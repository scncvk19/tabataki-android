// Top-level build file where you can add configuration options common to all sub-projects/modules.

// Sicherheitsupdates für transitive Abhängigkeiten der Build-Werkzeuge (AGP, Kotlin-Plugin).
// Diese Bibliotheken laufen nur beim Bauen und landen nicht in der App (APK).
// Die Constraints heben nur zu alte Versionen an; neuere Versionen aus AGP bleiben unberührt.
// Entfernen, sobald eine neue AGP-Version diese Stände selbst mitbringt.
buildscript {
    // Gleiche Quellen wie pluginManagement in settings.gradle.kts
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
    dependencies {
        classpath(platform("io.netty:netty-bom:4.1.141.Final"))
        constraints {
            classpath("org.bouncycastle:bcprov-jdk18on:1.87") { because("Dependabot: kritische Lücken < 1.85") }
            classpath("org.bouncycastle:bcpkix-jdk18on:1.87") { because("Dependabot: Lücke < 1.84, Version passend zu bcprov") }
            classpath("org.bouncycastle:bcutil-jdk18on:1.87") { because("muss zur bcprov-Version passen") }
            classpath("com.google.protobuf:protobuf-java:3.25.9") { because("Dependabot: DoS < 3.25.5") }
            classpath("com.google.protobuf:protobuf-java-util:3.25.9") { because("passend zu protobuf-java") }
            classpath("com.google.protobuf:protobuf-kotlin:3.25.9") { because("Dependabot: DoS < 3.25.5") }
            classpath("com.google.guava:guava:33.8.0-jre") { because("Dependabot: Lücken bis 33.7.1") }
            classpath("org.apache.commons:commons-compress:1.28.0") { because("Dependabot: DoS < 1.26.0") }
            classpath("org.bitbucket.b_c:jose4j:0.9.6") { because("Dependabot: DoS < 0.9.6") }
            classpath("org.jdom:jdom2:2.0.6.1") { because("Dependabot: XXE < 2.0.6.1") }
        }
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
}
