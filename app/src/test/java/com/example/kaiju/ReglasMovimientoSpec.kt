
package com.example.kaiju

import com.example.kaiju.model.ReglasMovimiento
import com.example.kaiju.model.Rol
import com.example.kaiju.model.TipoMovimiento
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class ReglasMovimientoSpec : FunSpec({

    test("administrador puede registrar entradas") {
        val permitido = ReglasMovimiento.puedeRegistrar(
            TipoMovimiento.ENTRADA,
            Rol.ADMINISTRADOR
        )

        permitido shouldBe true
    }

    test("administrador puede registrar ajustes") {
        val permitido = ReglasMovimiento.puedeRegistrar(
            TipoMovimiento.AJUSTE,
            Rol.ADMINISTRADOR
        )

        permitido shouldBe true
    }

    test("administrador no puede registrar ventas") {
        val permitido = ReglasMovimiento.puedeRegistrar(
            TipoMovimiento.SALIDA_VENTA,
            Rol.ADMINISTRADOR
        )

        permitido shouldBe false
    }

    test("encargado de inventario puede registrar todos los movimientos") {
        TipoMovimiento.entries.forEach { tipo ->
            ReglasMovimiento.puedeRegistrar(
                tipo,
                Rol.ENCARGADO_INVENTARIO
            ) shouldBe true
        }
    }

    test("vendedor solamente puede registrar ventas") {
        TipoMovimiento.entries.forEach { tipo ->
            val permitido = ReglasMovimiento.puedeRegistrar(
                tipo,
                Rol.VENDEDOR
            )

            permitido shouldBe (tipo == TipoMovimiento.SALIDA_VENTA)
        }
    }

    test("cantidad cero es rechazada") {
        val error = ReglasMovimiento.validar(
            tipo = TipoMovimiento.ENTRADA,
            cantidad = 0,
            motivo = "",
            rol = Rol.ADMINISTRADOR
        )

        error shouldBe "La cantidad debe ser distinta de cero"
    }

    test("cantidad negativa es rechazada en una entrada") {
        val error = ReglasMovimiento.validar(
            tipo = TipoMovimiento.ENTRADA,
            cantidad = -5,
            motivo = "",
            rol = Rol.ADMINISTRADOR
        )

        error shouldBe "La cantidad debe ser mayor que cero"
    }

    test("cantidad negativa es rechazada en una venta") {
        val error = ReglasMovimiento.validar(
            tipo = TipoMovimiento.SALIDA_VENTA,
            cantidad = -3,
            motivo = "",
            rol = Rol.VENDEDOR
        )

        error shouldBe "La cantidad debe ser mayor que cero"
    }

    test("cantidad minima de entero es rechazada") {
        val error = ReglasMovimiento.validar(
            tipo = TipoMovimiento.AJUSTE,
            cantidad = Int.MIN_VALUE,
            motivo = "Corrección de inventario",
            rol = Rol.ENCARGADO_INVENTARIO
        )

        error shouldBe "La cantidad está fuera del rango permitido"
    }

    test("ajuste sin motivo es rechazado") {
        val error = ReglasMovimiento.validar(
            tipo = TipoMovimiento.AJUSTE,
            cantidad = 5,
            motivo = "",
            rol = Rol.ADMINISTRADOR
        )

        error shouldBe "Debes indicar el motivo del ajuste"
    }

    test("ajuste con motivo es aceptado") {
        val error = ReglasMovimiento.validar(
            tipo = TipoMovimiento.AJUSTE,
            cantidad = -5,
            motivo = "Corrección por inventario físico",
            rol = Rol.ENCARGADO_INVENTARIO
        )

        error shouldBe null
    }

    test("movimiento sin permisos es rechazado") {
        val error = ReglasMovimiento.validar(
            tipo = TipoMovimiento.ENTRADA,
            cantidad = 5,
            motivo = "",
            rol = Rol.VENDEDOR
        )

        error shouldBe "Tu perfil no permite registrar este movimiento"
    }

    test("entrada valida no genera errores") {
        val error = ReglasMovimiento.validar(
            tipo = TipoMovimiento.ENTRADA,
            cantidad = 10,
            motivo = "",
            rol = Rol.ADMINISTRADOR
        )

        error shouldBe null
    }

    test("venta valida no genera errores") {
        val error = ReglasMovimiento.validar(
            tipo = TipoMovimiento.SALIDA_VENTA,
            cantidad = 2,
            motivo = "",
            rol = Rol.VENDEDOR
        )

        error shouldBe null
    }

    test("entrada aumenta el stock") {
        val variacion = ReglasMovimiento.calcularVariacion(
            TipoMovimiento.ENTRADA,
            10
        )

        variacion shouldBe 10
    }

    test("venta descuenta el stock") {
        val variacion = ReglasMovimiento.calcularVariacion(
            TipoMovimiento.SALIDA_VENTA,
            4
        )

        variacion shouldBe -4
    }

    test("salida por consumo descuenta el stock") {
        val variacion = ReglasMovimiento.calcularVariacion(
            TipoMovimiento.SALIDA_CONSUMO,
            3
        )

        variacion shouldBe -3
    }

    test("ajuste negativo disminuye el stock") {
        val variacion = ReglasMovimiento.calcularVariacion(
            TipoMovimiento.AJUSTE,
            -5
        )

        variacion shouldBe -5
    }

    test("ajuste positivo aumenta el stock") {
        val variacion = ReglasMovimiento.calcularVariacion(
            TipoMovimiento.AJUSTE,
            5
        )

        variacion shouldBe 5
    }
})
