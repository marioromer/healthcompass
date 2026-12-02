# Baut die Debug-APK von HealthCompass.
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12"
Set-Location $PSScriptRoot
if (-not (Test-Path .\gradlew.bat)) {
    & "$env:USERPROFILE\.HealthCompass-tools\gradle-8.11.1\bin\gradle.bat" wrapper --gradle-version 8.11.1 --no-daemon -q
}
.\gradlew.bat assembleDebug --console=plain *>&1 | Tee-Object -FilePath build.log
Write-Host "APK: $PSScriptRoot\app\build\outputs\apk\debug\app-debug.apk"
