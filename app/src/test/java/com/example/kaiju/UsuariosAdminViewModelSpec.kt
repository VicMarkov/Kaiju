
package com.example.kaiju

import com.example.kaiju.model.ActualizarUsuarioRequest
import com.example.kaiju.model.CrearUsuarioRequest
import com.example.kaiju.model.UsuarioDto
import com.example.kaiju.model.UsuarioOperacionResponse
import com.example.kaiju.repository.UsuariosAdminDataSource
import com.example.kaiju.viewmodel.UsuariosAdminViewModel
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

@OptIn(ExperimentalCoroutinesApi::class)
class UsuariosAdminViewModelSpec : FunSpec({

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    val usuario = UsuarioDto(
        id = 1,
        nombre = "Jose Prueba",
        correo = "jose@kaiju.local",
        rol = "Administrador",
        activo = true
    )

    test("cargar obtiene usuarios del backend simulado") {
        runTest {
            val repo = mockk<UsuariosAdminDataSource>()

            coEvery {
                repo.listarUsuarios("token")
            } returns listOf(usuario)

            val vm = UsuariosAdminViewModel(repo)

            vm.cargar("token")
            advanceUntilIdle()

            vm.usuarios.value.size shouldBe 1
            vm.usuarios.value.first().nombre shouldBe "Jose Prueba"
            vm.errorLista.value shouldBe null
            vm.cargandoLista.value shouldBe false

            coVerify(exactly = 1) {
                repo.listarUsuarios("token")
            }
        }
    }

    test("error al cargar muestra mensaje") {
        runTest {
            val repo = mockk<UsuariosAdminDataSource>()

            coEvery {
                repo.listarUsuarios(any())
            } throws IllegalStateException("Servidor no disponible")

            val vm = UsuariosAdminViewModel(repo)

            vm.cargar("token")
            advanceUntilIdle()

            vm.errorLista.value shouldBe "Servidor no disponible"
            vm.cargandoLista.value shouldBe false
        }
    }

    test("crear usuario envia datos correctos") {
        runTest {
            val repo = mockk<UsuariosAdminDataSource>()

            coEvery {
                repo.listarUsuarios(any())
            } returns listOf(usuario)

            coEvery {
                repo.crearUsuario(any(), any())
            } returns UsuarioOperacionResponse(
                mensaje = "Creado",
                usuario = usuario
            )

            val vm = UsuariosAdminViewModel(repo)

            vm.cargar("token")
            advanceUntilIdle()

            vm.nuevoUsuario()
            vm.cambiarNombre("Nuevo Usuario")
            vm.cambiarCorreo("nuevo@kaiju.local")
            vm.cambiarPassword("Password123")
            vm.cambiarRol("Vendedor")

            var resultado = false

            vm.guardarUsuario {
                resultado = it
            }

            advanceUntilIdle()

            resultado shouldBe true
            vm.mensaje.value shouldBe "Usuario creado correctamente"

            coVerify(exactly = 1) {
                repo.crearUsuario(
                    "token",
                    CrearUsuarioRequest(
                        nombre = "Nuevo Usuario",
                        correo = "nuevo@kaiju.local",
                        password = "Password123",
                        rolId = 3
                    )
                )
            }
        }
    }

    test("editar usuario actualiza datos sin password") {
        runTest {
            val repo = mockk<UsuariosAdminDataSource>()

            coEvery {
                repo.listarUsuarios(any())
            } returns listOf(usuario)

            coEvery {
                repo.actualizarUsuario(any(), any(), any())
            } returns UsuarioOperacionResponse(
                mensaje = "Actualizado",
                usuario = usuario
            )

            val vm = UsuariosAdminViewModel(repo)

            vm.cargar("token")
            advanceUntilIdle()

            vm.editarUsuario(usuario)
            vm.cambiarNombre("Nombre Actualizado")

            var resultado = false

            vm.guardarUsuario {
                resultado = it
            }

            advanceUntilIdle()

            resultado shouldBe true
            vm.mensaje.value shouldBe "Usuario actualizado correctamente"

            coVerify(exactly = 1) {
                repo.actualizarUsuario(
                    "token",
                    1,
                    ActualizarUsuarioRequest(
                        nombre = "Nombre Actualizado",
                        correo = "jose@kaiju.local",
                        rolId = 1
                    )
                )
            }
        }
    }

    test("desactivar usuario llama al repositorio") {
        runTest {
            val repo = mockk<UsuariosAdminDataSource>()

            coEvery {
                repo.eliminarUsuario(any(), any())
            } returns UsuarioOperacionResponse(
                mensaje = "Desactivado",
                usuario = usuario
            )

            coEvery {
                repo.listarUsuarios(any())
            } returns listOf(usuario.copy(activo = false))

            val vm = UsuariosAdminViewModel(repo)

            vm.cargar("token")
            advanceUntilIdle()

            vm.cambiarEstadoUsuario(usuario, activar = false)
            advanceUntilIdle()

            vm.mensaje.value shouldBe "Usuario desactivado correctamente"
            vm.usuarios.value.first().activo shouldBe false

            coVerify(exactly = 1) {
                repo.eliminarUsuario("token", 1)
            }
        }
    }

    test("activar usuario llama al repositorio") {
        runTest {
            val repo = mockk<UsuariosAdminDataSource>()

            coEvery {
                repo.activarUsuario(any(), any())
            } returns UsuarioOperacionResponse(
                mensaje = "Activado",
                usuario = usuario
            )

            coEvery {
                repo.listarUsuarios(any())
            } returns listOf(usuario)

            val vm = UsuariosAdminViewModel(repo)

            vm.cargar("token")
            advanceUntilIdle()

            vm.cambiarEstadoUsuario(
                usuario.copy(activo = false),
                activar = true
            )

            advanceUntilIdle()

            vm.mensaje.value shouldBe "Usuario activado correctamente"
            vm.usuarios.value.first().activo shouldBe true

            coVerify(exactly = 1) {
                repo.activarUsuario("token", 1)
            }
        }
    }

    test("error al guardar conserva mensaje de error") {
        runTest {
            val repo = mockk<UsuariosAdminDataSource>()

            coEvery {
                repo.listarUsuarios(any())
            } returns emptyList()

            coEvery {
                repo.crearUsuario(any(), any())
            } throws IllegalStateException("Correo ya registrado")

            val vm = UsuariosAdminViewModel(repo)

            vm.cargar("token")
            advanceUntilIdle()

            vm.nuevoUsuario()
            vm.cambiarNombre("Nuevo Usuario")
            vm.cambiarCorreo("nuevo@kaiju.local")
            vm.cambiarPassword("Password123")
            vm.cambiarRol("Vendedor")

            var resultado = true

            vm.guardarUsuario {
                resultado = it
            }

            advanceUntilIdle()

            resultado shouldBe false
            vm.errorGuardado.value shouldBe "Correo ya registrado"
            vm.guardando.value shouldBe false
        }
    }
})
