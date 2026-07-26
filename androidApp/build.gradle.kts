import java.util.Properties

plugins {
    // AGP 9+ ships Kotlin built-in; applying org.jetbrains.kotlin.android is now a
    // hard error (see https://kotl.in/gradle/agp-built-in-kotlin). Kotlin compilation
    // is provided by com.android.application; the `kotlin {}` block below still works.
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose)
    alias(libs.plugins.compose.compiler)
}

// ---------------------------------------------------------------------------------------------
// Review-build signing material. Read from a GITIGNORED `keystore.properties` at the repo root,
// or from environment variables (CI). NEVER hardcode credentials here (CLAUDE.md / security.md).
// When the material is absent the `review` signing config is simply not created — other devs and
// CI can still build `debug`/`release` without holding the review keystore.
// ---------------------------------------------------------------------------------------------
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}

fun signingValue(key: String, env: String): String? =
    (keystoreProps.getProperty(key) ?: System.getenv(env))?.takeIf { it.isNotBlank() }

val reviewStoreFile = signingValue("reviewStoreFile", "ASPEN_REVIEW_STORE_FILE")
val reviewStorePassword = signingValue("reviewStorePassword", "ASPEN_REVIEW_STORE_PASSWORD")
val reviewKeyAlias = signingValue("reviewKeyAlias", "ASPEN_REVIEW_KEY_ALIAS")
val reviewKeyPassword = signingValue("reviewKeyPassword", "ASPEN_REVIEW_KEY_PASSWORD")
val hasReviewSigning = listOf(
    reviewStoreFile, reviewStorePassword, reviewKeyAlias, reviewKeyPassword,
).all { it != null } && rootProject.file(reviewStoreFile!!).exists()

android {
    namespace = "app.aspen.android"
    compileSdk = libs.versions.compileSdk.get().toInt()

    defaultConfig {
        applicationId = "app.aspen.android"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        versionCode = 1
        versionName = "0.1.0"
    }

    buildFeatures {
        compose = true
        // Carries the two flags below. Until now the app inferred both from FLAG_DEBUGGABLE, which
        // conflated "show review tooling" with "point at the dev server" — see the `review` type.
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    signingConfigs {
        // Review-only key. NOT the production upload key — this build is never published to Play.
        if (hasReviewSigning) {
            create("review") {
                storeFile = rootProject.file(reviewStoreFile!!)
                storePassword = reviewStorePassword
                keyAlias = reviewKeyAlias
                keyPassword = reviewKeyPassword
            }
        }
    }

    defaultConfig {
        // SHOW_REVIEW_TOOLS — the debug companion/guard preview + the review-only reset.
        // DEV_SERVER_URL   — the optional account/AI backend; absent means "no server at all",
        //                    which is the correct, provably-offline default (docs/08).
        buildConfigField("boolean", "SHOW_REVIEW_TOOLS", "false")
        buildConfigField("String", "DEV_SERVER_URL", "null")
    }

    buildTypes {
        getByName("debug") {
            buildConfigField("boolean", "SHOW_REVIEW_TOOLS", "true")
            // Emulator loopback to the host machine — only ever meaningful on a dev emulator.
            buildConfigField("String", "DEV_SERVER_URL", "\"http://10.0.2.2:8080\"")
        }

        getByName("release") {
            isMinifyEnabled = false
        }

        // ------------------------------------------------------------------------------------
        // `review` — NON-PRODUCTION build for native-speaker l10n review (docs/12 §3).
        //
        // Signed and non-debuggable like a release, but with the review tooling compiled IN so a
        // reviewer can read companion lines and notification phrasing in their own language.
        // Deliberately carries NO server URL: reviewers are on real devices where the emulator
        // loopback is dead, and this build must never reach a backend.
        //
        // Distinct applicationId + version suffix so it installs alongside and can never be
        // mistaken for the real app. Ships PROVISIONAL, non-advisor-verified crisis content —
        // `crisisGateStrict` stays RED and this variant is NOT a release (CLAUDE.md #7).
        // ------------------------------------------------------------------------------------
        create("review") {
            initWith(getByName("release"))
            applicationIdSuffix = ".langreview"
            versionNameSuffix = "-langreview"
            isMinifyEnabled = false
            isDebuggable = false
            // Library modules have no `review` type; fall back to their release variant.
            matchingFallbacks += listOf("release")
            signingConfig = signingConfigs.findByName("review")
            buildConfigField("boolean", "SHOW_REVIEW_TOOLS", "true")
            buildConfigField("String", "DEV_SERVER_URL", "null")
        }
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    implementation(project(":shared:ui"))
    implementation(project(":shared:data"))
    implementation(project(":companion-overlay-android"))
    implementation(libs.androidx.work.runtime)
    implementation(compose.components.resources)
    implementation(libs.androidx.activity.compose)
    implementation(compose.runtime)
    implementation(compose.foundation)
    implementation(compose.material3)
    // Phase 6: transport for the optional account + server-routed AI (docs/00 #11). The entry
    // constructs the HttpClient; :shared:data stays engine-less (tests inject MockEngine).
    implementation(libs.ktor.client.core)
    implementation(libs.ktor.client.cio)
}
