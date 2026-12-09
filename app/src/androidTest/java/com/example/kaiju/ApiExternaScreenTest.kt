
package com.example.kaiju

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.kaiju.model.GatoApi
import com.example.kaiju.ui.screen.PantallaApiExterna
import com.example.kaiju.ui.theme.KaijuTheme
import com.example.kaiju.viewmodel.ApiExternaEstado
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ApiExternaScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun errorDeApiMuestraBotonReintentar() {
        var intentos = 0

        composeRule.setContent {
            KaijuTheme {
                PantallaApiExterna(
                    estado = ApiExternaEstado(
                        error = "No se pudo consultar The Cat API"
                    ),
                    onConsultarGato = { intentos++ },
                    onVolver = {}
                )
            }
        }

        composeRule
            .onNodeWithText("No se pudo consultar The Cat API")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Reintentar")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(1, intentos)
        }
    }

    @Test
    fun gatoRecibidoMuestraDatosYPermiteOtraConsulta() {
        val gato = GatoApi(
            id = "gato123",
            imagenUrl = "https://ejemplo.com/gato.jpg",
            nombreRaza = "Siamese",
            origen = "Thailand",
            temperamento = "Active, Social",
            esperanzaVida = "12 - 15"
        )

        var consultas = 0

        composeRule.setContent {
            KaijuTheme {
                PantallaApiExterna(
                    estado = ApiExternaEstado(gato = gato),
                    onConsultarGato = { consultas++ },
                    onVolver = {}
                )
            }
        }

        composeRule
            .onNodeWithText("Siamese")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Origen: Thailand")
            .assertIsDisplayed()

        composeRule
            .onNodeWithText("Otro gato")
            .performClick()

        composeRule.runOnIdle {
            assertEquals(1, consultas)
        }
    }
}
