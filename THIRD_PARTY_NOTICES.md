# Third-party notices

## Media assets

Tabataki currently contains no separately downloaded audio files. Android’s built-in `ToneGenerator` generates interval tones. Exercise announcements use an installed offline voice through Android’s `TextToSpeech` service. The APK does not include voice data.

The eleven exercise illustrations are drawn and animated in [MovementGuide.kt](app/src/main/java/com/example/tabataki/MovementGuide.kt) with Jetpack Compose. They require no external image downloads.

Before adding images, sounds, fonts or other media in the future, their source, creator, exact license and any required attribution must be documented here.

## Software dependencies

Android and Kotlin dependencies are managed through Gradle. The `org.json:json` dependency is used only for JVM tests. The dependencies retain their respective licenses and copyrights.
