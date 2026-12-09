
package com.example.kaiju.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.kaiju.ui.screen.PantallaAlertas
import com.example.kaiju.ui.screen.PantallaApiExterna
import com.example.kaiju.ui.screen.PantallaCatalogo
import com.example.kaiju.ui.screen.PantallaDetalleProducto
import com.example.kaiju.ui.screen.PantallaFormularioProducto
import com.example.kaiju.ui.screen.PantallaGestionUsuarios
import com.example.kaiju.ui.screen.PantallaLogin
import com.example.kaiju.ui.screen.PantallaMovimiento
import com.example.kaiju.viewmodel.ApiExternaViewModel
import com.example.kaiju.viewmodel.InventarioViewModel
import com.example.kaiju.viewmodel.SesionViewModel
import com.example.kaiju.viewmodel.UsuariosAdminViewModel

@Composable
fun AppNavHost() {

    val navController = rememberNavController()

    val sesionViewModel: SesionViewModel = viewModel()
    val inventarioViewModel: InventarioViewModel = viewModel()
    val usuariosViewModel: UsuariosAdminViewModel = viewModel()

    val usuarioActivo by sesionViewModel.usuarioActivo.collectAsState()
    val token by sesionViewModel.token.collectAsState()
    val alertas by inventarioViewModel.alertas.collectAsState()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route

    var toquesCatalogo by rememberSaveable {
        mutableIntStateOf(0)
    }

    val esAdministrador = sesionViewModel.esAdministrador()

    val destinosMenu = buildList {
        add(Rutas.Catalogo.ruta)
        add(Rutas.Movimiento.ruta)

        if (sesionViewModel.puedeVerAlertas()) {
            add(Rutas.Alertas.ruta)
        }

        if (esAdministrador) {
            add(Rutas.Usuarios.ruta)
        }
    }

    fun irA(destino: String) {
        navController.navigate(destino) {
            popUpTo(Rutas.Catalogo.ruta) {
                inclusive = false
            }
            launchSingleTop = true
        }
    }

    Scaffold(
        bottomBar = {
            if (
                usuarioActivo != null &&
                rutaActual != null &&
                rutaActual in destinosMenu
            ) {
                NavigationBar {

                    NavigationBarItem(
                        selected = rutaActual == Rutas.Catalogo.ruta,
                        onClick = {
                            toquesCatalogo++

                            if (toquesCatalogo >= 10) {
                                toquesCatalogo = 0

                                navController.navigate(
                                    Rutas.ApiExterna.ruta
                                ) {
                                    launchSingleTop = true
                                }
                            } else if (
                                rutaActual != Rutas.Catalogo.ruta
                            ) {
                                irA(Rutas.Catalogo.ruta)
                            }
                        },
                        icon = {
                            Icon(
                                Icons.Default.List,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text("Catálogo")
                        }
                    )

                    NavigationBarItem(
                        selected = rutaActual == Rutas.Movimiento.ruta,
                        onClick = {
                            irA(Rutas.Movimiento.ruta)
                        },
                        icon = {
                            Icon(
                                Icons.Default.ShoppingCart,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text("Movimiento")
                        }
                    )

                    if (sesionViewModel.puedeVerAlertas()) {
                        NavigationBarItem(
                            selected = rutaActual == Rutas.Alertas.ruta,
                            onClick = {
                                irA(Rutas.Alertas.ruta)
                            },
                            icon = {
                                if (alertas.isEmpty()) {
                                    Icon(
                                        Icons.Default.Notifications,
                                        contentDescription = null
                                    )
                                } else {
                                    BadgedBox(
                                        badge = {
                                            Badge {
                                                Text(
                                                    if (alertas.size > 99) {
                                                        "99+"
                                                    } else {
                                                        alertas.size.toString()
                                                    }
                                                )
                                            }
                                        }
                                    ) {
                                        Icon(
                                            Icons.Default.Notifications,
                                            contentDescription = null
                                        )
                                    }
                                }
                            },
                            label = {
                                Text("Alertas")
                            }
                        )
                    }

                    if (esAdministrador) {
                        NavigationBarItem(
                            selected = rutaActual == Rutas.Usuarios.ruta,
                            onClick = {
                                irA(Rutas.Usuarios.ruta)
                            },
                            icon = {
                                Icon(
                                    Icons.Default.Person,
                                    contentDescription = null
                                )
                            },
                            label = {
                                Text("Usuarios")
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Rutas.Login.ruta,
            modifier = Modifier.padding(innerPadding)
        ) {

            composable(Rutas.Login.ruta) {
                PantallaLogin(
                    sesionViewModel = sesionViewModel,
                    onIngresar = {
                        toquesCatalogo = 0

                        navController.navigate(
                            Rutas.Catalogo.ruta
                        ) {
                            popUpTo(Rutas.Login.ruta) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(Rutas.Catalogo.ruta) {
                PantallaCatalogo(
                    inventarioViewModel = inventarioViewModel,
                    sesionViewModel = sesionViewModel,
                    onProducto = { codigo ->
                        navController.navigate(
                            Rutas.Detalle.de(codigo)
                        )
                    },
                    onNuevoProducto = {
                        navController.navigate(
                            Rutas.Formulario.nuevo()
                        )
                    },
                    onCerrarSesion = {
                        toquesCatalogo = 0
                        sesionViewModel.cerrarSesion()

                        navController.navigate(
                            Rutas.Login.ruta
                        ) {
                            popUpTo(Rutas.Catalogo.ruta) {
                                inclusive = true
                            }
                        }
                    }
                )
            }

            composable(
                route = Rutas.Detalle.ruta,
                arguments = listOf(
                    navArgument("codigo") {
                        type = NavType.StringType
                    }
                )
            ) { entrada ->

                val codigo = entrada.arguments
                    ?.getString("codigo")
                    .orEmpty()

                PantallaDetalleProducto(
                    inventarioViewModel = inventarioViewModel,
                    sesionViewModel = sesionViewModel,
                    codigo = codigo,
                    onVolver = {
                        navController.popBackStack()
                    },
                    onRegistrarMovimiento = {
                        navController.navigate(
                            Rutas.MovimientoProducto.de(codigo)
                        )
                    },
                    onEditarProducto = { codigoProducto ->
                        navController.navigate(
                            Rutas.Formulario.editar(codigoProducto)
                        )
                    }
                )
            }

            composable(
                route = Rutas.Formulario.ruta,
                arguments = listOf(
                    navArgument("codigo") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { entrada ->

                val codigo = entrada.arguments
                    ?.getString("codigo")

                PantallaFormularioProducto(
                    inventarioViewModel = inventarioViewModel,
                    codigoAEditar = codigo,
                    onGuardado = {
                        navController.popBackStack()
                    },
                    onCancelar = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Rutas.Movimiento.ruta) {
                PantallaMovimiento(
                    inventarioViewModel = inventarioViewModel,
                    sesionViewModel = sesionViewModel
                )
            }

            composable(
                route = Rutas.MovimientoProducto.ruta,
                arguments = listOf(
                    navArgument("codigo") {
                        type = NavType.StringType
                    }
                )
            ) { entrada ->

                val codigo = entrada.arguments
                    ?.getString("codigo")
                    .orEmpty()

                PantallaMovimiento(
                    inventarioViewModel = inventarioViewModel,
                    sesionViewModel = sesionViewModel,
                    codigoProductoInicial = codigo,
                    onVolver = {
                        navController.popBackStack()
                    }
                )
            }

            composable(Rutas.Alertas.ruta) {
                PantallaAlertas(
                    inventarioViewModel = inventarioViewModel,
                    onProducto = { codigo ->
                        navController.navigate(
                            Rutas.Detalle.de(codigo)
                        )
                    }
                )
            }

            composable(Rutas.Usuarios.ruta) {
                PantallaGestionUsuarios(
                    usuariosViewModel = usuariosViewModel,
                    token = token,
                    idAdministrador = usuarioActivo
                        ?.id
                        ?.toIntOrNull()
                )
            }

            composable(Rutas.ApiExterna.ruta) {
                val apiViewModel: ApiExternaViewModel = viewModel()
                val estadoApi by apiViewModel.estado.collectAsState()

                LaunchedEffect(apiViewModel) {
                    val estadoInicial = apiViewModel.estado.value

                    if (
                        estadoInicial.gato == null &&
                        !estadoInicial.cargando &&
                        estadoInicial.error == null
                    ) {
                        apiViewModel.consultarGato()
                    }
                }

                PantallaApiExterna(
                    estado = estadoApi,
                    onConsultarGato = apiViewModel::consultarGato,
                    onVolver = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
