
package com.example.kaiju

import com.example.kaiju.model.Movimiento
import com.example.kaiju.model.Producto
import com.example.kaiju.model.TipoMovimiento
import com.example.kaiju.viewmodel.InventarioViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain

@OptIn(ExperimentalCoroutinesApi::class)
class InventarioDetalleSpec : FunSpec({

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    fun producto(codigo: String) = Producto(
        codigo = codigo,
        nombre = "Polera Kaiju",
        descripcion = "Producto de prueba",
        categoria = "Ropa",
        tipo = "Polera",
        precio = 10000,
        stockActual = 10,
        stockMinimo = 3,
        detalle = "Algodón"
    )

    fun movimiento(codigo: String) = Movimiento(
        id = "M001",
        codigoProducto = codigo,
        tipo = TipoMovimiento.ENTRADA,
        cantidad = 5,
        motivo = "Reposición",
        fecha = "15/12/2026 12:00",
        usuario = "Administrador"
    )

    test("editar producto carga los datos del formulario") {
        runTest {
            val vm = InventarioViewModel(
                fuenteProductos = MutableStateFlow(emptyList()),
                buscarProductoOperacion = { producto(it) }
            )

            vm.editarProducto("P001")
            runCurrent()

            vm.formulario.value.codigo shouldBe "P001"
            vm.formulario.value.nombre shouldBe "Polera Kaiju"
            vm.formulario.value.precio shouldBe "10000"
            vm.formulario.value.stockMinimo shouldBe "3"
            vm.formulario.value.detalle shouldBe "Algodón"
        }
    }

    test("editar producto inexistente deja formulario vacio") {
        runTest {
            val vm = InventarioViewModel(
                fuenteProductos = MutableStateFlow(emptyList()),
                buscarProductoOperacion = { null }
            )

            vm.editarProducto("NO-EXISTE")
            runCurrent()

            vm.formulario.value.codigo shouldBe ""
            vm.formulario.value.nombre shouldBe ""
        }
    }

    test("abrir detalle obtiene producto e historial") {
        runTest {
            val vm = InventarioViewModel(
                fuenteProductos = MutableStateFlow(emptyList()),
                observarProductoOperacion = {
                    MutableStateFlow(producto(it))
                },
                observarHistorialOperacion = {
                    MutableStateFlow(listOf(movimiento(it)))
                }
            )

            vm.abrirDetalle("P001")
            runCurrent()

            vm.productoDetalle.value?.codigo shouldBe "P001"
            vm.historial.value.size shouldBe 1
            vm.historial.value.first().cantidad shouldBe 5
        }
    }

    test("detalle se actualiza cuando cambia el producto") {
        runTest {
            val fuente = MutableStateFlow<Producto?>(producto("P001"))

            val vm = InventarioViewModel(
                fuenteProductos = MutableStateFlow(emptyList()),
                observarProductoOperacion = { fuente },
                observarHistorialOperacion = {
                    MutableStateFlow(emptyList())
                }
            )

            vm.abrirDetalle("P001")
            runCurrent()

            vm.productoDetalle.value?.precio shouldBe 10000

            fuente.value = producto("P001").copy(precio = 15000)
            runCurrent()

            vm.productoDetalle.value?.precio shouldBe 15000
        }
    }

    test("abrir otro detalle reemplaza el producto anterior") {
        runTest {
            val vm = InventarioViewModel(
                fuenteProductos = MutableStateFlow(emptyList()),
                observarProductoOperacion = {
                    MutableStateFlow(producto(it))
                },
                observarHistorialOperacion = {
                    MutableStateFlow(listOf(movimiento(it)))
                }
            )

            vm.abrirDetalle("P001")
            runCurrent()

            vm.productoDetalle.value?.codigo shouldBe "P001"

            vm.abrirDetalle("P002")
            runCurrent()

            vm.productoDetalle.value?.codigo shouldBe "P002"
            vm.historial.value.first().codigoProducto shouldBe "P002"
        }
    }

    test("historial refleja nuevos movimientos") {
        runTest {
            val historial = MutableStateFlow<List<Movimiento>>(emptyList())

            val vm = InventarioViewModel(
                fuenteProductos = MutableStateFlow(emptyList()),
                observarProductoOperacion = {
                    MutableStateFlow(producto(it))
                },
                observarHistorialOperacion = { historial }
            )

            vm.abrirDetalle("P001")
            runCurrent()

            vm.historial.value.size shouldBe 0

            historial.value = listOf(movimiento("P001"))
            runCurrent()

            vm.historial.value.size shouldBe 1
            vm.historial.value.first().tipo shouldBe TipoMovimiento.ENTRADA
        }
    }
})
