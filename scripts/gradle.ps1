# Ruft den Gradle-Wrapper von HealthCompass auf und reicht alle Argumente durch.
#   powershell -File scripts/gradle.ps1 testDebugUnitTest
#   powershell -File scripts/gradle.ps1 assembleDebug
#
# JDK: $env:HC_JAVA_HOME (falls gesetzt) > vorhandenes $env:JAVA_HOME > JDK aus dem PATH.
# JAVA_TOOL_OPTIONS legt die Unix-Domain-Sockets ins Gradle-Verzeichnis; ohne das scheitert Java in
# sandboxed Shells (z. B. Claude Code) mit "Unable to establish loopback connection".
$ErrorActionPreference = 'Stop'

if ($env:HC_JAVA_HOME) { $env:JAVA_HOME = $env:HC_JAVA_HOME }

$gradleTmp = Join-Path $env:USERPROFILE '.gradle\tmp'
New-Item -ItemType Directory -Force -Path $gradleTmp | Out-Null
$env:JAVA_TOOL_OPTIONS = "-Djdk.net.unixdomain.tmpdir=$gradleTmp"

# In Agent-Shells (Claude Code setzt CLAUDECODE=1) ohne Daemon: Ein Daemon erbt unter Windows die
# Ausgabe-Pipe des Aufrufers, sodass ein gepipeter Aufruf (z. B. `... | tail`) nie zurückkehrt.
# Erzwingen/abschalten per $env:HC_GRADLE_NO_DAEMON = '1' / '0'.
$noDaemon = if ($env:HC_GRADLE_NO_DAEMON) { $env:HC_GRADLE_NO_DAEMON -eq '1' } else { [bool]$env:CLAUDECODE }
$extra = @('--console=plain')
if ($noDaemon) { $extra += '--no-daemon' }

$repoRoot = Split-Path -Parent $PSScriptRoot
Push-Location $repoRoot
try {
    & .\gradlew.bat @extra @args
    exit $LASTEXITCODE
} finally {
    Pop-Location
}
