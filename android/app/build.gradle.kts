plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val geckoviewVersion: String by project
val extOut = layout.buildDirectory.dir("generated/ext")

// Собираем расширение: берём manifest.android.json как manifest.json (desktop-вариант не попадает в APK)
val prepareExt = tasks.register<Copy>("prepareExt") {
    from("../ext") {
        exclude("manifest.desktop.json", "manifest.android.json")
    }
    from("../ext/manifest.android.json") { rename { "manifest.json" } }
    into(extOut.map { it.dir("vpn-ext") })
}

android {
    namespace = "app.yourbrand.browser"
    compileSdk = 36
    defaultConfig {
        applicationId = "app.yourbrand.browser"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "0.1"
        ndk { abiFilters += "arm64-v8a" }
    }
    sourceSets["main"].assets.srcDir(extOut)
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

tasks.matching { it.name == "preBuild" }.configureEach { dependsOn(prepareExt) }

dependencies {
    // Release-канал, arm64 (имя артефакта по схеме Mozilla: geckoview-<arch>)
    implementation("org.mozilla.geckoview:geckoview-arm64-v8a:$geckoviewVersion")
    implementation("androidx.appcompat:appcompat:1.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")
}
