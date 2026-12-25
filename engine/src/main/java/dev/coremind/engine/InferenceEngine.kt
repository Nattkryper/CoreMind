package dev.coremind.engine

import android.app.ActivityManager
import android.content.Context
import java.io.DataInputStream
import java.io.File
import java.nio.ByteBuffer
import java.nio.CharBuffer
import java.nio.charset.CodingErrorAction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.trySendBlocking
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

interface InferenceEngine {
    /** Cold stream. Cancelling collection requests cooperative stop and native cleanup. */
    fun generate(
        model: File,
        prompt: String,
        settings: GenerationSettings = GenerationSettings()
    ): Flow<String>
}

data class GenerationSettings(
    val threads: Int = Runtime.getRuntime().availableProcessors().coerceIn(1, 4),
    val contextLength: Int = 2048,
    val maxTokens: Int = 256,
    val temperature: Float = 0.7f,
    val topK: Int = 40,
    val topP: Float = 0.95f,
    val minP: Float = 0.05f,
    val repetitionPenalty: Float = 1.1f,
    val seed: Int = -1
) {
    init {
        require(threads in 1..32 && contextLength in 128..8192)
        require(maxTokens in 1 until contextLength)
        require(temperature in 0f..2f && topK in 1..256)
        require(topP > 0f && topP <= 1f && minP in 0f..1f)
        require(repetitionPenalty in 0.5f..2f)
    }
}

enum class Failure { INVALID_MODEL, LOW_MEMORY, CONTEXT_LIMIT, GENERATION }
class InferenceException(val reason: Failure) : Exception(reason.name)

internal fun cacheBudget(available: Long, threshold: Long, modelBytes: Long): Long {
    // Leave space for Android and scratch buffers. Only an estimate, never a guarantee.
    val remainder = available - maxOf(threshold, available / 4)
    if (modelBytes <= 0 || remainder <= modelBytes) throw InferenceException(Failure.LOW_MEMORY)
    return remainder - modelBytes
}

internal fun checkHeader(file: File) {
    if (!file.isFile || file.length() < 24) throw InferenceException(Failure.INVALID_MODEL)
    DataInputStream(file.inputStream()).use {
        if (it.readInt() != 0x47475546 || Integer.reverseBytes(it.readInt()) !in 2..3 ||
            java.lang.Long.reverseBytes(it.readLong()) !in 1L..500_000L ||
            java.lang.Long.reverseBytes(it.readLong()) !in 1L..100_000L
        ) throw InferenceException(Failure.INVALID_MODEL)
    }
}

class LlamaEngine(context: Context) : InferenceEngine {
    private val manager = requireNotNull(context.applicationContext.getSystemService(ActivityManager::class.java))

    override fun generate(model: File, prompt: String, settings: GenerationSettings): Flow<String> =
        channelFlow {
            lock.withLock {
                if (prompt.length > 65536) throw InferenceException(Failure.CONTEXT_LIMIT)
                require(prompt.isNotBlank() && '\u0000' !in prompt)
                checkHeader(model)
                val mem = ActivityManager.MemoryInfo().also(manager::getMemoryInfo)
                if (mem.lowMemory) throw InferenceException(Failure.LOW_MEMORY)
                val budget = cacheBudget(mem.availMem, mem.threshold, model.length())
                val utf8 = PieceDecoder()
                val stream = NativeStream({ isActive }) { bytes ->
                    val text = utf8.decode(bytes)
                    text.isEmpty() || trySendBlocking(text).isSuccess
                }
                ensureActive()
                val status = with(settings) {
                    stream.run(
                        model.absolutePath.encodeToByteArray(), prompt.encodeToByteArray(),
                        threads, contextLength, maxTokens, temperature, topK, topP,
                        minP, repetitionPenalty, seed, budget
                    )
                }
                ensureActive()
                if (status != 0) throw InferenceException(
                    when (status) {
                        1 -> Failure.INVALID_MODEL
                        2 -> Failure.LOW_MEMORY
                        3 -> Failure.CONTEXT_LIMIT
                        else -> Failure.GENERATION
                    }
                )
                val tail = utf8.decode(byteArrayOf(), final = true)
                if (tail.isNotEmpty()) send(tail)
            }
        }.flowOn(Dispatchers.Default)

    private companion object {
        // One memory-intensive request at a time, even across different activities.
        val lock = Mutex()
    }
}

// Raw token bytes may split a Unicode scalar, including supplementary characters.
internal class PieceDecoder {
    private val decoder = Charsets.UTF_8.newDecoder()
        .onMalformedInput(CodingErrorAction.REPLACE)
        .onUnmappableCharacter(CodingErrorAction.REPLACE)
    private val buffer = ByteBuffer.allocate(8192 + 4)
    private val chars = CharBuffer.allocate(buffer.capacity())

    fun decode(piece: ByteArray, final: Boolean = false): String {
        buffer.put(piece)
        buffer.flip()
        chars.clear()
        check(decoder.decode(buffer, chars, final).isUnderflow)
        buffer.compact()
        chars.flip()
        return chars.toString()
    }
}

private class NativeStream(
    private val running: () -> Boolean,
    private val emitBytes: (ByteArray) -> Boolean
) {
    fun active(): Boolean = running()
    fun piece(bytes: ByteArray): Boolean = emitBytes(bytes)
    external fun run(
        path: ByteArray, prompt: ByteArray, threads: Int, context: Int,
        limit: Int, temperature: Float, topK: Int, topP: Float, minP: Float,
        repeat: Float, seed: Int, cacheBudget: Long
    ): Int

    companion object {
        init { System.loadLibrary("local_engine") }
    }
}
