package com.example.kaiju.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kaiju.model.ActualizarUsuarioRequest
import com.example.kaiju.model.CrearUsuarioRequest
import com.example.kaiju.model.FormularioUsuarioEstado
import com.example.kaiju.model.FormularioUsuarioErrores
import com.example.kaiju.model.UsuarioDto
import com.example.kaiju.repository.UsuariosAdminDataSource
import com.example.kaiju.repository.UsuariosAdminRemoto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsuariosAdminViewModel(
    private val repositorio: UsuariosAdminDataSource = UsuariosAdminRemoto
) : ViewModel() {

    val rolesDisponibles = listOf(
        "Administrador",
        "Encargado de inventario",
        "Vendedor"
    )

    private val _usuarios = MutableStateFlow<List<UsuarioDto>>(emptyList())
    val usuarios: StateFlow<List<UsuarioDto>> = _usuarios.asStateFlow()

    private val _cargandoLista = MutableStateFlow(false)
    val cargandoLista: StateFlow<Boolean> = _cargandoLista.asStateFlow()

    private val _errorLista = MutableStateFlow<String?>(null)
    val errorLista: StateFlow<String?> = _errorLista.asStateFlow()

    private val _formulario = MutableStateFlow(FormularioUsuarioEstado())
    val formulario: StateFlow<FormularioUsuarioEstado> = _formulario.asStateFlow()

    private val _erroresFormulario = MutableStateFlow(FormularioUsuarioErrores())
    val erroresFormulario: StateFlow<FormularioUsuarioErrores> =
        _erroresFormulario.asStateFlow()

    private val _guardando = MutableStateFlow(false)
    val guardando: StateFlow<Boolean> = _guardando.asStateFlow()

    private val _errorGuardado = MutableStateFlow<String?>(null)
    val errorGuardado: StateFlow<String?> = _errorGuardado.asStateFlow()

    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje: StateFlow<String?> = _mensaje.asStateFlow()

    private val _editando = MutableStateFlow(false)
    val editando: StateFlow<Boolean> = _editando.asStateFlow()

    private var idEditando: Int? = null
    private var token: String? = null

    fun cargar(token: String) {
        this.token = token

        if (_cargandoLista.value) return

        viewModelScope.launch {
            _cargandoLista.value = true
            _errorLista.value = null

            try {
                _usuarios.value = repositorio.listarUsuarios(token)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorLista.value = e.message ?: "No se pudieron obtener los usuarios"
            } finally {
                _cargandoLista.value = false
            }
        }
    }

    fun refrescar() {
        val actual = token ?: return
        cargar(actual)
    }

    fun nuevoUsuario() {
        idEditando = null
        _editando.value = false
        _formulario.value = FormularioUsuarioEstado()
        _erroresFormulario.value = FormularioUsuarioErrores()
        _errorGuardado.value = null
    }

    fun editarUsuario(usuario: UsuarioDto) {
        idEditando = usuario.id
        _editando.value = true
        _formulario.value = FormularioUsuarioEstado(
            nombre = usuario.nombre,
            correo = usuario.correo,
            password = "",
            rol = usuario.rol
        )
        _erroresFormulario.value = FormularioUsuarioErrores()
        _errorGuardado.value = null
    }

    fun cambiarNombre(valor: String) {
        _formulario.value = _formulario.value.copy(nombre = valor)
        limpiarErrorDe("nombre")
    }

    fun cambiarCorreo(valor: String) {
        _formulario.value = _formulario.value.copy(correo = valor)
        limpiarErrorDe("correo")
    }

    fun cambiarPassword(valor: String) {
        _formulario.value = _formulario.value.copy(password = valor)
        limpiarErrorDe("password")
    }

    fun cambiarRol(valor: String) {
        _formulario.value = _formulario.value.copy(rol = valor)
        limpiarErrorDe("rol")
    }

    fun descartarMensaje() {
        _mensaje.value = null
    }

    fun guardarUsuario(onResultado: (Boolean) -> Unit) {
        val tokenActual = token
        if (tokenActual == null) {
            _errorGuardado.value = "La sesión expiró, vuelve a iniciar sesión"
            onResultado(false)
            return
        }

        if (_guardando.value) return

        val errores = validarFormulario(_formulario.value, idEditando != null)
        _erroresFormulario.value = errores

        if (errores != FormularioUsuarioErrores()) {
            onResultado(false)
            return
        }

        viewModelScope.launch {
            _guardando.value = true
            _errorGuardado.value = null

            try {
                val estado = _formulario.value
                val rolId = idDeRol(estado.rol)

                if (idEditando == null) {
                    repositorio.crearUsuario(
                        token = tokenActual,
                        datos = CrearUsuarioRequest(
                            nombre = estado.nombre.trim(),
                            correo = estado.correo.trim(),
                            password = estado.password,
                            rolId = rolId
                        )
                    )
                    _mensaje.value = "Usuario creado correctamente"
                } else {
                    repositorio.actualizarUsuario(
                        token = tokenActual,
                        id = idEditando ?: 0,
                        datos = ActualizarUsuarioRequest(
                            nombre = estado.nombre.trim(),
                            correo = estado.correo.trim(),
                            rolId = rolId
                        )
                    )
                    _mensaje.value = "Usuario actualizado correctamente"
                }

                _usuarios.value =
                    repositorio.listarUsuarios(tokenActual)

                onResultado(true)

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorGuardado.value =
                    e.message ?: "No se pudo guardar el usuario"
                onResultado(false)
            } finally {
                _guardando.value = false
            }
        }
    }

    fun cambiarEstadoUsuario(usuario: UsuarioDto, activar: Boolean) {
        val tokenActual = token ?: return

        viewModelScope.launch {
            try {
                if (activar) {
                    repositorio.activarUsuario(tokenActual, usuario.id)
                    _mensaje.value = "Usuario activado correctamente"
                } else {
                    repositorio.eliminarUsuario(tokenActual, usuario.id)
                    _mensaje.value = "Usuario desactivado correctamente"
                }

                _usuarios.value =
                    repositorio.listarUsuarios(tokenActual)

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _errorLista.value =
                    e.message ?: "No se pudo cambiar el estado del usuario"
            }
        }
    }

    internal fun validarFormulario(
        estado: FormularioUsuarioEstado,
        esEdicion: Boolean
    ): FormularioUsuarioErrores {
        val nombre = estado.nombre.trim()
        val correo = estado.correo.trim()
        val password = estado.password

        val errorNombre = when {
            nombre.isEmpty() -> "El nombre es obligatorio"
            nombre.length > 100 -> "El nombre no supera los 100 caracteres"
            else -> null
        }

        val errorCorreo = when {
            correo.isEmpty() -> "El correo es obligatorio"
            correo.length > 150 -> "El correo no supera los 150 caracteres"
            !CORREO_VALIDO.matches(correo) -> "El correo no es válido"
            else -> null
        }

        val errorPassword = when {
            esEdicion -> null
            password.isEmpty() -> "La contraseña es obligatoria"
            password.length < 8 -> "Usa al menos 8 caracteres"
            password.toByteArray(Charsets.UTF_8).size > 72 ->
                "La contraseña no supera los 72 bytes"
            else -> null
        }

        val errorRol = when {
            estado.rol.isEmpty() -> "Debes elegir un rol"
            estado.rol !in rolesDisponibles -> "El rol no es válido"
            else -> null
        }

        return FormularioUsuarioErrores(
            nombre = errorNombre,
            correo = errorCorreo,
            password = errorPassword,
            rol = errorRol
        )
    }

    private fun limpiarErrorDe(campo: String) {
        val errores = _erroresFormulario.value
        _erroresFormulario.value = when (campo) {
            "nombre" -> errores.copy(nombre = null)
            "correo" -> errores.copy(correo = null)
            "password" -> errores.copy(password = null)
            "rol" -> errores.copy(rol = null)
            else -> errores
        }
        _errorGuardado.value = null
    }

    private fun idDeRol(nombre: String): Int = when (nombre) {
        "Administrador" -> 1
        "Encargado de inventario" -> 2
        "Vendedor" -> 3
        else -> 0
    }

    private companion object {
        val CORREO_VALIDO = Regex("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")
    }
}
