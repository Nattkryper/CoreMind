# CoreMind for Android

An early ARM64 developer build of an offline language model app. No account, model download service or remote inference. The UI supports English and Norwegian Bokmål, phone navigation and a wide-screen rail. It includes theme controls, shared instructions, CPU sampling settings, device readings and optional screenshot blocking. Chat is single-turn with incremental output. On-device generation and cancellation were tested on a Galaxy S25 Ultra running Android 17 with Qwen2.5-0.5B-Instruct Q4_K_M.

## Try the development APK

Use an ARM64 device with Android 8.0 or later. Primary target is the Galaxy S25 Ultra. Broader compatibility testing remains open. Install the debug-signed [local APK](app/build/outputs/apk/debug/app-debug.apk) with `adb install -r app/build/outputs/apk/debug/app-debug.apk` or transfer it to a test phone and open the file. Debug certificates differ between machines. Do not uninstall an existing build without preserving its local data.

Open Models, paste a trusted publisher SHA-256 if available, then choose Import GGUF and select a trusted single-file, little-endian v2/v3 decoder model from the system picker. Allow space for a private copy. Choose the model, open Chat and send a short message. Use Settings for advanced controls. Test in airplane mode. No weights bundled. Only a subset of llama.cpp models will fit or be supported. See [fixture and validation instructions](TESTING.md).

Prompts and responses live in memory. Shared instructions and settings persist locally without separate encryption. No INTERNET permission, analytics, account, ads or broad storage grants. Android's picker can expose third-party storage providers. Avoid sensitive data and untrusted files in this debug build.

## Build and develop

Use JDK 17 and set ANDROID_HOME to an SDK with platform 35, build-tools 35.0.0, platform-tools, NDK 27.2.12479018 and CMake 3.22.1. Install with the Android SDK Manager. First build needs internet for Gradle, Maven and the pinned llama.cpp source. CMake accepts the exact archive at .tools/llama.tgz for offline builds.

```sh
./gradlew :core:test :engine:testDebugUnitTest :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :engine:assembleDebugAndroidTest :app:lintDebug --continue
```

On Windows run gradlew.bat. On the original workstation use the project-local PowerShell setup in [testing](TESTING.md). CI runs on push, PR or manual dispatch, publishing the APK, checksum and reports. See [Android builds](https://github.com/Nattkryper/CoreMind/actions/workflows/android.yml). Hosted debug keys differ from local keys. Use a consistent signing key to update an existing installation.

Start with [agent rules](AGENTS.md), [handoff](PROJECT_STATUS.md) and [roadmap](ROADMAP.md). See [requirements](REQUIREMENTS.md), [architecture](ARCHITECTURE.md), [decisions and licensing](DECISIONS.md), [issues](KNOWN_ISSUES.md) and [changes](CHANGELOG.md). Apache-2.0 is proposed for app code pending review. No public release or screenshots yet.
