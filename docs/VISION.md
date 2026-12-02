# HealthCompass – Vision, Ziel und Kernschmerz

> Früherer Arbeitstitel: *MealBridge* (Prototyp für den Health-Connect-Machbarkeitstest).

> Ergebnis der Grill-Session vom 02.12.2026. Grundlage für Repo, Stories und `dws-run`.

## Kernschmerz

1. **Pflegeaufwand statt Tracking.** Die Rezepte kommen jede Woche neu aus ChatGPT → Cookidoo-Wochenplan und sind meist für 6 Personen ausgelegt. Damit sie in Samsung Health schnell auswählbar sind, müssen sie jede Woche von Hand als eigene Mahlzeiten angelegt, auf eine Portion umgerechnet und die alten wieder gelöscht werden. Dieser Aufwand fällt täglich bzw. wöchentlich an und gefährdet ein vollständiges Ernährungstagebuch.
2. **Daten ohne Erkenntnis.** Samsung Health sammelt über die Uhr Aktivität, Puls, Schlaf usw. und dazu die Ernährung, bietet aber keine brauchbare Gesamtauswertung.

## Vision

Ein **persönliches Werkzeug**, mit dem die eigenen Gesundheitsdaten **vollständig erfasst und verstanden** werden: Was ich esse, kommt ohne Pflegeaufwand ins Tagebuch, und alle Daten lassen sich auswerten.

**Rollenverteilung:** Samsung Health (über Health Connect) ist der **Datenpool**, der im Hintergrund misst und speichert. Diese App ist das **Werkzeug für den Alltag**.

**Identität: der KI-Kreislauf.** Die App schließt den Kreis, den Samsung Health offen lässt:

```
Planen (KI) → Tun (App, ein Tipp) → Messen (Uhr / Samsung Health) → Lernen (KI-Analyse) → neuer Plan
```

Jede Woche passt der Plan besser zu mir, weil er auf dem beruht, was tatsächlich passiert ist.

### Leitbild: der Planer-Gedanke (angelehnt an KOMPASS)

Vorbild ist die Methode papierbasierter Planungssysteme wie der KOMPASS-Planer (Zielsetzung → Planung → Reflexion), übertragen auf die Gesundheit. Der Unterschied: Die Uhr füllt einen Großteil automatisch aus.

| Planer (Papier) | HealthCompass |
|---|---|
| Vision und Werte | langfristige Gesundheitsziele (Gewicht, Fitness, Schlaf …) |
| Ziele und Planung | KI erstellt den Wochenplan (Essen, später Training) |
| Tages- und Wochenplanung | „Heute geplant“, mit einem Tipp „Gegessen“ |
| Habit Tracker | Gewohnheiten, die die Uhr automatisch misst, plus eigene Tags |
| Reflexion | KI-Analyse und Wochenrückblick, daraus der nächste Plan |

> HealthCompass ist ein eigenständiges privates Projekt und steht in keiner Verbindung zur Marke KOMPASS.

### Langfristiges Zielbild: KI-Begleiter (nicht v1)

Eine in die App eingebaute KI-Unterstützung, die mich **durch den Tag führt**: Sie gibt auf Basis meiner Daten und Verhaltensmuster Hinweise und Tipps, z. B. „Ruhepuls erhöht, heute lieber locker trainieren“, „Dir fehlen noch 40 g Eiweiß, passend wäre Rezept X“ oder „Nach spätem Essen schläfst du schlechter“.

> ⚠️ Zielkonflikt, als eigene ADR zu entscheiden, bevor es umgesetzt wird: Ein eingebauter Begleiter würde Gesundheitsdaten **automatisch** an einen KI-Anbieter senden (z. B. Claude-API). Das widerspricht dem heutigen Nicht-Ziel „keine Datenweitergabe außer per bewusstem Teilen“ und bringt API-Kosten sowie einen API-Schlüssel mit sich, der nicht ins öffentliche Repo darf.

## Zielgruppe

Nur ich selbst (ein Samsung-Android-Handy, Samsung Health, Galaxy Watch). Installation per APK (Sideloading). Das Repo ist öffentlich.

## Zwei Säulen

| # | Säule | Erste Ausbaustufe |
|---|-------|-------------------|
| 1 | **Import** (zuerst) | Wochenplan aus ChatGPT per Teilen übernehmen → mit einem Tipp „Gegessen“ eine Portion ins Samsung-Health-Tagebuch |
| 2 | **Auswertung** | JSON-Export der Gesundheitsdaten zur Analyse mit Claude/ChatGPT; eigene Berichte erst danach |

## Ablauf (Zielbild)

1. Einmal pro Woche erstellt ChatGPT Rezepte (→ Cookidoo-Wochenplan) **und** einen Block im **HealthCompass-Format** (JSON) mit Nährwerten pro Portion, Portionenzahl und geplanten Tagen/Mahlzeiten.
2. Den Block aus der ChatGPT-App per **Teilen** an HealthCompass senden. Die Rezepte landen in der Rezept-Bibliothek der App.
3. HealthCompass zeigt „Heute geplant“. Nach dem Essen tippst du auf **„Gegessen“** (Frühstück, Mittag oder Abend). Die Portion lässt sich anpassen, es gibt „Ausgelassen“. Alle bisherigen Rezepte bleiben für Reste und Ungeplantes auswählbar.
4. HealthCompass schreibt einen `NutritionRecord` über **Health Connect**, und Samsung Health übernimmt ihn ins Tagebuch.
5. Bei Bedarf: **Export** (wählbarer Zeitraum) → Teilen an Claude/ChatGPT zur Analyse.

## Architektur-Entscheidungen (→ ADRs)

- **Health Connect statt Samsung SDK.** Das Samsung Health Data SDK braucht zum Schreiben von Ernährungsdaten einen Partner-Access-Code, das alte SDK wird abgelöst. Health Connect funktioniert und ist auf dem Gerät verifiziert (30.11.2026).
- **ChatGPT ist die Datenquelle, nicht Cookidoo.** Kein Cookidoo-Login und keine inoffizielle API. Eigene Rezepte haben in Cookidoo oft keine Nährwerte, ChatGPT liefert sie mit.
- **Kanal: Android-Teilen-Menü.** Kein Server, keine Cloud, keine lokale API.
- **Auswahl in HealthCompass, Tagebuch in Samsung Health.** Health Connect kann keine Mahlzeiten-Vorlagen in Samsung Health anlegen, nur gegessene Mahlzeiten schreiben.
- **Eintragen nur nach Bestätigung**, nie automatisch zur Planzeit.
- **Anbieterneutrale KI-Schnittstelle (Prinzip, noch nicht ausgearbeitet).** KI-Funktionen (Plan erzeugen, Analyse, später der Begleiter) laufen über eine eigene Schnittstelle in der App. v1 bedient sie manuell (Teilen an ChatGPT/Claude, Rückweg über das Teilen-Menü). Später kann ein API-Anbieter angeschlossen werden (z. B. OpenAI-API oder OpenRouter), ohne den Rest der App umzubauen. Die Details (Anbieter, Datenschutz, Kosten, Schlüsselverwaltung) entscheidet eine eigene ADR, wenn es so weit ist.

## Export (Säule 2, v1)

- Einzeleinträge: Ernährung, Training, Schlaf, Gewicht/Körperzusammensetzung.
- Tageswerte: Schritte, verbrannte Kalorien (aktiv/gesamt), Puls (Ruhe, Min, Ø, Max).
- Zeitraum wählbar (7/30/90 Tage). Die Berechtigung „Verlauf lesen“ wird mit angefordert (sonst nur 30 Tage vor Erteilung).
- Ausgabe als JSON über das Teilen-Menü.

## Erfolgskriterien v1

1. In Samsung Health lege ich **keine eigenen Mahlzeiten mehr an** und lösche keine mehr. Cookidoo-/Thermomix-Gerichte trage ich über HealthCompass ein.
2. **Vollständiges Tagebuch:** Jede gekochte Mahlzeit aus dem Wochenplan steht als Portion mit korrekten Makros im Tagebuch.
3. **Spürbar schneller:** pro Mahlzeit höchstens 2 Tipps (App öffnen → „Gegessen“).
4. **Wöchentlicher Import in unter einer Minute** (vom fertigen ChatGPT-Block bis zu den Rezepten in der App).
5. Ein **30-Tage-Export** lässt sich ohne Nacharbeit von Claude/ChatGPT auswerten.

## Nicht-Ziele

- Keine Veröffentlichung im Play Store, keine anderen Nutzer.
- Keine Cookidoo-Anbindung (Login, API, Scraping).
- Kein eigener Server, keine Cloud, keine Datenweitergabe außer per bewusstem Teilen.
- Keine eigenen Diagramme oder Berichte in v1.
- Keine Nährwert-Datenbank und keine Einzel-Lebensmittel (Snacks weiterhin direkt in Samsung Health).
- Keine Zugangsdaten und keine persönlichen Gesundheitsdaten im öffentlichen Repo.

## Spätere Ausbaustufen

- Erinnerung per Benachrichtigung nach der geplanten Essenszeit („Gegessen?“).
- Eigene Berichte/Statistiken auf Basis der KI-Analyse (z. B. Energiebilanz, Wochen- und Monatstrends).
- Optional: Konsolen-/ADB-Eingang mit demselben HealthCompass-Format.

## Ideenspeicher (ungeordnet, nicht beschlossen)

- **Kreislauf schließen:** Wochen-Export samt fertigem Prompt („geplant vs. passiert → nächster Plan“) an ChatGPT/Claude. Später auch Trainingspläne im selben Format.
- **Tages-Cockpit:** Morgen-Briefing (Schlaf, Ruhepuls gegenüber eigenem Normalwert, Tagesform), Live-Energiebilanz, verbleibende Makros mit Rezeptvorschlag aus der Bibliothek, Widget für den Startbildschirm.
- **Erkenntnisse:** geglättete Trends, Zusammenhänge (Essenszeit ↔ Schlaf, Training ↔ Ruhepuls), Frühwarnung bei steigendem Ruhepuls, automatischer Wochenrückblick.
- **Was Samsung Health nicht abdeckt:** schnelle Notizen mit Tags (Stimmung, Energie, Stress, Alkohol), Nahrungsergänzung/Medikamente mit Erinnerung, Blutwerte und Arztbefunde, Arzt-Bericht als PDF.
- **Weitere Quellen:** alles, was in Health Connect landet (Waage, Blutdruckmessgerät, andere Apps).
