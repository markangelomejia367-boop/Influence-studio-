plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
val oauthClient = providers.gradleProperty("GOOGLE_WEB_CLIENT_ID").orElse("")
android {
    namespace = "com.angelo.influence"
    compileSdk = 36
    defaultConfig {
        applicationId = "com.angelo.influence"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0"
        buildConfigField("String", "GOOGLE_WEB_CLIENT_ID", "\"${oauthClient.get()}\"")
    }
    buildFeatures { buildConfig = true }
    compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
    kotlinOptions { jvmTarget = "17" }
    flavorDimensions += "mode"
    productFlavors {
        create("demo") {
            dimension = "mode"
            applicationIdSuffix = ".demo"
            versionNameSuffix = "-demo"
            resValue("string", "app_name", "Influence Studio Demo")
            buildConfigField("boolean", "DEMO_MODE", "true")
        }
        create("standard") {
            dimension = "mode"
            resValue("string", "app_name", "Influence Studio")
            buildConfigField("boolean", "DEMO_MODE", "false")
        }
    }
    buildTypes { getByName("release") { isMinifyEnabled = true; isShrinkResources = true; proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro") } }
}
dependencies {
    implementation("androidx.activity:activity-ktx:1.10.1")
    implementation("androidx.webkit:webkit:1.13.0")
    implementation("androidx.credentials:credentials:1.5.0")
    implementation("androidx.credentials:credentials-play-services-auth:1.5.0")
    implementation("com.google.android.libraries.identity.googleid:googleid:1.1.1")
    implementation("com.google.android.gms:play-services-auth:21.3.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.9.1")
}
