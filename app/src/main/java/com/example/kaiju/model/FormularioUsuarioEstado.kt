package com.example.kaiju.model

data class FormularioUsuarioEstado(
    val nombre: String = "",
    val correo: String = "",
    val password: String = "",
    val rol: String = ""
)

data class FormularioUsuarioErrores(
    val nombre: String? = null,
    val correo: String? = null,
    val password: String? = null,
    val rol: String? = null
)
