package com.example.kaiju

import com.example.kaiju.model.FormularioUsuarioEstado
import com.example.kaiju.viewmodel.UsuariosAdminViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UsuariosAdminViewModelTest {

    private val viewModel = UsuariosAdminViewModel()

    private fun formularioValido() = FormularioUsuarioEstado(
        nombre = "Jose Prueba",
        correo = "jose@kaiju.local",
        password = "Password123",
        rol = "Vendedor"
    )

    @Test
    fun nombreVacioEsRechazado() {
        val formulario = formularioValido().copy(nombre = "")

        val errores = viewModel.validarFormulario(
            formulario,
            esEdicion = false
        )

        assertEquals("El nombre es obligatorio", errores.nombre)
    }

    @Test
    fun correoInvalidoEsRechazado() {
        val formulario = formularioValido().copy(
            correo = "correo-invalido"
        )

        val errores = viewModel.validarFormulario(
            formulario,
            esEdicion = false
        )

        assertEquals("El correo no es válido", errores.correo)
    }

    @Test
    fun passwordCortaEsRechazada() {
        val formulario = formularioValido().copy(
            password = "123"
        )

        val errores = viewModel.validarFormulario(
            formulario,
            esEdicion = false
        )

        assertEquals("Usa al menos 8 caracteres", errores.password)
    }

    @Test
    fun rolVacioEsRechazado() {
        val formulario = formularioValido().copy(rol = "")

        val errores = viewModel.validarFormulario(
            formulario,
            esEdicion = false
        )

        assertEquals("Debes elegir un rol", errores.rol)
    }

    @Test
    fun editarUsuarioNoRequierePassword() {
        val formulario = formularioValido().copy(
            password = ""
        )

        val errores = viewModel.validarFormulario(
            formulario,
            esEdicion = true
        )

        assertNull(errores.nombre)
        assertNull(errores.correo)
        assertNull(errores.password)
        assertNull(errores.rol)
    }
}