
package com.example.kaiju

import com.example.kaiju.model.FormularioMovimientoEstado
import com.example.kaiju.model.FormularioMovimientoErrores
import com.example.kaiju.model.TipoMovimiento
import com.example.kaiju.model.ValidadorMovimiento
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ValidadorMovimientoSpec : FunSpec({

    fun formularioValido() = FormularioMovimientoEstado(
        codigoProducto = "P001",
        tipo = TipoMovimiento.ENTRADA.name,
        cantidad = "10",
        motivo = ""
    )

    test("movimiento valido no presenta errores") {
        ValidadorMovimiento.validar(
            formularioValido()
        ) shouldBe FormularioMovimientoErrores()
    }

    test("producto vacio es rechazado") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(codigoProducto = "")
        )

        errores.codigoProducto shouldBe "Selecciona un producto"
    }

    test("codigo con espacios es rechazado") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(codigoProducto = "   ")
        )

        errores.codigoProducto shouldBe "Selecciona un producto"
    }

    test("tipo vacio es rechazado") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(tipo = "")
        )

        errores.tipo shouldBe "Selecciona un tipo de movimiento"
    }

    test("tipo desconocido es rechazado") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(tipo = "DESCONOCIDO")
        )

        errores.tipo shouldBe "Selecciona un tipo de movimiento"
    }

    test("cantidad vacia es rechazada") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(cantidad = "")
        )

        errores.cantidad shouldBe "Ingresa una cantidad"
    }

    test("cantidad no numerica es rechazada") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(cantidad = "abc")
        )

        errores.cantidad shouldBe "Ingresa un número entero válido"
    }

    test("cantidad cero es rechazada") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(cantidad = "0")
        )

        errores.cantidad shouldBe "La cantidad debe ser distinta de cero"
    }

    test("cantidad fuera del rango es rechazada") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(cantidad = Int.MIN_VALUE.toString())
        )

        errores.cantidad shouldBe "La cantidad está fuera del rango permitido"
    }

    test("entrada negativa es rechazada") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(cantidad = "-5")
        )

        errores.cantidad shouldBe "La cantidad debe ser mayor que cero"
    }

    test("venta negativa es rechazada") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(
                tipo = TipoMovimiento.SALIDA_VENTA.name,
                cantidad = "-3"
            )
        )

        errores.cantidad shouldBe "La cantidad debe ser mayor que cero"
    }

    test("ajuste negativo es aceptado") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(
                tipo = TipoMovimiento.AJUSTE.name,
                cantidad = "-4",
                motivo = "Corrección de inventario"
            )
        )

        errores shouldBe FormularioMovimientoErrores()
    }

    test("ajuste sin motivo es rechazado") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(
                tipo = TipoMovimiento.AJUSTE.name,
                motivo = ""
            )
        )

        errores.motivo shouldBe "Debes indicar el motivo del ajuste"
    }

    test("ajuste con motivo es aceptado") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(
                tipo = TipoMovimiento.AJUSTE.name,
                motivo = "Conteo físico"
            )
        )

        errores shouldBe FormularioMovimientoErrores()
    }

    test("salida por consumo valida es aceptada") {
        val errores = ValidadorMovimiento.validar(
            formularioValido().copy(
                tipo = TipoMovimiento.SALIDA_CONSUMO.name,
                cantidad = "3"
            )
        )

        errores shouldBe FormularioMovimientoErrores()
    }
})
