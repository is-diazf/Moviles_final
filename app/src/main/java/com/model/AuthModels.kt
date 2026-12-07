
package com.model

data class LoginRequest(
    val correo: String,
    val contrasena: String
)

data class LoginResponse(
    val token: String,
    val rol: String,
    val correo: String,
    val cambioContrasenaPendiente: Boolean? = null
)

data class RegisterRequest(
    val correo: String,
    val contrasena: String,
    val rol: String = "OBSERVADOR"
)

data class RecoverRequest(
    val correo: String,
    val nuevaContrasena: String
)

data class SolicitarCodigoRequest(
    val correo: String
)

data class RestablecerContrasenaRequest(
    val correo: String,
    val codigo: String,
    val nuevaContrasena: String
)

data class CambiarContrasenaRequest(
    val contrasenaActual: String,
    val nuevaContrasena: String
)

data class CrearUsuarioRequest(
    val rut: String,
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val telefono: String,
    val direccion: String,
    val rol: String = "OBSERVADOR"
)

data class CambiarEstadoUsuarioRequest(
    val activo: Boolean
)

data class ActualizarUsuarioRequest(
    val rut: String,
    val nombres: String,
    val apellidos: String,
    val correo: String,
    val telefono: String,
    val direccion: String
)


