# Tabataki

**An Android interval timer for Tabata and HIIT workouts, with local training data and no account required.**

[Latest release](https://github.com/scncvk19/tabataki-android/releases/latest) · [Issues](https://github.com/scncvk19/tabataki-android/issues) · [OWA Labs](https://www.owalab.tech/)

<p><img src="https://www.owalab.tech/images/projects/tabataki/MainScreen.jpeg" alt="Tabataki – Startbildschirm und Intervall-Einstellungen" width="260"> <img src="https://www.owalab.tech/images/projects/tabataki/Tabata%20Timer.jpeg" alt="Tabataki – laufender Tabata-Timer" width="260"></p>

🇩🇪 [Deutsch](#deutsch)  
🇬🇧 [English](#english)

---

<a id="deutsch"></a>

# Deutsch

Tabataki ist eine Android-App für Intervall- und Tabata-Training. Das Projekt wurde als Lern- und Praxisprojekt entwickelt und verbindet Kotlin, Jetpack Compose, lokale Datenspeicherung sowie automatisierte Tests und Releases über GitHub Actions.

Die App ist in Entwicklung. Neue Bedienelemente in 1.1.0 sind auf Deutsch und Englisch verfügbar.

## Download und Update

**[Tabataki-1.1.0.apk herunterladen](https://github.com/scncvk19/tabataki-android/releases/download/v1.1.0/Tabataki-1.1.0.apk)** · [Release 1.1.0](https://github.com/scncvk19/tabataki-android/releases/tag/v1.1.0) · Android 7.0 oder neuer

SHA-256 der signierten APK

```text
01a6b740089ea858aa5d69e277a7a75580a2ed65cdffa53f8e8a138a6577e907
```

Die APK kommt direkt von GitHub Releases. Android kann vor der Installation eine Bestätigung verlangen.

### Von 1.0.15 auf 1.1.0 wechseln

1. **Vor dem Update** öffne ich in 1.0.15 **Routinen → Zahnrad → Export Backup (JSON)**. Ich öffne die gesicherte Datei und prüfe, ob unter `days` meine Trainingstage und unter `routines` die passenden Übungen stehen.
2. Ich installiere die signierte APK über die vorhandene App. Bei einer Fehlermeldung lasse ich die alte App installiert und behalte die Sicherung.
3. Ich prüfe meine Tage und eigenen Übungen. Falls etwas fehlt, wähle ich **Routinen → Zahnrad → JSON ergänzen**. Bei einem Lesefehler kann ich über **Originaldaten sichern** die gespeicherte Tagesliste als Rohtext exportieren.

**Tabataki Preview** hat einen eigenen Datenbereich. Meine dort erfassten Einheiten übernehme ich per JSON-Export aus der Preview und Import in die reguläre App. Die Sicherung bewahre ich privat auf, da sie ab 1.1.0 auch meinen Verlauf enthält.

## Training mit 1.1.0

| Funktion | So nutze ich sie |
| --- | --- |
| Timer | Ich stelle Arbeitszeit, Pause und Runden ein oder lade einen Trainingstag. Signaltöne markieren die Phasen. |
| Trainingsplan | Beim ersten Start wähle ich **Trainingsplan öffnen** und meine JSON-Datei. **Weiter mit** lädt später die nächste offene Einheit. |
| Wochenwechsel | Für jede Woche von 1 bis 12 verwende ich genau drei befüllte Tage, etwa `W01 A`, `W01 B` und `W01 C`. Nur ein vollständig abgelaufener Timer zählt. Wiederholungen und Ruhetage ersetzen keine offene Einheit. |
| Übungen und Ansagen | Ich kann eigene Übungen anlegen und für elf Bewegungen animierte Skizzen im Timer oder Katalog ansehen. **Ansage** nennt die nächste Übung im Countdown, wenn eine passende Offline-Stimme installiert ist. |
| Lauftracking | Ich aktiviere **GPS für diesen Lauf** und erlaube den genauen Standort. Im Hybridplan zählt der erkannte Laufblock bis einschließlich „Locker ausgehen“, sonst die gesamte Einheit. Die App berechnet die Pace ab 100 m. Empfangslücken können den Wert verfälschen. |
| Verlauf | Ich vergleiche die letzten fünf Laufwerte und kann die Wiederholungen im ersten Kniebeugensatz ergänzen. Die Trends laufen von alt nach neu. Die Liste beginnt mit der neuesten Einheit. Lösche ich den letzten Abschluss eines Tages, wird er im Plan wieder offen. |

### Displaysperre und Pausen

- **Ohne aktiven GPS-Dienst** pausiert das Training beim Sperren des Displays oder beim Wechsel in den Hintergrund. Ich setze es von Hand fort.
- **Mit GPS** hält die App die CPU auch beim Aufwärmen bis zu 90 Minuten am Stück wach. Pause, Abbruch und Ende geben die Sperre frei.
- Bei einer Lücke von mehr als zwei Sekunden zwischen Timeraufrufen pausiert das Training automatisch. Die fehlenden Sekunden werden nicht nachgeholt. Geplante Intervallpausen zählen zur Messzeit, manuelle und automatische Unterbrechungen bleiben außen vor.

### Import und Datensicherung

Beim Ergänzen haben vorhandene Daten Vorrang. Die App erkennt Tage und Verlaufseinträge an ihrer ID, Übungen an Kategorie und Name. Die kompakte Tagesliste darf bis zu 1,5 MB groß sein. Der Import prüft die Datei vor dem Speichern.

Beim Einlesen der alten Tagesliste aus 1.0.15 kann die App Zahlen in Textform, fehlende Übungslisten, leere Namen und doppelte IDs verarbeiten. Beim ersten Speichern übernimmt Room die Tage aus den bisherigen Einstellungen. Die Migration von Datenbankversion 2 auf 3 erhält die Übungstabelle. Bei Problemen bleibe ich bei der gesicherten Datei und einem Korrekturbuild mit höherer Versionsnummer. Ein Downgrade kann die Daten unzugänglich machen.

## Technik

- Kotlin
- Jetpack Compose
- Material 3
- Room
- DataStore
- Gradle
- GitHub Actions

## Neu in 1.1.1

- ✅ Ich sehe alle 195 mitgelieferten Übungen mit Name, Fokus und Beschreibung sowie die gesamte Oberfläche und die Ansagen in allen sieben Sprachen. Eigene Übungen samt eigener Kategorie und geänderte Texte zeigt die App so an, wie ich sie geschrieben habe. Nur eingebaute Kategorien übersetzt sie. Heißt eine Übung im Plan genau wie eine mitgelieferte, erscheint sie im Timer in der App-Sprache. Namen meiner eigenen Übungen bleiben auch im Plan unverändert.
- ✅ Jede mitgelieferte Übung hat eine animierte Bewegungsskizze. Bei eigenen Übungen, auch in meiner Mobilitätsroutine, sucht die App anhand typischer Wörter im Namen eine passende Skizze mit Anleitung. Schlagfolgen setzt sie Aktion für Aktion aus dem Namen zusammen, zum Beispiel Jab, Slip und Cross. Ist die Zuordnung unklar, zeigt sie keine.
- ✅ Eine eigene Beschreibung aus der Bibliothek erscheint im Timer, wenn der Name dort eindeutig ist. Sonst steht dort die Anleitung der passenden Bewegung.
- ✅ Eine Boxglocke trennt die Phasen: ein Schlag zum Start der Arbeit, drei Schläge am Ende.
- ⬜ Klang und Lautstärke der Glocke sowie die Ansage danach prüfe ich noch auf dem Handy.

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

## Prüfstand für 1.1.0

- ✅ [Build und Tests](https://github.com/scncvk19/tabataki-android/actions/runs/52796036118) mit 17 Unit-Tests, Android Lint und kompiliertem Android-Testpaket. Der [Release-Build](https://github.com/scncvk19/tabataki-android/actions/runs/52800533593) hat die signierte APK bereitgestellt.
- ✅ Die [unabhängige Nachprüfung](https://github.com/scncvk19/tabataki-android/pull/11#pullrequestreview-6563704205) bestätigt die beiden Korrekturen für Timerlücken und alte Trainingspläne. Die Tests liefen unter simuliertem Android 14 mit Robolectric.
- ⬜ Auf einem echten Gerät stehen das Update mit vorhandenen Daten, zehn Minuten mit GPS bei gesperrtem Display im Vergleich zur Stoppuhr, eine bekannte Strecke mit Pause und die Ansage im Flugmodus aus.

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

The app is under development. The new controls in 1.1.0 are available in German and English.

## Download and update

**[Download Tabataki-1.1.0.apk](https://github.com/scncvk19/tabataki-android/releases/download/v1.1.0/Tabataki-1.1.0.apk)** · [Release 1.1.0](https://github.com/scncvk19/tabataki-android/releases/tag/v1.1.0) · Android 7.0 or later

SHA-256 of the signed APK

```text
01a6b740089ea858aa5d69e277a7a75580a2ed65cdffa53f8e8a138a6577e907
```

GitHub Releases distributes the APK directly. Android may ask for confirmation before installation.

### Updating from 1.0.15

1. **Before updating**, I open **Routines → gear icon → Export Backup (JSON)** in 1.0.15. I open the saved file and check that `days` contains my training days and each `routines` list contains the expected exercises.
2. I install the signed APK over the existing app. If installation fails, I keep the old app and the backup.
3. I check my days and custom exercises. To add missing entries, I use **Routines → gear icon → Add from JSON**. If the stored day list cannot be read, **Save original data** exports the raw text.

**Tabataki Preview** stores data separately. I can export a JSON backup from Preview and import it into the regular app. I keep this file private because backups from 1.1.0 onward include workout history.

## Training with 1.1.0

| Feature | How I use it |
| --- | --- |
| Timer | I set work time, rest and rounds or load a training day. Tones mark phase changes. |
| Training plan | I select **Open plan** on first launch and choose my JSON file. **Next** loads the next outstanding session. |
| Weekly progression | Each week from 1 to 12 uses three non-empty days such as `W01 A`, `W01 B` and `W01 C`. Only a completed timer counts. Repeats and rest days do not fill other slots. |
| Exercises and voice | I can add custom exercises and view eleven animated movements in the timer or library. **Voice** announces the next exercise during the countdown if a matching offline voice is installed. |
| Running | I select **GPS for this run** and allow precise location. In the hybrid plan, the detected running block ends after “Locker ausgehen”. Otherwise the entire workout is measured. Pace is calculated from 100 m. Reception gaps can affect the result. |
| History | I can compare the last five runs and record first-set squat counts. Trends run from oldest to newest. Sessions are listed newest first. Deleting the last completion of a day reopens it in the plan. |

### Screen lock and pauses

- **Without an active GPS service**, the timer pauses when I lock the screen or switch to another app. I resume manually.
- **With GPS**, the app keeps the CPU awake for up to 90 minutes at a time, including warm-up. Pausing, stopping or completing the workout releases the lock.
- A gap of more than two seconds between timer ticks pauses the workout automatically. Missed seconds are discarded. Scheduled interval rests count towards measured time. Manual and automatic pauses do not.

### Import and backup

Existing data takes priority. The app matches days and sessions by ID and exercises by category and name. The compact day list is limited to 1.5 MB. Files are validated before saving.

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

No account or location permission is needed for the timer. Optional GPS uses precise location for the selected run via an Android foreground service, including when locked. Only distance and duration are stored, never coordinates. Voice cues use an installed offline Android voice.

Training data and settings are stored locally on the device. Tabataki currently does not use its own backend server for this data and does not transmit it to its own online service.

Android cloud backups and app-data transfer through Android's backup and device-transfer mechanisms are intentionally disabled or excluded. A manual JSON export is available for deliberate backups.

## Verification for 1.1.0

- ✅ [Build and checks](https://github.com/scncvk19/tabataki-android/actions/runs/52796036118) covered 17 unit tests, Android Lint and compilation of the Android test APK. The [release workflow](https://github.com/scncvk19/tabataki-android/actions/runs/52800533593) produced the signed APK.
- ✅ The [independent follow-up review](https://github.com/scncvk19/tabataki-android/pull/11#pullrequestreview-6563704205) verified the fixes for timer gaps and legacy plans on simulated Android 14 using Robolectric.
- ⬜ Physical device checks are pending for the upgrade with existing data, ten minutes of GPS timing with a locked screen against a stopwatch, a known route with a pause and voice cues in airplane mode.

## Feedback

Bugs, improvement suggestions, and ideas are welcome and can be submitted through [GitHub Issues](https://github.com/scncvk19/tabataki-android/issues).

Constructive feedback helps improve Tabataki both technically and functionally.

## Usage rights

This repository is **not licensed as an open-source project**. The source code is made available for viewing and evaluation. No permission is granted to copy, modify, redistribute, or use it in another project without the copyright holder's prior written permission.

See [COPYRIGHT.md](COPYRIGHT.md) for details. Third-party dependencies remain subject to their respective licenses.
