# Architecture Rules — HealthCompass

> Die Konventionen, Seams und Fallen, die ein Implement-Lauf in dieser Codebasis einhalten muss.
> Begleiter zum Domänen-Glossar (`CONTEXT.md`) und zu den ADRs (`docs/adr`). Vision, Entscheidungen
> und Nicht-Ziele stehen in `docs/VISION.md`.

> **Status: aspirational (Stand 2026-12-02).** Das Repo ist ein Greenfield-Prototyp: Heute existiert nur
> `MainActivity.kt` (klassische Views, Health Connect direkt in der Activity) als Machbarkeitstest. Die
> Regeln unten sind die **beabsichtigten** Konventionen, mit dem Nutzer abgestimmt. Neuer Code folgt ihnen;
> der Prototyp wird beim Umbau schrittweise angeglichen. Eine Regel wird „gelebt“, sobald Code sie zeigt —
> dann diesen Hinweis an der Stelle entfernen. Living doc: Implement-Läufe halten es über `domain-modeling`
> aktuell.

## Layering and structure

- **Layers:** UI (Jetpack Compose, Screens + Komponenten) → ViewModel (MVVM, Zustand als `StateFlow`)
  → Domäne (reine Kotlin-Logik: Rezepte, Portionen, Nährwerte, Import-Format) → Ports (Schnittstellen)
  ← Adapter (Health Connect, Room, KI/Teilen-Menü).
- **A feature touches them in this order:** Domänen-Logik + Port-Schnittstelle → Adapter → ViewModel → Compose-UI.
- **Abhängigkeitsrichtung:** Domäne kennt weder Android noch Health Connect noch Room. ViewModels sprechen
  nur über Ports, nie direkt mit `HealthConnectClient` oder DAOs.
- **File placement:** Paket pro Fachbereich unter `com.healthcompass.<bereich>` (z. B. `nutrition`, `recipes`,
  `plan`, `export`), darin bei Bedarf `ui/`, `data/` (Adapter), Domäne direkt im Bereichspaket.
  Gemeinsames Design-System unter `com.healthcompass.ui.theme` / `com.healthcompass.ui.components`.
- **Design-Architektur:** _Lücke — entsteht in Issue #1_ (Theme-Tokens, Typografie, Abstände,
  wiederverwendbare Komponenten, erarbeitet mit *impeccable*). Danach hier verlinken; neue Screens bauen
  ausschließlich auf diesen Tokens/Komponenten auf.

## Naming and conventions

- **Naming:** `{Bereich}Screen` (Composable), `{Bereich}ViewModel`, `{Bereich}UiState` (immutable data class),
  Ports als fachliches Interface ohne Präfix (z. B. `NutritionDiary`), Adapter mit Technologie-Präfix
  (`HealthConnectNutritionDiary`), Fakes mit `Fake`-Präfix (`FakeNutritionDiary`).
- **Sprache:** Code-Bezeichner Englisch; UI-Texte, Kommentare, Testnamen und Doku Deutsch.
- **Testnamen:** Backtick-Namen in Deutsch, die das Verhalten beschreiben.
- **Dependency Injection:** manuell — ein `AppContainer` im `Application`-Objekt erzeugt Adapter und reicht
  Ports an ViewModel-Factories. Kein Hilt/Koin.
- **Persistenz:** Room für die Rezept-Bibliothek (Entities/DAOs im `data/`-Paket des Bereichs, hinter einem Port).
- **Async:** Coroutines; ViewModels nutzen `viewModelScope`, Zustand nach außen nur als `StateFlow`.

## Seams and module boundaries

- **Test at these seams:** Domänen-Funktionen (rein, direkt testbar) und ViewModels gegen Fakes der Ports.
- **Health Connect:** immer hinter eigenem Port (z. B. Ernährungstagebuch schreiben/lesen) mit Fake für Tests.
  Nur der Adapter importiert `androidx.health.connect.*`.
- **KI:** anbieterneutraler Port (v1: Teilen-Menü hin/zurück; später optional API-Anbieter) — siehe
  `docs/VISION.md`. Kein Anbieter-SDK außerhalb des Adapters.
- **Do not test past:** Health-Connect-Client, Room-DAOs und Android-Intents nicht in Unit-Tests ansprechen;
  sie bleiben hinter ihren Ports.
- **Adapters that already exist:** keine (der Prototyp in `MainActivity.kt` ruft Health Connect direkt;
  wird beim ersten echten Feature hinter den Port gezogen). Erste extrahierte reine Funktion:
  `nutrition/NumberParsing.kt`.

## Test conventions

- **Framework / stack:** JUnit 4 + `kotlinx-coroutines-test` (lokale JVM-Unit-Tests). Ausführen:
  `powershell -NoProfile -ExecutionPolicy Bypass -File scripts/gradle.ps1 testDebugUnitTest`;
  JUnit-XML unter `app/build/test-results/testDebugUnitTest/`.
- **BDD vs unit:** kein BDD-Framework; Akzeptanzkriterien werden als Unit-Tests auf Domänen- und
  ViewModel-Ebene ausgedrückt. Instrumentierte/UI-Tests: _Lücke — noch nicht entschieden._
- **Tags / categories:** neue Tests eines Tickets tragen die Issue-Nummer im Testnamen, z. B.
  ``fun `@1 Gegessen markiert die Mahlzeit`()`` (passt auf `workItemTagPattern`).
- **Personas / example values:** ein Nutzer (ich selbst); Beispieldaten sind erfundene Rezepte mit
  plausiblen Nährwerten. **Niemals echte Gesundheitsdaten** in Tests oder Fixtures (öffentliches Repo).
- **Where tests live:** `app/src/test/java/com/healthcompass/<bereich>/…Test.kt`, gespiegelt zum Produktivpaket.

## Known pitfalls

- **Java/Gradle in der Claude-Shell:** Ohne `JAVA_TOOL_OPTIONS=-Djdk.net.unixdomain.tmpdir=…` scheitert Java mit
  „Unable to establish loopback connection“; Gradle-Befehle müssen ungesandboxt laufen
  (`dangerouslyDisableSandbox`), PowerShell-Skripte brauchen `-ExecutionPolicy Bypass`. Ein Gradle-Daemon hält
  unter Windows die Ausgabe-Pipe offen — `scripts/gradle.ps1` setzt deshalb in Agent-Shells `--no-daemon`.
  Immer über `scripts/gradle.ps1` bauen/testen, nie `gradlew.bat` direkt. JDK über `HC_JAVA_HOME` (JDK 21).
- **Samsung-Health-Sync:** Was über Health Connect geschrieben wird, erscheint in Samsung Health erst nach dem
  Sync und teils verzögert. Ob ein Eintrag wirklich im Tagebuch landet, lässt sich nur auf dem echten Gerät
  prüfen — Unit-Tests beweisen nur den Aufruf am Port.

## Coding standards

- **Standards doc:** dieses Dokument. Zusätzlich verbindlich:
  - Keine Zugangsdaten, API-Schlüssel oder persönlichen Gesundheitsdaten im Repo (auch nicht in Tests,
    Story-Artefakten unter `refinement/` oder Logs); Exporte liegen nur lokal (`exports/` ist gitignored).
  - Eintragen nach Health Connect nur nach ausdrücklicher Bestätigung durch den Nutzer, nie automatisch.
  - Kotlin-Standardstil (offizielle Kotlin Coding Conventions); Linter: _Lücke — noch keiner konfiguriert._

## Decisions to respect

- Siehe `docs/adr` (noch leer; Kandidaten in `docs/VISION.md` → „Architektur-Entscheidungen“). Für
  Implementierer bindend: Health Connect statt Samsung SDK · ChatGPT als Datenquelle, keine Cookidoo-Anbindung ·
  Kanal Android-Teilen-Menü, kein Server/keine Cloud · Auswahl in HealthCompass, Tagebuch in Samsung Health ·
  Eintragen nur nach Bestätigung · anbieterneutrale KI-Schnittstelle (eingebauter KI-Begleiter erst nach eigener ADR).
