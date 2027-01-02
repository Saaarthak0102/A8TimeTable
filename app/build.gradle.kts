plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
}

val ciVersionCode = System.getenv("VERSION_CODE")?.toIntOrNull() ?: 1
val ciVersionName = System.getenv("VERSION_NAME") ?: "2.0.$ciVersionCode"

val envKeystorePath = System.getenv("KEYSTORE_PATH")
val envKeystorePassword = System.getenv("KEYSTORE_PASSWORD")
val envKeyAlias = System.getenv("KEY_ALIAS")
val envKeyPassword = System.getenv("KEY_PASSWORD")
val missingSigningVars = listOfNotNull(
    "KEYSTORE_PATH".takeIf { envKeystorePath.isNullOrBlank() },
    "KEYSTORE_PASSWORD".takeIf { envKeystorePassword.isNullOrBlank() },
    "KEY_ALIAS".takeIf { envKeyAlias.isNullOrBlank() },
    "KEY_PASSWORD".takeIf { envKeyPassword.isNullOrBlank() }
)
val hasReleaseSigning = missingSigningVars.isEmpty()
val isCi = System.getenv("CI").equals("true", ignoreCase = true)
val allowUnsignedLocal = System.getenv("ALLOW_UNSIGNED_RELEASE").equals("true", ignoreCase = true)

// Copy the single source of truth data/schedule.json into generated APK assets
val generatedScheduleDir = layout.buildDirectory.dir("generated/scheduleAssets")
val copyRootSchedule by tasks.registering(Copy::class) {
    from(rootProject.file("data/schedule.json"))
    into(generatedScheduleDir)
}

android {
    namespace = "com.sarthak.dotslot"
    compileSdk = 35

    defaultConfig {
        // Kept as com.sarthak.a8widget so updates install cleanly over existing builds
        applicationId = "com.sarthak.a8widget"
        minSdk = 31
        targetSdk = 35
        versionCode = ciVersionCode
        versionName = ciVersionName
    }

    sourceSets {
        getByName("main") {
            assets.srcDir(generatedScheduleDir)
        }
    }

    buildFeatures {
        compose = true
    }

    signingConfigs {
        if (hasReleaseSigning) {
            create("release") {
                storeFile = file(envKeystorePath!!)
                storePassword = envKeystorePassword
                keyAlias = envKeyAlias
                keyPassword = envKeyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (hasReleaseSigning) {
                signingConfig = signingConfigs.getByName("release")
            } else if (isCi || !allowUnsignedLocal) {
                logger.warn(
                    "Release signing not configured (missing: ${missingSigningVars.joinToString()}). " +
                        "Set all 4 env vars, or set ALLOW_UNSIGNED_RELEASE=true for a local unsigned build."
                )
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = "17"
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

val verifyRequiredFonts by tasks.registering {
    val requiredFonts = listOf(
        file("src/main/res/font/doto_static.ttf"),
        file("src/main/res/font/instrument_serif.ttf"),
        file("src/main/res/font/space_grotesk_regular.ttf"),
        file("src/main/res/font/space_grotesk_medium.ttf"),
        file("src/main/res/font/space_grotesk_bold.ttf")
    )
    doLast {
        val missing = requiredFonts.filter { !it.exists() || it.length() == 0L }
        if (missing.isNotEmpty()) {
            throw GradleException(
                "Missing required font file(s): ${missing.joinToString { it.path }}. " +
                    "All OFL fonts (Doto, Instrument Serif, Space Grotesk) must exist in res/font/."
            )
        }
    }
}

tasks.named("preBuild") {
    dependsOn(copyRootSchedule, verifyRequiredFonts)
}

tasks.matching { it.name == "assembleRelease" || it.name == "packageRelease" }.configureEach {
    doFirst {
        if (!hasReleaseSigning && (isCi || !allowUnsignedLocal)) {
            throw GradleException(
                "Release signing is required but missing env vars: ${missingSigningVars.joinToString()}. " +
                    "Configure KEYSTORE_PATH, KEYSTORE_PASSWORD, KEY_ALIAS, and KEY_PASSWORD " +
                    "(or set ALLOW_UNSIGNED_RELEASE=true for an intentional unsigned local build)."
            )
        }
    }
}

tasks.withType<Test> {
    systemProperty("scheduleJsonPath", rootProject.file("data/schedule.json").absolutePath)
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.10.01")
    implementation(composeBom)
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")

    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
