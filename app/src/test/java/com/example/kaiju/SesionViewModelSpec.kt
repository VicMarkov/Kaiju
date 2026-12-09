
package com.example.kaiju

import com.example.kaiju.model.LoginResponse
import com.example.kaiju.model.Rol
import com.example.kaiju.model.UsuarioDto
import com.example.kaiju.viewmodel.SesionViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SesionViewModelSpec : FunSpec({

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    fun respuesta(rol: String) = LoginResponse(
        mensaje = "Inicio de sesión correcto",
        token = "token-de-prueba",
        usuario = UsuarioDto(
            id = 1,
            nombre = "Usuario Prueba",
            correo = "prueba@kaiju.local",
            rol = rol
        )
    )

    test("correo vacio es rechazado sin consultar el backend") {
        runTest {
            var llamadas = 0

            val vm = SesionViewModel { _, _ ->
                llamadas++
                respuesta("Administrador")
            }

            vm.iniciarSesionRemota("", "12345678") {}

            vm.errorLogin.value shouldBe
                    "Debes ingresar correo y contraseña"

            llamadas shouldBe 0
            vm.usuarioActivo.value shouldBe null
        }
    }

    test("password vacia es rechazada") {
        runTest {
            val vm = SesionViewModel { _, _ ->
                respuesta("Administrador")
            }

            vm.iniciarSesionRemota("admin@kaiju.local", "") {}

            vm.errorLogin.value shouldBe
                    "Debes ingresar correo y contraseña"

            vm.usuarioActivo.value shouldBe null
        }
    }

    test("administrador inicia sesion con permisos completos") {
        runTest {
            var exito = false

            val vm = SesionViewModel { _, _ ->
                respuesta("Administrador")
            }

            vm.iniciarSesionRemota("admin@kaiju.local", "12345678") {
                exito = true
            }

            advanceUntilIdle()

            exito shouldBe true
            vm.usuarioActivo.value?.rol shouldBe Rol.ADMINISTRADOR
            vm.token.value shouldBe "token-de-prueba"
            vm.esAdministrador() shouldBe true
            vm.puedeVerAlertas() shouldBe true
            vm.cargandoLogin.value shouldBe false
        }
    }

    test("vendedor inicia sesion con permisos restringidos") {
        runTest {
            val vm = SesionViewModel { _, _ ->
                respuesta("Vendedor")
            }

            vm.iniciarSesionRemota("vendedor@kaiju.local", "12345678") {}

            advanceUntilIdle()

            vm.usuarioActivo.value?.rol shouldBe Rol.VENDEDOR
            vm.esAdministrador() shouldBe false
            vm.puedeVerAlertas() shouldBe false
        }
    }

    test("encargado de inventario puede ver alertas") {
        runTest {
            val vm = SesionViewModel { _, _ ->
                respuesta("Encargado de inventario")
            }

            vm.iniciarSesionRemota("inventario@kaiju.local", "12345678") {}

            advanceUntilIdle()

            vm.usuarioActivo.value?.rol shouldBe
                    Rol.ENCARGADO_INVENTARIO

            vm.esAdministrador() shouldBe false
            vm.puedeVerAlertas() shouldBe true
        }
    }

    test("rol desconocido es rechazado") {
        runTest {
            var exito = false

            val vm = SesionViewModel { _, _ ->
                respuesta("Supervisor")
            }

            vm.iniciarSesionRemota("prueba@kaiju.local", "12345678") {
                exito = true
            }

            advanceUntilIdle()

            exito shouldBe false
            vm.usuarioActivo.value shouldBe null
            vm.errorLogin.value shouldBe
                    "El usuario tiene un rol no reconocido"
        }
    }

    test("credenciales incorrectas muestran error") {
        runTest {
            val vm = SesionViewModel { _, _ ->
                throw IllegalArgumentException("Credenciales incorrectas")
            }

            vm.iniciarSesionRemota("prueba@kaiju.local", "incorrecta") {}

            advanceUntilIdle()

            vm.errorLogin.value shouldBe "Credenciales incorrectas"
            vm.usuarioActivo.value shouldBe null
            vm.cargandoLogin.value shouldBe false
        }
    }

    test("error de conexion muestra mensaje al usuario") {
        runTest {
            val vm = SesionViewModel { _, _ ->
                throw IOException("Sin conexión")
            }

            vm.iniciarSesionRemota("prueba@kaiju.local", "12345678") {}

            advanceUntilIdle()

            vm.errorLogin.value shouldBe
                    "No se pudo conectar con el servidor"

            vm.usuarioActivo.value shouldBe null
            vm.cargandoLogin.value shouldBe false
        }
    }

    test("cerrar sesion elimina usuario y token") {
        runTest {
            val vm = SesionViewModel { _, _ ->
                respuesta("Administrador")
            }

            vm.iniciarSesionRemota("admin@kaiju.local", "12345678") {}

            advanceUntilIdle()

            vm.usuarioActivo.value?.rol shouldBe Rol.ADMINISTRADOR
            vm.token.value shouldBe "token-de-prueba"

            vm.cerrarSesion()

            vm.usuarioActivo.value shouldBe null
            vm.token.value shouldBe null
            vm.errorLogin.value shouldBe null
            vm.esAdministrador() shouldBe false
            vm.puedeVerAlertas() shouldBe false
        }
    }
})
