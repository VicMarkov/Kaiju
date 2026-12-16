
package com.example.kaiju

import com.example.kaiju.model.FormularioProductoEstado
import com.example.kaiju.model.FormularioProductoErrores
import com.example.kaiju.model.Producto
import com.example.kaiju.model.ValidadorProducto
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ValidadorProductoSpec : FunSpec({

    fun formularioValido() = FormularioProductoEstado(
        codigo = "P001",
        nombre = "Polera Kaiju",
        categoria = "Ropa",
        precio = "10000",
        stockMinimo = "5"
    )

    fun productoExistente() = Producto(
        codigo = "P001",
        nombre = "Polera Kaiju",
        descripcion = "",
        categoria = "Ropa",
        tipo = "Polera",
        precio = 10000,
        stockActual = 10,
        stockMinimo = 5
    )

    test("formulario valido no presenta errores") {
        ValidadorProducto.validar(
            formularioValido()
        ) shouldBe FormularioProductoErrores()
    }

    test("codigo vacio es rechazado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(codigo = "")
        )

        errores.codigo shouldBe "El código es obligatorio"
    }

    test("codigo duplicado es rechazado") {
        val errores = ValidadorProducto.validar(
            estado = formularioValido(),
            productos = listOf(productoExistente())
        )

        errores.codigo shouldBe "Ese código ya existe en el catálogo"
    }

    test("codigo duplicado se detecta sin distinguir mayusculas") {
        val errores = ValidadorProducto.validar(
            estado = formularioValido().copy(codigo = "p001"),
            productos = listOf(productoExistente())
        )

        errores.codigo shouldBe "Ese código ya existe en el catálogo"
    }

    test("codigo no se puede modificar durante la edicion") {
        val errores = ValidadorProducto.validar(
            estado = formularioValido().copy(codigo = "P002"),
            codigoOriginal = "P001"
        )

        errores.codigo shouldBe
                "No se puede modificar el código de un producto"
    }

    test("editar un producto conservando su codigo es valido") {
        val errores = ValidadorProducto.validar(
            estado = formularioValido(),
            codigoOriginal = "P001",
            productos = listOf(productoExistente())
        )

        errores.codigo shouldBe null
    }

    test("nombre vacio es rechazado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(nombre = "")
        )

        errores.nombre shouldBe "El nombre es obligatorio"
    }

    test("nombre con menos de tres caracteres es rechazado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(nombre = "AB")
        )

        errores.nombre shouldBe "Debe tener al menos 3 caracteres"
    }

    test("categoria vacia es rechazada") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(categoria = "")
        )

        errores.categoria shouldBe "Elige una categoría"
    }

    test("precio vacio es rechazado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(precio = "")
        )

        errores.precio shouldBe "El precio es obligatorio"
    }

    test("precio no numerico es rechazado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(precio = "abc")
        )

        errores.precio shouldBe "Escribe un número entero"
    }

    test("precio cero es rechazado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(precio = "0")
        )

        errores.precio shouldBe "Debe ser mayor que cero"
    }

    test("precio negativo es rechazado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(precio = "-500")
        )

        errores.precio shouldBe "Debe ser mayor que cero"
    }

    test("stock minimo vacio es rechazado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(stockMinimo = "")
        )

        errores.stockMinimo shouldBe "El stock mínimo es obligatorio"
    }

    test("stock minimo no numerico es rechazado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(stockMinimo = "abc")
        )

        errores.stockMinimo shouldBe "Escribe un número entero"
    }

    test("stock minimo negativo es rechazado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(stockMinimo = "-1")
        )

        errores.stockMinimo shouldBe "Debe ser mayor que cero"
    }


    test("stock minimo cero es rechazado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(stockMinimo = "0")
        )

        errores.stockMinimo shouldBe "Debe ser mayor que cero"
    }

    test("stock minimo igual a uno es aceptado") {
        val errores = ValidadorProducto.validar(
            formularioValido().copy(stockMinimo = "1")
        )

        errores.stockMinimo shouldBe null
    }

})
