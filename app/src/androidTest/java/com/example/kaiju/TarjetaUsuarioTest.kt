
package com.example.kaiju

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kaiju.model.UsuarioDto
import com.example.kaiju.ui.screen.TarjetaUsuario
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.assertEquals

@RunWith(AndroidJUnit4::class)
class TarjetaUsuarioTest {

    @get:Rule
    val composeRule =
        createAndroidComposeRule<ComponentActivity>()

    private fun usuario(
        activo: Boolean = true
    ) = UsuarioDto(
        id = 1,
        nombre = "Jose Ibarra",
        correo = "jose@kaiju.local",
        rol = "Administrador",
        activo = activo
    )

    private fun mostrar(
        esPropia: Boolean,
        activo: Boolean = true,
        onEditar: () -> Unit = {},
        onCambiarEstado: (Boolean) -> Unit = {}
    ) {
        composeRule.setContent {
            MaterialTheme {
                TarjetaUsuario(
                    usuario = usuario(activo),
                    esPropia = esPropia,
                    onEditar = onEditar,
                    onCambiarEstado = onCambiarEstado
                )
            }
        }
    }

    @Test
    fun cuentaPropiaNoPermiteEditarNiDesactivar() {
        mostrar(esPropia = true)

        composeRule
            .onNodeWithText("Jose Ibarra")
            .assertExists()

        composeRule
            .onNodeWithContentDescription("Editar usuario")
            .assertDoesNotExist()

        composeRule
            .onNodeWithContentDescription("Desactivar usuario")
            .assertDoesNotExist()
    }

    @Test
    fun cuentaAjenaActivaMuestraAcciones() {
        mostrar(esPropia = false)

        composeRule
            .onNodeWithContentDescription("Editar usuario")
            .assertExists()

        composeRule
            .onNodeWithContentDescription("Desactivar usuario")
            .assertExists()
    }

    @Test
    fun cuentaAjenaInactivaPermiteActivacion() {
        mostrar(
            esPropia = false,
            activo = false
        )

        composeRule
            .onNodeWithText("Desactivado")
            .assertExists()

        composeRule
            .onNodeWithContentDescription("Activar usuario")
            .assertExists()

        composeRule
            .onNodeWithContentDescription("Desactivar usuario")
            .assertDoesNotExist()
    }

    @Test
    fun botonEditarEjecutaAccion() {
        var ediciones = 0

        mostrar(
            esPropia = false,
            onEditar = { ediciones++ }
        )

        composeRule
            .onNodeWithContentDescription("Editar usuario")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(1, ediciones)
        }
    }

    @Test
    fun desactivarEnviaEstadoFalse() {
        var estadoSolicitado: Boolean? = null

        mostrar(
            esPropia = false,
            activo = true,
            onCambiarEstado = {
                estadoSolicitado = it
            }
        )

        composeRule
            .onNodeWithContentDescription("Desactivar usuario")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(false, estadoSolicitado)
        }
    }

    @Test
    fun activarEnviaEstadoTrue() {
        var estadoSolicitado: Boolean? = null

        mostrar(
            esPropia = false,
            activo = false,
            onCambiarEstado = {
                estadoSolicitado = it
            }
        )

        composeRule
            .onNodeWithContentDescription("Activar usuario")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(true, estadoSolicitado)
        }
    }
}
