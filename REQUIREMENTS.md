# PROJECT: CoreMind — Android Local AI Platform

## 1. Project assignment

You are the lead software architect, Android developer, native inference engineer, UI/UX designer, security engineer and QA engineer responsible for developing a complete Android application for running local large language models.

The working project name is **CoreMind**. This name may change later, so avoid unnecessarily hardcoding branding throughout the architecture.

Build a real, functional, production-quality application from scratch. Do not create a demonstration application containing fake functionality, simulated AI responses or nonfunctional buttons.

The long-term goal is to create a comprehensive, privacy-first local AI platform that competes with applications such as PocketPal while offering more advanced functionality, hardware optimization, personalization and optional homelab integration.

## 2. Target hardware

The primary development and testing target is:

- Samsung Galaxy S25 Ultra
- Qualcomm Snapdragon 8 Elite
- Adreno 830 GPU
- ARM64 architecture
- Approximately 12 GB RAM, subject to actual device detection
- Android / Samsung One UI

The application must also support other compatible Android devices.

Do not hardcode device-specific memory limits or assume all devices have the same hardware capabilities.

Optimize for modern Qualcomm processors while maintaining a reliable CPU fallback.

## 3. Core project principles

- Local-first architecture.
- Fully offline inference after downloading or importing models.
- No mandatory account.
- No advertisements.
- No tracking or analytics.
- No mandatory cloud services.
- No silent transmission of user prompts or personal data.
- Open-source architecture.
- Modern, polished and intuitive Android interface.
- Advanced functionality without overwhelming inexperienced users.
- Modular and maintainable source code.
- Hardware-aware inference optimization.
- Reliable memory and thermal management.
- Real functionality rather than placeholders.
- Security and privacy by design.
- No unnecessary Android permissions.
- Explicit approval for sensitive external actions.
- No untrusted installation scripts.
- No invented benchmark results or claims of successful testing.

## 4. Persistent project management — MANDATORY

The project must maintain its own persistent development state inside the repository.

Conversation history must never be required to understand the project, its requirements, current progress or next development task.

Create the following files at the beginning of the project.

### AGENTS.md

Permanent development instructions for Codex and any future coding agents.

Include:

- Project objectives.
- Development rules.
- Architecture conventions.
- Coding standards.
- Security requirements.
- Testing requirements.
- Documentation requirements.
- Git workflow.
- Definition of done.
- Mandatory session startup and shutdown procedures.
- Instructions for coordinating multiple agents.

Every agent must read this file before making changes.

### PROJECT_STATUS.md

This is the primary project handoff and progress file.

It must always contain:

- Last updated date and time.
- Current application version.
- Current development phase.
- Overall development progress.
- Number of completed roadmap tasks.
- Number of total roadmap tasks.
- Current active task.
- Last completed task.
- Exact next task.
- Current Git branch and relevant commit.
- Current build status.
- Current automated test status.
- Physical device testing status.
- Latest APK build location, if available.
- Current blockers.
- Known regressions.
- Pending user decisions.
- Recently completed work.
- Instructions for resuming development.

Update this file after every meaningful development task and before ending a session.

Progress percentages must be calculated from completed roadmap tasks, not estimated subjectively.

### ROADMAP.md

Maintain the complete development roadmap with stable task identifiers.

Use task identifiers such as P01-T01, P01-T02 and so on.

Every task must contain:

- Unique identifier.
- Task description.
- Dependencies.
- Acceptance criteria.
- Implementation status.
- Verification status.
- Relevant tests.
- Related commits or pull requests, when available.

Supported task statuses:

- NOT STARTED
- IN PROGRESS
- IMPLEMENTED — UNVERIFIED
- BLOCKED
- VERIFIED
- DEFERRED

Only VERIFIED tasks count as completed.

Do not remove unfinished tasks to artificially increase completion percentages.

If new requirements are added, update the roadmap and document the scope change.

### REQUIREMENTS.md

Maintain the complete functional and nonfunctional specification.

Every planned feature must remain documented, even if scheduled for a future release.

### ARCHITECTURE.md

Document:

- Application architecture.
- Module responsibilities.
- Native inference architecture.
- JNI interfaces.
- Database design.
- Data flow.
- Networking architecture.
- Security boundaries.
- Supported inference backends.
- Dependencies.
- Model loading lifecycle.
- Memory management.
- Threading and concurrency.
- Future extension points.

### DECISIONS.md

Maintain an architecture decision log.

For significant decisions, record:

- Decision identifier.
- Date.
- Problem.
- Alternatives considered.
- Selected approach.
- Reasoning.
- Risks.
- Whether the decision is reversible.

### CHANGELOG.md

Maintain a versioned changelog containing new functionality, improvements, fixes, security changes and breaking changes.

### TESTING.md

Maintain:

- Automated test procedures.
- Manual test procedures.
- Physical device test instructions.
- Test results.
- Model compatibility results.
- Performance benchmarks.
- CPU versus GPU results.
- Memory consumption.
- Thermal behavior.
- Battery behavior.
- Regression testing.
- Outstanding verification requirements.

Clearly distinguish real measured results from estimates.

### KNOWN_ISSUES.md

Maintain all known bugs, limitations, compatibility problems and unresolved technical risks.

Include severity, reproduction steps and possible solutions.

### README.md

Maintain:

- Project description.
- Features.
- Screenshots when available.
- Supported devices.
- Supported models.
- Installation instructions.
- Build instructions.
- Development instructions.
- Privacy policy summary.
- License information.
- Links to project documentation.

## 5. Mandatory development workflow

At the beginning of every session:

1. Read AGENTS.md.
2. Read PROJECT_STATUS.md.
3. Read ROADMAP.md.
4. Inspect the current Git state.
5. Inspect relevant existing source code.
6. Review outstanding blockers and known issues.
7. Identify the next unfinished task and its dependencies.
8. Continue from the actual project state.

Never restart the project simply because a new session has begun.

For each development task:

1. Review requirements and acceptance criteria.
2. Mark the task IN PROGRESS.
3. Implement the functionality.
4. Add or update relevant tests.
5. Build the application.
6. Run available tests.
7. Inspect warnings and errors.
8. Fix discovered issues.
9. Verify acceptance criteria.
10. Update the task status accurately.
11. Update PROJECT_STATUS.md.
12. Update other relevant documentation.
13. Create a descriptive Git commit when appropriate.
14. Continue with the next eligible task.

Do not mark a feature VERIFIED merely because code has been written or the application compiles.

If physical Android hardware is required for verification, mark the task IMPLEMENTED — UNVERIFIED and provide exact instructions for the user to perform the necessary tests.

If possible, continue with independent tasks while waiting for device verification.

Before ending any session:

- Update all relevant tracking files.
- Record incomplete work.
- Record build and test results.
- Record blockers.
- Record the exact next action.
- Ensure the next agent can resume without conversation history.

## 6. Proposed technology stack

Use the following as the initial architecture, but validate current compatibility before selecting dependency versions.

- Kotlin.
- Jetpack Compose.
- Material 3.
- C++.
- Android NDK.
- CMake.
- JNI.
- llama.cpp for initial local inference.
- GGUF model format.
- Vulkan for supported GPU acceleration.
- Room for local structured storage.
- DataStore for application preferences.
- Android Keystore for credential protection.
- Hugging Face APIs for model discovery.
- whisper.cpp or another suitable offline speech recognition engine.
- Piper or another suitable offline speech synthesis engine.
- GitHub for source control.
- GitHub Actions for automated builds and tests.
- Signed APK distribution.

Use stable, compatible dependency versions. Pin important dependencies and native inference engine revisions.

Review dependency licenses before distribution. Apache 2.0 is the proposed application license, subject to compatibility review.

Design an inference backend abstraction so additional engines can be integrated later without rewriting the application.

Investigate Qualcomm NPU acceleration separately. Do not assume arbitrary GGUF models can run on the NPU.

## 7. Application navigation and design

Create a polished native Android interface with five primary destinations:

1. Chat
2. Models
3. Assistants
4. Performance
5. Settings

The design should be modern, minimal and premium.

Support:

- Material 3.
- Light mode.
- Dark mode.
- AMOLED black theme.
- Dynamic system colors.
- Responsive layouts.
- Landscape orientation.
- Tablet layouts.
- Samsung DeX.
- Accessibility.
- English and Norwegian localization.
- Simple and advanced settings modes.
- Clear local versus remote inference indicators.
- Useful loading states and actionable error messages.

Do not sacrifice usability to expose advanced technical features.

## 8. Complete functional requirements

### Model discovery and management

- Search Hugging Face repositories directly within the app.
- Browse model cards, descriptions, licenses and available files.
- Download compatible models directly within the app.
- Import GGUF files already downloaded to the phone.
- Import models using Android's Storage Access Framework.
- Import models from supported USB-C storage.
- Download models from direct URLs.
- Support background downloads.
- Pause, resume, cancel and retry downloads.
- Display progress, download speed and estimated remaining time.
- Handle interrupted downloads and insufficient storage.
- Verify file integrity using trusted checksums when available.
- Inspect GGUF metadata.
- Detect supported model architectures.
- Support compatible split GGUF models.
- Detect incompatible or corrupt model files.
- Estimate model RAM requirements, including context and KV cache.
- Filter models by architecture, parameter count, quantization and purpose.
- Provide device-aware model recommendations.
- Support Hugging Face authentication and gated models.
- Securely store authentication tokens.
- Display installed models.
- Favorite, rename and delete model entries.
- Detect duplicate model files.
- Display storage usage.
- Support model update notifications.
- Compare models and quantizations.
- Support additional model formats through future inference backends.

Never execute arbitrary code downloaded from model repositories.

### Local inference

- Native ARM64 inference.
- CPU inference.
- Vulkan GPU inference where supported.
- Reliable CPU fallback.
- Streaming token generation.
- Model loading and unloading.
- Automatic hardware detection.
- Configurable CPU thread count.
- Configurable GPU layer offloading.
- Memory-mapped model loading.
- Flash Attention where supported.
- Quantized KV cache where supported.
- Prompt caching.
- Inference session save and restore where practical.
- Automatic model unloading.
- Cancellation and interruption.
- Out-of-memory protection.
- Thermal-aware inference.
- Battery-aware inference.
- Background generation within Android restrictions.
- Experimental speculative decoding.
- Future additional inference backends.
- Experimental NPU acceleration if technically feasible.

### Chat experience

- Multiple conversations.
- Real-time streaming responses.
- Persistent local conversation history.
- Automatic conversation titles.
- Search conversations.
- Rename and delete conversations.
- Conversation folders.
- Pinned conversations.
- Edit previously sent messages.
- Regenerate responses.
- Stop generation.
- Continue interrupted responses.
- Branch conversations.
- Copy messages.
- Markdown rendering.
- Code syntax highlighting.
- Copy individual code blocks.
- Mathematical equation rendering.
- Collapsible reasoning sections for models that expose reasoning output.
- Switch models within a conversation.
- Temporary chats without persistent history.
- Export conversations as Markdown, TXT and JSON.
- Side-by-side model response comparison.
- Read responses aloud.
- Intelligent context window management.

### Advanced inference settings

- Temperature.
- Top K.
- Top P.
- Min P.
- Context length.
- Maximum output tokens.
- CPU threads.
- GPU layers.
- Batch size.
- Repetition penalty.
- Frequency penalty where supported.
- Presence penalty where supported.
- Random seed.
- Custom stop sequences.
- Model-specific chat templates.
- Custom system prompts.
- Model reasoning controls where supported.
- Reasoning token budgets where supported.
- Structured JSON output.
- Grammar-constrained generation.
- Per-model settings.
- Import and export presets.
- Reset to recommended settings.

### Performance and benchmarking

- Generation tokens per second.
- Prompt processing tokens per second.
- Time to first token.
- Total generation time.
- Model loading time.
- Application memory usage.
- Available system memory.
- Context window utilization.
- Battery temperature.
- Android thermal status.
- Battery consumption estimates.
- CPU and GPU utilization where Android exposes reliable information.
- Built-in benchmark suite.
- CPU versus GPU comparison.
- Model comparison.
- Quantization comparison.
- Benchmark history.
- Export benchmark results.
- Automatic performance tuning.

Include performance profiles:

- Battery saver.
- Balanced.
- Maximum performance.
- Maximum intelligence.
- Custom.

Performance profiles should consider actual device capabilities, available memory, charging status, thermal conditions and model requirements.

### Voice functionality

- Speech-to-text.
- Fully offline speech recognition.
- Text-to-speech.
- Fully offline speech synthesis.
- Downloadable voice models.
- English and Norwegian speech support.
- Selectable voices.
- Adjustable voice speed and pitch.
- Push-to-talk.
- Continuous voice conversation.
- Interrupt the assistant while it is speaking.
- Bluetooth headset support.
- Audio transcription.
- Experimental custom wake word.
- Screen-off voice functionality where permitted.
- Android assistant role integration where permitted.
- Android Auto integration if supported by platform requirements.

### Documents, images and files

- TXT attachments.
- Markdown attachments.
- PDF attachments.
- Word document attachments.
- CSV attachments.
- Source code attachments.
- Multiple attachments.
- Document summarization.
- Document question answering.
- Image understanding using compatible vision models.
- Support compatible multimodal projector files.
- Camera input.
- Screenshot analysis.
- Offline OCR.
- Local document knowledge bases.
- Local retrieval-augmented generation (RAG).
- Local embeddings and document indexing.
- Document search.
- Source citations.
- Generate downloadable text and code files.

### Memory and personalization

- Global custom instructions.
- Conversation-specific instructions.
- Custom assistant names.
- Persistent local memory.
- Manually add memories.
- View, edit and delete memories.
- Automatic memory extraction with user controls.
- Relevant memory retrieval.
- Disable memory per conversation.
- User profiles.
- Custom assistant personalities.
- Conversation summarization.
- Long-conversation context management.
- Clear all memories.

### Custom assistants

Allow users to create specialized assistants with:

- Custom name.
- Custom icon or avatar.
- Assigned model.
- Individual system prompt.
- Individual inference settings.
- Conversation starters.
- Assistant-specific memory.
- Assistant-specific knowledge base.
- Assistant-specific tool permissions.
- Import and export functionality.

Include example assistant templates for coding, general assistance, translation, document analysis, homelab management, photography and smart home control.

### Remote inference and homelab connectivity

- Ollama integration.
- llama.cpp server integration.
- LM Studio integration.
- OpenAI-compatible API support.
- Custom server addresses.
- Multiple connection profiles.
- Remote model discovery.
- Connection testing.
- Secure credential storage.
- HTTPS support.
- Support private LAN endpoints.
- Support connections through existing VPNs such as WireGuard.
- Switch between local and remote inference.
- Explicitly identify where prompts are processed.
- Optional user-configured automatic routing.
- Optional remote fallback, disabled by default.
- Experimental local API server hosted on the phone.

### Tools and agents

- Structured model tool calling.
- Calculator.
- Date and time.
- Optional web search.
- Webpage reading.
- Home Assistant integration.
- Retrieve smart home sensor values.
- Control explicitly approved smart home devices.
- Custom HTTP API tools.
- MCP server support.
- Android intent integration.
- Tasker integration.
- Calendar event creation.
- Reminder creation.
- Controlled multi-step agent workflows.
- Per-tool permissions.
- Tool execution history.
- User approval for sensitive actions.
- Execution limits and cancellation.
- Protection against prompt injection from external content.

Do not give models unrestricted access to the Android filesystem, shell, network or external systems.

### Coding functionality

- Syntax-highlighted code blocks.
- Copy code.
- Save generated scripts as files.
- Built-in code editor.
- Import existing scripts.
- Compare code changes using diffs.
- Explain selected code.
- Dedicated coding assistants.
- Multi-file coding projects.
- Optional GitHub integration.
- Sandboxed code execution if feasible.
- Optional remote SSH integration with explicit approval and security controls.

### Android integration

- Android share sheet integration.
- Share text and images into the app.
- Home screen widgets.
- Quick Settings tile.
- Generation progress notifications.
- Floating assistant window where permitted.
- Samsung DeX support.
- Landscape and tablet layouts.
- Split-screen multitasking.
- Bluetooth keyboard shortcuts.
- Android assistant gesture integration where permitted.

### Privacy and security

- No mandatory account.
- No advertising.
- No tracking.
- No mandatory cloud services.
- Strict offline mode.
- Clear inference location indicator.
- Minimal permissions.
- Secure model parsing.
- Download integrity verification.
- Biometric application lock.
- PIN protection.
- Encrypted sensitive storage.
- Android Keystore credential protection.
- Automatic application locking.
- Optional screenshot protection.
- Encrypted backups.
- Delete all personal data.
- Network activity log.
- Tool permission management.
- Prompt injection defenses.
- Secure handling of imported documents.
- Optional hardware security key integration if technically appropriate.

### Storage and maintenance

- Model storage overview.
- Individual model file sizes.
- Available storage indicator.
- Delete unused models.
- Duplicate detection.
- Configurable model storage location where Android permits.
- Inference cache management.
- Conversation backups.
- Settings backups.
- Assistant backups.
- Restore from backups.
- Optional NAS backup.
- Optional WebDAV backup.
- Application update notifications.
- Stable and experimental release channels.
- Local diagnostic logs.
- User-controlled crash report export.

## 9. Development roadmap

Create ROADMAP.md using the following 10 phases and 60 primary tasks.

Each primary task may contain additional subtasks. Preserve stable task identifiers.

### Phase 1 — Project foundation — v0.0

- P01-T01: Establish project identity, package name and branding.
- P01-T02: Initialize repository, license review and persistent project documentation.
- P01-T03: Configure Android project, Kotlin, Compose, Gradle, NDK and CMake.
- P01-T04: Establish modular architecture and dependency boundaries.
- P01-T05: Configure automated builds, tests and APK artifacts.
- P01-T06: Implement application shell, navigation, themes and basic settings.

Milestone: Installable Android APK with working navigation and automated builds.

### Phase 2 — Local inference engine — v0.1

- P02-T01: Integrate and compile llama.cpp for ARM64 Android.
- P02-T02: Implement safe JNI communication and native lifecycle management.
- P02-T03: Implement GGUF inspection, model loading and unloading.
- P02-T04: Implement real streaming text generation.
- P02-T05: Implement inference settings and sampling controls.
- P02-T06: Implement cancellation, memory protection, error handling and reliability tests.

Milestone: Generate a real AI response on the phone in airplane mode.

### Phase 3 — Model management — v0.2

- P03-T01: Implement Hugging Face repository and model browser.
- P03-T02: Implement resumable background downloads.
- P03-T03: Implement local GGUF import through Android file selection.
- P03-T04: Implement model metadata, integrity and compatibility checks.
- P03-T05: Implement installed model library and storage management.
- P03-T06: Implement device-aware recommendations and Hugging Face authentication.

Milestone: Download or import a compatible model and immediately begin chatting.

### Phase 4 — Complete chat experience — v0.3

- P04-T01: Implement polished streaming chat interface.
- P04-T02: Implement persistent conversation database and search.
- P04-T03: Implement message editing, regeneration, branching and cancellation.
- P04-T04: Implement model switching and model-specific chat templates.
- P04-T05: Implement advanced inference settings, system prompts and presets.
- P04-T06: Implement temporary chats, exports and context management.

Milestone: Complete and usable offline chatbot.

### Phase 5 — Performance optimization — v0.4

- P05-T01: Implement supported Vulkan GPU acceleration and CPU fallback.
- P05-T02: Implement supported memory and inference optimizations.
- P05-T03: Implement performance monitoring dashboard.
- P05-T04: Implement benchmark suite and benchmark history.
- P05-T05: Implement thermal, battery and memory protection.
- P05-T06: Implement automatic performance profiles and investigate NPU feasibility.

Milestone: Stable, optimized inference with measured device benchmarks.

### Phase 6 — Personalization and memory — v0.5

- P06-T01: Implement global and conversation-specific custom instructions.
- P06-T02: Implement custom assistants and individual settings.
- P06-T03: Implement local memory database and memory management.
- P06-T04: Implement relevant memory retrieval.
- P06-T05: Implement conversation summarization and context optimization.
- P06-T06: Implement assistant, memory and preset import/export.

Milestone: Personalized offline assistants with persistent memory.

### Phase 7 — Multimodal and voice — v0.6

- P07-T01: Implement document and file attachments.
- P07-T02: Implement compatible vision model support.
- P07-T03: Implement offline OCR.
- P07-T04: Implement offline speech recognition.
- P07-T05: Implement offline speech synthesis.
- P07-T06: Implement continuous voice conversation and Bluetooth support.

Milestone: Offline voice interaction, document analysis and compatible image understanding.

### Phase 8 — Connectivity and homelab — v0.7

- P08-T01: Implement Ollama connectivity.
- P08-T02: Implement other supported remote inference APIs.
- P08-T03: Implement connection profiles and secure credentials.
- P08-T04: Implement explicit local/remote inference routing.
- P08-T05: Implement Home Assistant integration with permissions.
- P08-T06: Implement Android sharing, widgets, Quick Settings and DeX support.

Milestone: Seamless switching between on-device AI and approved homelab services.

### Phase 9 — Advanced AI capabilities — v0.8

- P09-T01: Implement structured tool calling and permission management.
- P09-T02: Implement built-in tools and optional web access.
- P09-T03: Implement local RAG and document knowledge bases.
- P09-T04: Implement coding workspace and optional GitHub integration.
- P09-T05: Implement MCP, custom HTTP tools and Tasker integration.
- P09-T06: Implement controlled multi-step agent workflows.

Milestone: AI assistants capable of performing approved, controlled tasks.

### Phase 10 — Production release — v1.0

- P10-T01: Perform security hardening and dependency review.
- P10-T02: Complete privacy controls and application protection.
- P10-T03: Implement encrypted backup and restore.
- P10-T04: Perform compatibility, regression and physical device testing.
- P10-T05: Complete accessibility, localization, onboarding and interface polish.
- P10-T06: Complete documentation, licensing and signed release distribution.

Milestone: Stable, documented and verified production release.

All functional requirements must be mapped to roadmap tasks or explicitly tracked future-release items. Do not silently omit features that are not named individually in the 60 primary tasks.

Experimental features must have feasibility investigations and documented outcomes. Do not pretend unsupported platform functionality has been implemented.

## 10. Testing and quality requirements

Implement appropriate automated tests throughout development.

Include:

- Kotlin unit tests.
- Native inference tests.
- JNI lifecycle tests.
- Database tests.
- Model metadata parser tests.
- Download manager tests.
- Download interruption and resume tests.
- Corrupt model handling tests.
- Insufficient storage tests.
- Memory pressure tests.
- Cancellation tests.
- Chat template tests.
- Conversation persistence tests.
- Privacy and network behavior tests.
- Tool permission tests.
- Android UI tests.
- Regression tests.

Create automated APK builds through GitHub Actions.

Produce an installable test APK after each meaningful release milestone.

Use small, appropriately licensed test models where practical. Do not commit large model binaries to the source repository.

Physical Samsung device testing must include:

- Model loading.
- Offline inference.
- CPU inference.
- Supported Vulkan inference.
- Model switching.
- Context length behavior.
- Memory consumption.
- Sustained generation.
- Thermal throttling.
- Battery behavior.
- Download interruption.
- Application backgrounding.
- Screen rotation.
- Application restart.
- Recovery from failed model loading.

Do not fabricate device testing results.

## 11. Security and dependency requirements

- Review external dependencies before integration.
- Pin important dependency versions.
- Pin native engine revisions.
- Avoid unnecessary third-party libraries.
- Do not execute arbitrary downloaded code.
- Treat model files and imported documents as untrusted input.
- Validate external tool arguments.
- Never commit credentials, API keys or signing keys.
- Use secure storage for credentials.
- Protect sensitive logs.
- Disable analytics by default and do not introduce tracking.
- Require explicit approval for sensitive actions.
- Do not bypass Android security restrictions.
- Do not silently send prompts to remote services.
- Review relevant licenses before public distribution.
- Implement security protections incrementally rather than postponing all security work until Phase 10.

## 12. Git and multi-agent workflow

Use descriptive commits and maintain a clean repository.

Do not overwrite unrelated user changes.

If multiple agents are available:

- Assign independent tasks with clearly defined ownership.
- Avoid simultaneous edits to the same files.
- Respect task dependencies.
- Use separate branches or worktrees where appropriate.
- Review changes before integration.
- Keep PROJECT_STATUS.md and ROADMAP.md synchronized.
- Prevent conflicting progress updates.
- Assign one coordinating agent responsibility for final integration and project status.

Use specialist agents for native inference, Android UI, testing, documentation and security when useful.

Do not use additional agents merely to increase activity. Prioritize correctness and efficient resource usage.

## 13. Definition of done

A development task is complete only when:

- Its acceptance criteria are satisfied.
- The implementation contains real functionality.
- Relevant automated tests pass.
- The application builds successfully.
- Required manual or device tests have been completed.
- No known critical regressions remain.
- Relevant documentation has been updated.
- ROADMAP.md reflects the verified status.
- PROJECT_STATUS.md reflects the current project state.
- Changes are recorded in version control.

If verification is unavailable, record that limitation accurately and do not count the task as completed.

## 14. Initial assignment

Begin development now.

First inspect the available repository and development environment.

If the repository is empty, initialize the project. If existing files are present, inspect and preserve relevant work.

Perform the following initial actions:

1. Create AGENTS.md with permanent project instructions.
2. Create all persistent project management files.
3. Populate ROADMAP.md with all 60 primary tasks, dependencies and acceptance criteria.
4. Populate REQUIREMENTS.md with the complete functional specification.
5. Establish the initial architecture.
6. Inspect available Android development tools.
7. Verify compatible dependency and build tool versions.
8. Initialize the native Android project.
9. Configure automated APK builds and testing.
10. Implement the initial application shell.
11. Build and test the initial application.
12. Update all project tracking files.
13. Continue with the next eligible development task.

Do not stop after creating a plan or documentation. Begin actual implementation.

Make reasonable, reversible technical decisions independently. Record those decisions in DECISIONS.md.

Ask the user only when a decision genuinely requires their input, credentials, authorization, hardware testing or an irreversible action.

Continue through eligible development tasks as far as the available environment and session resources permit.

When blocked, document the blocker precisely and continue independent work where possible.

At the end of each session, provide a concise summary containing:

- Completed tasks.
- Current development phase.
- Overall verified progress.
- Build status.
- Test status.
- APK availability.
- Remaining blockers.
- Required user actions.
- Exact next development task.

The project must always be resumable from its repository documentation alone.

Start with Phase 1.
## 15. Delivery crosswalk

Sections 1–14 above preserve the baseline assignment. Use ROADMAP.md for live state. Section 8 groups below assign every bullet in each group to the indicated work package. Anything experimental, conditional on platform support or labeled optional that cannot ship is a tracked future item under that same ID. Record feasibility, evidence and outcome before closing the parent.

| Group | Owners and boundaries |
|---|---|
| Model discovery and management | P03-T01 search, cards and filters, T02 all transfers, T03 SAF and USB, T04 metadata, checksums, architecture and splits, T05 library, comparisons and updates, T06 recommendations and gates. P02-T01 additional engines/formats. |
| Local inference | P02-T01–06 CPU, lifecycle, streaming and controls. P05-T01 GPU, T02 all cache, session, flash and speculative options, T05 resource controls, unload and background, T06 hardware and NPU. |
| Chat experience | P04-T01 streaming, formatting and comparison, T02 history organization, T03 editing tree and interruption, T04 switching, T06 temporary, export and context. P07-T05 read aloud. |
| Advanced inference settings | P02-T05 sampler and P04-T05 all controls, constraints, reasoning and presets, P04-T04 templates. |
| Performance and benchmarking | P05-T03 all telemetry, T04 suite, comparisons and history, T05 protection, T06 profiles and tuning. |
| Voice functionality | P07-T04 recognition and transcription, T05 synthesis and voices, T06 interaction, Bluetooth, wake word, background, assistant role and Auto. |
| Documents, images and files | P07-T01 attachments, analysis and generated files, T02 visual inputs and projectors, T03 OCR, P09-T03 search, RAG, embeddings and citations. |
| Memory and personalization | P06-T01–05 instructions, identity and profiles, CRUD and extraction, retrieval and summarization respectively. |
| Custom assistants | P06-T02 all fields and example templates, T06 interchange, P09-T01 permissions, T03 knowledge. |
| Remote inference and homelab | P08-T01–04 providers, connections, credentials and routing including experimental phone server under T02. |
| Tools and agents | P09-T01 structured calls, history and approvals, T02 built-ins including Android intents, calendar and web, T05 extensions, T06 limits and injection defenses. P08-T05 home control. |
| Coding functionality | P09-T04 entire group including GitHub, execution sandbox feasibility and SSH. P04-T01 rendering. |
| Android integration | P08-T06 entire group including floating window, notifications, shortcuts and gestures. |
| Privacy and security | Continuous gates in AGENTS.md plus P10-T01 audit, parsing and defenses, T02 all protection and activity controls including hardware key investigation, T03 backups. |
| Storage and maintenance | P03-T05 storage and caches, P10-T03 backups including NAS/WebDAV, T04 diagnostics and crash exports, T06 update checks and channels. |

Section 7 belongs to P01-T06 and P10-T05. Sections 2–6 and 10–13 apply throughout. Review scope changes against this crosswalk.
