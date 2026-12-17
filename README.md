# MobileShield — Android Security & Privacy Auditor

MCA project and lightweight local-first Android security audit prototype.
Android 10 (API 29) through API 36; no account, backend, root privilege, or Android Studio required to use the provided APK.

## Install the ready-to-run APK
1. Download MobileShield.apk on your Android phone.
2. Open it using the system file manager. If prompted, allow installation from that specific trusted file manager, then disable that permission again afterward.
3. Open MobileShield > Run full device scan. Allow several seconds.
4. Use Audit, Apps, Privacy, Tools and Reports. Reports > Export PDF opens the system file chooser. Settings > Automatic audit schedules a scan approximately every six hours (OS scheduling may delay it). Notification permission is optional.
5. Run a second scan to see the permission-change timeline.

The APK is signed with a local demo signing key, not a Play Store release key. Do not distribute it as a production release until real-device testing and policy review are complete. An APK signed with a different key cannot update this installation without uninstalling it (which removes local history).

## Features
- Offline inventory of visible apps: requested/reported granted permissions, version, installer, system/user classification; explainable rule-based review priority and app comparison.
- Device audit: screen lock, developer settings, USB debugging, OS and patch freshness, encryption, partial root indicators.
- Hardware and network: reported sensor availability, location/Wi-Fi/Bluetooth state where accessible, VPN, proxy, private DNS, Wi-Fi encryption where exposed.
- Privacy: reported accessibility, device administrators, notification listeners, permission inventory and snapshot differences.
- Small experimental local logistic regression model (synthetic examples only), shown separately in app details; not a validated malware model. Optional redacted external AI prompt sharing, no API key embedded.
- Offline URL pattern checks and QR image import (ZXing). Never automatically opens a decoded URL.
- Optional Google Cloud Web Risk lookup for a user-selected URL. Requires a user-provided API key for an enabled Web Risk project. Use a restricted disposable key for personal testing; key is not saved, but direct client-side key use is not suitable for a shared commercial key. Google receives the full URL and may charge for API usage. Do not check private links or links containing access tokens. No-match does not mean safe.
- Private local persistence (last 10 scans), PDF export, manual and OS-managed background scans and optional notifications.

## Architecture (v1.2)
Feature packages under `app/src/main/java/com/mobileshield/audit/`:
- `core/`: data models, shared scan context, scanner interface and integration engine.
- `dashboard/`: pure dashboard summary calculations.
- `device/`, `apps/`, `privacy/`, `hardware/`, `network/`: separate Android API adapters and independently testable policies.
- `intelligence/`: rule scoring, URL heuristics and experimental local ML.
- `threat/`, `qr/`: provider lookup and offline QR decoding.
- `monitoring/`: job scheduler and notification decision policy.
- `storage/`, `reports/`: JSON history codec, Android file storage, report content and PDF rendering.
- `settings/`: appearance settings and palettes.
- `ui/`: seven dedicated screens, reusable UI helpers and the activity host.
- Root MainActivity and ScanJob are tiny stable Android component bridges (preserving update compatibility).

`tests/unit/` contains independently runnable module tests. `tests/integration/` exercises the actual scan orchestration and cross-module data flow using simulated Android observations. Build scripts are separate from the app; no test dependencies are packaged in the APK.

Score = 100 * PASS / (PASS + REVIEW), rounded. UNKNOWN and INFO are excluded. If no scored findings are available the score is not assessed. This is a configuration review score, not a probability of compromise. App priority uses transparent permission and special-access indicators; sensitive permissions can be legitimate.

## Limitations
- No continuous real-time camera/microphone or permission-usage history for other apps; such checks are marked UNKNOWN. No packet capture, malware signatures, root escalation, bootloader or Play Protect verification; no claim of full app visibility. Several special access grants cannot be reliably queried across apps.
- Root checks are partial file/build indicators. Rooted phones can use this same APK without root; there are no privileged checks.
- Wi-Fi security and special access results depend on Android/OEM visibility. No sensor data or recordings are captured. Hardware availability is not permission usage.
- Background scans are periodic snapshots, not guaranteed exact-time or instant detection. Alerts exclude private app details in notification text.
- Full automatic malware scanning, live privacy monitoring, full external AI integration and Play Store approval are not completed. AI prompt sharing requires the user to choose another app.
- Android 10+ signed APK was built and verified, but no physical device/emulator was available in the development environment. The installed UI, Android service behavior and real PDF export need phone acceptance testing. Live Web Risk is untested without a valid key.

## Build/edit source
Option A: Open this folder in Android Studio. Use JDK 17+, Android SDK 36, accept SDK licenses, allow Gradle sync and install onto a device. Gradle plugin 8.10.1; use Gradle 8.11.1+. One runtime dependency: ZXing core 3.5.3. No embedded API keys.
Option B: Linux/macOS without Gradle: install JDK, SDK platform 36, build-tools 36.0.0, zip, and obtain ZXing 3.5.3 core JAR from Maven Central. Run:
```bash
export ANDROID_JAR="$ANDROID_HOME/platforms/android-36/android.jar"
export BUILD_TOOLS="$ANDROID_HOME/build-tools/36.0.0"
export ZXING_JAR="/path/to/core-3.5.3.jar"
./build-apk.sh
```
Optional ECJ_JAR points at Eclipse compiler 3.39.0 when javac is unavailable. Output: build/output/MobileShield.apk. The build creates a local debug keystore if necessary; retain it locally if you need to update installations. An APK file is already supplied.
Test script: set ECJ_JAR, ZXING_JAR and JSON_JAR, then ./test.sh all. The host-only JSON library is not shipped inside the APK. See MODULES.md for selecting tests and running them on Windows.

## Privacy and Play Store distribution
Broad package visibility is requested because the app's core function is security analysis; distribution through Play Store requires the relevant declaration and approval, a release signing setup, data safety form, privacy policy and real-device testing. The app does not send inventory or scans to a server automatically. For public release do not ship shared service keys; replace optional client key entry with an approved service architecture as appropriate. The current build is a demonstration, not a guarantee of platform compliance.
Third-party license: see licenses/.

## Version 1.1 — Threat Ops
- Graphite/charcoal and amber security-operations design, original custom category glyphs and clearer score layout.
- Light and dark modes: use the header's Light/Dark button or Settings > Appearance. The selection is saved locally (defaults to dark mode); native dialogs and system bar icons follow the choice.
- Separate semantic colors for PASS, REVIEW and UNKNOWN, with a 4.5:1 minimum text contrast test across both palettes. A compact vertical score layout is used on narrow screens and at large font scales.
- Dashboard cards open the matching section; the audit view can show all categories. High scores are not presented as proof of safety.
- Version code 2 is intended as an update to the original APK using the same local demo key. If Android rejects an update, verify its signature/device compatibility rather than deleting scan history.

## Version 1.2 — Modular implementation
All 12 functional areas are separated, with additional shared UI, core and storage packages. Google Java Format was applied to improve code readability. Version code 3 preserves the application package and original demo signing certificate. Scan history JSON and appearance keys remain compatible; the manifest activity and service names remain unchanged. Device integration needs the on-phone checklist in MODULES.md. The Wi-Fi rule treats unrecognized encryption types as UNKNOWN rather than assuming they pass.
