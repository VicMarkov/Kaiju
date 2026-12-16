
package com.example.kaiju

import com.example.kaiju.model.FiltroUsuarios
import com.example.kaiju.model.UsuarioDto
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class FiltroUsuariosSpec : FunSpec({

    val usuarios = listOf(
        UsuarioDto(
            id = 1,
            nombre = "Jose Ibarra",
            correo = "jose@kaiju.local",
            rol = "Administrador",
            activo = true
        ),
        UsuarioDto(
            id = 2,
            nombre = "Vicente Markov",
            correo = "vicente@kaiju.local",
            rol = "Vendedor",
            activo = true
        ),
        UsuarioDto(
            id = 3,
            nombre = "Camila Torres",
            correo = "camila@kaiju.local",
            rol = "Encargado de inventario",
            activo = false
        )
    )

    test("busqueda vacia devuelve todos los usuarios") {
        FiltroUsuarios.filtrar(
            usuarios, ""
        ) shouldBe usuarios
    }

    test("busqueda por nombre encuentra usuario") {
        val resultado = FiltroUsuarios.filtrar(
            usuarios, "Vicente"
        )

        resultado.map { it.id } shouldBe listOf(2)
    }

    test("busqueda por correo encuentra usuario") {
        val resultado = FiltroUsuarios.filtrar(
            usuarios, "camila@"
        )

        resultado.map { it.id } shouldBe listOf(3)
    }

    test("busqueda ignora mayusculas y minusculas") {
        val resultado = FiltroUsuarios.filtrar(
            usuarios, "JOSE"
        )

        resultado.map { it.id } shouldBe listOf(1)
    }

    test("busqueda sin coincidencias devuelve lista vacia") {
        val resultado = FiltroUsuarios.filtrar(
            usuarios, "desconocido"
        )

        resultado.isEmpty() shouldBe true
    }

    test("lista original vacia no produce resultados") {
        val resultado = FiltroUsuarios.filtrar(
            emptyList(), "jose"
        )

        resultado shouldBe emptyList()
    }
})
