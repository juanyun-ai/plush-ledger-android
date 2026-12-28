import java.io.FileInputStream
import java.security.KeyStore
import java.security.MessageDigest

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("com.google.devtools.ksp")
}

android {
    namespace = "com.plushledger"
    compileSdk = 36

    /*
     * Public versions through 1.4.0 were signed with this machine's historical
     * Android debug certificate. A different key cannot update those installs.
     *
     * Release builds are therefore unsigned by default. Producing an update for
     * the existing public line is an explicit, auditable choice:
     *   -PRONGRONG_SIGNING_MODE=legacy-continuity
     *
     * A future private production key must ship under a separately planned app
     * identity; silently switching the key for this applicationId is forbidden.
     */
    val signingMode = providers.gradleProperty("RONGRONG_SIGNING_MODE")
        .orElse("unsigned")
        .get()
    require(signingMode in setOf("unsigned", "legacy-continuity")) {
        "RONGRONG_SIGNING_MODE must be 'unsigned' or 'legacy-continuity'."
    }
    val legacyContinuityCertificateSha256 =
        "A68F1E9DB827FE48C0699F3FF7C88B29C2219174B5DA8B8B8BB1F5590B213584"

    defaultConfig {
        applicationId = "online.xiaoxing.rongrongledger"
        minSdk = 26
        targetSdk = 36
        versionCode = 150
        versionName = "1.5.0"

        val supabaseUrl = providers.gradleProperty("SUPABASE_URL").orNull ?: ""
        val supabaseAnonKey = providers.gradleProperty("SUPABASE_ANON_KEY").orNull ?: ""
        val phoneAuthEnabled = providers.gradleProperty("PHONE_AUTH_ENABLED").orNull
            ?.toBooleanStrictOrNull() ?: false
        buildConfigField("String", "SUPABASE_URL", "\"$supabaseUrl\"")
        buildConfigField("String", "SUPABASE_ANON_KEY", "\"$supabaseAnonKey\"")
        buildConfigField("boolean", "PHONE_AUTH_ENABLED", phoneAuthEnabled.toString())

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        getByName("release") {
            // Existing public installs use this certificate; changing it breaks in-place updates.
            signingConfig = if (signingMode == "legacy-continuity") {
                signingConfigs.getByName("debug")
            } else {
                null
            }
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    val verifyLegacyContinuityKey = tasks.register("verifyLegacyContinuityKey") {
        group = "verification"
        description = "Fails unless the selected legacy keystore is the exact public-install certificate."
        onlyIf { signingMode == "legacy-continuity" }
        doLast {
            val config = signingConfigs.getByName("debug")
            val storeFile = requireNotNull(config.storeFile) {
                "The historical continuity keystore path is unavailable."
            }
            check(storeFile.isFile) {
                "Historical continuity keystore not found: ${storeFile.absolutePath}"
            }
            val storePassword = requireNotNull(config.storePassword).toCharArray()
            val keyAlias = requireNotNull(config.keyAlias)
            val keyStore = KeyStore.getInstance("JKS")
            FileInputStream(storeFile).use { keyStore.load(it, storePassword) }
            val certificate = requireNotNull(keyStore.getCertificate(keyAlias)) {
                "Alias '$keyAlias' is missing from the continuity keystore."
            }
            val actualSha256 = MessageDigest.getInstance("SHA-256")
                .digest(certificate.encoded)
                .joinToString("") { "%02X".format(it) }
            check(actualSha256 == legacyContinuityCertificateSha256) {
                "Refusing to sign: selected certificate is $actualSha256, " +
                    "but public installs require $legacyContinuityCertificateSha256."
            }
            println("Historical continuity certificate verified: ${actualSha256.lowercase()}")
        }
    }

    if (signingMode == "legacy-continuity") {
        tasks.matching {
            it.name == "validateSigningRelease" || it.name == "packageRelease"
        }.configureEach {
            dependsOn(verifyLegacyContinuityKey)
        }
    }

    tasks.register("printReleaseSigningPolicy") {
        group = "verification"
        description = "Prints the signing policy selected for the release build."
        if (signingMode == "legacy-continuity") {
            dependsOn(verifyLegacyContinuityKey)
        }
        doLast {
            val detail = when (signingMode) {
                "legacy-continuity" ->
                    "legacy-continuity: exact historical certificate verified at build time"
                else -> "unsigned: safe for CI verification, not publishable"
            }
            println("RongRong release signing mode: $detail")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
        isCoreLibraryDesugaringEnabled = true
    }

    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    coreLibraryDesugaring("com.android.tools:desugar_jdk_libs:2.1.4")

    implementation(platform("androidx.compose:compose-bom:2024.12.01"))
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.biometric:biometric:1.1.0")
    implementation("androidx.compose.animation:animation")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material:material-icons-extended")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.datastore:datastore-preferences:1.1.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.room:room-ktx:2.6.1")
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.work:work-runtime-ktx:2.9.1")
    implementation("io.coil-kt:coil-compose:2.7.0")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.9.0")
    implementation("com.google.zxing:core:3.5.3")

    ksp("androidx.room:room-compiler:2.6.1")

    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")

    testImplementation("junit:junit:4.13.2")
    testImplementation("androidx.room:room-testing:2.6.1")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0")

    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test:runner:1.6.2")
}
