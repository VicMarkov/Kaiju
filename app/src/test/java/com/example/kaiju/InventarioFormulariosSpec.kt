
package com.example.kaiju

import com.example.kaiju.model.Producto
import com.example.kaiju.model.Rol
import com.example.kaiju.model.TipoMovimiento
import com.example.kaiju.model.Usuario
import com.example.kaiju.viewmodel.InventarioViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runCurrent

@OptIn(ExperimentalCoroutinesApi::class)
class InventarioFormulariosSpec : FunSpec({

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    fun producto() = Producto(
        codigo = "P001",
        nombre = "Polera Kaiju",
        descripcion = "Producto de prueba",
        categoria = "Ropa",
        tipo = "Polera",
        precio = 10000,
        stockActual = 10,
        stockMinimo = 3
    )

    fun viewModel() = InventarioViewModel(
        fuenteProductos = MutableStateFlow(emptyList())
    )

    fun completarProducto(vm: InventarioViewModel) {
        vm.cambiarCodigo("P001")
        vm.cambiarNombre("Polera Kaiju")
        vm.cambiarCategoria("Ropa")
        vm.cambiarTipo("Polera")
        vm.cambiarPrecio("10000")
        vm.cambiarStockMinimo("3")
        vm.cambiarDescripcion("Producto de prueba")
        vm.cambiarDetalle("Algodón")
    }

    val vendedor = Usuario(
        id = "1",
        nombre = "Vendedor Prueba",
        rol = Rol.VENDEDOR
    )

    val administrador = Usuario(
        id = "2",
        nombre = "Administrador Prueba",
        rol = Rol.ADMINISTRADOR
    )

    test("nuevo producto comienza con formulario vacio") {
        runTest {
            val vm = viewModel()

            vm.cambiarNombre("Nombre anterior")
            vm.nuevoProducto()

            vm.formulario.value.nombre shouldBe ""
            vm.formulario.value.codigo shouldBe ""
            vm.errorGuardado.value shouldBe null
        }
    }

    test("campos del producto actualizan el formulario") {
        runTest {
            val vm = viewModel()
            completarProducto(vm)

            vm.formulario.value.codigo shouldBe "P001"
            vm.formulario.value.nombre shouldBe "Polera Kaiju"
            vm.formulario.value.precio shouldBe "10000"
            vm.formulario.value.stockMinimo shouldBe "3"
            vm.formulario.value.detalle shouldBe "Algodón"
        }
    }

    test("producto sin datos es rechazado") {
        runTest {
            val vm = viewModel()
            var resultado: Boolean? = null

            vm.guardarProducto { resultado = it }

            resultado shouldBe false
            vm.erroresFormulario.value.codigo shouldBe
                    "El código es obligatorio"
            vm.erroresFormulario.value.nombre shouldBe
                    "El nombre es obligatorio"
            vm.guardandoProducto.value shouldBe false
        }
    }

    test("precio negativo es rechazado") {
        runTest {
            val vm = viewModel()
            completarProducto(vm)
            vm.cambiarPrecio("-100")

            var resultado: Boolean? = null
            vm.guardarProducto { resultado = it }

            resultado shouldBe false
            vm.erroresFormulario.value.precio shouldBe
                    "Debe ser mayor que cero"
        }
    }


    test("codigo duplicado es rechazado") {
        runTest {
            val vm = InventarioViewModel(
                MutableStateFlow(listOf(producto()))
            )
            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.productos.collect()
            }
            runCurrent()
            vm.productos.value.size shouldBe 1
            completarProducto(vm)
            var resultado: Boolean? = null
            vm.guardarProducto {
                resultado = it
            }
            resultado shouldBe false
            vm.erroresFormulario.value.codigo shouldBe
                    "Ese código ya existe en el catálogo"
            vm.guardandoProducto.value shouldBe false
        }
    }


    test("nuevo movimiento permite indicar producto inicial") {
        runTest {
            val vm = viewModel()

            vm.nuevoMovimiento("P001")

            vm.formularioMovimiento.value.codigoProducto shouldBe "P001"
            vm.formularioMovimiento.value.tipo shouldBe ""
            vm.formularioMovimiento.value.cantidad shouldBe ""
        }
    }

    test("campos de movimiento actualizan el formulario") {
        runTest {
            val vm = viewModel()

            vm.cambiarProductoMovimiento("P001")
            vm.cambiarTipoMovimiento(TipoMovimiento.ENTRADA.name)
            vm.cambiarCantidadMovimiento("5")
            vm.cambiarMotivoMovimiento("Reposición")

            vm.formularioMovimiento.value.codigoProducto shouldBe "P001"
            vm.formularioMovimiento.value.tipo shouldBe
                    TipoMovimiento.ENTRADA.name
            vm.formularioMovimiento.value.cantidad shouldBe "5"
            vm.formularioMovimiento.value.motivo shouldBe "Reposición"
        }
    }

    test("movimiento incompleto es rechazado") {
        runTest {
            val vm = viewModel()
            var resultado: Boolean? = null

            vm.guardarMovimiento(vendedor) {
                resultado = it
            }

            resultado shouldBe false
            vm.erroresMovimiento.value.codigoProducto shouldBe
                    "Selecciona un producto"
            vm.erroresMovimiento.value.cantidad shouldBe
                    "Ingresa una cantidad"
        }
    }

    test("cantidad cero es rechazada") {
        runTest {
            val vm = viewModel()

            vm.nuevoMovimiento("P001")
            vm.cambiarTipoMovimiento(TipoMovimiento.SALIDA_VENTA.name)
            vm.cambiarCantidadMovimiento("0")

            var resultado: Boolean? = null
            vm.guardarMovimiento(vendedor) {
                resultado = it
            }

            resultado shouldBe false
            vm.erroresMovimiento.value.cantidad shouldBe
                    "La cantidad debe ser distinta de cero"
        }
    }

    test("ajuste sin motivo es rechazado") {
        runTest {
            val vm = viewModel()

            vm.nuevoMovimiento("P001")
            vm.cambiarTipoMovimiento(TipoMovimiento.AJUSTE.name)
            vm.cambiarCantidadMovimiento("5")

            var resultado: Boolean? = null
            vm.guardarMovimiento(administrador) {
                resultado = it
            }

            resultado shouldBe false
            vm.erroresMovimiento.value.motivo shouldBe
                    "Debes indicar el motivo del ajuste"
        }
    }

    test("vendedor no puede registrar entrada") {
        runTest {
            val vm = viewModel()

            vm.nuevoMovimiento("P001")
            vm.cambiarTipoMovimiento(TipoMovimiento.ENTRADA.name)
            vm.cambiarCantidadMovimiento("5")

            var resultado: Boolean? = null
            vm.guardarMovimiento(vendedor) {
                resultado = it
            }

            resultado shouldBe false
            vm.errorMovimiento.value shouldBe
                    "Tu perfil no permite registrar este movimiento"
        }
    }

    test("movimiento sin usuario es rechazado") {
        runTest {
            val vm = viewModel()

            vm.nuevoMovimiento("P001")
            vm.cambiarTipoMovimiento(TipoMovimiento.ENTRADA.name)
            vm.cambiarCantidadMovimiento("5")

            var resultado: Boolean? = null
            vm.guardarMovimiento(null) {
                resultado = it
            }

            resultado shouldBe false
            vm.errorMovimiento.value shouldBe
                    "Debes iniciar sesión"
        }
    }

    test("nuevo movimiento limpia el formulario anterior") {
        runTest {
            val vm = viewModel()

            vm.cambiarProductoMovimiento("P001")
            vm.cambiarCantidadMovimiento("10")
            vm.cambiarMotivoMovimiento("Prueba")

            vm.nuevoMovimiento()

            vm.formularioMovimiento.value.codigoProducto shouldBe ""
            vm.formularioMovimiento.value.cantidad shouldBe ""
            vm.formularioMovimiento.value.motivo shouldBe ""
        }
    }

    test("producto inexistente no aparece en el catalogo") {
        runTest {
            val vm = viewModel()

            vm.productoDe("NO-EXISTE") shouldBe null
        }
    }
})
