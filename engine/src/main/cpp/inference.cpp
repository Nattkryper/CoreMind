#include <jni.h>
#include "llama.h"
#include <algorithm>
#include <memory>
#include <mutex>
#include <string>
#include <vector>

namespace {
enum Result { OK, INVALID_MODEL, LOW_MEMORY, CONTEXT_LIMIT, GENERATION };

// Synchronous callbacks only. No JVM references survive this call.
struct Stream {
    JNIEnv *env;
    jobject receiver;
    jmethodID active;
    jmethodID piece;

    bool running() const {
        if (env->ExceptionCheck()) return false;
        const bool result = env->CallBooleanMethod(receiver, active);
        return !env->ExceptionCheck() && result;
    }

    bool send(const char *data, int len) const {
        auto bytes = env->NewByteArray(len);
        if (!bytes) return false;
        env->SetByteArrayRegion(bytes, 0, len, reinterpret_cast<const jbyte *>(data));
        if (env->ExceptionCheck()) return false;
        const bool result = env->CallBooleanMethod(receiver, piece, bytes);
        env->DeleteLocalRef(bytes);
        return !env->ExceptionCheck() && result;
    }
};

std::string read_bytes(JNIEnv *env, jbyteArray input) {
    const int n = env->GetArrayLength(input);
    std::string bytes(n, '\0');
    env->GetByteArrayRegion(input, 0, n, reinterpret_cast<jbyte *>(bytes.data()));
    return bytes;
}

Result generate(Stream &out, const std::string &path, std::string prompt,
                int threads, int context, int limit, float temperature, int top_k,
                float top_p, float min_p, float repeat, int seed, jlong cache_budget) {
    static std::once_flag once;
    std::call_once(once, [] {
        llama_log_set([](ggml_log_level, const char *, void *) {}, nullptr);
        llama_backend_init();
    });
    if (!out.running()) return OK;
    auto params = llama_model_default_params();
    params.n_gpu_layers = 0;
    params.load_mode = LLAMA_LOAD_MODE_MMAP;
    params.progress_callback_user_data = &out;
    params.progress_callback = [](float, void *state) {
        return static_cast<Stream *>(state)->running();
    };
    std::unique_ptr<llama_model, decltype(&llama_model_free)> model(
        llama_model_load_from_file(path.c_str(), params), llama_model_free);
    if (!out.running()) return OK;
    auto *m = model.get();
    if (!m || llama_model_has_encoder(m) || !llama_model_has_decoder(m)) return INVALID_MODEL;
    const auto *vocab = llama_model_get_vocab(m);
    const auto *templ = llama_model_chat_template(m, nullptr);
    bool formatted = false;
    if (templ && *templ) {
        // Only llama.cpp's built-in formats are recognized. No Jinja interpreter.
        const llama_chat_message user{"user", prompt.c_str()};
        std::vector<char> buf(prompt.size() + 8192);
        const int n = llama_chat_apply_template(templ, &user, 1, true, buf.data(), buf.size());
        if (n > 0 && n <= static_cast<int>(buf.size())) {
            prompt.assign(buf.data(), n);
            formatted = true;
        }
    }
    context = std::min(context, llama_model_n_ctx_train(m));
    if (context <= limit) return CONTEXT_LIMIT;
    std::vector<llama_token> tokens(context);
    const int count = llama_tokenize(vocab, prompt.data(), prompt.size(), tokens.data(),
                                     context, true, formatted);
    if (count < 1 || count > context - limit) return CONTEXT_LIMIT;

    // Estimate f16 key + value storage for standard attention before creating the context.
    const int heads = llama_model_n_head(m);
    const int kv_heads = llama_model_n_head_kv(m);
    if (heads <= 0 || kv_heads <= 0) return INVALID_MODEL;
    const double kv = 4.0 * context * llama_model_n_layer(m) * llama_model_n_embd(m)
                    * kv_heads / heads;
    if (kv > cache_budget) return LOW_MEMORY;
    auto options = llama_context_default_params();
    options.n_ctx = context;
    options.n_threads = options.n_threads_batch = threads;
    options.n_batch = options.n_ubatch = 64;
    std::unique_ptr<llama_context, decltype(&llama_free)> ctx(
        llama_init_from_model(m, options), llama_free);
    if (!ctx) return GENERATION;
    std::unique_ptr<llama_sampler, decltype(&llama_sampler_free)> chain(
        llama_sampler_chain_init(llama_sampler_chain_default_params()), llama_sampler_free);
    if (!chain) return LOW_MEMORY;
    auto add = [&](llama_sampler *s) {
        if (!s) throw std::bad_alloc();
        llama_sampler_chain_add(chain.get(), s);
    };
    if (repeat != 1.0f)
        add(llama_sampler_init_penalties(llama_vocab_n_tokens(vocab), 64, repeat, 0, 0));
    if (temperature == 0) {
        add(llama_sampler_init_greedy());
    } else {
        add(llama_sampler_init_top_k(top_k));
        add(llama_sampler_init_top_p(top_p, 1));
        add(llama_sampler_init_min_p(min_p, 1));
        add(llama_sampler_init_temp(temperature));
        add(llama_sampler_init_dist(seed));
    }

    std::unique_ptr<llama_batch_ext, decltype(&llama_batch_ext_free)> batch(
        llama_batch_ext_init(ctx.get()), llama_batch_ext_free);
    if (!batch) return LOW_MEMORY;
    auto *b = batch.get();
    int pos = 0;
    int end = count;
    while (out.running()) {
        llama_batch_ext_clear(b);
        int idx = -1;
        const int stop = std::min(pos + 64, end);
        while (pos < stop) {
            idx = llama_batch_ext_add_token(b, 0, tokens[pos]);
            if (idx < 0 || !llama_batch_ext_set_pos(b, idx, &pos)) return GENERATION;
            ++pos;
        }
        if (!llama_batch_ext_set_output_logits(b, idx, true) ||
            llama_process(ctx.get(), LLAMA_PROCESS_TYPE_DECODE, b)) return GENERATION;
        if (pos < end) continue;
        const auto id = llama_sampler_sample(chain.get(), ctx.get(), -1);
        if (id < 0) return GENERATION;
        if (llama_vocab_is_eog(vocab, id)) break;
        char buf[8192];
        const int n = llama_token_to_piece(vocab, id, buf, sizeof(buf), 0, false);
        if (n < 0) return GENERATION;
        if (n && !out.send(buf, n)) break;
        tokens[end++] = id;
        if (end == count + limit) break;
    }
    return OK;
}
} // namespace

extern "C" JNIEXPORT jint JNICALL
Java_dev_coremind_engine_NativeStream_run(JNIEnv *env, jobject receiver,
        jbyteArray path, jbyteArray prompt, jint threads, jint context, jint limit,
        jfloat temperature, jint top_k, jfloat top_p, jfloat min_p, jfloat repeat,
        jint seed, jlong cache_budget) {
    try {
        auto type = env->GetObjectClass(receiver);
        if (!type) return GENERATION;
        auto active = env->GetMethodID(type, "active", "()Z");
        if (!active) return GENERATION;
        auto piece = env->GetMethodID(type, "piece", "([B)Z");
        if (!piece) return GENERATION;
        Stream out{env, receiver, active, piece};
        auto file = read_bytes(env, path);
        if (env->ExceptionCheck()) return GENERATION;
        auto input = read_bytes(env, prompt);
        if (env->ExceptionCheck()) return GENERATION;
        return generate(out, file, input, threads, context, limit, temperature,
                        top_k, top_p, min_p, repeat, seed, cache_budget);
    } catch (const std::bad_alloc &) {
        return LOW_MEMORY;
    } catch (...) {
        return GENERATION;
    }
}
