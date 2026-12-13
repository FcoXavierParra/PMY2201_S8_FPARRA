plugins {
    alias(libs.plugins.android.library)
}

// Dominio de la pizzería: clientes, productos, repartidores y pedidos (lógica sin Android)
android {
    namespace = "com.example.pizzeria.datos"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        minSdk = 23
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
        // java.time (LocalDate) existe desde API 26; el desugaring lo habilita en API 23-25
        isCoreLibraryDesugaringEnabled = true
    }
}

dependencies {
    implementation(project(":utilidades"))
    coreLibraryDesugaring(libs.desugar.jdk.libs)
    testImplementation(libs.junit)
    testImplementation(libs.kotlin.test.junit)
}
