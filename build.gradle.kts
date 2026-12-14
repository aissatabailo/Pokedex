// Fichier racine : on déclare seulement les versions des plugins (apply false)
buildscript {
    extra.apply {
        // Version du compilateur Compose, compatible avec Kotlin 1.9.10
        set("compose_compiler_version", "1.5.3")
    }
}
plugins {
    id("com.android.application") version "8.1.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.10" apply false
}
