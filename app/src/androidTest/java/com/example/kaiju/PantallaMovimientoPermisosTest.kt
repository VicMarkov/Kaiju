
package com.example.kaiju

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kaiju.model.LoginResponse
import com.example.kaiju.model.UsuarioDto
import com.example.kaiju.ui.screen.PantallaMovimiento
import com.example.kaiju.viewmodel.InventarioViewModel
import com.example.kaiju.viewmodel.SesionViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PantallaMovimientoPermisosTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    private fun prepararPantalla(rol: String) {
        val sesion = SesionViewModel { _, _ ->
            LoginResponse(
                mensaje = "Inicio correcto",
                token = "token-prueba",
                usuario = UsuarioDto(
                    id = 1,
                    nombre = "Usuario Prueba",
                    correo = "usuario@kaiju.local",
                    rol = rol
                )
            )
        }

        val inventario = InventarioViewModel(
            fuenteProductos = MutableStateFlow(emptyList())
        )

        composeRule.setContent {
            MaterialTheme {
                PantallaMovimiento(
                    inventarioViewModel = inventario,
                    sesionViewModel = sesion
                )
            }
        }

        composeRule.runOnIdle {
            sesion.iniciarSesionRemota(
                correo = "usuario@kaiju.local",
                password = "Password123",
                onExito = {}
            )
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            sesion.usuarioActivo.value != null
        }

        composeRule.waitForIdle()
    }

    @Test
    fun administradorSoloVeEntradasYAjustes() {
        prepararPantalla("Administrador")

        composeRule.onNodeWithText(
            "Entrada de mercadería"
        ).assertExists()

        composeRule.onNodeWithText(
            "Ajuste de inventario"
        ).assertExists()

        composeRule.onNodeWithText(
            "Salida por venta"
        ).assertDoesNotExist()

        composeRule.onNodeWithText(
            "Salida por consumo"
        ).assertDoesNotExist()
    }

    @Test
    fun vendedorSoloVeSalidaPorVenta() {
        prepararPantalla("Vendedor")

        composeRule.onNodeWithText(
            "Salida por venta"
        ).assertExists()

        composeRule.onNodeWithText(
            "Entrada de mercadería"
        ).assertDoesNotExist()

        composeRule.onNodeWithText(
            "Salida por consumo"
        ).assertDoesNotExist()

        composeRule.onNodeWithText(
            "Ajuste de inventario"
        ).assertDoesNotExist()
    }

    @Test
    fun encargadoPuedeVerTodosLosMovimientos() {
        prepararPantalla("Encargado de inventario")

        composeRule.onNodeWithText(
            "Entrada de mercadería"
        ).assertExists()

        composeRule.onNodeWithText(
            "Salida por venta"
        ).assertExists()

        composeRule.onNodeWithText(
            "Salida por consumo"
        ).assertExists()

        composeRule.onNodeWithText(
            "Ajuste de inventario"
        ).assertExists()
    }
}
