import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

fun apiBaseUrlField(propertyName: String): String {
    val value = providers.gradleProperty(propertyName).getOrElse("").trim()
    if (value.isEmpty()) return "\"\""

    val uri = runCatching { URI(value) }.getOrNull()
    require(
        uri != null && uri.scheme == "https" && uri.host != null &&
            uri.userInfo == null && uri.query == null && uri.fragment == null &&
            (uri.path.isEmpty() || uri.path == "/") &&
            (uri.port == -1 || uri.port in 1..65535)
    ) {
        "$propertyName yalnızca kimlik bilgisi, sorgu veya ek yol içermeyen bir HTTPS adresi olabilir."
    }
    return "\"$value\""
}

android {
    namespace = "com.afterlifevault.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.afterlifevault.app"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            if (providers.gradleProperty("afterlifePeopleAuditTestEnabled").orNull == "true") {
                applicationIdSuffix = ".peopleaudit"
            }
            buildConfigField("String", "API_BASE_URL", apiBaseUrlField("afterlifeDevApiBaseUrl"))
            buildConfigField(
                "boolean", "VAULT_RECOVERY_TEST_ENABLED",
                (providers.gradleProperty("afterlifeVaultRecoveryTestEnabled").orNull == "true").toString(),
            )
        }
        release {
            buildConfigField("String", "API_BASE_URL", apiBaseUrlField("afterlifeReleaseApiBaseUrl"))
            buildConfigField("boolean", "VAULT_RECOVERY_TEST_ENABLED", "false")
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
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.security.crypto)

    testImplementation(libs.junit)
    testImplementation(libs.json.jvm)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
