plugins {
    // Aquí solo declaramos las herramientas, no las aplicamos
    id("com.android.application") version "9.0.1" apply false
    id("com.android.library") version "8.2.2" apply false
    id("org.jetbrains.kotlin.android") version "2.2.10" apply false
    alias(libs.plugins.google.gms.google.services) apply false
}