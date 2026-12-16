package com.example.kaiju.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kaiju.model.FormularioProductoErrores
import com.example.kaiju.model.FormularioProductoEstado
import com.example.kaiju.model.Movimiento
import com.example.kaiju.model.Producto
import com.example.kaiju.model.FormularioMovimientoEstado
import com.example.kaiju.model.FormularioMovimientoErrores
import com.example.kaiju.model.ReglasMovimiento
import com.example.kaiju.model.TipoMovimiento
import com.example.kaiju.model.Usuario
import com.example.kaiju.repository.CATEGORIAS
import com.example.kaiju.repository.InventarioRepository
import com.example.kaiju.repository.TIPOS_DETALLE
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import com.example.kaiju.model.ValidadorProducto
import com.example.kaiju.model.ValidadorMovimiento
import kotlinx.coroutines.flow.Flow


class InventarioViewModel(
    private val fuenteProductos: Flow<List<Producto>> =
        InventarioRepository.observarProductos(),

    private val guardarProductoOperacion:
    suspend (Producto, String?) -> Unit =
        { producto, codigoOriginal ->
            InventarioRepository.guardarProducto(
                producto = producto,
                codigoOriginal = codigoOriginal
            )
        },

    private val registrarMovimientoOperacion:
    suspend (String, TipoMovimiento, Int, String, Usuario) -> Unit =
        { codigo, tipo, cantidad, motivo, usuario ->
            InventarioRepository.registrarMovimiento(
                codigoProducto = codigo,
                tipo = tipo,
                cantidad = cantidad,
                motivo = motivo,
                usuario = usuario
            )
        },

    private val buscarProductoOperacion:
    suspend (String) -> Producto? =
        { codigo -> InventarioRepository.buscarProducto(codigo) },

    private val observarProductoOperacion:
        (String) -> Flow<Producto?> =
        { codigo -> InventarioRepository.observarProducto(codigo) },

    private val observarHistorialOperacion:
        (String) -> Flow<List<Movimiento>> =
        { codigo -> InventarioRepository.observarHistorial(codigo) }

) : ViewModel() {



    val productos: StateFlow<List<Producto>> =
        fuenteProductos
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = emptyList()
            )

    private val _busqueda = MutableStateFlow("")
    val busqueda: StateFlow<String> = _busqueda.asStateFlow()

    private val _categoriaSeleccionada = MutableStateFlow("Todas")
    val categoriaSeleccionada: StateFlow<String> = _categoriaSeleccionada.asStateFlow()

    val categorias: List<String> = listOf("Todas") + CATEGORIAS

    val categoriasProducto: List<String> = CATEGORIAS

    val tiposDetalle: List<String> = TIPOS_DETALLE

    val catalogo: StateFlow<List<Producto>> =
        combine(productos, _busqueda, _categoriaSeleccionada) { lista, busqueda, categoria ->
            lista.filter { producto ->
                val coincideBusqueda = busqueda.isBlank() ||
                    producto.nombre.contains(busqueda, ignoreCase = true) ||
                    producto.codigo.contains(busqueda, ignoreCase = true)
                val coincideCategoria = categoria == "Todas" || producto.categoria == categoria
                coincideBusqueda && coincideCategoria
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val alertas: StateFlow<List<Producto>> = productos
        .map { lista -> lista.filter { it.estaEnAlerta() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun buscar(texto: String) {
        _busqueda.value = texto
    }

    fun filtrarPorCategoria(categoria: String) {
        _categoriaSeleccionada.value = categoria
    }

    fun productoDe(codigo: String): Producto? =
        productos.value.find { it.codigo == codigo }

    private val _productoDetalle = MutableStateFlow<Producto?>(null)
    val productoDetalle: StateFlow<Producto?> = _productoDetalle.asStateFlow()

    private val _historial = MutableStateFlow<List<Movimiento>>(emptyList())
    val historial: StateFlow<List<Movimiento>> = _historial.asStateFlow()

    private var detalleJob: Job? = null


    fun abrirDetalle(codigo: String) {
        detalleJob?.cancel()

        _productoDetalle.value = null
        _historial.value = emptyList()

        detalleJob = viewModelScope.launch {
            launch {
                observarProductoOperacion(codigo)
                    .collect { producto ->
                        _productoDetalle.value = producto
                    }
            }

            launch {
                observarHistorialOperacion(codigo)
                    .collect { movimientos ->
                        _historial.value = movimientos
                    }
            }
        }
    }

    fun asignarFoto(
        codigo: String,
        ruta: String
    ) {
        viewModelScope.launch {
            try {
                InventarioRepository.asignarFoto(codigo, ruta)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e(
                    "KaijuInventario",
                    "Error al guardar la fotografía",
                    e
                )
            }
        }
    }



    private val _formulario = MutableStateFlow(FormularioProductoEstado())
    val formulario: StateFlow<FormularioProductoEstado> = _formulario.asStateFlow()

    private val _erroresFormulario = MutableStateFlow(FormularioProductoErrores())
    val erroresFormulario: StateFlow<FormularioProductoErrores> = _erroresFormulario.asStateFlow()

    private val _formularioMovimiento =
        MutableStateFlow(FormularioMovimientoEstado())

    val formularioMovimiento: StateFlow<FormularioMovimientoEstado> =
        _formularioMovimiento.asStateFlow()

    private val _erroresMovimiento =
        MutableStateFlow(FormularioMovimientoErrores())

    val erroresMovimiento: StateFlow<FormularioMovimientoErrores> =
        _erroresMovimiento.asStateFlow()

    private val _guardandoMovimiento = MutableStateFlow(false)

    val guardandoMovimiento: StateFlow<Boolean> =
        _guardandoMovimiento.asStateFlow()

    private val _errorMovimiento = MutableStateFlow<String?>(null)

    val errorMovimiento: StateFlow<String?> =
        _errorMovimiento.asStateFlow()


    private val _guardandoProducto = MutableStateFlow(false)
    val guardandoProducto: StateFlow<Boolean> =
        _guardandoProducto.asStateFlow()

    private val _errorGuardado = MutableStateFlow<String?>(null)
    val errorGuardado: StateFlow<String?> =
        _errorGuardado.asStateFlow()


    private var codigoEditando: String? = null

    fun nuevoProducto() {
        codigoEditando = null
        _formulario.value = FormularioProductoEstado()
        _erroresFormulario.value = FormularioProductoErrores()
        _errorGuardado.value = null
    }


    fun editarProducto(codigo: String) {
        codigoEditando = codigo
        _formulario.value = FormularioProductoEstado()
        _erroresFormulario.value = FormularioProductoErrores()
        _errorGuardado.value = null

        viewModelScope.launch {
            val producto =
                buscarProductoOperacion(codigo) ?: return@launch

            if (codigoEditando != codigo) return@launch

            _formulario.value = FormularioProductoEstado(
                codigo = producto.codigo,
                nombre = producto.nombre,
                descripcion = producto.descripcion,
                categoria = producto.categoria,
                tipo = producto.tipo,
                precio = producto.precio.toString(),
                stockMinimo = producto.stockMinimo.toString(),
                detalle = producto.detalle
            )
        }
    }


    fun cambiarCodigo(valor: String) {
        _formulario.value = _formulario.value.copy(codigo = valor)
        limpiarErrorDe("codigo")
    }

    fun cambiarNombre(valor: String) {
        _formulario.value = _formulario.value.copy(nombre = valor)
        limpiarErrorDe("nombre")
    }

    fun cambiarDescripcion(valor: String) {
        _formulario.value = _formulario.value.copy(descripcion = valor)
    }

    fun cambiarCategoria(valor: String) {
        _formulario.value = _formulario.value.copy(categoria = valor)
        limpiarErrorDe("categoria")
    }

    fun cambiarTipo(valor: String) {
        _formulario.value = _formulario.value.copy(tipo = valor)
    }

    fun cambiarPrecio(valor: String) {
        _formulario.value = _formulario.value.copy(precio = valor)
        limpiarErrorDe("precio")
    }

    fun cambiarStockMinimo(valor: String) {
        _formulario.value = _formulario.value.copy(stockMinimo = valor)
        limpiarErrorDe("stockMinimo")
    }

    fun cambiarDetalle(valor: String) {
        _formulario.value = _formulario.value.copy(detalle = valor)
    }

    private fun limpiarErrorDe(campo: String) {
        val errores = _erroresFormulario.value
        _erroresFormulario.value = when (campo) {
            "codigo" -> errores.copy(codigo = null)
            "nombre" -> errores.copy(nombre = null)
            "categoria" -> errores.copy(categoria = null)
            "precio" -> errores.copy(precio = null)
            "stockMinimo" -> errores.copy(stockMinimo = null)
            else -> errores
        }
    }


    fun guardarProducto(
        onResultado: (Boolean) -> Unit
    ) {
        // Evitar dos guardados simultáneos
        if (_guardandoProducto.value) return

        val estado = _formulario.value

        val errores = validarFormularioProducto(
            estado,
            codigoEditando
        )

        _erroresFormulario.value = errores
        _errorGuardado.value = null

        // Los errores de formulario siguen mostrándose
        // junto a los campos correspondientes.
        if (errores != FormularioProductoErrores()) {
            onResultado(false)
            return
        }


        val producto = Producto(
            codigo = estado.codigo.trim(),
            nombre = estado.nombre.trim(),
            descripcion = estado.descripcion.trim(),
            categoria = estado.categoria,
            tipo = estado.tipo.ifBlank { "Sin detalle" },
            precio = estado.precio.trim().toInt(),
            stockActual = 0,
            stockMinimo = estado.stockMinimo.trim().toInt(),
            detalle = estado.detalle.trim(),
            fotoPath = ""
        )

        _guardandoProducto.value = true

        viewModelScope.launch {

            try {
                // Esperar el guardado real en Room
                guardarProductoOperacion(producto, codigoEditando)

                // La observación de Room actualizará el catálogo automáticamente.
                onResultado(true)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {
                _errorGuardado.value =
                    "No se pudo guardar el producto. " +
                            "Inténtalo nuevamente."

                onResultado(false)

            } finally {
                _guardandoProducto.value = false
            }
        }
    }


    private fun validarFormularioProducto(
        estado: FormularioProductoEstado,
        codigoOriginal: String?
    ): FormularioProductoErrores =
        ValidadorProducto.validar(
            estado = estado,
            codigoOriginal = codigoOriginal,
            productos = productos.value
        )

    private fun validarFormularioMovimiento(
        estado: FormularioMovimientoEstado,
        usuario: Usuario?
    ): FormularioMovimientoErrores =
        ValidadorMovimiento.validar(estado)

    fun guardarMovimiento(
        usuario: Usuario?,
        onResultado: (Boolean) -> Unit
    ) {
        if (_guardandoMovimiento.value) return

        val estado = _formularioMovimiento.value

        _errorMovimiento.value = null

        val errores = validarFormularioMovimiento(
            estado = estado,
            usuario = usuario
        )

        _erroresMovimiento.value = errores

        if (errores != FormularioMovimientoErrores()) {
            onResultado(false)
            return
        }

        if (usuario == null) {
            _errorMovimiento.value = "Debes iniciar sesión"
            onResultado(false)
            return
        }

        val tipo = TipoMovimiento.valueOf(estado.tipo)
        val cantidad = estado.cantidad.trim().toInt()

        val errorReglas = ReglasMovimiento.validar(
            tipo = tipo,
            cantidad = cantidad,
            motivo = estado.motivo,
            rol = usuario.rol
        )

        if (errorReglas != null) {
            _errorMovimiento.value = errorReglas
            onResultado(false)
            return
        }

        _guardandoMovimiento.value = true

        viewModelScope.launch {
            try {
                registrarMovimientoOperacion(
                    estado.codigoProducto.trim(),
                    tipo,
                    cantidad,
                    estado.motivo.trim(),
                    usuario
                )

                _formularioMovimiento.value =
                    FormularioMovimientoEstado()

                _erroresMovimiento.value =
                    FormularioMovimientoErrores()

                onResultado(true)

            } catch (e: CancellationException) {
                throw e

            } catch (e: IllegalArgumentException) {
                _errorMovimiento.value =
                    e.message ?: "Movimiento inválido"

                onResultado(false)

            } catch (e: Exception) {
                _errorMovimiento.value =
                    "No se pudo registrar el movimiento"

                onResultado(false)

            } finally {
                _guardandoMovimiento.value = false
            }
        }
    }

    fun nuevoMovimiento(codigoProducto: String = "") {
        if (_guardandoMovimiento.value) return

        _formularioMovimiento.value = FormularioMovimientoEstado(
            codigoProducto = codigoProducto
        )
        _erroresMovimiento.value = FormularioMovimientoErrores()
        _errorMovimiento.value = null
    }

    fun cambiarProductoMovimiento(valor: String) {
        _formularioMovimiento.value =
            _formularioMovimiento.value.copy(codigoProducto = valor)

        _erroresMovimiento.value =
            _erroresMovimiento.value.copy(codigoProducto = null)
    }

    fun cambiarTipoMovimiento(valor: String) {
        _formularioMovimiento.value =
            _formularioMovimiento.value.copy(tipo = valor)

        _erroresMovimiento.value =
            _erroresMovimiento.value.copy(tipo = null)

        _errorMovimiento.value = null
    }

    fun cambiarCantidadMovimiento(valor: String) {
        _formularioMovimiento.value =
            _formularioMovimiento.value.copy(cantidad = valor)

        _erroresMovimiento.value =
            _erroresMovimiento.value.copy(cantidad = null)

        _errorMovimiento.value = null
    }

    fun cambiarMotivoMovimiento(valor: String) {
        _formularioMovimiento.value =
            _formularioMovimiento.value.copy(motivo = valor)

        _erroresMovimiento.value =
            _erroresMovimiento.value.copy(motivo = null)

        _errorMovimiento.value = null
    }
}
