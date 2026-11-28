package com.example.kaiju.repository

import com.example.kaiju.BuildConfig
import com.example.kaiju.model.ActualizarUsuarioRequest
import com.example.kaiju.model.CrearUsuarioRequest
import com.example.kaiju.model.LoginRequest
import com.example.kaiju.model.LoginResponse
import com.example.kaiju.model.UsuarioDto
import com.example.kaiju.model.UsuarioOperacionResponse
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object UsuarioRemotoRepository {

    private val api: UsuarioApiService by lazy {
        require(BuildConfig.KAIJU_BACKEND_URL.isNotBlank()) {
            "Configura KAIJU_BACKEND_URL en local.properties"
        }

        Retrofit.Builder()
            .baseUrl(BuildConfig.KAIJU_BACKEND_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(UsuarioApiService::class.java)
    }

    suspend fun iniciarSesion(
        correo: String,
        password: String
    ): LoginResponse {
        val respuesta = api.iniciarSesion(
            LoginRequest(
                correo = correo.trim(),
                password = password
            )
        )

        if (!respuesta.isSuccessful) {
            throw IllegalArgumentException(
                when (respuesta.code()) {
                    400 -> "Debes ingresar correo y contraseña"
                    401 -> "Credenciales incorrectas"
                    else -> "No se pudo iniciar sesión"
                }
            )
        }

        return respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )
    }

    suspend fun listarUsuarios(token: String): List<UsuarioDto> {
        val respuesta = api.listarUsuarios("Bearer $token")

        if (!respuesta.isSuccessful) {
            throw IllegalStateException(
                "No se pudieron obtener los usuarios: HTTP ${respuesta.code()}"
            )
        }

        return respuesta.body().orEmpty()
    }

    suspend fun crearUsuario(
        token: String,
        datos: CrearUsuarioRequest
    ): UsuarioOperacionResponse {
        val respuesta = api.crearUsuario("Bearer $token", datos)

        if (!respuesta.isSuccessful) {
            throw IllegalStateException(
                "No se pudo crear el usuario: HTTP ${respuesta.code()}"
            )
        }

        return requireNotNull(respuesta.body())
    }

    suspend fun actualizarUsuario(
        token: String,
        id: Int,
        datos: ActualizarUsuarioRequest
    ): UsuarioOperacionResponse {
        val respuesta = api.actualizarUsuario(
            "Bearer $token",
            id,
            datos
        )

        if (!respuesta.isSuccessful) {
            throw IllegalStateException(
                "No se pudo actualizar el usuario: HTTP ${respuesta.code()}"
            )
        }

        return requireNotNull(respuesta.body())
    }

    suspend fun eliminarUsuario(
        token: String,
        id: Int
    ): UsuarioOperacionResponse {
        val respuesta = api.eliminarUsuario("Bearer $token", id)

        if (!respuesta.isSuccessful) {
            throw IllegalStateException(
                "No se pudo desactivar el usuario: HTTP ${respuesta.code()}"
            )
        }

        return requireNotNull(respuesta.body())
    }

    suspend fun activarUsuario(
        token: String,
        id: Int
    ): UsuarioOperacionResponse {
        val respuesta = api.activarUsuario("Bearer $token", id)

        if (!respuesta.isSuccessful) {
            throw IllegalStateException(
                "No se pudo activar el usuario: HTTP ${respuesta.code()}"
            )
        }

        return requireNotNull(respuesta.body())
    }
}