
package com.model

data class Usuario(
    val id: Long,
    val nombre: String? = null,
    val correo: String,
    val contrasena: String = "",
    val rol: Rol,
    val rut: String? = null,
    val nombres: String? = null,
    val apellidos: String? = null,
    val telefono: String? = null,
    val direccion: String? = null,
    val activo: Boolean? = null,
    val cambioContrasenaPendiente: Boolean? = null
)
