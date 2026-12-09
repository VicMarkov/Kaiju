
package com.example.kaiju.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kaiju.model.LoginResponse
import com.example.kaiju.model.Rol
import com.example.kaiju.model.Usuario
import com.example.kaiju.repository.UsuarioRemotoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SesionViewModel(
    private val autenticar: suspend (String, String) -> LoginResponse =
        UsuarioRemotoRepository::iniciarSesion
) : ViewModel() {

    private val _usuarioActivo = MutableStateFlow<Usuario?>(null)
    val usuarioActivo = _usuarioActivo.asStateFlow()

    private val _cargandoLogin = MutableStateFlow(false)
    val cargandoLogin = _cargandoLogin.asStateFlow()

    private val _errorLogin = MutableStateFlow<String?>(null)
    val errorLogin = _errorLogin.asStateFlow()

    private val _token = MutableStateFlow<String?>(null)
    val token = _token.asStateFlow()

    fun cerrarSesion() {
        _usuarioActivo.value = null
        _token.value = null
        _errorLogin.value = null
        _cargandoLogin.value = false
    }

    fun esAdministrador(): Boolean =
        _usuarioActivo.value?.rol == Rol.ADMINISTRADOR

    fun puedeVerAlertas(): Boolean =
        _usuarioActivo.value?.rol == Rol.ADMINISTRADOR ||
                _usuarioActivo.value?.rol == Rol.ENCARGADO_INVENTARIO

    fun iniciarSesionRemota(
        correo: String,
        password: String,
        onExito: () -> Unit
    ) {
        if (_cargandoLogin.value) return

        if (correo.isBlank() || password.isBlank()) {
            _errorLogin.value = "Debes ingresar correo y contraseña"
            return
        }

        viewModelScope.launch {
            _cargandoLogin.value = true
            _errorLogin.value = null

            try {
                val respuesta = autenticar(correo, password)
                val usuario = respuesta.usuario

                val rol = when (usuario.rol.trim().lowercase()) {
                    "administrador" -> Rol.ADMINISTRADOR

                    "encargado de inventario",
                    "encargado inventario" ->
                        Rol.ENCARGADO_INVENTARIO

                    "vendedor" -> Rol.VENDEDOR

                    else -> throw IllegalStateException(
                        "El usuario tiene un rol no reconocido"
                    )
                }

                _usuarioActivo.value = Usuario(
                    id = usuario.id.toString(),
                    nombre = usuario.nombre,
                    rol = rol
                )

                _token.value = respuesta.token
                onExito()

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorLogin.value = when (e) {
                    is IllegalArgumentException -> e.message
                    is IllegalStateException -> e.message
                    else -> "No se pudo conectar con el servidor"
                }
            } finally {
                _cargandoLogin.value = false
            }
        }
    }
}
