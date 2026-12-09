
package com.example.kaiju

import com.example.kaiju.model.Producto
import com.example.kaiju.viewmodel.InventarioViewModel
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.flow.collect

@OptIn(ExperimentalCoroutinesApi::class)
class InventarioViewModelSpec : FunSpec({

    beforeTest {
        Dispatchers.setMain(StandardTestDispatcher())
    }

    afterTest {
        Dispatchers.resetMain()
    }

    fun producto(
        codigo: String,
        nombre: String,
        categoria: String,
        stock: Int,
        minimo: Int
    ) = Producto(
        codigo = codigo,
        nombre = nombre,
        descripcion = "Producto de prueba",
        categoria = categoria,
        tipo = "General",
        precio = 10000,
        stockActual = stock,
        stockMinimo = minimo
    )

    val productosPrueba = listOf(
        producto("P001", "Polera Kaiju", "Ropa", 10, 3),
        producto("P002", "Pantalon Kaiju", "Ropa", 2, 5),
        producto("A001", "Gorro Kaiju", "Accesorios", 8, 2)
    )

    test("el catalogo muestra todos los productos") {
        runTest {
            val fuente = MutableStateFlow(productosPrueba)
            val vm = InventarioViewModel(fuente)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.catalogo.collect()
            }

            runCurrent()

            vm.catalogo.value.size shouldBe 3
        }
    }

    test("buscar filtra productos por nombre") {
        runTest {
            val fuente = MutableStateFlow(productosPrueba)
            val vm = InventarioViewModel(fuente)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.catalogo.collect()
            }

            runCurrent()

            vm.buscar("polera")
            runCurrent()

            vm.catalogo.value.size shouldBe 1
            vm.catalogo.value.first().codigo shouldBe "P001"
        }
    }

    test("buscar filtra productos por codigo") {
        runTest {
            val fuente = MutableStateFlow(productosPrueba)
            val vm = InventarioViewModel(fuente)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.catalogo.collect()
            }

            runCurrent()

            vm.buscar("A001")
            runCurrent()

            vm.catalogo.value.size shouldBe 1
            vm.catalogo.value.first().nombre shouldBe "Gorro Kaiju"
        }
    }

    test("filtrar por categoria muestra productos correspondientes") {
        runTest {
            val fuente = MutableStateFlow(productosPrueba)
            val vm = InventarioViewModel(fuente)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.catalogo.collect()
            }

            runCurrent()

            vm.filtrarPorCategoria("Ropa")
            runCurrent()

            vm.catalogo.value.size shouldBe 2
        }
    }

    test("busqueda y categoria se aplican simultaneamente") {
        runTest {
            val fuente = MutableStateFlow(productosPrueba)
            val vm = InventarioViewModel(fuente)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.catalogo.collect()
            }

            runCurrent()

            vm.buscar("Kaiju")
            vm.filtrarPorCategoria("Accesorios")
            runCurrent()

            vm.catalogo.value.size shouldBe 1
            vm.catalogo.value.first().codigo shouldBe "A001"
        }
    }

    test("las alertas incluyen productos con stock bajo") {
        runTest {
            val fuente = MutableStateFlow(productosPrueba)
            val vm = InventarioViewModel(fuente)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.alertas.collect()
            }

            runCurrent()

            vm.alertas.value.size shouldBe 1
            vm.alertas.value.first().codigo shouldBe "P002"
        }
    }

    test("el catalogo se actualiza cuando cambian los productos") {
        runTest {
            val fuente = MutableStateFlow(productosPrueba)
            val vm = InventarioViewModel(fuente)

            backgroundScope.launch(
                UnconfinedTestDispatcher(testScheduler)
            ) {
                vm.catalogo.collect()
            }

            runCurrent()
            vm.catalogo.value.size shouldBe 3

            fuente.value = productosPrueba.take(2)
            runCurrent()

            vm.catalogo.value.size shouldBe 2
        }
    }
})
