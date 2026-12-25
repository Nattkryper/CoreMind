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

Omit --offline for first resolution. Omit the fixture property for the standard 15 host tests. Windows lint can lock JARs across clean builds. Stop only the project daemons as above.

## Host evidence • 2026-12-25

- ModelStoreTest (8) covers bad headers and metadata, inspection, cancellation, low space, name containment, deduplication, full publisher checksums and rejection of damaged duplicates. InferenceTest (4) covers headers, memory, sampler and split Unicode. SamplingTest (3) covers preferences and invalid settings.
- Optional QwenImportTest (1) passed on [Qwen2.5-0.5B-Instruct Q4_K_M](https://huggingface.co/Qwen/Qwen2.5-0.5B-Instruct-GGUF/tree/9217f5db79a29953eb74d5343926648285ec7e67), publisher metadata Apache-2.0. File qwen2.5-0.5b-instruct-q4_k_m.gguf, 491400032 bytes, downloaded as .tools/qwen.gguf, verified full SHA-256 74a4da8c9fdbcd15bd1f6d01d621410d31c6fc00986f5eb687824e7b93d7a9db before use. Real private copy and parser report qwen2 and 291 tensors. No model generation measured.
- Inspect merged APK for no INTERNET, no broad storage grants, correct ARM64 library and license. [Actions run 51794343676](https://github.com/Nattkryper/CoreMind/actions/runs/51794343676) passed and published arm64-debug (artifact 17852198086).

## Physical test procedure

1. Use a dedicated ARM64 test device. Record model, Android/One UI, RAM, free space, battery, temperature and build hash. Enable USB debugging for a trusted computer and confirm adb devices shows device. Run `./gradlew :app:connectedDebugAndroidTest :engine:connectedDebugAndroidTest`. UI tests cover five tabs, recreation and themes. Native tests exercise repeated truncated loads. The real-model test skips unless provisioned.
2. Install the engine test APK and provision the verified fixture in private test storage using PowerShell with adb on PATH. Confirm the printed SHA-256 matches the trusted value above before running instrumentation. Do not reinstall between provisioning and execution.

```powershell
adb install --user 0 -r -t engine/build/outputs/apk/androidTest/debug/engine-debug-androidTest.apk
adb shell run-as dev.coremind.engine.test mkdir -p files
$tmp = "/data/local/tmp/coremind-" + [guid]::NewGuid().ToString("N") + ".gguf"
adb push .tools/qwen.gguf $tmp
if ($LASTEXITCODE) { throw "Transfer failed" }
try {
    adb shell "cat $tmp | run-as dev.coremind.engine.test sh -c 'cat > files/fixture.gguf'"
    adb shell run-as dev.coremind.engine.test sha256sum files/fixture.gguf
} finally { adb shell rm $tmp }
```

Run `adb shell am instrument --user 0 -w -r dev.coremind.engine.test/androidx.test.runner.AndroidJUnitRunner`. Count two completed status codes of 0. The summary alone can hide an assumption skip. For all six UI tests use the same Qwen fixture as the selected model in the app and install the app test APK. Run `adb shell am instrument --user 0 -w -r dev.coremind.app.test/androidx.test.runner.AndroidJUnitRunner`. Use a clean test profile with no personal instructions.

3. Install the app APK using README. Switch English/Bokmål, rotate and resize all five tabs, try large fonts and TalkBack, change themes and screenshot policy, force stop, reopen and confirm retained settings. Confirm drafts survive rotation but prompts disappear after process death.
4. Transfer the verified fixture to Downloads. Import via Models. Test cancel, duplicate import, USB storage, low storage and invalid files. Confirm library survives restart, duplicate does not create a second copy, errors permit retry and delete requires confirmation.
5. In airplane mode select CPU model, ask “Count from one to ten”, observe incremental text, stop, resend, background and rotate while busy. Check a long prompt at context 512 fails gracefully and a short prompt still works. Switch to another trusted small model, then return. Check system network usage and logs for prompt leakage.
6. Record load time, first token, throughput, memory via adb shell dumpsys meminfo dev.coremind.app, thermal status, battery and throttling on repeated sustained turns. Stop if overheating. No measurements, GPU comparison, Vulkan support or battery estimates yet.

Future regression gates include Room migrations and conversation persistence, download resume and checksum failures, template fixtures, tool denial and injection tests, background recovery and repeated CPU/Vulkan measurements. Run applicable gates on Samsung and a second compatible device.

## Initial clean run • 2026-12-25

The offline command above succeeded after releasing the Windows lint cache lock. 160 Gradle tasks, 14 host tests with no failures or skips, app and both instrumentation APKs built. Offline lint 0 errors, 4 warnings (target, compile SDK, ChromeOS ABI and conservative free space). Prior online lint also flagged five dependency updates. APK signature v2 and 16 KB zip alignment passed. Packaged ARM64 liblocal_engine.so and MIT notice present. aapt reports dev.coremind.app, API 26–35 min/target and only the application-scoped dynamic receiver permission. Checked all ten tracking documents, 60 distinct IDs, resource-only app branding and no reverse imports into app from core or engine.

APK SHA-256 7D164F263DB86E9380702A56CF2FD0D368196ACF3B100B19ABC8D8C905EBCC55.


## Galaxy S25 Ultra • 2026-12-25

- SM-S938B, Android 17, ARM64, One UI property 90000. ADB authorized on primary profile. Available memory varies. Device identifiers and personal logs excluded.
- The Android library test APK initially inherited target 26. Phone warning threshold 28. Corrected to target 35 and confirmed installed package metadata. Main app and UI test always targeted 35. Original UI run failed in Espresso InputManager reflection. Updated test libraries fixed this.
- The first unprovisioned engine run skipped the real fixture. The slow unoptimized run was interrupted by installing the replacement and reported a process crash. Neither run counts. Confirmed exact full hash in the private engine test package. Optimized test run with airplane_mode_on=1 and wifi_on=0 returned two successful status codes. Three more two-test runs also passed. Native tests repeatedly reject truncated files, cancel a real stream after its first piece, reload, and compare nonblank multi-piece generations at seed 42, four threads, 16-token cap. No throughput benchmark claimed.
- Six UI tests passed with six explicit success codes. Navigation across all destinations, portrait and landscape transitions, private drafts, theme retention after recreation, invalid checksum blocking across recreation and a real Qwen reply through Chat. UI run separate from radio isolation test. The app fixture was provisioned directly into private storage and verified with SHA-256. Android file picker and USB import remain unverified. Temporary test packages removed and app cold-started successfully with private model retained.
- Local build 2bf46e5, APK SHA-256 93F71C750AA2514FFF6EFCADB866427E51DDC14E7E269A599428EC17993DCB28. 16/16 host tests passed including the real fixture. Offline lint 0 errors and 7 warnings covering target, dependencies, ABI and usable space. v2 signature and 16 KB zipalign checks passed. No INTERNET permission. No prolonged thermal, low-memory recovery or battery tests yet.
