
package com.example.kaiju

import com.example.kaiju.model.Producto
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ProductoSpec : FunSpec({

    fun crearProducto(
        stockActual: Int,
        stockMinimo: Int
    ) = Producto(
        codigo = "P001",
        nombre = "Polera Kaiju",
        descripcion = "Polera de algodón",
        categoria = "Ropa",
        tipo = "Polera",
        precio = 10000,
        stockActual = stockActual,
        stockMinimo = stockMinimo
    )

    test("stock superior al minimo no genera alerta") {
        val producto = crearProducto(
            stockActual = 15,
            stockMinimo = 5
        )

        producto.estaEnAlerta() shouldBe false
    }

    test("stock igual al minimo genera alerta") {
        val producto = crearProducto(
            stockActual = 5,
            stockMinimo = 5
        )

        producto.estaEnAlerta() shouldBe true
    }

    test("stock inferior al minimo genera alerta") {
        val producto = crearProducto(
            stockActual = 2,
            stockMinimo = 5
        )

        producto.estaEnAlerta() shouldBe true
    }

    test("stock cero genera alerta si el minimo es positivo") {
        val producto = crearProducto(
            stockActual = 0,
            stockMinimo = 5
        )

        producto.estaEnAlerta() shouldBe true
    }

    test("stock cero con minimo cero genera alerta") {
        val producto = crearProducto(
            stockActual = 0,
            stockMinimo = 0
        )

        producto.estaEnAlerta() shouldBe true
    }
})
