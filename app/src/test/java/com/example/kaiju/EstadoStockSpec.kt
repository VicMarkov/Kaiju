
package com.example.kaiju

import com.example.kaiju.model.Producto
import com.example.kaiju.ui.components.EstadoStock
import com.example.kaiju.ui.components.estadoStock
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class EstadoStockSpec : FunSpec({

    fun producto(
        stockActual: Int,
        stockMinimo: Int
    ) = Producto(
        codigo = "P001",
        nombre = "Polera Kaiju",
        descripcion = "Producto de prueba",
        categoria = "Ropa",
        tipo = "Polera",
        precio = 10000,
        stockActual = stockActual,
        stockMinimo = stockMinimo
    )

    test("stock superior al minimo indica disponible") {
        producto(20, 5).estadoStock() shouldBe EstadoStock.OK
    }

    test("stock igual al minimo indica stock bajo") {
        producto(5, 5).estadoStock() shouldBe EstadoStock.BAJO
    }

    test("stock inferior al minimo indica stock bajo") {
        producto(2, 5).estadoStock() shouldBe EstadoStock.BAJO
    }

    test("stock cero indica estado critico") {
        producto(0, 5).estadoStock() shouldBe EstadoStock.CRITICO
    }

    test("stock negativo indica estado critico") {
        producto(-2, 5).estadoStock() shouldBe EstadoStock.CRITICO
    }

    test("stock positivo con minimo cero indica disponible") {
        producto(3, 0).estadoStock() shouldBe EstadoStock.OK
    }
})
