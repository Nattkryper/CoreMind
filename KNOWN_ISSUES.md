# Open issues • 0.0.1-dev

| Severity | Reproduction or limitation | Mitigation and owner |
|---|---|---|
| High | No Android device attached. UI, cancellation, real decoding and memory pressure unverified. | Run TESTING.md steps before trusting responses or claiming stability. P01-T06, P02-T01–06. |
| High | Import a malicious or unsupported model with plausible metadata. Partial preflight cannot guarantee safe native load. Parser runs in process, KV memory is estimated and native faults can terminate the app. | Trusted fixtures only. Add tensor bounds, trusted digests, parser isolation and stress tests under P03-T04 and P02-T06. |
| Medium | Kill process mid-import. A private .part can remain, and a blocked provider read may delay cancellation. | Add orphan recovery and cancellable provider access P03-T03. Avoid interrupting imports. |
| Medium | Switch models or send another turn. Only latest exchange remains and shared instructions are plain text prefixed to the prompt. Unknown templates fall back to raw completion. | P04-T02/T04, P06-T01. No persistent history or true role overrides yet. |
| Medium | Enter sensitive instructions. Private DataStore has no independent encryption. Debug build permits debugging. | Avoid sensitive data. P10-T02 secure storage and locking. |
| Medium | No remote to run Actions. Local checks do not prove GitHub artifact publication. | P01-T05 awaits authorized repository. |
| Low | Run clean on Windows after lint. Gradle may hold lint JARs open. | Stop project daemons, rerun with --no-daemon. |
| Low | Lint flags SDK target, newer dependencies, missing x86_64 and conservative storage checks. | Maintain ARM64 scope. Review compatible upgrades and storage policy before release. |

No known regression against an earlier release. Roadmap tracks remaining features including downloads, GPU, voice and remote services.
