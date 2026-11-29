package com.example.kaiju.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.kaiju.model.FormularioUsuarioErrores
import com.example.kaiju.model.FormularioUsuarioEstado
import com.example.kaiju.model.UsuarioDto
import com.example.kaiju.viewmodel.UsuariosAdminViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaGestionUsuarios(
    usuariosViewModel: UsuariosAdminViewModel,
    token: String?,
    idAdministrador: Int?
) {
    val usuarios by usuariosViewModel.usuarios.collectAsState()
    val cargando by usuariosViewModel.cargandoLista.collectAsState()
    val errorLista by usuariosViewModel.errorLista.collectAsState()
    val mensaje by usuariosViewModel.mensaje.collectAsState()

    val formulario by usuariosViewModel.formulario.collectAsState()
    val errores by usuariosViewModel.erroresFormulario.collectAsState()
    val guardando by usuariosViewModel.guardando.collectAsState()
    val errorGuardado by usuariosViewModel.errorGuardado.collectAsState()
    val editando by usuariosViewModel.editando.collectAsState()

    var dialogoAbierto by remember { mutableStateOf(false) }
    var usuarioAEliminar by remember { mutableStateOf<UsuarioDto?>(null) }
    var busqueda by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(token) {
        if (!token.isNullOrBlank()) {
            usuariosViewModel.cargar(token)
        }
    }

    LaunchedEffect(mensaje) {
        mensaje?.let {
            snackbarHostState.showSnackbar(it)
            usuariosViewModel.descartarMensaje()
        }
    }

    val usuariosFiltrados = remember(usuarios, busqueda) {
        if (busqueda.isBlank()) usuarios
        else usuarios.filter {
            it.nombre.contains(busqueda, ignoreCase = true) ||
                it.correo.contains(busqueda, ignoreCase = true)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    usuariosViewModel.nuevoUsuario()
                    dialogoAbierto = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Nuevo usuario") }
            )
        }
    ) { relleno ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(relleno)
        ) {
            TopAppBar(
                title = {
                    Column {
                        Text("Usuarios", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "${usuarios.size} cuentas registradas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                windowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp)
            )

            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                placeholder = { Text("Buscar por nombre o correo") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = null)
                },
                singleLine = true
            )

            when {
                cargando && usuarios.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                errorLista != null && usuarios.isEmpty() -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = errorLista ?: "",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Button(onClick = usuariosViewModel::refrescar) {
                            Icon(Icons.Default.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Reintentar")
                        }
                    }
                }

                usuariosFiltrados.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (busqueda.isBlank())
                                "Aún no hay usuarios registrados"
                            else "Sin resultados para \"$busqueda\"",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 4.dp,
                            bottom = 88.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(usuariosFiltrados, key = { it.id }) { usuario ->
                            TarjetaUsuario(
                                usuario = usuario,
                                esPropia = usuario.id == idAdministrador,
                                onEditar = {
                                    usuariosViewModel.editarUsuario(usuario)
                                    dialogoAbierto = true
                                },
                                onCambiarEstado = { activar ->
                                    if (activar) {
                                        usuariosViewModel.cambiarEstadoUsuario(
                                            usuario,
                                            activar = true
                                        )
                                    } else {
                                        usuarioAEliminar = usuario
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (dialogoAbierto) {
        DialogoFormularioUsuario(
            esEdicion = editando,
            formulario = formulario,
            errores = errores,
            guardando = guardando,
            errorGuardado = errorGuardado,
            roles = usuariosViewModel.rolesDisponibles,
            onNombre = usuariosViewModel::cambiarNombre,
            onCorreo = usuariosViewModel::cambiarCorreo,
            onPassword = usuariosViewModel::cambiarPassword,
            onRol = usuariosViewModel::cambiarRol,
            onGuardar = {
                usuariosViewModel.guardarUsuario { exito ->
                    if (exito) dialogoAbierto = false
                }
            },
            onCancelar = { dialogoAbierto = false }
        )
    }

    usuarioAEliminar?.let { usuario ->
        AlertDialog(
            onDismissRequest = { usuarioAEliminar = null },
            title = { Text("Desactivar usuario") },
            text = {
                Text(
                    "¿Desactivar la cuenta de ${usuario.nombre}? " +
                        "Podrás volver a activarla desde esta lista."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        usuariosViewModel.cambiarEstadoUsuario(
                            usuario,
                            activar = false
                        )
                        usuarioAEliminar = null
                    }
                ) {
                    Text("Desactivar")
                }
            },
            dismissButton = {
                TextButton(onClick = { usuarioAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TarjetaUsuario(
    usuario: UsuarioDto,
    esPropia: Boolean,
    onEditar: () -> Unit,
    onCambiarEstado: (Boolean) -> Unit
) {
    val activo = usuario.activo ?: true

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = usuario.nombre,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = usuario.correo,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = usuario.rol,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (!activo) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Desactivado",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            if (!esPropia) {
                IconButton(onClick = onEditar) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar usuario"
                    )
                }

                IconButton(
                    onClick = { onCambiarEstado(!activo) }
                ) {
                    Icon(
                        imageVector = if (activo) Icons.Default.Delete
                        else Icons.Default.Check,
                        contentDescription = if (activo) "Desactivar usuario"
                        else "Activar usuario",
                        tint = if (activo) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DialogoFormularioUsuario(
    esEdicion: Boolean,
    formulario: FormularioUsuarioEstado,
    errores: FormularioUsuarioErrores,
    guardando: Boolean,
    errorGuardado: String?,
    roles: List<String>,
    onNombre: (String) -> Unit,
    onCorreo: (String) -> Unit,
    onPassword: (String) -> Unit,
    onRol: (String) -> Unit,
    onGuardar: () -> Unit,
    onCancelar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!guardando) onCancelar() },
        title = {
            Text(if (esEdicion) "Editar usuario" else "Nuevo usuario")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = formulario.nombre,
                    onValueChange = onNombre,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Nombre *") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    isError = errores.nombre != null,
                    supportingText = { errores.nombre?.let { Text(it) } },
                    singleLine = true
                )

                OutlinedTextField(
                    value = formulario.correo,
                    onValueChange = onCorreo,
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Correo electrónico *") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    isError = errores.correo != null,
                    supportingText = { errores.correo?.let { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true
                )

                if (!esEdicion) {
                    OutlinedTextField(
                        value = formulario.password,
                        onValueChange = onPassword,
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Contraseña *") },
                        leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                        isError = errores.password != null,
                        supportingText = { errores.password?.let { Text(it) } },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true
                    )
                }

                SelectorDeRol(
                    valor = formulario.rol,
                    error = errores.rol,
                    opciones = roles,
                    onElegir = onRol
                )

                errorGuardado?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = onGuardar, enabled = !guardando) {
                if (guardando) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Icon(Icons.Default.Check, contentDescription = null)
                }
                Text(if (guardando) " Guardando..." else " Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar, enabled = !guardando) {
                Text("Cancelar")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorDeRol(
    valor: String,
    error: String?,
    opciones: List<String>,
    onElegir: (String) -> Unit
) {
    var expandido by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expandido,
        onExpandedChange = { expandido = it }
    ) {
        OutlinedTextField(
            value = valor,
            onValueChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            label = { Text("Rol *") },
            leadingIcon = { Icon(Icons.Default.List, contentDescription = null) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandido)
            },
            isError = error != null,
            supportingText = { error?.let { Text(it) } },
            readOnly = true,
            singleLine = true
        )
        ExposedDropdownMenu(
            expanded = expandido,
            onDismissRequest = { expandido = false }
        ) {
            opciones.forEach { opcion ->
                DropdownMenuItem(
                    text = { Text(opcion) },
                    onClick = {
                        onElegir(opcion)
                        expandido = false
                    }
                )
            }
        }
    }
}
