# Verification runbook

## Local build

On the original PC set the following in PowerShell from the repository root. These local tools, debug keys, model and caches are ignored. Other machines should follow README.md.

```powershell
$env:JAVA_HOME=(Resolve-Path '.tools/jdk*').Path
$env:ANDROID_HOME=(Resolve-Path .tools/sdk).Path
$env:GRADLE_USER_HOME="$PWD\.tools\g"
$env:ANDROID_USER_HOME="$PWD\.tools\android"

.\gradlew.bat --stop
.\gradlew.bat --no-daemon --offline clean :core:test :engine:testDebugUnitTest :app:testDebugUnitTest :app:assembleDebug :app:assembleDebugAndroidTest :engine:assembleDebugAndroidTest :app:lintDebug --continue '-PqwenFixture=.tools/qwen.gguf'
$apk = 'app/build/outputs/apk/debug/app-debug.apk'
& "$env:ANDROID_HOME/build-tools/35.0.0/apksigner.bat" verify --verbose $apk
& "$env:ANDROID_HOME/build-tools/35.0.0/zipalign.exe" -c -P 16 4 $apk
& "$env:ANDROID_HOME/build-tools/35.0.0/aapt.exe" dump badging $apk
```

Omit --offline for first resolution. Omit the fixture property for the standard 13 host tests. Windows lint can lock JARs across clean builds. Stop only the project daemons as above.

## Host evidence • 2026-12-25

- ModelStoreTest (6) covers bad headers and metadata, inspection, cancellation, low space, name containment and deduplication. InferenceTest (4) covers headers, memory, sampler and split Unicode. SamplingTest (3) covers preferences and invalid settings.
- Optional QwenImportTest (1) passed on [Qwen2.5-0.5B-Instruct Q4_K_M](https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/tree/9217f5db79a29953eb74d5343926648285ec7e67), publisher metadata Apache-2.0. File qwen2.5-0.5b-instruct-q4_k_m.gguf, 491400032 bytes, downloaded as .tools/qwen.gguf, verified full SHA-256 74a4da8c9fdbcd15bd1f6d01d621410d31c6fc00986f5eb687824e7b93d7a9db before use. Real private copy and parser report qwen2 and 291 tensors. No model generation measured.
- Inspect merged APK for no INTERNET, no broad storage grants, correct ARM64 library and license. CI is configured but has no hosted run. No connected target reported by adb devices.

## Physical tests pending

1. Use a dedicated ARM64 test device. Record model, Android/One UI, RAM, free space, battery, temperature and build hash. Enable USB debugging for a trusted computer and confirm adb devices shows device. Run `./gradlew :app:connectedDebugAndroidTest :engine:connectedDebugAndroidTest`. UI tests cover five tabs, recreation and themes. Native tests exercise repeated truncated loads. The real-model test skips unless provisioned.
2. For non-skipped JNI coverage, after installing the engine test APK run the following from cmd.exe with adb on PATH. Check the output for two executed tests and no skips. Do not reinstall between provisioning and execution.

```bat
adb install -r -t engine\build\outputs\apk\androidTest\debug\engine-debug-androidTest.apk
adb shell run-as dev.coremind.engine.test mkdir -p files
adb exec-in run-as dev.coremind.engine.test sh -c "'cat > files/fixture.gguf'" < .tools\qwen.gguf
adb shell am instrument -w dev.coremind.engine.test/androidx.test.runner.AndroidJUnitRunner
```

3. Install the app APK using README. Switch English/Bokmål, rotate and resize all five tabs, try large fonts and TalkBack, change themes and screenshot policy, force stop, reopen and confirm retained settings. Confirm drafts survive rotation but prompts disappear after process death.
4. Transfer the verified fixture to Downloads. Import via Models. Test cancel, duplicate import, USB storage, low storage and invalid files. Confirm library survives restart, duplicate does not create a second copy, errors permit retry and delete requires confirmation.
5. In airplane mode select CPU model, ask “Count from one to ten”, observe incremental text, stop, resend, background and rotate while busy. Check a long prompt at context 512 fails gracefully and a short prompt still works. Switch to another trusted small model, then return. Check system network usage and logs for prompt leakage.
6. Record load time, first token, throughput, memory via adb shell dumpsys meminfo dev.coremind.app, thermal status, battery and throttling on repeated sustained turns. Stop if overheating. No measurements, GPU comparison, Vulkan support or battery estimates yet.

Future regression gates include Room migrations and conversation persistence, download resume and checksum failures, template fixtures, tool denial and injection tests, background recovery and repeated CPU/Vulkan measurements. Run applicable gates on Samsung and a second compatible device.

## Final clean run • 2026-12-25

The offline command above succeeded after releasing the Windows lint cache lock. 160 Gradle tasks, 14 host tests with no failures or skips, app and both instrumentation APKs built. Offline lint 0 errors, 4 warnings (target, compile SDK, ChromeOS ABI and conservative free space). Prior online lint also flagged five dependency updates. APK signature v2 and 16 KB zip alignment passed. Packaged ARM64 liblocal_engine.so and MIT notice present. aapt reports dev.coremind.app, API 26–35 min/target and only the application-scoped dynamic receiver permission. Checked all ten tracking documents, 60 distinct IDs, resource-only app branding and no reverse imports into app from core or engine.

APK SHA-256 7D164F263DB86E9380702A56CF2FD0D368196ACF3B100B19ABC8D8C905EBCC55.
