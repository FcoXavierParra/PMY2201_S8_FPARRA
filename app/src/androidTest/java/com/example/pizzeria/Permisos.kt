package com.example.pizzeria

import androidx.test.platform.app.InstrumentationRegistry
import org.junit.rules.TestRule
import org.junit.runner.Description
import org.junit.runners.model.Statement

// Concede POST_NOTIFICATIONS antes de lanzar la Activity. Sin esto, el diálogo del sistema
// tapa la pantalla de inicio y la prueba no encuentra la UI de la app.
object Permisos {
    fun concederNotificaciones(): TestRule = TestRule { base: Statement, _: Description ->
        object : Statement() {
            override fun evaluate() {
                InstrumentationRegistry.getInstrumentation().uiAutomation
                    .executeShellCommand("pm grant com.example.pizzeria android.permission.POST_NOTIFICATIONS")
                    .close()
                base.evaluate()
            }
        }
    }
}
