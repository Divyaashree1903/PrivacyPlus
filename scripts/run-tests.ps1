param([string]$Module = "all")
$ErrorActionPreference = "Stop"
Set-Location (Join-Path $PSScriptRoot "..")
$deps = Join-Path (Get-Location) "build/test-deps"
New-Item -ItemType Directory -Path $deps -Force | Out-Null
$base = "https://repo.maven.apache.org/maven2"
function Get-Jar($url,$name) {
  $path = Join-Path $deps $name
  if (-not (Test-Path $path)) {
    Invoke-WebRequest -Uri $url -OutFile "$path.tmp"
    Move-Item "$path.tmp" $path
  }
  return $path
}
$ecj = Get-Jar "$base/org/eclipse/jdt/ecj/3.39.0/ecj-3.39.0.jar" "ecj.jar"
$zxing = Get-Jar "$base/com/google/zxing/core/3.5.3/core-3.5.3.jar" "zxing.jar"
$json = Get-Jar "$base/org/json/json/20240303/json-20240303.jar" "json.jar"
$src = "app/src/main/java/com/mobileshield/audit"
$sourceNames = @("core/Audit","core/ScanContext","core/ScanModule","core/ScanEngine","device/DeviceRules","apps/AppRules","privacy/PermissionHistory","hardware/HardwareRules","network/NetworkRules","dashboard/DashboardSummary","intelligence/Risk","intelligence/OfflineModel","qr/Qr","threat/Threat","monitoring/MonitoringPolicy","storage/HistoryCodec","reports/ReportContent","settings/Appearance","settings/Palette")
$sources = @($sourceNames | ForEach-Object { "$src/$_.java" })
$sources += @(Get-ChildItem tests -Recurse -Filter *.java | ForEach-Object FullName)
New-Item -ItemType Directory -Path build/tests -Force | Out-Null
$cp = "$json;$zxing"
& java -jar $ecj -proc:none -8 -nowarn -classpath $cp -d build/tests @sources
if ($LASTEXITCODE -ne 0) { throw "Test compilation failed" }
$groups = @{
  dashboard=@("DashboardTest");device=@("DeviceTest");apps=@("AppsTest");privacy=@("PrivacyTest","ChangeTest")
  hardware=@("HardwareTest");network=@("NetworkTest");intelligence=@("RiskTest","ModelTest")
  threat=@("ThreatTest");qr=@("QrTest");monitoring=@("MonitoringTest");reports=@("ReportTest","StorageTest")
  settings=@("SettingsTest","PaletteTest");integration=@("ScanIntegrationTest")
}
if ($Module -eq "all") { $order=@("dashboard","device","apps","privacy","hardware","network","intelligence","threat","qr","monitoring","reports","settings","integration") } else { $order=@($Module) }
foreach ($group in $order) {
  if (-not $groups.ContainsKey($group)) { throw "Unknown module: $group" }
  foreach ($test in $groups[$group]) {
    Write-Host "=== $test ==="
    & java -cp "build/tests;$cp" "com.mobileshield.audit.tests.$test"
    if ($LASTEXITCODE -ne 0) { throw "Test failed: $test" }
  }
}
