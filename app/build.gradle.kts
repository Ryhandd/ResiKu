import java.util.Properties

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

val versionNameProp = (project.findProperty("versionName") as String?) ?: "1.0.0"
val versionCodeProp = (project.findProperty("versionCode") as String?)?.toInt() ?: 1
// Alamat Worker scraper bawaan. Bisa ditimpa lewat -PresikuApiBase / env, atau diganti di layar Setelan.
val apiBaseProp = (project.findProperty("resikuApiBase") as String?)?.takeIf { it.isNotBlank() }
    ?: System.getenv("RESIKU_API_BASE")?.takeIf { it.isNotBlank() }
    ?: "https://resiku.ryhandd.workers.dev"

// Signing: env vars (CI) or keystore.properties (local). Falls back to debug signing.
val keystoreProps = Properties().apply {
    val f = rootProject.file("keystore.properties")
    if (f.exists()) f.inputStream().use { load(it) }
}
fun signingValue(env: String, key: String): String? =
    System.getenv(env)?.takeIf { it.isNotBlank() } ?: keystoreProps.getProperty(key)

android {
    namespace = "com.ryhandd.resiku"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.ryhandd.resiku"
        minSdk = 26
        targetSdk = 36
        versionCode = versionCodeProp
        versionName = versionNameProp
        resourceConfigurations += listOf("id", "en")
        buildConfigField("String", "API_BASE", "\"$apiBaseProp\"")
    }

    signingConfigs {
        create("release") {
            val storePath = signingValue("RESIKU_KEYSTORE_PATH", "storeFile")
            if (storePath != null) {
                storeFile = file(storePath)
                storePassword = signingValue("RESIKU_KEYSTORE_PASSWORD", "storePassword")
                keyAlias = signingValue("RESIKU_KEY_ALIAS", "keyAlias")
                keyPassword = signingValue("RESIKU_KEY_PASSWORD", "keyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            val rel = signingConfigs.getByName("release")
            signingConfig = if (rel.storeFile != null) rel else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions {
        unitTests.all {
            it.maxHeapSize = "256m"
            it.jvmArgs("-XX:+UseSerialGC")
        }
    }
    buildFeatures {
        buildConfig = true
    }
    packaging {
        resources.excludes += listOf("META-INF/*.version", "META-INF/**/*.kotlin_builtins", "kotlin/**", "DebugProbesKt.bin")
    }
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        freeCompilerArgs.addAll("-Xno-param-assertions", "-Xno-call-assertions", "-Xno-receiver-assertions")
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.json:json:20240303")
}
