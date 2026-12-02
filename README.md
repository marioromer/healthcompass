# HealthCompass

Persönliches Android-Werkzeug rund um die eigenen Gesundheitsdaten. Samsung Health (über **Health Connect**) ist der Datenpool, HealthCompass das Werkzeug für den Alltag.

**Kreislauf:** Planen (KI) → Tun (App, ein Tipp) → Messen (Uhr / Samsung Health) → Lernen (KI-Analyse) → neuer Plan.

- **Säule 1 – Import:** Wochenplan mit Rezepten und Nährwerten aus ChatGPT per Teilen übernehmen und mit einem Tipp „Gegessen“ eine Portion ins Samsung-Health-Tagebuch schreiben.
- **Säule 2 – Auswertung:** Gesundheitsdaten als JSON exportieren, um sie mit Claude/ChatGPT zu analysieren.

Vision, Ziele, Entscheidungen und Nicht-Ziele: [docs/VISION.md](docs/VISION.md).

> Privates Projekt für den Eigengebrauch, nicht im Play Store. Steht in keiner Verbindung zu Samsung, Vorwerk/Cookidoo oder der Marke KOMPASS.

## Stand

Machbarkeitsprototyp: Eine Activity schreibt, liest und löscht `NutritionRecord`s über Health Connect. Auf einem Samsung-Gerät ist verifiziert, dass die Einträge im Ernährungstagebuch von Samsung Health erscheinen.

## Bauen

Voraussetzungen: JDK 21, Android SDK (Plattform 36, Build-Tools 35), Gradle-Wrapper liegt bei.

1. `local.properties` mit `sdk.dir=<Pfad zum Android SDK>` anlegen (nicht versioniert).
2. Bauen:

   ```powershell
   .\gradlew.bat assembleDebug
   ```

   oder `build.ps1` (setzt `JAVA_HOME` auf das lokale JDK 21).
3. Die APK liegt danach unter `app/build/outputs/apk/debug/app-debug.apk` und wird per Sideloading installiert.

Stack: Kotlin, `androidx.health.connect:connect-client` 1.1.0, AGP 8.9.1, compileSdk 36, minSdk 28.
