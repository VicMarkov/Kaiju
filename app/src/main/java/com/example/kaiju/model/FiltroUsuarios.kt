
package com.example.kaiju.model

object FiltroUsuarios {

    fun filtrar(
        usuarios: List<UsuarioDto>,
        busqueda: String
    ): List<UsuarioDto> {
        if (busqueda.isBlank()) return usuarios

        return usuarios.filter { usuario ->
            usuario.nombre.contains(
                busqueda,
                ignoreCase = true
            ) || usuario.correo.contains(
                busqueda,
                ignoreCase = true
            )
        }
    }
}
