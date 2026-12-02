# Baut die Debug-APK von HealthCompass (über scripts/gradle.ps1; JDK per $env:HC_JAVA_HOME wählbar).
Set-Location $PSScriptRoot
& "$PSScriptRoot\scripts\gradle.ps1" assembleDebug *>&1 | Tee-Object -FilePath build.log
Write-Host "APK: $PSScriptRoot\app\build\outputs\apk\debug\app-debug.apk"
