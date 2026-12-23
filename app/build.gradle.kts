import groovy.json.JsonSlurper

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("kotlin-kapt")
    id("com.google.gms.google-services")
}

val googleServicesFile = rootProject.file("app/google-services.json")
val uploadStorePath = System.getenv("UPLOAD_KEYSTORE")?.takeIf { it.isNotBlank() }.orEmpty()
val uploadStoreFile = if (uploadStorePath.isEmpty()) rootProject.file("build/no-upload.keystore") else file(uploadStorePath)
val uploadStorePassword = System.getenv("UPLOAD_STORE_PASSWORD") ?: ""
val uploadKeyAlias = System.getenv("UPLOAD_KEY_ALIAS") ?: "upload"
val uploadKeyPassword = System.getenv("UPLOAD_KEY_PASSWORD") ?: ""
val hasUploadKey = uploadStoreFile.exists() && uploadStorePassword.isNotEmpty() && uploadKeyPassword.isNotEmpty()
val defaultWebClientID: String = run {
    if (!googleServicesFile.exists()) {
        ""
    } else {
        val json = JsonSlurper().parse(googleServicesFile) as Map<*, *>
        val clients = (json["client"] as? List<*>).orEmpty()
        val appClient = clients.mapNotNull { it as? Map<*, *> }.firstOrNull { client ->
            val info = client["client_info"] as? Map<*, *>
            val android = info?.get("android_client_info") as? Map<*, *>
            android?.get("package_name") == "com.example.gymtracker" || android?.get("package_name") == "com.luisnzx.gymtracker"
        }
        val webClient = appClient?.let { client ->
            (client["oauth_client"] as? List<*>).orEmpty()
                .mapNotNull { it as? Map<*, *> }
                .firstOrNull { it["client_type"] == 3 }
        }
        webClient?.get("client_id") as? String
            ?: ""
    }
}

android {
    namespace = "com.example.gymtracker"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.luisnzx.gymtracker"
        minSdk = 26
        targetSdk = 36
        versionCode = 69
                versionName = "3.11.0-beta.26"

        buildConfigField("String", "DEFAULT_WEB_CLIENT_ID", "\"$defaultWebClientID\"")

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
            create("upload") {
                if (hasUploadKey) {
                    storeFile = uploadStoreFile
                    storePassword = uploadStorePassword
                    keyAlias = uploadKeyAlias
                    keyPassword = uploadKeyPassword
                }
            }
        }

        buildTypes {
            release {
                isMinifyEnabled = true
                isShrinkResources = true
                proguardFiles(
                    getDefaultProguardFile("proguard-android-optimize.txt"),
                    "proguard-rules.pro"
                )
                signingConfig = if (hasUploadKey) {
                                    signingConfigs.getByName("upload")
                                } else {
                                    signingConfigs.getByName("debug")
                                }
                            }
                        }

                    // Never ship a debug/unsigned release: fail before bundling if the upload key is missing.
    tasks.matching { it.name == "bundleRelease" || it.name == "assembleRelease" }.all {
        doFirst {
            if (!hasUploadKey) {
                throw GradleException("Release signing is not configured. Set UPLOAD_KEYSTORE, UPLOAD_STORE_PASSWORD and UPLOAD_KEY_PASSWORD before building a release. Refusing to fall back to a debug key.")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    
    kotlinOptions {
        jvmTarget = "17"
    }
    
    buildFeatures {
        compose = true
        buildConfig = true
    }

    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.14"
    }
    
    sourceSets {
            getByName("main") {
                java.setSrcDirs(listOf("src/main_minimal/java"))
            }
        }

        // Compatibilidad con algunas sincronizaciones de IDE/Android Studio que piden
        // esta tarea en :app y no la encuentra el plugin de Kotlin (KTIJ-35330).
        if (tasks.findByName("prepareKotlinBuildScriptModel") == null) {
            tasks.register("prepareKotlinBuildScriptModel") { }
        }

        packaging {
            resources {
                excludes += "/META-INF/{AL2.0,LGPL,v2}"
            }
        }
    }


dependencies {
    // Core Android
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.activity:activity-compose:1.8.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("androidx.compose.runtime:runtime-livedata")
    
    // Jetpack Compose
    val composeBom = platform("androidx.compose:compose-bom:2024.02.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")
    
    // Navigation Compose
    implementation("androidx.navigation:navigation-compose:2.7.6")
    
    // ViewModel & LiveData
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.6.2")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.6.2")
    
    // Room Database
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    implementation("androidx.room:room-paging:2.6.1") // For loading history efficiently

    // Coil - Image Loading with Avatar support
    implementation("io.coil-kt:coil-compose:2.5.0")
    implementation("io.coil-kt:coil-gif:2.5.0")
    implementation("io.coil-kt:coil-svg:2.5.0")
    
    // DataStore for settings persistence
    implementation("androidx.datastore:datastore-preferences:1.0.0")
    
    // Lottie animations
    implementation("com.airbnb.android:lottie-compose:6.2.0")
    
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // Offline Spanish speech recognition
    implementation("com.alphacephei:vosk-android:0.3.75")
    
    // Testing
    testImplementation("junit:junit:4.13.2")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation(composeBom)
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    
    // Coroutines for background tasks
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")

    // Firebase Authentication + Credential Manager
    implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
    implementation("com.google.firebase:firebase-auth")
    implementation("com.google.firebase:firebase-firestore")
    implementation("androidx.credentials:credentials:1.3.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.3.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")

    // Health Connect: read steps for the health card.
    implementation("androidx.health.connect:connect-client:1.1.0")
}
