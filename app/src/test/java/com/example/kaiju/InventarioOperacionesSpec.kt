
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
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class InventarioOperacionesSpec : FunSpec({

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    fun completarProducto(vm: InventarioViewModel) {
        vm.cambiarCodigo("P001")
        vm.cambiarNombre("Polera Kaiju")
        vm.cambiarCategoria("Ropa")
        vm.cambiarTipo("Polera")
        vm.cambiarPrecio("10000")
        vm.cambiarStockMinimo("3")
    }

    fun completarMovimiento(vm: InventarioViewModel) {
        vm.nuevoMovimiento("P001")
        vm.cambiarTipoMovimiento(TipoMovimiento.SALIDA_VENTA.name)
        vm.cambiarCantidadMovimiento("2")
        vm.cambiarMotivoMovimiento("Venta")
    }

    val vendedor = Usuario(
        id = "1",
        nombre = "Vendedor Prueba",
        rol = Rol.VENDEDOR
    )

    test("guardar producto exitosamente") {
        runTest {
            var productoGuardado: Producto? = null
            var codigoOriginal: String? = "SIN_EJECUTAR"

            val vm = InventarioViewModel(
                fuenteProductos = MutableStateFlow(emptyList()),
                guardarProductoOperacion = { producto, codigo ->
                    productoGuardado = producto
                    codigoOriginal = codigo
                }
            )

            completarProducto(vm)

            var resultado: Boolean? = null
            vm.guardarProducto { resultado = it }

            advanceUntilIdle()

            resultado shouldBe true
            productoGuardado?.codigo shouldBe "P001"
            productoGuardado?.precio shouldBe 10000
            codigoOriginal shouldBe null
            vm.guardandoProducto.value shouldBe false
            vm.errorGuardado.value shouldBe null
        }
    }

    test("error de Room al guardar producto") {
        runTest {
            val vm = InventarioViewModel(
                fuenteProductos = MutableStateFlow(emptyList()),
                guardarProductoOperacion = { _, _ ->
                    throw IllegalStateException("Error de base de datos")
                }
            )

            completarProducto(vm)

            var resultado: Boolean? = null
            vm.guardarProducto { resultado = it }

            advanceUntilIdle()

            resultado shouldBe false
            vm.guardandoProducto.value shouldBe false
            vm.errorGuardado.value shouldBe
                    "No se pudo guardar el producto. Inténtalo nuevamente."
        }
    }

    test("registrar venta correctamente") {
        runTest {
            var codigoRecibido = ""
            var cantidadRecibida = 0
            var tipoRecibido: TipoMovimiento? = null

            val vm = InventarioViewModel(
                fuenteProductos = MutableStateFlow(emptyList()),
                registrarMovimientoOperacion =
                    { codigo, tipo, cantidad, _, _ ->
                        codigoRecibido = codigo
                        cantidadRecibida = cantidad
                        tipoRecibido = tipo
                    }
            )

            completarMovimiento(vm)

            var resultado: Boolean? = null
            vm.guardarMovimiento(vendedor) { resultado = it }

            advanceUntilIdle()

            resultado shouldBe true
            codigoRecibido shouldBe "P001"
            cantidadRecibida shouldBe 2
            tipoRecibido shouldBe TipoMovimiento.SALIDA_VENTA

            vm.formularioMovimiento.value.codigoProducto shouldBe ""
            vm.guardandoMovimiento.value shouldBe false
            vm.errorMovimiento.value shouldBe null
        }
    }

    test("stock insuficiente muestra error de movimiento") {
        runTest {
            val vm = InventarioViewModel(
                fuenteProductos = MutableStateFlow(emptyList()),
                registrarMovimientoOperacion =
                    { _, _, _, _, _ ->
                        throw IllegalArgumentException(
                            "El producto no existe o el stock es insuficiente"
                        )
                    }
            )

            completarMovimiento(vm)

            var resultado: Boolean? = null
            vm.guardarMovimiento(vendedor) { resultado = it }

            advanceUntilIdle()

            resultado shouldBe false
            vm.errorMovimiento.value shouldBe
                    "El producto no existe o el stock es insuficiente"
            vm.guardandoMovimiento.value shouldBe false
        }
    }

    test("error inesperado al registrar movimiento") {
        runTest {
            val vm = InventarioViewModel(
                fuenteProductos = MutableStateFlow(emptyList()),
                registrarMovimientoOperacion =
                    { _, _, _, _, _ ->
                        throw RuntimeException("Fallo inesperado")
                    }
            )

            completarMovimiento(vm)

            var resultado: Boolean? = null
            vm.guardarMovimiento(vendedor) { resultado = it }

            advanceUntilIdle()

            resultado shouldBe false
            vm.errorMovimiento.value shouldBe
                    "No se pudo registrar el movimiento"
            vm.guardandoMovimiento.value shouldBe false
        }
    }
})
