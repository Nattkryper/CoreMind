# System design • 0.0.1-dev

## Implemented

- `:app` is an Android application. MainActivity owns the Compose shell, navigation state and window privacy flag. Preferences DataStore holds theme, dynamic color, screenshot policy, advanced settings, sampling controls and shared instructions in app-private storage. Drafts and LocalSession ViewModels survive activity recreation. Only the current exchange is in memory. Instructions are prepended as plain text to a user turn.
- `:core` is a Kotlin/JVM library without Android or engine dependencies. ModelStore streams the SAF input into a random temporary file, checks space, bounds metadata inspection, syncs and moves it inside noBackupFilesDir/models. Sanitized labels and a 96-bit SHA-256 prefix identify duplicates. This fingerprint does not establish publisher authenticity. If provided, the full trusted SHA-256 must match both incoming bytes and any reused local copy. Input is captured before starting the IO job. Gguf.kt limits metadata bytes, dimensions and counts, reads architecture, rejects multi-part files and checks data offsets. Native validation remains necessary.
- `:engine` is an Android library independent of the UI. InferenceEngine.generate(File, String, GenerationSettings) returns a cold Flow. A process-wide mutex serializes requests. LlamaEngine checks header and ActivityManager headroom before the JNI call on Dispatchers.Default. Storage reads during import run on IO. UI receives incremental decoded UTF-8.
- NativeStream.run receives UTF-8 byte arrays, sampling limits and the estimated remaining KV budget. Synchronous active() and piece(byte[]) callbacks poll cancellation and pass partial bytes under backpressure. Native result codes map to invalid model, low memory, context overflow or generation failure. A call owns its mmap model, context, sampler and batches via RAII. No persistent native handles. Backend initialization is once per process. Model, context and KV cache are released each turn. CPU only, baseline ARMv8-A, 64-token prompt batches, recognized llama templates or raw fallback. No Jinja execution. Estimates cannot guarantee survival under memory pressure.

## Trust boundaries

No INTERNET, storage or microphone permission. SAF providers may themselves access remote files chosen by the user. No content URI grants retained. No embedded web content, telemetry, credential storage or tool calls. Android backup and device transfer exclusions are explicit. Debug APK is debuggable. App-private preferences are not independently encrypted. Treat the in-process parser as a remaining risk and restrict testing to trusted models. No automatic network fallback.

## Planned boundaries

Room migrations will cover Conversation → Message (parent ID for branches), Model, Assistant, Preset, Memory, Document → Chunk, Benchmark and ToolGrant. Keep model binaries outside SQL. Persist messages transactionally, exclude temporary chats and test deletion cascades. Introduce repositories between ViewModels and Room. Add Vulkan behind device capability checks with explicit CPU fallback. Future engines adapt InferenceEngine. Evaluate NPU separately.

Separate opt-in network clients for discovery, downloads, and remote inference. Enforce offline mode and explicit endpoint routing before I/O. Keep credentials in Keystore-backed storage. Treat document and tool content as data, enforce authorization and limits in the host. Voice and retrieval get separate lifecycle and memory budgets. See [decisions](DECISIONS.md) for versions and tradeoffs.
