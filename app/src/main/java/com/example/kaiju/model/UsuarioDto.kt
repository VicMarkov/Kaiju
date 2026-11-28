package com.example.kaiju.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val correo: String,
    val password: String
)

data class UsuarioDto(
    val id: Int,
    val nombre: String,
    val correo: String,
    val rol: String,
    @SerializedName("rol_id")
    val rolId: Int? = null,
    val activo: Boolean? = null
)

data class LoginResponse(
    val mensaje: String,
    val token: String,
    val usuario: UsuarioDto
)

data class CrearUsuarioRequest(
    val nombre: String,
    val correo: String,
    val password: String,
    @SerializedName("rol_id")
    val rolId: Int
)

data class ActualizarUsuarioRequest(
    val nombre: String? = null,
    val correo: String? = null,
    @SerializedName("rol_id")
    val rolId: Int? = null
)

data class UsuarioOperacionResponse(
    val mensaje: String,
    val usuario: UsuarioDto
)

data class ApiError(
    val error: String
)