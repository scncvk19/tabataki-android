# Tabataki

**An Android interval timer for Tabata and HIIT workouts, with local training data and no account required.**

**[Tabataki-1.1.2.apk](https://github.com/scncvk19/tabataki-android/releases/download/v1.1.2/Tabataki-1.1.2.apk)** · [Latest release](https://github.com/scncvk19/tabataki-android/releases/latest) · [Issues](https://github.com/scncvk19/tabataki-android/issues) · [OWA Labs](https://www.owalab.tech/)

<p><img src="https://www.owalab.tech/images/projects/tabataki/MainScreen.jpeg" alt="Tabataki – Startbildschirm und Intervall-Einstellungen" width="260"> <img src="https://www.owalab.tech/images/projects/tabataki/Tabata%20Timer.jpeg" alt="Tabataki – laufender Tabata-Timer" width="260"></p>

🇩🇪 [Deutsch](#deutsch)  
🇬🇧 [English](#english)

---

<a id="deutsch"></a>

# Deutsch

Tabataki ist eine Android-App für Intervall- und Tabata-Training. Das Projekt wurde als Lern- und Praxisprojekt entwickelt und verbindet Kotlin, Jetpack Compose, lokale Datenspeicherung sowie automatisierte Tests und Releases über GitHub Actions.

Oberfläche, Ansagen und die 195 mitgelieferten Übungen sind auf Deutsch, Englisch, Spanisch, Französisch, Italienisch, Türkisch und Russisch verfügbar.

## Download und Update

**[Tabataki-1.1.2.apk herunterladen](https://github.com/scncvk19/tabataki-android/releases/download/v1.1.2/Tabataki-1.1.2.apk)** · [Release 1.1.2](https://github.com/scncvk19/tabataki-android/releases/tag/v1.1.2) · Android 7.0 oder neuer

Für das Update lade ich unter **Assets** die signierte Datei **Tabataki-1.1.2.apk** herunter. Das ZIP-Archiv **Source code** brauche ich für die Installation nicht.

**SHA-256 laut GitHub Releases**

```text
cc674b3f35ab351e8d2e7e37480d8c3099a5b5be39bf947aabe3eb6feeb23a14
```

### Auf 1.1.2 aktualisieren

1. **Vor dem Update** wähle ich in 1.1.1 **Routinen → Zahnrad → Sicherung exportieren (JSON)**. In 1.0.15 und 1.1.0 heißt der Eintrag **Export Backup (JSON)**. Ich prüfe in der Datei die Trainingstage unter `days`, die Übungen je Tag unter `routines` und ab 1.1.0 den Verlauf unter `history`.
2. Ich installiere die signierte APK über die vorhandene App. Bei einer Fehlermeldung lasse ich die alte App installiert und behalte die Sicherung.
3. Ich prüfe meine Tage und eigenen Übungen. Falls etwas fehlt, wähle ich **Routinen → Zahnrad → JSON ergänzen**. Bei einem Lesefehler kann ich über **Originaldaten sichern** die gespeicherte Tagesliste als Rohtext exportieren.

**Tabataki Preview** hat einen eigenen Datenbereich. Meine dort erfassten Einheiten übernehme ich per JSON-Export aus der Preview und Import in die reguläre App. Die Sicherung bewahre ich privat auf, da sie seit 1.1.0 auch meinen Verlauf enthält.

## Training mit 1.1.2

| Funktion | So nutze ich sie |
| --- | --- |
| Timer | Ich stelle Arbeitszeit, Pause und Runden ein oder lade einen Trainingstag. Ein Glockenschlag startet die Arbeitsphase, drei beenden sie. In den letzten drei Sekunden höre ich kurze Pieptöne. |
| Trainingsplan | Beim ersten Start wähle ich **Trainingsplan öffnen** und meine JSON-Datei. **Weiter mit** lädt später die nächste offene Einheit. |
| Wochenwechsel | Für jede Woche von 1 bis 12 verwende ich genau drei befüllte Tage, etwa `W01 A`, `W01 B` und `W01 C`. Nur ein vollständig abgelaufener Timer zählt. Wiederholungen und Ruhetage ersetzen keine offene Einheit. |
| Übungen und Ansagen | Alle 195 mitgelieferten Übungen haben eine animierte Skizze. Mit **Ansage** höre ich im Countdown den Namen der nächsten Übung, wenn eine passende Offline-Stimme installiert ist. |
| Lauftracking | Ich aktiviere **GPS für diesen Lauf** und erlaube den genauen Standort. Im Hybridplan zählt der erkannte Laufblock bis einschließlich „Locker ausgehen“, sonst die gesamte Einheit. Die App berechnet die Pace ab 100 m. Empfangslücken können den Wert verfälschen. |
| Verlauf | Ich vergleiche die letzten fünf Laufwerte und kann die Wiederholungen im ersten Kniebeugensatz ergänzen. Die Trends laufen von alt nach neu. Die Liste beginnt mit der neuesten Einheit. Lösche ich den letzten Abschluss eines Tages, wird er im Plan wieder offen. |

### Eigene Übungen und Boxkombinationen

Unter **Übungen** ergänze ich den Katalog. Beim Sprachwechsel bleiben meine eigenen Texte erhalten. Bei einem mitgelieferten Übungsnamen sehe ich im Plan die Übersetzung in der App-Sprache. Kommt der Name nur bei eigenen Übungen vor, bleibt er unverändert. Der Timer findet die Anleitung über den Namen. Bei einem eindeutigen Treffer zeigt er meine Beschreibung. Bei mehreren gleichnamigen Einträgen verwendet er die Standardanleitung, sofern eine passende Bewegung bekannt ist.

Bei **Jab · Pivot · Jab** sehe ich den Drehschritt zwischen den beiden Schlägen. **Haken L – Haken R** zeigt erst die linke, dann die rechte Hand. Die Skizzen zeigen die linke Hand vorn. Bei einer mehrdeutigen Angabe wie **Haken L/R** lässt die App die Skizze weg.

Bei „Schulterblatt Liegestützen“, „Schulterblätter Liegestütze“ und „Scapula Push-ups“ zeigt die Skizze die Bewegung des oberen Rückens mit gestreckten Armen.

### Displaysperre und Pausen

- **Mit und ohne GPS** kann ich das Display sperren oder die App wechseln. Ein Vordergrunddienst hält die CPU bis zu 90 Minuten am Stück wach. Bei manueller Pause, Abbruch oder Trainingsende endet der Dienst. Beim Fortsetzen startet er erneut.
- Kann Android den Dienst nicht starten, sehe ich einen Hinweis und der Timer pausiert im Hintergrund. Entferne ich die App aus der Übersicht der zuletzt geöffneten Apps, endet der Dienst.
- Bei einer Lücke von mehr als zwei Sekunden zwischen Timeraufrufen pausiert das Training automatisch. Die fehlenden Sekunden werden nicht nachgeholt. Geplante Intervallpausen zählen zur Messzeit, manuelle und automatische Unterbrechungen bleiben außen vor.

### Import und Datensicherung

Ab 1.1.1 wähle ich unter **Routinen → Zahnrad** die Option **Sicherung exportieren (JSON)**. Beim Ergänzen haben vorhandene Daten Vorrang. Die App erkennt Tage und Verlaufseinträge an ihrer ID, Übungen an Kategorie und Name. Die kompakte Tagesliste darf bis zu 1,5 MB groß sein. Der Import prüft die Datei vor dem Speichern.

Beim Einlesen der alten Tagesliste aus 1.0.15 kann die App Zahlen in Textform, fehlende Übungslisten, leere Namen und doppelte IDs verarbeiten. Beim ersten Speichern übernimmt Room die Tage aus den bisherigen Einstellungen. Die Migration von Datenbankversion 2 auf 3 erhält die Übungstabelle. Bei Problemen bleibe ich bei der gesicherten Datei und einem Korrekturbuild mit höherer Versionsnummer. Ein Downgrade kann die Daten unzugänglich machen.

## Technik

- Kotlin
- Jetpack Compose
- Material 3
- Room
- DataStore
- Gradle
- GitHub Actions

## Lokale Entwicklung

1. Repository klonen.
2. Repository in Android Studio öffnen.
3. Gradle-Abhängigkeiten synchronisieren.
4. App auf einem Emulator oder Android-Gerät starten.

Das Android-Projekt liegt direkt in der Repository-Wurzel.

Für die lokalen Qualitätsprüfungen kann unter Windows PowerShell beispielsweise folgender Befehl verwendet werden:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
```

## Qualitätssicherung

GitHub Actions prüft Änderungen automatisiert. Dazu gehören derzeit:

- Unit-Tests
- Android Lint
- Debug-APK-Build
- Kompilierung des Instrumentation-Test-APKs
- signierter Release-Build bei neuen Versionen

Neue Releases werden automatisiert erstellt und mit dem hinterlegten Release-Schlüssel signiert. Der private Signierschlüssel ist nicht Bestandteil des Repository-Quellcodes.

## Datenschutz

Ich nutze den Timer ohne Konto und ohne Standortfreigabe. Ausschließlich für GPS kann ich pro Lauf den genauen Standort erlauben. Die App misst dann über einen Android-Vordergrunddienst, auch bei gesperrtem Bildschirm. Ab Android 13 kann die Benachrichtigung in der Leiste fehlen. Die App speichert die zurückgelegte Distanz und die Messdauer. Die Koordinaten werden verworfen. Für Ansagen nutzt sie eine installierte Offline-Stimme der Android-Sprachausgabe.

Trainingsdaten und Einstellungen werden lokal auf dem Gerät gespeichert. Tabataki verwendet derzeit keinen eigenen Backend-Server für diese Daten und überträgt sie nicht an einen eigenen Online-Dienst.

Android-Cloud-Backups sowie die Übernahme von App-Daten über die von Android bereitgestellten Backup- und Geräteübertragungsmechanismen sind bewusst deaktiviert bzw. ausgeschlossen. Für eine bewusste Sicherung steht der manuelle JSON-Export zur Verfügung.

## Prüfstand für 1.1.2

- ✅ Der [Release-Build](https://github.com/scncvk19/tabataki-android/actions/runs/52830827488) hat die signierte APK für [Version 1.1.2](https://github.com/scncvk19/tabataki-android/releases/tag/v1.1.2) veröffentlicht. Der Versionscode ist `10102`.
- ✅ [Android CI](https://github.com/scncvk19/tabataki-android/actions/runs/52830827256) hat für denselben Stand die 37 Unit-Tests, Android Lint und beide Debug-Builds erfolgreich abgeschlossen. Der Android-Test für den Hintergrundbetrieb wurde dabei nur kompiliert.
- ✅ Im [Review von PR 16](https://github.com/scncvk19/tabataki-android/pull/16#pullrequestreview-6565369277) lief der Timer in der Simulation bei gesperrtem Display ohne GPS bis zum Ende. Die App zählte die Einheit einmal.
- ⬜ Auf dem Handy prüfe ich das Update mit vorhandenen Daten und vergleiche die Timerzeit bei gesperrtem Display mit einer Stoppuhr. Dafür trainiere ich jeweils zehn Minuten mit und ohne GPS. Ich prüfe Glocke, Ansage, Pause und Fortsetzen. Mit GPS kontrolliere ich die Strecke, ohne GPS erwarte ich keine Standortabfrage und keine Distanz.

## Feedback

Fehler, Verbesserungsvorschläge und Ideen sind willkommen und können über [GitHub Issues](https://github.com/scncvk19/tabataki-android/issues) gemeldet werden.

Konstruktives Feedback hilft dabei, Tabataki technisch und funktional weiterzuentwickeln.

## Nutzungsrechte

Dieses Repository ist **nicht als Open-Source-Projekt lizenziert**. Der Quellcode wird zur Ansicht und Bewertung bereitgestellt. Ohne vorherige schriftliche Erlaubnis des Rechteinhabers wird keine Erlaubnis zur Übernahme, Veränderung, Weiterverteilung oder Nutzung in anderen Projekten erteilt.

Weitere Informationen stehen in [COPYRIGHT.md](COPYRIGHT.md). Abhängigkeiten von Drittanbietern unterliegen ihren jeweiligen Lizenzen.

---

<a id="english"></a>

# English

Tabataki is an Android app for interval and Tabata training. It was created as a learning and hands-on development project combining Kotlin, Jetpack Compose, local data storage, and automated testing and releases with GitHub Actions.

The interface, voice cues and all 195 built-in exercises are available in German, English, Spanish, French, Italian, Turkish and Russian.

## Download and update

**[Download Tabataki-1.1.2.apk](https://github.com/scncvk19/tabataki-android/releases/download/v1.1.2/Tabataki-1.1.2.apk)** · [Release 1.1.2](https://github.com/scncvk19/tabataki-android/releases/tag/v1.1.2) · Android 7.0 or later

To update the app, I download the signed **Tabataki-1.1.2.apk** file under **Assets**. I can skip the **Source code** archives.

**SHA-256 reported by GitHub Releases**

```text
cc674b3f35ab351e8d2e7e37480d8c3099a5b5be39bf947aabe3eb6feeb23a14
```

### Updating to 1.1.2

1. **Before updating** from 1.1.1, I select **Routines → gear icon → Export backup (JSON)**. In 1.0.15 and 1.1.0 the option is called **Export Backup (JSON)**. I check the file for training days under `days`, exercises under `routines` and, from 1.1.0 onward, sessions under `history`.
2. I install the signed APK over the existing app. If installation fails, I keep the old app and the backup.
3. I check my days and custom exercises. To add missing entries, I use **Routines → gear icon → Add from JSON**. If the stored day list cannot be read, **Save original data** exports the raw text.

**Tabataki Preview** stores data separately. I can export a JSON backup from Preview and import it into the regular app. I keep this file private because backups from 1.1.0 onward include workout history.

## Training with 1.1.2

| Feature | How I use it |
| --- | --- |
| Timer | I set work time, rest and rounds or load a training day. One bell marks the start of work and three mark the end. Short beeps signal the final three seconds of each countdown. |
| Training plan | I select **Open training plan** on first launch and choose my JSON file. **Next** loads the next outstanding session. |
| Weekly progression | Each week from 1 to 12 uses three non-empty days such as `W01 A`, `W01 B` and `W01 C`. Only a completed timer counts. Repeats and rest days do not fill other slots. |
| Exercises and voice | All 195 built-in exercises have animated guides. With **Voice** enabled, I hear the next exercise name during the countdown if a matching offline voice is installed. |
| Running | I select **GPS for this run** and allow precise location. In the hybrid plan, the detected running block ends after “Locker ausgehen”. Otherwise the entire workout is measured. Pace is calculated from 100 m. Reception gaps can affect the result. |
| History | I can compare the last five runs and record first-set squat counts. Trends run from oldest to newest. Sessions are listed newest first. Deleting the last completion of a day reopens it in the plan. |

### Custom exercises and boxing combinations

I add custom exercises in **Exercises**. My own text stays in its original language when I switch languages. Plans show built-in exercise names in the selected app language. If only custom exercises use a name, it stays as entered. The timer looks up instructions by name. A unique match shows my description. If several exercises share the name, the timer uses the standard instructions when it recognizes the movement.

**Jab · Pivot · Jab** shows the pivot between the punches. **Left hook – right hook** shows the left hand first, then the right. The illustrations use a left-hand lead. An ambiguous label such as **Hook L/R** has no illustration.

The sketch for “Scapula Push-ups”, “Scapular Push-up” and “Schulterblätter Liegestütze” shows the upper back moving with straight arms.

### Screen lock and pauses

- **With or without GPS**, I can lock the screen or switch apps. A foreground service keeps the CPU awake for up to 90 minutes at a time. Pausing manually, stopping or completing the workout stops the service. Resuming restarts it.
- If Android cannot start the service, I see a warning and the timer pauses in the background. Removing the app from recent tasks stops the service.
- A gap of more than two seconds between timer ticks pauses the workout automatically. Missed seconds are discarded. Scheduled interval rests count towards measured time. Manual and automatic pauses do not.

### Import and backup

From 1.1.1 onward, I select **Routines → gear icon → Export backup (JSON)** to save a copy. Existing data takes priority on import. The app matches days and sessions by ID and exercises by category and name. The compact day list is limited to 1.5 MB. Files are validated before saving.

When reading stored days from 1.0.15, the app handles numbers saved as text, missing routine lists, blank names and duplicate IDs. Room takes over the old day list on first save. Database migration 2 to 3 preserves the exercise table. If there is a problem, I keep my backup and use a corrective build with a higher version code. A downgrade may make data inaccessible.

## Technology

- Kotlin
- Jetpack Compose
- Material 3
- Room
- DataStore
- Gradle
- GitHub Actions

## Local development

1. Clone the repository.
2. Open the repository in Android Studio.
3. Sync the Gradle dependencies.
4. Run the app on an emulator or Android device.

The Android project is located directly in the repository root.

On Windows PowerShell, the local quality checks can be run with:

```powershell
.\gradlew.bat testDebugUnitTest lintDebug assembleDebug assembleDebugAndroidTest
```

## Quality assurance

GitHub Actions automatically checks changes. The current workflow includes:

- unit tests
- Android Lint
- debug APK build
- instrumentation-test APK compilation
- signed release build for new versions

New releases are created automatically and signed with the configured release key. The private signing key is not stored in the repository source code.

## Privacy

No account or location permission is needed for the timer. Optional GPS uses precise location for the selected run via an Android foreground service, including when locked. On Android 13 and later, the notification may be missing from the notification drawer. Only distance and duration are stored, never coordinates. Voice cues use an installed offline Android voice.

Training data and settings are stored locally on the device. Tabataki currently does not use its own backend server for this data and does not transmit it to its own online service.

Android cloud backups and app-data transfer through Android's backup and device-transfer mechanisms are intentionally disabled or excluded. A manual JSON export is available for deliberate backups.

## Verification for 1.1.2

- ✅ The [release workflow](https://github.com/scncvk19/tabataki-android/actions/runs/52830827488) published the signed APK for [version 1.1.2](https://github.com/scncvk19/tabataki-android/releases/tag/v1.1.2) with version code `10102`.
- ✅ [Android CI](https://github.com/scncvk19/tabataki-android/actions/runs/52830827256) passed 37 unit tests and Android Lint and built both debug APKs for the same commit. The Android background test was compiled only.
- ✅ In the [review of PR 16](https://github.com/scncvk19/tabataki-android/pull/16#pullrequestreview-6565369277), a simulated workout finished with the screen locked and GPS off. It was recorded once.
- ⬜ On a phone I will check the update with existing data and compare two ten-minute locked-screen workouts against a stopwatch, once with GPS and once without. I will check bells, voice cues, pause and resume. With GPS I will verify the distance. Without GPS I expect no location prompt and no recorded distance.

## Feedback

Bugs, improvement suggestions, and ideas are welcome and can be submitted through [GitHub Issues](https://github.com/scncvk19/tabataki-android/issues).

Constructive feedback helps improve Tabataki both technically and functionally.

## Usage rights

This repository is **not licensed as an open-source project**. The source code is made available for viewing and evaluation. No permission is granted to copy, modify, redistribute, or use it in another project without the copyright holder's prior written permission.

See [COPYRIGHT.md](COPYRIGHT.md) for details. Third-party dependencies remain subject to their respective licenses.
