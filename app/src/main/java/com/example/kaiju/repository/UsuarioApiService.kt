package com.example.kaiju.repository

import com.example.kaiju.model.ActualizarUsuarioRequest
import com.example.kaiju.model.CrearUsuarioRequest
import com.example.kaiju.model.LoginRequest
import com.example.kaiju.model.LoginResponse
import com.example.kaiju.model.UsuarioDto
import com.example.kaiju.model.UsuarioOperacionResponse

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UsuarioApiService {

    @POST("api/v1/auth/login")
    suspend fun iniciarSesion(
        @Body datos: LoginRequest
    ): Response<LoginResponse>

    @GET("api/v1/usuarios")
    suspend fun listarUsuarios(
        @Header("Authorization") token: String
    ): Response<List<UsuarioDto>>

    @POST("api/v1/usuarios")
    suspend fun crearUsuario(
        @Header("Authorization") token: String,
        @Body usuario: CrearUsuarioRequest
    ): Response<UsuarioOperacionResponse>

    @PUT("api/v1/usuarios/{id}")
    suspend fun actualizarUsuario(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body datos: ActualizarUsuarioRequest
    ): Response<UsuarioOperacionResponse>

    @DELETE("api/v1/usuarios/{id}")
    suspend fun eliminarUsuario(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<UsuarioOperacionResponse>

    @PATCH("api/v1/usuarios/{id}/activar")
    suspend fun activarUsuario(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<UsuarioOperacionResponse>
}