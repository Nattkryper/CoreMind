# Decision log

All entries dated 2026-12-25.

| ID | Problem and alternatives | Choice and reason | Risk and reversibility |
|---|---|---|---|
| D01 | Personal namespace vs product namespace | dev.coremind.app with localized CoreMind and a vector icon keeps branding replaceable | Check availability before publication. Package change breaks installed updates after publication. |
| D02 | Single project vs feature modules | app → core and engine for independent host tests and replaceable inference | API churn, reversible by refactoring |
| D03 | Latest tooling vs stable pinned set | JDK 17, Gradle 8.13 checksum, AGP 8.11.1, Kotlin and Compose compiler 2.2.21, Compose BOM 2025.05.01, compile/target 35, min 26, NDK 27.2.12479018, CMake 3.22.1. [Google matrix](https://developer.android.com/build/releases/past-releases/agp-8-11-0-release-notes) and local builds inform compatibility. | Some pins lag latest. Review target and updates before distribution. Reversible. |
| D04 | CPU vs immediate GPU and NPU | Static llama.cpp 7b923e60af99239b876f33c192b736623ab573cf via SHA-256 checked archive. CPU baseline supports older ARM64 and avoids untested driver paths. | Debug throughput unknown. Reversible behind engine interface. |
| D05 | Persistent file grants vs private copies | SAF private copies enable mmap and offline restarts without broad permissions | Requires extra storage. Reversible with storage migration. |
| D06 | Persistent sessions vs one native call per turn | Scope resources to a synchronous JNI request, deliver bytes by Flow, minimize stale handles | Reload latency. Reversible after lifecycle tests. |
| D07 | Publish immediately vs local development | Local Git main and debug signing only initially. User authorized publication to Nattkryper/CoreMind on 2026-12-25 | Public history cannot be reliably recalled. Keep keys and models excluded. |

## Initial license review

Apache-2.0 proposed for original code, final grant pending. AndroidX, Kotlin, coroutines and Gradle use Apache-2.0 at project level. JUnit 4 is test only (EPL-1.0). llama.cpp is MIT and its license is packaged in engine assets. Temurin and Android SDK/NDK are build tools with separate terms. The SDK agreement was accepted by the user. Before public distribution inventory transitive and bundled native licenses, include notices, review signing and branding, confirm app license, and check each redistributed model separately. No model shipped.


## D08 • 2026-12-25

The Android library test APK inherited target 26. Align its test target to 35 instead of changing minSdk or suppressing OS warnings. Pin Espresso 3.7.0, runner 1.7.0 and ext:junit 1.3.0 after the old Espresso injector failed on Android 17. Use the runner SDK manager by explicit path with JDK 21 for SDK setup, Gradle remains on JDK 17. Reversible, older Android test coverage remains open.

## D09 • 2026-12-25

Use -O2 with debug symbols for native debug builds. The initial unoptimized one-thread test took over a minute and was interrupted by test APK replacement. Optimized four-thread tests passed. This also optimizes the JNI translation unit and may complicate stepping. Reversible. No speedup inference from these different test settings.
