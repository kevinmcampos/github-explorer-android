import java.util.Properties

plugins {
    alias(libs.plugins.android.library)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.apollo)
}

val localProps =
    Properties().apply {
        val localFile = rootProject.file("local.properties")
        if (localFile.exists()) {
            load(localFile.inputStream())
        }
    }
val githubToken: String? = localProps.getProperty("GITHUB_TOKEN")

android {
    namespace = "dev.kevincampos.githubexplorer.apollo"
    compileSdk = 36

    defaultConfig {
        minSdk = 26

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        consumerProguardFiles("consumer-rules.pro")

        buildConfigField("String", "GITHUB_TOKEN", "\"${githubToken ?: ""}\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    buildFeatures.buildConfig = true

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

kotlin {
    compilerOptions {
        jvmTarget = org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_11
    }
}

apollo {
    service("github") {
        packageName.set("dev.kevincampos.githubexplorer.graphql")
        generateKotlinModels.set(true)
        introspection {
            endpointUrl.set("https://api.github.com/graphql")
            if (!githubToken.isNullOrBlank()) {
                headers.put("Authorization", "Bearer $githubToken")
            } else {
                logger.error("⚠️ Missing GITHUB_TOKEN in local.properties")
            }
            schemaFile.set(file("src/main/graphql/schema.graphqls"))
        }
    }
}

dependencies {
    implementation(project(":data"))
    implementation(project(":domain"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.koin.core)

    implementation(libs.apollo.runtime)
    implementation(libs.apollo.adapters)

    testImplementation(libs.junit)
    testImplementation(libs.apollo.testing.support)
    testImplementation(libs.kotlinx.coroutines.test)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
}
