
package com.example.kaiju.repository

import com.example.kaiju.BuildConfig
import com.example.kaiju.model.ActualizarUsuarioRequest
import com.example.kaiju.model.ApiError
import com.example.kaiju.model.CrearUsuarioRequest
import com.example.kaiju.model.LoginRequest
import com.example.kaiju.model.LoginResponse
import com.example.kaiju.model.UsuarioDto
import com.example.kaiju.model.UsuarioOperacionResponse
import com.google.gson.Gson
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object UsuarioRemotoRepository {

    private val gson = Gson()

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

    private fun mensajeDeError(
        respuesta: Response<*>,
        porDefecto: String
    ): String {
        val cuerpo = respuesta.errorBody()?.string().orEmpty()

        val mensajeDelServidor = runCatching {
            gson.fromJson(cuerpo, ApiError::class.java)?.error
        }.getOrNull()

        return if (!mensajeDelServidor.isNullOrBlank()) {
            mensajeDelServidor
        } else {
            "$porDefecto (HTTP ${respuesta.code()})"
        }
    }

    suspend fun iniciarSesion(
        correo: String,
        password: String,
        servicio: UsuarioApiService = api
    ): LoginResponse {
        val respuesta = servicio.iniciarSesion(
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
                    403 -> "Usuario inhabilitado. Contacta al administrador para solicitar la reactivación de tu cuenta."
                    else -> "No se pudo iniciar sesión"
                }
            )
        }


        return respuesta.body()
            ?: throw IllegalStateException(
                "El servidor devolvió una respuesta vacía"
            )
    }

    suspend fun listarUsuarios(
        token: String,
        servicio: UsuarioApiService = api
    ): List<UsuarioDto> {
        val respuesta = servicio.listarUsuarios("Bearer $token")

        if (!respuesta.isSuccessful) {
            throw IllegalStateException(
                mensajeDeError(
                    respuesta,
                    "No se pudieron obtener los usuarios"
                )
            )
        }

        return respuesta.body().orEmpty()
    }

    suspend fun crearUsuario(
        token: String,
        datos: CrearUsuarioRequest,
        servicio: UsuarioApiService = api
    ): UsuarioOperacionResponse {
        val respuesta = servicio.crearUsuario(
            "Bearer $token",
            datos
        )

        if (!respuesta.isSuccessful) {
            throw IllegalStateException(
                mensajeDeError(respuesta, "No se pudo crear el usuario")
            )
        }

        return requireNotNull(respuesta.body())
    }

    suspend fun actualizarUsuario(
        token: String,
        id: Int,
        datos: ActualizarUsuarioRequest,
        servicio: UsuarioApiService = api
    ): UsuarioOperacionResponse {
        val respuesta = servicio.actualizarUsuario(
            "Bearer $token",
            id,
            datos
        )

        if (!respuesta.isSuccessful) {
            throw IllegalStateException(
                mensajeDeError(respuesta, "No se pudo actualizar el usuario")
            )
        }

        return requireNotNull(respuesta.body())
    }

    suspend fun eliminarUsuario(
        token: String,
        id: Int,
        servicio: UsuarioApiService = api
    ): UsuarioOperacionResponse {
        val respuesta = servicio.eliminarUsuario(
            "Bearer $token",
            id
        )

        if (!respuesta.isSuccessful) {
            throw IllegalStateException(
                mensajeDeError(respuesta, "No se pudo desactivar el usuario")
            )
        }

        return requireNotNull(respuesta.body())
    }

    suspend fun activarUsuario(
        token: String,
        id: Int,
        servicio: UsuarioApiService = api
    ): UsuarioOperacionResponse {
        val respuesta = servicio.activarUsuario(
            "Bearer $token",
            id
        )

        if (!respuesta.isSuccessful) {
            throw IllegalStateException(
                mensajeDeError(respuesta, "No se pudo activar el usuario")
            )
        }

        return requireNotNull(respuesta.body())
    }
}
