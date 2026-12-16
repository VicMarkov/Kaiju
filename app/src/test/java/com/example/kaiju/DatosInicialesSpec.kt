
package com.example.kaiju

import com.example.kaiju.database.Convertidores
import com.example.kaiju.model.Rol
import com.example.kaiju.model.TipoMovimiento
import com.example.kaiju.repository.CATEGORIAS
import com.example.kaiju.repository.DatosDePrueba
import com.example.kaiju.repository.TIPOS_DETALLE
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class DatosInicialesSpec : FunSpec({

    test("el inventario inicial contiene once productos") {
        DatosDePrueba.productos.size shouldBe 11
    }

    test("los codigos de productos son unicos") {
        val codigos = DatosDePrueba.productos.map { it.codigo }

        codigos.distinct().size shouldBe codigos.size
    }

    test("los productos tienen valores validos") {
        DatosDePrueba.productos.all {
            it.codigo.isNotBlank() &&
                    it.nombre.isNotBlank() &&
                    it.precio > 0 &&
                    it.stockActual >= 0 &&
                    it.stockMinimo >= 0 &&
                    it.categoria in CATEGORIAS &&
                    it.tipo in TIPOS_DETALLE
        } shouldBe true
    }

    test("existen los tres roles iniciales") {
        val roles = DatosDePrueba.usuarios.map { it.rol }.toSet()

        roles shouldBe setOf(
            Rol.ADMINISTRADOR,
            Rol.VENDEDOR,
            Rol.ENCARGADO_INVENTARIO
        )
    }

    test("los movimientos pertenecen a productos existentes") {
        val codigos = DatosDePrueba.productos
            .map { it.codigo }
            .toSet()

        DatosDePrueba.movimientos.all {
            it.codigoProducto in codigos
        } shouldBe true
    }

    test("los movimientos tienen identificadores unicos") {
        val ids = DatosDePrueba.movimientos.map { it.id }

        ids.distinct().size shouldBe ids.size
    }

    test("los tipos de movimiento se convierten correctamente") {
        val convertidor = Convertidores()

        TipoMovimiento.entries.forEach { tipo ->
            val texto = convertidor.desdeTipoMovimiento(tipo)

            convertidor.haciaTipoMovimiento(texto) shouldBe tipo
        }
    }

    test("los roles se convierten correctamente") {
        val convertidor = Convertidores()

        Rol.entries.forEach { rol ->
            val texto = convertidor.desdeRol(rol)

            convertidor.haciaRol(texto) shouldBe rol
        }
    }
})
