// Top-level build file where you can add configuration options common to all sub-projects/modules.
buildscript {
    dependencies {
        classpath("com.android.tools.build:gradle:8.2.0")
//        classpath("com.google.devtools.ksp:symbol-processing-gradle-plugin:1.9.22-1.0.17")
        classpath(kotlin("gradle-plugin", version = "1.9.22"))
    }
    repositories {
        google()
        mavenCentral()
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
//    alias(libs.plugins.ksp)
    id("com.google.protobuf") version "0.9.3" apply false
    id("com.google.dagger.hilt.android") version "2.56.1" apply false
}