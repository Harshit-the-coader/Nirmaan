plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.nimaan"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.nimaan"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
//    implementation ("com.github.ArjunGupta08:Horizontal-CalendarDate-With-Click-listener:1.1.0")
    implementation("io.github.b-sahana:horizontalcalendar:1.2.2")
//    implementation("com.github.Mulham-Raee:Horizontal-Calendar:1.3.4")
    implementation("com.github.prolificinteractive:material-calendarview:2.0.1")
    implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")
    implementation("com.jakewharton.threetenabp:threetenabp:1.4.4")
//    implementation("com.prolificinteractive:material-calendarview:1.9.0")
    implementation(libs.constraintlayout)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}