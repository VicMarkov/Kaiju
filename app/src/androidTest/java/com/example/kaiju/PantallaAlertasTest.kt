
package com.example.kaiju

import androidx.activity.ComponentActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kaiju.model.Producto
import com.example.kaiju.ui.screen.PantallaAlertas
import com.example.kaiju.viewmodel.InventarioViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PantallaAlertasTest {

    @get:Rule
    val composeRule =
        createAndroidComposeRule<ComponentActivity>()

    private fun producto(
        codigo: String,
        nombre: String,
        stock: Int,
        minimo: Int
    ) = Producto(
        codigo = codigo,
        nombre = nombre,
        descripcion = "Producto de prueba",
        categoria = "Ropa",
        tipo = "General",
        precio = 10000,
        stockActual = stock,
        stockMinimo = minimo
    )

    private fun mostrarPantalla(
        productos: List<Producto>
    ): InventarioViewModel {

        val inventario = InventarioViewModel(
            fuenteProductos = MutableStateFlow(productos)
        )

        composeRule.setContent {
            MaterialTheme {
                PantallaAlertas(
                    inventarioViewModel = inventario,
                    onProducto = {}
                )
            }
        }

        composeRule.waitUntil(timeoutMillis = 5_000) {
            inventario.productos.value.size == productos.size
        }

        composeRule.waitForIdle()

        return inventario
    }

    @Test
    fun sinAlertasMuestraMensajeDeEstadoCorrecto() {
        mostrarPantalla(
            listOf(
                producto("P001", "Polera Kaiju", 20, 5)
            )
        )

        composeRule.onNodeWithText(
            "Todo en orden: no hay productos en alerta."
        ).assertExists()

        composeRule.onNodeWithText(
            "Sin productos por debajo del mínimo"
        ).assertExists()
    }

    @Test
    fun sinAlertasNotificarMuestraAviso() {
        mostrarPantalla(emptyList())

        composeRule.onNodeWithContentDescription(
            "Avisar por notificación"
        ).performClick()

        composeRule.onNodeWithText(
            "No hay productos en alerta."
        ).assertExists()
    }

    @Test
    fun productoConStockBajoApareceEnAlertas() {
        val inventario = mostrarPantalla(
            listOf(
                producto("P001", "Polera Kaiju", 2, 5),
                producto("P002", "Pantalón Kaiju", 20, 5)
            )
        )

        composeRule.waitUntil(timeoutMillis = 5_000) {
            inventario.alertas.value.size == 1
        }

        composeRule.onNodeWithText(
            "1 productos requieren reposición"
        ).assertExists()

        composeRule.onNodeWithText(
            "Polera Kaiju"
        ).assertExists()

        composeRule.runOnIdle {
            assertEquals(
                "P001",
                inventario.alertas.value.first().codigo
            )
        }
    }

    @Test
    fun contadorReflejaCantidadDeAlertas() {
        val inventario = mostrarPantalla(
            listOf(
                producto("P001", "Polera Kaiju", 2, 5),
                producto("P002", "Gorro Kaiju", 0, 3),
                producto("P003", "Chaqueta Kaiju", 15, 5)
            )
        )

        composeRule.waitUntil(timeoutMillis = 5_000) {
            inventario.alertas.value.size == 2
        }

        composeRule.onNodeWithText(
            "2 productos requieren reposición"
        ).assertExists()

        composeRule.runOnIdle {
            assertEquals(
                2,
                inventario.alertas.value.size
            )
        }
    }
}
