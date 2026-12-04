import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
}

val oscarLocalProperties = Properties().apply {
    load(
        providers.fileContents(rootProject.layout.projectDirectory.file("oscar.local.properties"))
            .asText.orElse("").get().reader()
    )
}

android {
    namespace = "com.example.oscarapp"
    compileSdk {
        version = release(37) {
            minorApiLevel = 1
        }
    }

    buildFeatures {
        resValues = true
    }

    defaultConfig {
        applicationId = "com.example.oscarapp"
        minSdk = 29
        targetSdk = 36
        versionCode = 5
        versionName = "1.4"

        resValue(
            "string",
            "oscar_api_base_url",
            providers.gradleProperty("oscarApiBaseUrl")
                .orElse(oscarLocalProperties.getProperty("oscarApiBaseUrl", "http://10.0.2.2:8080/"))
                .get()
        )

        resValue(
            "string",
            "oscar_catalogo_base_url",
            providers.gradleProperty("oscarCatalogoBaseUrl")
                .orElse("http://200.236.3.97/")
                .get()
        )

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            optimization {
                enable = false
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {
    implementation(libs.androidx.activity.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.androidx.core.ktx)
    implementation(libs.material)

    implementation("androidx.recyclerview:recyclerview:1.3.2")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.6.2")
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.picasso:picasso:2.8")

    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
}
