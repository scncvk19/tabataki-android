# Tabataki

**An Android interval timer for Tabata and HIIT workouts, with local training data and no account required.**

[Download latest APK](https://github.com/scncvk19/tabataki-android/releases/latest) · [Issues](https://github.com/scncvk19/tabataki-android/issues) · [OWA Labs](https://www.owalab.tech/)

<p><img src="https://www.owalab.tech/images/projects/tabataki/MainScreen.jpeg" alt="Tabataki – Startbildschirm und Intervall-Einstellungen" width="260"> <img src="https://www.owalab.tech/images/projects/tabataki/Tabata%20Timer.jpeg" alt="Tabataki – laufender Tabata-Timer" width="260"></p>

🇩🇪 [Deutsch](#deutsch)  
🇬🇧 [English](#english)

---

<a id="deutsch"></a>

# Deutsch

Tabataki ist eine Android-App für Intervall- und Tabata-Training. Das Projekt wurde als Lern- und Praxisprojekt entwickelt und verbindet Kotlin, Jetpack Compose, lokale Datenspeicherung sowie automatisierte Tests und Releases über GitHub Actions.

Die App befindet sich weiterhin in Entwicklung, ist aber bereits als signierte APK für Android verfügbar.

## Download

**Bisheriger Release:** `v1.0.15`  
**APK:** `Tabataki-1.0.15.apk`

- [Aktuellen Release öffnen](https://github.com/scncvk19/tabataki-android/releases/latest)
- [Tabataki-1.0.15.apk direkt herunterladen](https://github.com/scncvk19/tabataki-android/releases/download/v1.0.15/Tabataki-1.0.15.apk)

**SHA-256:**

```text
f4e17894427e1be314f029ca92ed1a76e5f9b4f3a74914c2fb10932ddf12e388
```

> Tabataki wird derzeit außerhalb des Google Play Stores über GitHub Releases verteilt. Je nach Android- und Play-Protect-Einstellungen kann die Installation einer APK aus externen Quellen eine zusätzliche Bestätigung erfordern.

Wenn bereits eine ältere Tabataki-Version installiert ist, die mit demselben Release-Schlüssel signiert wurde, kann die neue APK normalerweise direkt als Update installiert werden. Vor einer Deinstallation empfiehlt sich ein manueller JSON-Export der eigenen Trainingsdaten.

## Funktionen

- konfigurierbarer Intervall-Timer
- Arbeits-, Pausen- und Rundeneinstellungen
- Trainingstage und Routinen
- integrierter Übungskatalog
- eigene Übungen und Kategorien
- lokale Speicherung ohne Benutzerkonto
- Import und Export von Trainingsdaten als JSON
- akustische Signale bei Phasenwechseln
- mehrsprachige Benutzeroberfläche
- dunkles, trainingsorientiertes Design
- eigenes Tabataki-App-Icon

## Trainingsplan ab 1.1.0

1. Beim ersten Start kann ich die Einführung überspringen und direkt über **Trainingsplan öffnen** meine JSON-Datei wählen. Ein neuer Plan lädt dann die erste offene Einheit. Bei vorhandenen Tagen nutze ich das Zahnrad → **JSON ergänzen**. Alte Tageslisten funktionieren weiterhin. Gleiche Tages- oder Sitzungs-IDs und gleiche Übungsnamen innerhalb einer Kategorie werden übersprungen. Der Export enthält auch den persönlichen Verlauf. Ich bewahre die Datei privat auf.
2. Auf der Startseite lädt **Weiter mit** die nächste Einheit. Vollständige Wochen mit genau je einem Tag wie `W01 A`, `W01 B` und `W01 C` zählen bis Woche 12. Ich kann Tage wiederholen. Erst das Timerende zählt. Das Löschen des letzten Abschlusses eines Tages öffnet ihn wieder.
3. Ich starte mit **Ansage** und bei Bedarf **GPS für diesen Lauf**. Die Skizzen zu ausgewählten Bewegungen sehe ich im Timer und im Katalog. Beim Hybrid-Lauf zählt der Abschnitt ab Joggen bzw. Laufen bis einschließlich „Locker ausgehen“, sonst die ganze Einheit. Intervallpausen zählen mit, manuelle Pausen nicht. Für die Pace sind mindestens 100 m nötig. Empfangslücken können den Wert verfälschen.
4. Im **Verlauf** sehe ich die letzten fünf Laufwerte und kann die Wiederholungen im ersten Kniebeugensatz ergänzen. Die Reihenfolge geht von alt nach neu. Die Einträge darunter sind nach Datum absteigend sortiert.

### Aufgaben für 1.1.0

- ✅ Ich habe die sechs Funktionen und Bewegungsskizzen implementiert. Die neuen Bedienelemente verwenden Deutsch oder Englisch. Vor dem Speichern begrenze ich die kompakte Tagesliste auf 1,5 MB.
- ✅ Ich habe Tests für Wochenwechsel, Import, GPS-Filter und Pace ergänzt.
- ✅ Ich habe die beiden Einwände aus [Review #11](https://github.com/scncvk19/tabataki-android/pull/11#pullrequestreview-6563403254) bearbeitet und Tests für Zeitlücken und alte JSON-Daten ergänzt.
- ⬜ Erneute unabhängige Prüfung und Praxistest von Upgrade, Offline-Stimme, GPS bei Displaysperre und Berechtigungsentzug stehen aus.

Wenn die App ohne aktiven GPS-Dienst in den Hintergrund wechselt, pausiert mein Training. Mit GPS hält die App die CPU auch beim Aufwärmen bis zu 90 Minuten am Stück wach. Bei Pause, Abbruch oder Ende gibt sie die Sperre frei. Liegen mehr als zwei Sekunden zwischen Timeraufrufen, pausiert die Einheit. Ich setze sie bewusst fort. Die Lücke zählt weder für die Trainingszeit noch für die Pace.

Beim Einlesen der Tagesliste aus 1.0.15 wandelt die App Zahlen in Textform um, ergänzt fehlende Übungslisten und leere Namen und vergibt für doppelte IDs stabile Ersatzwerte. Die Originaldaten bleiben erhalten. Bei einem Lesefehler kann ich unter **Routinen → Originaldaten sichern** die gespeicherte Tagesliste als Rohtext exportieren. Neue Importe bleiben streng geprüft.

Für Tests nutze ich das separate Paket **Tabataki Preview** aus der Android-CI. Es hat einen eigenen Datenbereich und kann parallel zur Release-App installiert werden. Eine neue Preview kann einen anderen Debug-Schlüssel haben. Ich sichere meine Daten vor dem Entfernen der Preview.

Beim ersten Speichern übernimmt Room die Tage aus den bisherigen Einstellungen. Die Migration 2 → 3 ergänzt Plan und Verlauf ohne Löschen der Übungen. Vor einem Update exportiere ich die Daten. Bei Problemen nutze ich einen Korrekturbuild mit höherer Versionsnummer. Ein Downgrade auf die ältere Datenbankversion ist kein sicherer Rückweg.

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

Ich nutze den Timer ohne Konto und ohne Standortfreigabe. Ausschließlich für GPS kann ich pro Lauf den genauen Standort erlauben. Die App misst dann über einen Android-Vordergrunddienst, auch bei gesperrtem Bildschirm. Ab Android 13 kann die Benachrichtigung in der Leiste fehlen. Sie speichert Strecke und Messdauer, keine Koordinaten. Für Ansagen nutzt sie eine installierte Offline-Stimme der Android-Sprachausgabe.

Trainingsdaten und Einstellungen werden lokal auf dem Gerät gespeichert. Tabataki verwendet derzeit keinen eigenen Backend-Server für diese Daten und überträgt sie nicht an einen eigenen Online-Dienst.

Android-Cloud-Backups sowie die Übernahme von App-Daten über die von Android bereitgestellten Backup- und Geräteübertragungsmechanismen sind bewusst deaktiviert bzw. ausgeschlossen. Für eine bewusste Sicherung steht der manuelle JSON-Export zur Verfügung.

## Projektstatus

**In Entwicklung.**

Die App ist als installierbare Android-APK verfügbar. Releases sollten derzeit weiterhin als Entwicklungs- und Testversionen betrachtet werden.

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

The app is still under development, but a signed Android APK is already available.

## Download

**Previous release:** `v1.0.15`  
**APK:** `Tabataki-1.0.15.apk`

- [Open the latest release](https://github.com/scncvk19/tabataki-android/releases/latest)
- [Download Tabataki-1.0.15.apk directly](https://github.com/scncvk19/tabataki-android/releases/download/v1.0.15/Tabataki-1.0.15.apk)

**SHA-256:**

```text
f4e17894427e1be314f029ca92ed1a76e5f9b4f3a74914c2fb10932ddf12e388
```

> Tabataki is currently distributed outside the Google Play Store through GitHub Releases. Depending on Android and Play Protect settings, installing an APK from an external source may require additional confirmation.

If an older Tabataki version signed with the same release key is already installed, the new APK can normally be installed directly as an update. Before uninstalling the app, exporting personal training data as JSON is recommended.

## Features

- configurable interval timer
- work, rest, and round settings
- workout days and routines
- built-in exercise catalog
- custom exercises and categories
- local storage without a user account
- JSON import and export of training data
- audio signals when training phases change
- multilingual user interface
- dark, training-focused design
- custom Tabataki app icon

## Training plan from 1.1.0

Open a JSON plan under Routines. Import adds missing days and history by ID and exercises by category and name. Exports include private history. Complete A/B/C weeks (W01 through W12) advance after completed sessions. History compares recent runs and optional first-set squat counts. Enable voice and per-run GPS on the timer screen. Selected exercises include animated guides.

Without an active GPS service the timer pauses in the background. During GPS workouts a partial wake lock keeps the CPU awake for up to 90 minutes at a time. Gaps over two seconds pause the timer until manual resume. Old stored day lists are normalized separately from new imports. If loading fails, use **Routines → Save original data** to export the raw day list.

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

## Project status

**In development.**

The app is available as an installable Android APK. Releases should currently still be considered development and testing versions.

## Feedback

Bugs, improvement suggestions, and ideas are welcome and can be submitted through [GitHub Issues](https://github.com/scncvk19/tabataki-android/issues).

Constructive feedback helps improve Tabataki both technically and functionally.

## Usage rights

This repository is **not licensed as an open-source project**. The source code is made available for viewing and evaluation. No permission is granted to copy, modify, redistribute, or use it in another project without the copyright holder's prior written permission.

See [COPYRIGHT.md](COPYRIGHT.md) for details. Third-party dependencies remain subject to their respective licenses.
