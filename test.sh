#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${ECJ_JAR:?Path to ECJ compiler jar}"
: "${ZXING_JAR:?Path to ZXing core 3.5.3 jar}"
: "${JSON_JAR:?Path to org.json 20240303 jar (host test only)}"
src=app/src/main/java/com/mobileshield/audit
mkdir -p build/tests
cp="$JSON_JAR:$ZXING_JAR"
sources=(
 "$src"/core/{Audit,ScanContext,ScanModule,ScanEngine}.java
 "$src"/device/DeviceRules.java "$src"/apps/AppRules.java
 "$src"/privacy/PermissionHistory.java "$src"/hardware/HardwareRules.java
 "$src"/network/NetworkRules.java "$src"/dashboard/DashboardSummary.java
 "$src"/intelligence/{Risk,OfflineModel}.java "$src"/qr/Qr.java
 "$src"/threat/Threat.java "$src"/monitoring/MonitoringPolicy.java
 "$src"/storage/HistoryCodec.java "$src"/reports/ReportContent.java
 "$src"/settings/{Appearance,Palette}.java
)
java -jar "$ECJ_JAR" -proc:none -8 -nowarn -classpath "$cp" -d build/tests "${sources[@]}" tests/unit/*.java tests/integration/*.java
run(){ for t in "$@"; do echo "=== $t ==="; java -cp "build/tests:$cp" "com.mobileshield.audit.tests.$t"; done; }
case "${1:-all}" in
 dashboard)run DashboardTest;; device)run DeviceTest;; apps)run AppsTest;;
 privacy)run PrivacyTest ChangeTest;; hardware)run HardwareTest;; network)run NetworkTest;;
 intelligence)run RiskTest ModelTest;; threat)run ThreatTest;; qr)run QrTest;;
 monitoring)run MonitoringTest;; reports)run ReportTest StorageTest;; settings)run SettingsTest PaletteTest;;
 integration)run ScanIntegrationTest;;
 all)run DashboardTest DeviceTest AppsTest PrivacyTest ChangeTest HardwareTest NetworkTest RiskTest ModelTest ThreatTest QrTest MonitoringTest ReportTest StorageTest SettingsTest PaletteTest ScanIntegrationTest;;
 *)echo "Usage: $0 {all|dashboard|device|apps|privacy|hardware|network|intelligence|threat|qr|monitoring|reports|settings|integration}" >&2;exit 2;;
esac
