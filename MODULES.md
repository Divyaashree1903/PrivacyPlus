# MobileShield v1.2 — Module map and test guide

All paths in the table are relative to app/src/main/java/com/mobileshield/audit/.

| Module | Source package(s) | What it contains | Host unit test command |
|---|---|---|---|
| Dashboard | dashboard/, ui/DashboardScreen.java | Overall score, per-category counts, recommendations | ./test.sh dashboard |
| Device | device/ | Android device checks, patch and root-indicator rules | ./test.sh device |
| App Security | apps/, ui/AppsScreen.java | Package inventory, permission risk and comparison | ./test.sh apps |
| Privacy | privacy/, ui/PrivacyScreen.java | Special-access inventory, permissions and snapshot changes | ./test.sh privacy |
| Hardware | hardware/ | Sensor and service availability | ./test.sh hardware |
| Network | network/ | Connectivity, Wi-Fi protection, proxy, VPN, DNS | ./test.sh network |
| Intelligence | intelligence/ | Rule score, review levels, offline ML and URL indicators | ./test.sh intelligence |
| Threat Intelligence | threat/, ui/ToolsScreen.java | Optional Web Risk request and response handling | ./test.sh threat |
| QR | qr/, ui/ToolsScreen.java | Offline QR decoding, no auto-open | ./test.sh qr |
| Monitoring | monitoring/ | JobScheduler periodic audit and alert decision | ./test.sh monitoring |
| Reports and History | reports/, storage/, ui/ReportsScreen.java | JSON codec, retention, report text and PDF | ./test.sh reports |
| Settings | settings/, ui/SettingsScreen.java | Persisted appearance and contrast-safe palette | ./test.sh settings |

Shared `core/` contains Audit models, ScanContext, ScanModule interface, ScanEngine and AuditRunner. The runner wires fresh Android API adapters; privacy scan runs before apps so app risk can use special-access findings. A failed scanner yields UNKNOWN and later scanners continue.

Shared `ui/` includes UiActivity (app navigation and lifecycle), Screen (reusable rendering helpers), DashboardScreen, AuditScreen, AppsScreen, PrivacyScreen, ToolsScreen, ReportsScreen, SettingsScreen. MainActivity and ScanJob at package root preserve stable manifest component names.

## Reproduce the host tests
Requirements: Java 17+ (JDK recommended), Internet for first download. No Android SDK needed for these host tests.

Linux/macOS:
```bash
./scripts/run-tests.sh all
./scripts/run-tests.sh device
./scripts/run-tests.sh integration
```

Windows PowerShell (from the extracted project directory):
```powershell
powershell -ExecutionPolicy Bypass -File .\scripts\run-tests.ps1 all
```
The PowerShell option applies only to this process. Inspect the scripts before executing them. It downloads test-only dependencies from Maven Central into build/test-deps. The individual test names in the table also work with the Windows script.

Unit logic and simulated integration tests exercise real rules, data model, serialization, QR decoder and parsing. They do not run Android platform APIs. Live UI, actual device observations, Android system jobs, file operations through Android, PDF rendering and live Web Risk API remain unverified until a phone is used.

## Phone acceptance checklist (not run in build environment)
1. Install release/MobileShield.apk on Android 10+; launch and run a full audit. Verify no crash and inspect all five audit categories.
2. Compare screen lock, patch date and developer/debugging state with Android Settings.
3. Open Apps; inspect a known app's requested/granted permissions and compare two apps. Compare risk rationale to actual permission data.
4. On a test device, grant/revoke a test app permission and rerun a scan. Verify the privacy change timeline.
5. Verify hardware availability and Wi-Fi/network findings against phone settings. Unknown is expected when access is restricted.
6. Try a normal HTTPS URL, invalid URL and HTTP/IP fixture. Verify no URL is opened automatically.
7. Import a QR image; confirm decoded text, then explicitly run URL review.
8. Optional: supply a restricted Web Risk key and a non-private test URL, consent, and verify actual response. Never send private/token-bearing URLs.
9. Enable automatic scan and notifications, allow OS scheduling, and verify a later history snapshot; no promise of exact execution time.
10. Export a PDF, open it with the phone's viewer, inspect every page and compare to latest findings.
11. Switch light/dark; close and reopen app; check persisted appearance and scan history.
12. Run again, then confirm dashboard totals, category scores, change timeline and reports agree.

## APK installation
Open release/MobileShield.apk using a trusted file manager. The installer is signed using the same demo key as v1.0/v1.1. No private signing key or API credential is included.
