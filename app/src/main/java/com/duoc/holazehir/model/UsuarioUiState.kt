package com.duoc.holazehir.model

import androidx.annotation.StringRes

// Modelo principal que representa el estado del formulario del usuario
data class UsuarioUiState(
    val nombre: String = "",
    val correo: String = "",
    val clave: String = "",
    val aceptaTerminos: Boolean = false,
    val errores: UsuarioErrores = UsuarioErrores()
)

// Modelo que almacena posibles errores individuales del formulario
// (IDs de recursos de texto, para que se muestren en el idioma de la app)
data class UsuarioErrores(
    @StringRes val nombre: Int? = null,
    @StringRes val correo: Int? = null,
    @StringRes val clave: Int? = null
)