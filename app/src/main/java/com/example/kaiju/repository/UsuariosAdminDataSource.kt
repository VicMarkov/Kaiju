
package com.example.kaiju.repository

import com.example.kaiju.model.ActualizarUsuarioRequest
import com.example.kaiju.model.CrearUsuarioRequest
import com.example.kaiju.model.UsuarioDto
import com.example.kaiju.model.UsuarioOperacionResponse

interface UsuariosAdminDataSource {

    suspend fun listarUsuarios(token: String): List<UsuarioDto>

    suspend fun crearUsuario(
        token: String,
        datos: CrearUsuarioRequest
    ): UsuarioOperacionResponse

    suspend fun actualizarUsuario(
        token: String,
        id: Int,
        datos: ActualizarUsuarioRequest
    ): UsuarioOperacionResponse

    suspend fun eliminarUsuario(
        token: String,
        id: Int
    ): UsuarioOperacionResponse

    suspend fun activarUsuario(
        token: String,
        id: Int
    ): UsuarioOperacionResponse
}

object UsuariosAdminRemoto : UsuariosAdminDataSource {

    override suspend fun listarUsuarios(token: String) =
        UsuarioRemotoRepository.listarUsuarios(token)

    override suspend fun crearUsuario(
        token: String,
        datos: CrearUsuarioRequest
    ) = UsuarioRemotoRepository.crearUsuario(token, datos)

    override suspend fun actualizarUsuario(
        token: String,
        id: Int,
        datos: ActualizarUsuarioRequest
    ) = UsuarioRemotoRepository.actualizarUsuario(token, id, datos)

    override suspend fun eliminarUsuario(
        token: String,
        id: Int
    ) = UsuarioRemotoRepository.eliminarUsuario(token, id)

    override suspend fun activarUsuario(
        token: String,
        id: Int
    ) = UsuarioRemotoRepository.activarUsuario(token, id)
}
