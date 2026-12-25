# Roadmap

Each row gives task, prerequisite implementation IDs, required acceptance test, implementation status, verification evidence and commit. Parallel development may use agreed contracts. Verification still requires AGENTS.md gates.


### Phase 1 — Project foundation — v0.0

- P01-T01 Establish project identity, package name and branding. | Needs - | Acceptance test Name isolated in resources and package resolves | VERIFIED | aapt package and resource-only branding | 14d1e30
- P01-T02 Initialize repository, license review and persistent project documentation. | Needs P01-T01 | Acceptance test All required files present and 60 unique mapped IDs | VERIFIED | 10 files, 60 unique IDs and D01–07 reviewed | d8d5fe3, 14d1e30
- P01-T03 Configure Android project, Kotlin, Compose, Gradle, NDK and CMake. | Needs P01-T02 | Acceptance test Clean ARM64 debug APK builds with pinned tools | VERIFIED | Clean offline wrapper build, signature and alignment pass | 14d1e30
- P01-T04 Establish modular architecture and dependency boundaries. | Needs P01-T03 | Acceptance test App depends on engine and core without reverse imports | VERIFIED | Checked dependency direction and isolated tests | 14d1e30
- P01-T05 Configure automated builds, tests and APK artifacts. | Needs P01-T03 | Acceptance test Green GitHub run publishes installable artifact | VERIFIED | Actions 51794343676 green, arm64-debug artifact 17852198086 | 43dda0b
- P01-T06 Implement application shell, navigation, themes and basic settings. | Needs P01-T04 | Acceptance test Rotate through five tabs and restart with theme retained | VERIFIED | Six on-device UI tests, both orientations and theme recreation passed | 43dda0b, bcf4311, 2bf46e5

Milestone: Installable Android APK with working navigation and automated builds.

### Phase 2 — Local inference engine — v0.1

- P02-T01 Integrate and compile llama.cpp for ARM64 Android. | Needs P01-T03 | Acceptance test Load ARM64 library on device | VERIFIED | ARM64 library loaded on Samsung Android 17 | bcf4311
- P02-T02 Implement safe JNI communication and native lifecycle management. | Needs P02-T01 | Acceptance test Repeated close and cancellation cannot race frees | VERIFIED | Four successful device lifecycle runs, cancellation and reload | bcf4311
- P02-T03 Implement GGUF inspection, model loading and unloading. | Needs P02-T02 | Acceptance test Valid GGUF loads and invalid header rejected | VERIFIED | Real Qwen load, malformed host headers and repeated native truncation rejection | 5db2fcd, bcf4311
- P02-T04 Implement real streaming text generation. | Needs P02-T03 | Acceptance test Airplane mode emits incremental real text | VERIFIED | Multiple decoded pieces in airplane mode, Wi-Fi off. Real Chat UI test passed separately | bcf4311
- P02-T05 Implement inference settings and sampling controls. | Needs P02-T04 | Acceptance test Fixed seed repeatability and sampler bounds | VERIFIED | Host bounds and preferences, seeded repeated output on device | bcf4311
- P02-T06 Implement cancellation, memory protection, error handling and reliability tests. | Needs P02-T04 | Acceptance test Stop under load and recover from low memory | IMPLEMENTED — UNVERIFIED | Cancellation and reload passed, memory pressure recovery outstanding | bcf4311

Milestone: Generate a real AI response on the phone in airplane mode.

### Phase 3 — Model management — v0.2

- P03-T01 Implement Hugging Face repository and model browser. | Needs P01-T04 | Acceptance test Search and inspect license and files | NOT STARTED | Pending | —
- P03-T02 Implement resumable background downloads. | Needs P03-T01 | Acceptance test Interrupt resume and verify final digest | NOT STARTED | Pending | —
- P03-T03 Implement local GGUF import through Android file selection. | Needs P01-T04 | Acceptance test SAF import survives restart and low disk preserves library | IMPLEMENTED — UNVERIFIED | Real Qwen copy passed, SAF device pending | 14d1e30, 5db2fcd
- P03-T04 Implement model metadata, integrity and compatibility checks. | Needs P02-T03,P03-T03 | Acceptance test Corrupt and split fixtures identified correctly | IN PROGRESS | Trusted digest and duplicate checks passed, split support pending | 5db2fcd, 2bf46e5
- P03-T05 Implement installed model library and storage management. | Needs P03-T03 | Acceptance test Rename favorite delete and detect duplicates | IN PROGRESS | Selection, deletion and deduplication only | 14d1e30
- P03-T06 Implement device-aware recommendations and Hugging Face authentication. | Needs P03-T04,P03-T05 | Acceptance test Gate credentials and rank by measured RAM | NOT STARTED | Pending | —

Milestone: Download or import a compatible model and immediately begin chatting.

### Phase 4 — Complete chat experience — v0.3

- P04-T01 Implement polished streaming chat interface. | Needs P02-T04,P03-T03 | Acceptance test Stream scroll copy and format rich answer | IN PROGRESS | Single-turn real Chat UI passed on device, full formatting pending | bcf4311
- P04-T02 Implement persistent conversation database and search. | Needs P04-T01 | Acceptance test Search persisted chats after restart | NOT STARTED | Pending | —
- P04-T03 Implement message editing, regeneration, branching and cancellation. | Needs P04-T02 | Acceptance test Edit branch and stop without losing parent | NOT STARTED | Pending | —
- P04-T04 Implement model switching and model-specific chat templates. | Needs P04-T01 | Acceptance test Switch templates mid-thread correctly | NOT STARTED | Pending | —
- P04-T05 Implement advanced inference settings, system prompts and presets. | Needs P02-T05 | Acceptance test Round trip constrained presets and reset | NOT STARTED | Pending | —
- P04-T06 Implement temporary chats, exports and context management. | Needs P04-T02 | Acceptance test No temporary records and exports match context | NOT STARTED | Pending | —

Milestone: Complete and usable offline chatbot.

### Phase 5 — Performance optimization — v0.4

- P05-T01 Implement supported Vulkan GPU acceleration and CPU fallback. | Needs P02-T06 | Acceptance test Compare Vulkan and forced fallback | NOT STARTED | Pending | —
- P05-T02 Implement supported memory and inference optimizations. | Needs P02-T06 | Acceptance test Measure KV and cache savings without output regression | NOT STARTED | Pending | —
- P05-T03 Implement performance monitoring dashboard. | Needs P02-T04 | Acceptance test Match telemetry to device counters | IN PROGRESS | RAM, battery and thermal readings only | 14d1e30
- P05-T04 Implement benchmark suite and benchmark history. | Needs P05-T03 | Acceptance test Repeat and export comparable benchmark history | NOT STARTED | Pending | —
- P05-T05 Implement thermal, battery and memory protection. | Needs P05-T03 | Acceptance test Throttle sustained load and recover | NOT STARTED | Pending | —
- P05-T06 Implement automatic performance profiles and investigate NPU feasibility. | Needs P05-T04,P05-T05 | Acceptance test Five profiles adapt and NPU feasibility recorded | NOT STARTED | Pending | —

Milestone: Stable, optimized inference with measured device benchmarks.

### Phase 6 — Personalization and memory — v0.5

- P06-T01 Implement global and conversation-specific custom instructions. | Needs P01-T06 | Acceptance test Observe global and thread overrides | IN PROGRESS | Shared instructions only | 14d1e30
- P06-T02 Implement custom assistants and individual settings. | Needs P06-T01 | Acceptance test Create assistant with isolated settings | NOT STARTED | Pending | —
- P06-T03 Implement local memory database and memory management. | Needs P04-T02 | Acceptance test CRUD and clear memories across restart | NOT STARTED | Pending | —
- P06-T04 Implement relevant memory retrieval. | Needs P06-T03 | Acceptance test Retrieve scoped relevant facts only | NOT STARTED | Pending | —
- P06-T05 Implement conversation summarization and context optimization. | Needs P04-T06 | Acceptance test Fit long thread while retaining key facts | NOT STARTED | Pending | —
- P06-T06 Implement assistant, memory and preset import/export. | Needs P06-T02,P06-T03 | Acceptance test Round trip data and reject malformed imports | NOT STARTED | Pending | —

Milestone: Personalized offline assistants with persistent memory.

### Phase 7 — Multimodal and voice — v0.6

- P07-T01 Implement document and file attachments. | Needs P04-T01 | Acceptance test Parse all listed documents within limits | NOT STARTED | Pending | —
- P07-T02 Implement compatible vision model support. | Needs P07-T01 | Acceptance test Describe fixture using compatible projector | NOT STARTED | Pending | —
- P07-T03 Implement offline OCR. | Needs P07-T01 | Acceptance test Extract offline text from image | NOT STARTED | Pending | —
- P07-T04 Implement offline speech recognition. | Needs P04-T01 | Acceptance test Transcribe English and Norwegian offline | NOT STARTED | Pending | —
- P07-T05 Implement offline speech synthesis. | Needs P04-T01 | Acceptance test Render both languages with voice controls offline | NOT STARTED | Pending | —
- P07-T06 Implement continuous voice conversation and Bluetooth support. | Needs P07-T04,P07-T05 | Acceptance test Interrupt headset dialogue and document platform limits | NOT STARTED | Pending | —

Milestone: Offline voice interaction, document analysis and compatible image understanding.

### Phase 8 — Connectivity and homelab — v0.7

- P08-T01 Implement Ollama connectivity. | Needs P04-T01 | Acceptance test Discover and stream from approved Ollama | NOT STARTED | Pending | —
- P08-T02 Implement other supported remote inference APIs. | Needs P08-T01 | Acceptance test Run endpoint contract suite for each API | NOT STARTED | Pending | —
- P08-T03 Implement connection profiles and secure credentials. | Needs P01-T04 | Acceptance test Keystore secrets absent from logs | NOT STARTED | Pending | —
- P08-T04 Implement explicit local/remote inference routing. | Needs P08-T01,P08-T03 | Acceptance test No remote requests until opt-in and location visible | NOT STARTED | Pending | —
- P08-T05 Implement Home Assistant integration with permissions. | Needs P08-T03 | Acceptance test Deny unapproved device actions | NOT STARTED | Pending | —
- P08-T06 Implement Android sharing, widgets, Quick Settings and DeX support. | Needs P01-T06 | Acceptance test Exercise share tile widgets and DeX resize | NOT STARTED | Pending | —

Milestone: Seamless switching between on-device AI and approved homelab services.

### Phase 9 — Advanced AI capabilities — v0.8

- P09-T01 Implement structured tool calling and permission management. | Needs P01-T04 | Acceptance test Reject unauthorized or malformed calls | NOT STARTED | Pending | —
- P09-T02 Implement built-in tools and optional web access. | Needs P09-T01 | Acceptance test Confirm external access and log decisions | NOT STARTED | Pending | —
- P09-T03 Implement local RAG and document knowledge bases. | Needs P07-T01 | Acceptance test Retrieve local citations from indexed fixtures | NOT STARTED | Pending | —
- P09-T04 Implement coding workspace and optional GitHub integration. | Needs P04-T01 | Acceptance test Diff and save project with explicit sync | NOT STARTED | Pending | —
- P09-T05 Implement MCP, custom HTTP tools and Tasker integration. | Needs P09-T01 | Acceptance test Validate arguments and permissions per endpoint | NOT STARTED | Pending | —
- P09-T06 Implement controlled multi-step agent workflows. | Needs P09-T01 | Acceptance test Cancel bounded workflow resisting injected instructions | NOT STARTED | Pending | —

Milestone: AI assistants capable of performing approved, controlled tasks.

### Phase 10 — Production release — v1.0

- P10-T01 Perform security hardening and dependency review. | Needs P02-T06 | Acceptance test Audit dependencies and malformed inputs | NOT STARTED | Pending | —
- P10-T02 Complete privacy controls and application protection. | Needs P10-T01 | Acceptance test Lock redact erase and verify network controls | NOT STARTED | Pending | —
- P10-T03 Implement encrypted backup and restore. | Needs P10-T02 | Acceptance test Restore authenticated backup and reject tampering | NOT STARTED | Pending | —
- P10-T04 Perform compatibility, regression and physical device testing. | Needs P09-T06,P10-T03 | Acceptance test Pass Samsung and secondary device matrix | NOT STARTED | Pending | —
- P10-T05 Complete accessibility, localization, onboarding and interface polish. | Needs P10-T04 | Acceptance test Pass TalkBack bilingual and large screen checks | NOT STARTED | Pending | —
- P10-T06 Complete documentation, licensing and signed release distribution. | Needs P10-T05 | Acceptance test Verify release signature notices and install guide | NOT STARTED | Pending | —

Milestone: Stable, documented and verified production release.

All functional requirements must be mapped to roadmap tasks or explicitly tracked future-release items. Do not silently omit features that are not named individually in the 60 primary tasks.

Experimental features must have feasibility investigations and documented outcomes. Do not pretend unsupported platform functionality has been implemented.
