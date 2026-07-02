plugins {
    id("com.android.library")
    id("org.jetbrains.kotlin.android")
}

repositories {
    google()
    mavenCentral()
}

android {
    namespace = "com.hj.silkdecode"
    compileSdk = 33

    defaultConfig {
        minSdk = 24
        targetSdk = 33

        externalNativeBuild {
            cmake {
                abiFilters("armeabi-v7a", "arm64-v8a")
                arguments("-DANDROID_ARM_MODE=arm", "-DANDROID_STL=c++_static")
                cppFlags("-fexceptions", "-frtti")
            }
        }
        ndk {
            abiFilters.add("armeabi-v7a")
            abiFilters.add("arm64-v8a")
        }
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
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }
    kotlinOptions {
        jvmTarget = "1.8"
    }
    externalNativeBuild {
        cmake {
            path = file("src/main/cpp/CMakeLists.txt")
            version = "3.22.1"
        }
    }
    ndkVersion = "25.1.8937393"
    buildToolsVersion = "33.0.1"
}

dependencies {

}