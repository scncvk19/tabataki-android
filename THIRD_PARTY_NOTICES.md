# Third-party notices

## Boxing bell

`app/src/main/res/raw/bell_work.ogg` and `bell_rest.ogg` were synthesized for Tabataki from sine waves and noise. They contain no recordings or third-party material and replace the generated tones at phase changes. The three countdown beeps still use `ToneGenerator`.

## Media assets

The bell sounds are bundled with the app. Exercise announcements use an installed offline voice through Android’s `TextToSpeech` service. The APK does not include voice data.

I use Jetpack Compose to draw all 195 built-in exercises and recognized custom movements. [MovementCatalog.kt](app/src/main/java/com/example/tabataki/MovementCatalog.kt) defines the poses, [BoxingWords.kt](app/src/main/java/com/example/tabataki/BoxingWords.kt) identifies boxing sequences and [MovementGuide.kt](app/src/main/java/com/example/tabataki/MovementGuide.kt) animates the figures. No external images are downloaded.

Before adding images, sounds, fonts or other media in the future, their source, creator, exact license and any required attribution must be documented here.

## Software dependencies

Android and Kotlin dependencies are managed through Gradle. The `org.json:json` dependency is used only for JVM tests. The dependencies retain their respective licenses and copyrights.
