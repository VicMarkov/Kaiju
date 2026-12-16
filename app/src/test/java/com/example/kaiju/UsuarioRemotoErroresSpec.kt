
package com.example.kaiju

import com.example.kaiju.model.ActualizarUsuarioRequest
import com.example.kaiju.model.CrearUsuarioRequest
import com.example.kaiju.model.UsuarioOperacionResponse
import com.example.kaiju.repository.UsuarioApiService
import com.example.kaiju.repository.UsuarioRemotoRepository
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class UsuarioRemotoErroresSpec : FunSpec({

    fun <T> errorHttp(
        codigo: Int,
        mensaje: String
    ): Response<T> = Response.error(
        codigo,
        """{"error":"$mensaje"}"""
            .toResponseBody("application/json".toMediaType())
    )

    val datosCrear = CrearUsuarioRequest(
        nombre = "Usuario Prueba",
        correo = "usuario@kaiju.local",
        password = "Password123",
        rolId = 3
    )

    val datosActualizar = ActualizarUsuarioRequest(
        nombre = "Usuario Actualizado",
        correo = "usuario@kaiju.local",
        rolId = 2
    )

    test("error HTTP 404 al actualizar usuario") {
        runTest {
            val api = mockk<UsuarioApiService>()

            coEvery {
                api.actualizarUsuario(any(), any(), any())
            } returns errorHttp<UsuarioOperacionResponse>(
                404, "Usuario no encontrado"
            )

            val error = shouldThrow<IllegalStateException> {
                UsuarioRemotoRepository.actualizarUsuario(
                    "token", 99, datosActualizar, api
                )
            }

            error.message shouldBe "Usuario no encontrado"
        }
    }

    test("error HTTP 403 al desactivar usuario") {
        runTest {
            val api = mockk<UsuarioApiService>()

            coEvery {
                api.eliminarUsuario(any(), any())
            } returns errorHttp<UsuarioOperacionResponse>(
                403, "No tienes permisos"
            )

            val error = shouldThrow<IllegalStateException> {
                UsuarioRemotoRepository.eliminarUsuario(
                    "token", 1, api
                )
            }

            error.message shouldBe "No tienes permisos"
        }
    }

    test("error HTTP 500 al activar usuario") {
        runTest {
            val api = mockk<UsuarioApiService>()

            coEvery {
                api.activarUsuario(any(), any())
            } returns errorHttp<UsuarioOperacionResponse>(
                500, "Error interno"
            )

            val error = shouldThrow<IllegalStateException> {
                UsuarioRemotoRepository.activarUsuario(
                    "token", 1, api
                )
            }

            error.message shouldBe "Error interno"
        }
    }

    test("crear usuario rechaza respuesta vacia") {
        runTest {
            val api = mockk<UsuarioApiService>()

            coEvery {
                api.crearUsuario(any(), any())
            } returns Response.success<UsuarioOperacionResponse>(null)

            shouldThrow<IllegalArgumentException> {
                UsuarioRemotoRepository.crearUsuario(
                    "token", datosCrear, api
                )
            }
        }
    }

    test("actualizar usuario rechaza respuesta vacia") {
        runTest {
            val api = mockk<UsuarioApiService>()

            coEvery {
                api.actualizarUsuario(any(), any(), any())
            } returns Response.success<UsuarioOperacionResponse>(null)

            shouldThrow<IllegalArgumentException> {
                UsuarioRemotoRepository.actualizarUsuario(
                    "token", 1, datosActualizar, api
                )
            }
        }
    }

    test("desactivar usuario rechaza respuesta vacia") {
        runTest {
            val api = mockk<UsuarioApiService>()

            coEvery {
                api.eliminarUsuario(any(), any())
            } returns Response.success<UsuarioOperacionResponse>(null)

            shouldThrow<IllegalArgumentException> {
                UsuarioRemotoRepository.eliminarUsuario(
                    "token", 1, api
                )
            }
        }
    }

    test("activar usuario rechaza respuesta vacia") {
        runTest {
            val api = mockk<UsuarioApiService>()

            coEvery {
                api.activarUsuario(any(), any())
            } returns Response.success<UsuarioOperacionResponse>(null)

            shouldThrow<IllegalArgumentException> {
                UsuarioRemotoRepository.activarUsuario(
                    "token", 1, api
                )
            }
        }
    }

    test("error HTTP sin mensaje utiliza texto predeterminado") {
        runTest {
            val api = mockk<UsuarioApiService>()

            coEvery {
                api.actualizarUsuario(any(), any(), any())
            } returns errorHttp<UsuarioOperacionResponse>(
                500, ""
            )

            val error = shouldThrow<IllegalStateException> {
                UsuarioRemotoRepository.actualizarUsuario(
                    "token", 1, datosActualizar, api
                )
            }

            error.message shouldBe
                    "No se pudo actualizar el usuario (HTTP 500)"
        }
    }
})
