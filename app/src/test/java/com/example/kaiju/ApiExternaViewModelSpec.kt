
package com.example.kaiju

import kotlinx.coroutines.test.runCurrent
import com.example.kaiju.model.GatoApi
import com.example.kaiju.repository.CatRepository
import com.example.kaiju.viewmodel.ApiExternaViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class ApiExternaViewModelSpec : FunSpec({

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    val gatoPrueba = GatoApi(
        id = "gato123",
        imagenUrl = "https://ejemplo.com/gato.jpg",
        nombreRaza = "Siamese",
        origen = "Thailand",
        temperamento = "Active, Social",
        esperanzaVida = "12 - 15"
    )

    test("consulta exitosa muestra los datos del gato") {
        runTest {
            val repository = mockk<CatRepository>()

            coEvery {
                repository.obtenerGatoAleatorio()
            } returns gatoPrueba

            val viewModel = ApiExternaViewModel(repository)

            viewModel.consultarGato()
            advanceUntilIdle()

            viewModel.estado.value.gato shouldBe gatoPrueba
            viewModel.estado.value.error shouldBe null
            viewModel.estado.value.cargando shouldBe false

            coVerify(exactly = 1) {
                repository.obtenerGatoAleatorio()
            }
        }
    }

    test("la pantalla indica carga mientras consulta") {
        runTest {
            val repository = mockk<CatRepository>()

            coEvery {
                repository.obtenerGatoAleatorio()
            } returns gatoPrueba

            val viewModel = ApiExternaViewModel(repository)

            viewModel.consultarGato()
            runCurrent()

            viewModel.estado.value.gato shouldBe gatoPrueba
            viewModel.estado.value.cargando shouldBe false
        }
    }

    test("error de conexion muestra mensaje") {
        runTest {
            val repository = mockk<CatRepository>()

            coEvery {
                repository.obtenerGatoAleatorio()
            } throws IOException("Sin conexión")

            val viewModel = ApiExternaViewModel(repository)

            viewModel.consultarGato()
            advanceUntilIdle()

            viewModel.estado.value.gato shouldBe null
            viewModel.estado.value.cargando shouldBe false
            viewModel.estado.value.error shouldBe
                    "No se pudo consultar The Cat API"
        }
    }

    test("reintento funciona despues de un error") {
        runTest {
            val repository = mockk<CatRepository>()

            coEvery {
                repository.obtenerGatoAleatorio()
            } throws IOException("Sin conexión") andThen gatoPrueba

            val viewModel = ApiExternaViewModel(repository)

            viewModel.consultarGato()
            advanceUntilIdle()

            viewModel.estado.value.error shouldBe
                    "No se pudo consultar The Cat API"

            viewModel.consultarGato()
            advanceUntilIdle()

            viewModel.estado.value.gato shouldBe gatoPrueba
            viewModel.estado.value.error shouldBe null

            coVerify(exactly = 2) {
                repository.obtenerGatoAleatorio()
            }
        }
    }

    test("otro gato reemplaza los datos anteriores") {
        runTest {
            val repository = mockk<CatRepository>()

            val segundoGato = gatoPrueba.copy(
                id = "gato456",
                nombreRaza = "Bengal"
            )

            coEvery {
                repository.obtenerGatoAleatorio()
            } returns gatoPrueba andThen segundoGato

            val viewModel = ApiExternaViewModel(repository)

            viewModel.consultarGato()
            advanceUntilIdle()

            viewModel.estado.value.gato?.id shouldBe "gato123"

            viewModel.consultarGato()
            advanceUntilIdle()

            viewModel.estado.value.gato?.id shouldBe "gato456"
            viewModel.estado.value.gato?.nombreRaza shouldBe "Bengal"
        }
    }
})
