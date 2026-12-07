package com.viewmodel

import android.app.Application
import android.content.Context
import android.util.Log
import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.data.RetrofitClient
import com.data.autorizacion
import com.model.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    private val preferencias = application.getSharedPreferences(
        "cuentas_demo",
        Context.MODE_PRIVATE
    )

    private var usuarioActual by mutableStateOf<Usuario?>(null)
    private var iniciandoSesion = false
    private var registrandoUsuario = false

    var gestionandoUsuario by mutableStateOf(false)
        private set

    var cargandoObservadores by mutableStateOf(false)
        private set

    var errorObservadores by mutableStateOf("")
        private set

    var listaObservadores by mutableStateOf<List<Usuario>>(emptyList())
        private set

    fun obtenerUsuarioActual(): Usuario? = usuarioActual

    fun obtenerRolActual(): Rol? {
        return if (_uiState.value.cambioContrasenaPendiente == false) {
            usuarioActual?.rol
        } else {
            null
        }
    }

    fun requiereCambioContrasena(): Boolean {
        return _uiState.value.cambioContrasenaPendiente == true
    }

    fun cargarObservadores() {
        if (cargandoObservadores) return
        if (obtenerRolActual() != Rol.SUPERVISOR) return

        cargandoObservadores = true
        errorObservadores = ""

        viewModelScope.launch {
            try {
                val token = autorizacion(getApplication())
                val response = RetrofitClient.authApi.getUsers(token)

                if (response.isSuccessful) {
                    val todosLosUsuarios = response.body() ?: emptyList()

                    listaObservadores = todosLosUsuarios.filter {
                        it.rol == Rol.OBSERVADOR
                    }
                } else {
                    errorObservadores = when (response.code()) {
                        401 -> "Sesion invalida o expirada"
                        403 -> "No tiene permisos"
                        else -> "No se pudo cargar la lista de observadores"
                    }

                    Log.e(
                        "API_USERS",
                        "Error del servidor: ${response.code()}"
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                errorObservadores = "Debe iniciar sesion"
            } catch (e: Exception) {
                errorObservadores = "Error de conexion al servidor"
                Log.e("API_USERS", "Error al cargar usuarios", e)
            } finally {
                cargandoObservadores = false
            }
        }
    }

    fun onUsuarioChange(valor: String) {
        if (iniciandoSesion) return

        _uiState.update {
            it.copy(
                usuario = valor,
                errorUsuario = null,
                errorContrasena = null,
                inicioExitoso = false,
                mensaje = ""
            )
        }
    }

    fun onContrasenaChange(valor: String) {
        if (iniciandoSesion) return

        _uiState.update {
            it.copy(
                contrasena = valor,
                errorUsuario = null,
                errorContrasena = null,
                inicioExitoso = false,
                mensaje = ""
            )
        }
    }

    fun iniciarSesion() {
        if (iniciandoSesion || usuarioActual != null) return

        val estado = _uiState.value
        val correo = estado.usuario.trim()
        val contrasena = estado.contrasena

        val errorCorreo = when {
            correo.isBlank() -> "Ingrese su correo"
            !Patterns.EMAIL_ADDRESS.matcher(correo).matches() ->
                "Ingrese un correo valido"
            else -> null
        }

        val errorClave = if (contrasena.isBlank()) {
            "Ingrese su contrasena"
        } else {
            null
        }

        if (errorCorreo != null || errorClave != null) {
            _uiState.update {
                it.copy(
                    errorUsuario = errorCorreo,
                    errorContrasena = errorClave,
                    inicioExitoso = false
                )
            }
            return
        }

        iniciandoSesion = true

        _uiState.update {
            it.copy(
                mensaje = "",
                errorUsuario = null,
                errorContrasena = null,
                inicioExitoso = false,
                cambioContrasenaPendiente = null,
                cambioContrasenaExitoso = false
            )
        }

        viewModelScope.launch {
            try {
                val response = RetrofitClient.authApi.login(
                    LoginRequest(correo, contrasena)
                )

                if (response.isSuccessful) {
                    val data = response.body()

                    if (data == null || data.token.isBlank()) {
                        mostrarErrorLogin("Respuesta invalida del servidor")
                        return@launch
                    }

                    val rolUsuario = when (data.rol) {
                        "SUPERVISOR" -> Rol.SUPERVISOR
                        "OBSERVADOR" -> Rol.OBSERVADOR
                        else -> null
                    }

                    if (rolUsuario == null) {
                        mostrarErrorLogin("Rol de usuario no valido")
                        return@launch
                    }

                    val cambioPendiente = data.cambioContrasenaPendiente

                    if (cambioPendiente == null) {
                        mostrarErrorLogin(
                            "El servidor no informo el estado de la contrasena"
                        )
                        return@launch
                    }

                    preferencias.edit()
                        .putString("jwt_token", data.token)
                        .putString("user_correo", data.correo)
                        .putString("user_rol", data.rol)
                        .putBoolean(
                            "cambio_contrasena_pendiente",
                            cambioPendiente
                        )
                        .apply()

                    usuarioActual = Usuario(
                        id = 0,
                        nombre = if (rolUsuario == Rol.SUPERVISOR) {
                            "Supervisor"
                        } else {
                            "Observador"
                        },
                        correo = data.correo,
                        contrasena = "",
                        rol = rolUsuario,
                        cambioContrasenaPendiente = cambioPendiente
                    )

                    _uiState.update {
                        it.copy(
                            contrasena = "",
                            inicioExitoso = true,
                            errorUsuario = null,
                            errorContrasena = null,
                            cambioContrasenaPendiente = cambioPendiente,
                            mensaje = if (cambioPendiente) {
                                "Debe cambiar su contrasena temporal"
                            } else {
                                "Bienvenido a Rincon Sur"
                            }
                        )
                    }
                } else {
                    when (response.code()) {
                        401, 403 -> {
                            _uiState.update {
                                it.copy(
                                    inicioExitoso = false,
                                    errorUsuario = " ",
                                    errorContrasena = " ",
                                    mensaje = "Credenciales incorrectas"
                                )
                            }
                        }

                        429 -> mostrarErrorLogin(
                            "Demasiados intentos. Intente mas tarde"
                        )

                        else -> mostrarErrorLogin(
                            "No se pudo iniciar sesion"
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                mostrarErrorLogin("Error de conexion al servidor")
            } finally {
                iniciandoSesion = false
            }
        }
    }

    private fun mostrarErrorLogin(mensaje: String) {
        usuarioActual = null
        preferencias.edit().clear().apply()

        _uiState.update {
            it.copy(
                inicioExitoso = false,
                cambioContrasenaPendiente = null,
                mensaje = mensaje
            )
        }
    }

    fun validarContrasena(contrasena: String): Boolean {
        return contrasena.length >= 8 &&
                contrasena.any { it.isUpperCase() } &&
                contrasena.any { it.isLowerCase() } &&
                contrasena.any { it.isDigit() } &&
                contrasena.any {
                    !it.isLetterOrDigit() && !it.isWhitespace()
                }
    }

    fun cambiarClaveInicial(
        contrasenaActual: String,
        nuevaContrasena: String,
        repetirContrasena: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (_uiState.value.cambiandoContrasena) return

        if (usuarioActual == null || !requiereCambioContrasena()) {
            onResult(false, "No existe un cambio de contrasena pendiente")
            return
        }

        if (contrasenaActual.isBlank()) {
            onResult(false, "Ingrese su contrasena temporal")
            return
        }

        if (!validarContrasena(nuevaContrasena)) {
            onResult(
                false,
                "La contrasena no cumple los requisitos de seguridad"
            )
            return
        }

        if (nuevaContrasena != repetirContrasena) {
            onResult(false, "Las contrasenas no coinciden")
            return
        }

        if (contrasenaActual == nuevaContrasena) {
            onResult(
                false,
                "La nueva contrasena debe ser diferente de la temporal"
            )
            return
        }

        _uiState.update {
            it.copy(
                cambiandoContrasena = true,
                cambioContrasenaExitoso = false
            )
        }

        val correoActual = usuarioActual?.correo.orEmpty()

        cambiarContrasena(
            contrasenaActual,
            nuevaContrasena
        ) { exito, mensaje ->

            if (exito) {
                cerrarSesion()

                _uiState.value = LoginUiState(
                    usuario = correoActual,
                    cambioContrasenaExitoso = true,
                    mensaje = "Contrasena actualizada. Inicie sesion nuevamente"
                )

                onResult(true, "Contrasena actualizada correctamente")
            } else {
                _uiState.update {
                    it.copy(
                        cambiandoContrasena = false,
                        cambioContrasenaExitoso = false
                    )
                }

                onResult(false, mensaje)
            }
        }
    }

    fun solicitarCodigoRecuperacion(
        correo: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val correoValido = correo.trim()

        if (!Patterns.EMAIL_ADDRESS.matcher(correoValido).matches()) {
            onResult(false, "Ingrese un correo valido")
            return
        }

        viewModelScope.launch {
            try {
                val response = RetrofitClient.authApi.solicitarCodigo(
                    SolicitarCodigoRequest(correoValido)
                )

                if (response.isSuccessful) {
                    onResult(
                        true,
                        "Si el correo esta registrado, recibira un codigo de recuperacion"
                    )
                } else {
                    val mensaje = when (response.code()) {
                        429 -> "Demasiadas solicitudes. Intente mas tarde"
                        else -> "No se pudo procesar la solicitud"
                    }

                    onResult(false, mensaje)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onResult(false, "Error de conexion al servidor")
            }
        }
    }

    fun restablecerContrasena(
        correo: String,
        codigo: String,
        nuevaContrasena: String,
        repetirContrasena: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val correoValido = correo.trim()

        if (!Patterns.EMAIL_ADDRESS.matcher(correoValido).matches()) {
            onResult(false, "Ingrese un correo valido")
            return
        }

        if (!codigo.matches(Regex("[0-9]{6}"))) {
            onResult(false, "Ingrese un codigo de 6 digitos")
            return
        }

        if (!validarContrasena(nuevaContrasena)) {
            onResult(
                false,
                "La contrasena no cumple los requisitos de seguridad"
            )
            return
        }

        if (nuevaContrasena != repetirContrasena) {
            onResult(false, "Las contrasenas no coinciden")
            return
        }

        viewModelScope.launch {
            try {
                val response = RetrofitClient.authApi.restablecerContrasena(
                    RestablecerContrasenaRequest(
                        correo = correoValido,
                        codigo = codigo,
                        nuevaContrasena = nuevaContrasena
                    )
                )

                if (response.isSuccessful) {
                    _uiState.value = LoginUiState(
                        usuario = correoValido
                    )

                    onResult(true, "Contrasena actualizada correctamente")
                } else {
                    val mensaje = when (response.code()) {
                        400, 401, 403 -> "Codigo invalido o expirado"
                        429 -> "Demasiados intentos. Intente mas tarde"
                        else -> "No se pudo restablecer la contrasena"
                    }

                    onResult(false, mensaje)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                onResult(false, "Error de conexion al servidor")
            }
        }
    }

    fun recuperarContrasena(
        correo: String,
        nuevaContrasena: String,
        onResult: (Boolean, String) -> Unit
    ) {
        onResult(false, "Debe utilizar un codigo de recuperacion")
    }

    fun cambiarContrasena(
        contrasenaActual: String,
        nuevaContrasena: String,
        onResult: (Boolean, String) -> Unit
    ) {
        if (contrasenaActual.isBlank()) {
            onResult(false, "Ingrese su contrasena actual")
            return
        }

        if (!validarContrasena(nuevaContrasena)) {
            onResult(
                false,
                "La contrasena no cumple los requisitos de seguridad"
            )
            return
        }

        if (contrasenaActual == nuevaContrasena) {
            onResult(
                false,
                "La nueva contrasena debe ser diferente de la actual"
            )
            return
        }

        viewModelScope.launch {
            try {
                val token = autorizacion(getApplication())

                val response = RetrofitClient.authApi.cambiarContrasena(
                    token,
                    CambiarContrasenaRequest(
                        contrasenaActual = contrasenaActual,
                        nuevaContrasena = nuevaContrasena
                    )
                )

                if (response.isSuccessful) {
                    onResult(true, "Contrasena actualizada correctamente")
                } else {
                    val mensaje = when (response.code()) {
                        400 -> "No se pudo validar la contrasena actual"
                        401 -> "Sesion invalida o expirada"
                        403 -> "No se pudo autorizar el cambio"
                        404 -> "Servicio de cambio de contrasena no disponible"
                        429 -> "Demasiados intentos. Intente mas tarde"
                        else -> "No se pudo actualizar la contrasena"
                    }

                    onResult(false, mensaje)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                onResult(false, "Debe iniciar sesion")
            } catch (e: Exception) {
                onResult(false, "Error de conexion al servidor")
            }
        }
    }

    fun registrarUsuario(
        request: CrearUsuarioRequest,
        onResult: (Boolean, String) -> Unit
    ) {
        if (registrandoUsuario) {
            onResult(false, "Ya existe un registro en proceso")
            return
        }

        if (obtenerRolActual() != Rol.SUPERVISOR) {
            onResult(false, "Solo el supervisor puede registrar usuarios")
            return
        }

        if (
            request.rut.isBlank() ||
            request.nombres.isBlank() ||
            request.apellidos.isBlank() ||
            request.correo.isBlank() ||
            request.telefono.isBlank() ||
            request.direccion.isBlank()
        ) {
            onResult(false, "Todos los campos son obligatorios")
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(request.correo.trim()).matches()) {
            onResult(false, "Ingrese un correo valido")
            return
        }

        if (request.rol != "OBSERVADOR") {
            onResult(false, "Rol no permitido")
            return
        }

        registrandoUsuario = true

        viewModelScope.launch {
            try {
                val token = autorizacion(getApplication())

                val response = RetrofitClient.authApi.crearUsuario(
                    token,
                    request
                )

                if (response.isSuccessful) {
                    cargarObservadores()
                    onResult(true, "Usuario registrado correctamente")
                } else {
                    onResult(false, obtenerMensajeError(response.code()))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                onResult(false, "Debe iniciar sesion")
            } catch (e: Exception) {
                onResult(false, "Error de conexion al servidor")
            } finally {
                registrandoUsuario = false
            }
        }
    }

    fun cambiarEstadoUsuario(
        id: Long,
        activo: Boolean,
        onResult: (Boolean, String) -> Unit
    ) {
        if (gestionandoUsuario) {
            onResult(false, "Existe una operacion en proceso")
            return
        }

        if (obtenerRolActual() != Rol.SUPERVISOR) {
            onResult(false, "No tiene permisos")
            return
        }

        val usuario = listaObservadores.find {
            it.id == id
        }

        if (id <= 0 || usuario == null) {
            onResult(false, "Usuario no valido")
            return
        }

        gestionandoUsuario = true

        viewModelScope.launch {
            try {
                val token = autorizacion(getApplication())

                val response = RetrofitClient.authApi.cambiarEstadoUsuario(
                    token,
                    id,
                    CambiarEstadoUsuarioRequest(activo = activo)
                )

                if (response.isSuccessful) {
                    listaObservadores = listaObservadores.map {
                        if (it.id == id) {
                            it.copy(activo = activo)
                        } else {
                            it
                        }
                    }

                    cargarObservadores()

                    val mensaje = if (activo) {
                        "Usuario habilitado correctamente"
                    } else {
                        "Usuario deshabilitado correctamente"
                    }

                    onResult(true, mensaje)
                } else {
                    onResult(false, obtenerMensajeError(response.code()))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                onResult(false, "Debe iniciar sesion")
            } catch (e: Exception) {
                onResult(false, "Error de conexion al servidor")
            } finally {
                gestionandoUsuario = false
            }
        }
    }

    fun actualizarUsuario(
        id: Long,
        request: ActualizarUsuarioRequest,
        onResult: (Boolean, String) -> Unit
    ) {
        if (gestionandoUsuario) {
            onResult(false, "Existe una operacion en proceso")
            return
        }

        if (obtenerRolActual() != Rol.SUPERVISOR) {
            onResult(false, "No tiene permisos")
            return
        }

        if (id <= 0 || listaObservadores.none { it.id == id }) {
            onResult(false, "Usuario no valido")
            return
        }

        if (
            request.rut.isBlank() ||
            request.nombres.isBlank() ||
            request.apellidos.isBlank() ||
            request.correo.isBlank() ||
            request.telefono.isBlank() ||
            request.direccion.isBlank()
        ) {
            onResult(false, "Todos los campos son obligatorios")
            return
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(request.correo.trim()).matches()) {
            onResult(false, "Ingrese un correo valido")
            return
        }

        gestionandoUsuario = true

        viewModelScope.launch {
            try {
                val token = autorizacion(getApplication())

                val response = RetrofitClient.authApi.actualizarUsuario(
                    token,
                    id,
                    request
                )

                if (response.isSuccessful) {
                    listaObservadores = listaObservadores.map {
                        if (it.id == id) {
                            it.copy(
                                rut = request.rut,
                                nombre = "${request.nombres} ${request.apellidos}",
                                nombres = request.nombres,
                                apellidos = request.apellidos,
                                correo = request.correo,
                                telefono = request.telefono,
                                direccion = request.direccion
                            )
                        } else {
                            it
                        }
                    }

                    cargarObservadores()
                    onResult(true, "Datos actualizados correctamente")
                } else {
                    onResult(false, obtenerMensajeError(response.code()))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                onResult(false, "Debe iniciar sesion")
            } catch (e: Exception) {
                onResult(false, "Error de conexion al servidor")
            } finally {
                gestionandoUsuario = false
            }
        }
    }

    private fun obtenerMensajeError(codigo: Int): String {
        return when (codigo) {
            400 -> "Los datos ingresados no son validos"
            401 -> "Sesion invalida o expirada"
            403 -> "No tiene permisos"
            404 -> "Usuario o servicio no disponible"
            409 -> "Existe un conflicto con los datos registrados"
            429 -> "Demasiadas solicitudes"
            500 -> "Error interno del servidor"
            503 -> "Servicio temporalmente no disponible"
            else -> "No se pudo completar la operacion"
        }
    }

    fun crearNuevoObservador(
        correo: String,
        contrasena: String,
        onResult: (Boolean) -> Unit
    ) {
        onResult(false)
    }

    fun modificarContrasenaObservador(
        correo: String,
        nuevaContrasena: String,
        onResult: (Boolean) -> Unit
    ) {
        onResult(false)
    }

    fun eliminarUsuario(
        correo: String,
        onResult: (Boolean) -> Unit
    ) {
        onResult(false)
    }

    fun cerrarSesion() {
        usuarioActual = null
        listaObservadores = emptyList()
        errorObservadores = ""
        preferencias.edit().clear().apply()
        _uiState.value = LoginUiState()
    }
}