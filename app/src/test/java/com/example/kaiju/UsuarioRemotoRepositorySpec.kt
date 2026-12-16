
package com.example.kaiju

import com.example.kaiju.model.ActualizarUsuarioRequest
import com.example.kaiju.model.CrearUsuarioRequest
import com.example.kaiju.model.LoginResponse
import com.example.kaiju.model.UsuarioDto
import com.example.kaiju.model.UsuarioOperacionResponse
import com.example.kaiju.repository.UsuarioApiService
import com.example.kaiju.repository.UsuarioRemotoRepository
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.assertions.throwables.shouldThrow
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.Response

class UsuarioRemotoRepositorySpec : FunSpec({

    fun usuario() = UsuarioDto(
        id = 1,
        nombre = "Administrador Prueba",
        correo = "admin@kaiju.local",
        rol = "Administrador",
        activo = true
    )


    fun <T> errorHttp(
        codigo: Int,
        mensaje: String
    ): Response<T> =
        Response.error(
            codigo,
            """{"error":"$mensaje"}"""
                .toResponseBody("application/json".toMediaType())
        )


    test("login exitoso devuelve token y usuario") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.iniciarSesion(any())
            } returns Response.success(
                LoginResponse("Bienvenido", "jwt-prueba", usuario())
            )

            val resultado = UsuarioRemotoRepository.iniciarSesion(
                correo = " admin@kaiju.local ",
                password = "12345678",
                servicio = servicio
            )

            resultado.token shouldBe "jwt-prueba"
            resultado.usuario.rol shouldBe "Administrador"

            coVerify(exactly = 1) {
                servicio.iniciarSesion(
                    match {
                        it.correo == "admin@kaiju.local" &&
                                it.password == "12345678"
                    }
                )
            }
        }
    }

    test("login con HTTP 401 rechaza credenciales") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.iniciarSesion(any())
            } returns errorHttp<LoginResponse>(401, "No autorizado")

            val error = shouldThrow<IllegalArgumentException> {
                UsuarioRemotoRepository.iniciarSesion(
                    "admin@kaiju.local",
                    "incorrecta",
                    servicio
                )
            }

            error.message shouldBe "Credenciales incorrectas"
        }
    }

    test("login con HTTP 400 exige credenciales") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.iniciarSesion(any())
            } returns errorHttp<LoginResponse>(400, "Datos incompletos")

            val error = shouldThrow<IllegalArgumentException> {
                UsuarioRemotoRepository.iniciarSesion(
                    "admin@kaiju.local",
                    "",
                    servicio
                )
            }

            error.message shouldBe "Debes ingresar correo y contraseña"
        }
    }

    test("listar usuarios incluye token Bearer") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.listarUsuarios("Bearer jwt-prueba")
            } returns Response.success(listOf(usuario()))

            val usuarios = UsuarioRemotoRepository.listarUsuarios(
                "jwt-prueba",
                servicio
            )

            usuarios.size shouldBe 1

            coVerify(exactly = 1) {
                servicio.listarUsuarios("Bearer jwt-prueba")
            }
        }
    }

    test("error HTTP al listar muestra mensaje del backend") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.listarUsuarios(any())
            } returns errorHttp<List<UsuarioDto>>(403, "Acceso denegado")

            val error = shouldThrow<IllegalStateException> {
                UsuarioRemotoRepository.listarUsuarios(
                    "jwt-prueba",
                    servicio
                )
            }

            error.message shouldBe "Acceso denegado"
        }
    }

    test("crear usuario envia rol y token correctos") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            val datos = CrearUsuarioRequest(
                nombre = "Nuevo Usuario",
                correo = "nuevo@kaiju.local",
                password = "Password123",
                rolId = 3
            )

            coEvery {
                servicio.crearUsuario(any(), any())
            } returns Response.success(
                UsuarioOperacionResponse("Creado", usuario())
            )

            val respuesta = UsuarioRemotoRepository.crearUsuario(
                "jwt-prueba",
                datos,
                servicio
            )

            respuesta.mensaje shouldBe "Creado"

            coVerify(exactly = 1) {
                servicio.crearUsuario("Bearer jwt-prueba", datos)
            }
        }
    }

    test("actualizar usuario envia identificador") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            val datos = ActualizarUsuarioRequest(
                nombre = "Usuario Actualizado",
                rolId = 2
            )

            coEvery {
                servicio.actualizarUsuario(any(), any(), any())
            } returns Response.success(
                UsuarioOperacionResponse("Actualizado", usuario())
            )

            UsuarioRemotoRepository.actualizarUsuario(
                "jwt-prueba",
                15,
                datos,
                servicio
            )

            coVerify(exactly = 1) {
                servicio.actualizarUsuario(
                    "Bearer jwt-prueba",
                    15,
                    datos
                )
            }
        }
    }

    test("desactivar usuario consume DELETE") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.eliminarUsuario(any(), any())
            } returns Response.success(
                UsuarioOperacionResponse("Desactivado", usuario())
            )

            UsuarioRemotoRepository.eliminarUsuario(
                "jwt-prueba",
                15,
                servicio
            )

            coVerify(exactly = 1) {
                servicio.eliminarUsuario("Bearer jwt-prueba", 15)
            }
        }
    }

    test("activar usuario consume PATCH") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.activarUsuario(any(), any())
            } returns Response.success(
                UsuarioOperacionResponse("Activado", usuario())
            )

            UsuarioRemotoRepository.activarUsuario(
                "jwt-prueba",
                15,
                servicio
            )

            coVerify(exactly = 1) {
                servicio.activarUsuario("Bearer jwt-prueba", 15)
            }
        }
    }


    test("login con HTTP 500 muestra error general") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.iniciarSesion(any())
            } returns errorHttp<LoginResponse>(
                500,
                "Error interno"
            )

            val error = shouldThrow<IllegalArgumentException> {
                UsuarioRemotoRepository.iniciarSesion(
                    "admin@kaiju.local",
                    "Password123",
                    servicio
                )
            }

            error.message shouldBe "No se pudo iniciar sesión"
        }
    }

    test("login con respuesta vacia es rechazado") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.iniciarSesion(any())
            } returns Response.success<LoginResponse>(null)

            val error = shouldThrow<IllegalStateException> {
                UsuarioRemotoRepository.iniciarSesion(
                    "admin@kaiju.local",
                    "Password123",
                    servicio
                )
            }

            error.message shouldBe
                    "El servidor devolvió una respuesta vacía"
        }
    }

    test("listar usuarios con respuesta vacia devuelve lista vacia") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.listarUsuarios(any())
            } returns Response.success<List<UsuarioDto>>(null)

            val resultado = UsuarioRemotoRepository.listarUsuarios(
                "jwt-prueba",
                servicio
            )

            resultado.isEmpty() shouldBe true
        }
    }

    test("crear usuario con error HTTP muestra mensaje del servidor") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.crearUsuario(any(), any())
            } returns errorHttp<UsuarioOperacionResponse>(
                409,
                "El correo ya existe"
            )

            val datos = CrearUsuarioRequest(
                nombre = "Usuario Prueba",
                correo = "repetido@kaiju.local",
                password = "Password123",
                rolId = 3
            )

            val error = shouldThrow<IllegalStateException> {
                UsuarioRemotoRepository.crearUsuario(
                    "jwt-prueba",
                    datos,
                    servicio
                )
            }

            error.message shouldBe "El correo ya existe"
        }
    }

    test("activar usuario con error HTTP sin mensaje usa error predeterminado") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.activarUsuario(any(), any())
            } returns errorHttp<UsuarioOperacionResponse>(
                500,
                ""
            )

            val error = shouldThrow<IllegalStateException> {
                UsuarioRemotoRepository.activarUsuario(
                    "jwt-prueba",
                    15,
                    servicio
                )
            }

            error.message shouldBe
                    "No se pudo activar el usuario (HTTP 500)"
        }
    }



    test("login rechaza usuario inhabilitado") {
        runTest {
            val servicio = mockk<UsuarioApiService>()

            coEvery {
                servicio.iniciarSesion(any())
            } returns errorHttp<LoginResponse>(
                403,
                "Usuario inhabilitado"
            )

            val error = shouldThrow<IllegalArgumentException> {
                UsuarioRemotoRepository.iniciarSesion(
                    correo = "usuario@kaiju.local",
                    password = "Password123",
                    servicio = servicio
                )
            }

            error.message shouldBe
                    "Usuario inhabilitado. Contacta al administrador para solicitar la reactivación de tu cuenta."
        }
    }



})
