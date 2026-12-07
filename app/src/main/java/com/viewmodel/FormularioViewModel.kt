
package com.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.data.Registro
import com.data.RetrofitClient
import com.data.autorizacion
import com.model.ClasificacionCliente
import com.model.FormularioUiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class FormularioViewModel(application: Application) :
    AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(FormularioUiState())

    val uiState: StateFlow<FormularioUiState> = _uiState.asStateFlow()

    private var correoObservador = ""

    private var guardando = false

    fun establecerObservador(correo: String) {
        correoObservador = correo
    }

    fun onAccesoChange(valor: String) {

        if (guardando) return

        _uiState.update {
            it.copy(
                acceso = valor,
                errorAcceso = null,
                mensaje = "",
                registroExitoso = false
            )
        }
    }

    fun onClasificacionChange(valor: ClasificacionCliente) {

        if (guardando) return

        _uiState.update {
            it.copy(
                clasificacion = valor,
                errorClasificacion = null,
                mensaje = "",
                registroExitoso = false
            )
        }
    }

    fun onRangoEtarioChange(valor: String) {

        if (guardando) return

        _uiState.update {
            it.copy(
                rangoEtario = valor,
                errorRangoEtario = null,
                mensaje = "",
                registroExitoso = false
            )
        }
    }

    fun onTipoCompaniaChange(valor: String) {

        if (guardando) return

        _uiState.update {
            it.copy(
                tipoCompania = valor,
                errorTipoCompania = null,
                mensaje = "",
                registroExitoso = false
            )
        }
    }

    fun onComprasOtraTiendaChange(valor: Boolean) {

        if (guardando) return

        _uiState.update {
            it.copy(
                comprasOtraTienda = valor,
                mensaje = "",
                registroExitoso = false
            )
        }
    }

    fun validarFormulario(): Boolean {

        val estado = _uiState.value

        val errorAcceso =
            if (estado.acceso !in listOf("A1", "A2", "A3", "A4")) {
                "Debe seleccionar un acceso valido"
            } else null

        val errorClasificacion =
            if (estado.clasificacion == null) {
                "Debe seleccionar una clasificacion"
            } else null

        val errorRangoEtario =
            if (estado.rangoEtario.isBlank()) {
                "Debe seleccionar un rango etario"
            } else null

        val errorTipoCompania =
            if (estado.tipoCompania.isBlank()) {
                "Debe seleccionar el tipo de compania"
            } else null

        _uiState.update {
            it.copy(
                errorAcceso = errorAcceso,
                errorClasificacion = errorClasificacion,
                errorRangoEtario = errorRangoEtario,
                errorTipoCompania = errorTipoCompania
            )
        }

        return errorAcceso == null &&
                errorClasificacion == null &&
                errorRangoEtario == null &&
                errorTipoCompania == null
    }

    fun guardarObservacion() {

        if (guardando) return

        if (!validarFormulario()) {

            mostrarError("Complete los campos obligatorios")

            return
        }

        if (correoObservador.isBlank()) {

            mostrarError("No se ha identificado al observador")

            return
        }

        val estado = _uiState.value

        val clasificacion = estado.clasificacion ?: return

        val ahora = Date()

        val fechaActual = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        ).format(ahora)

        val horaActual = SimpleDateFormat(
            "HH:mm:ss",
            Locale.getDefault()
        ).format(ahora)

        val registro = Registro(
            acceso = estado.acceso,
            clasificacion = clasificacion.etiqueta,
            rangoEtario = estado.rangoEtario,
            tipoCompania = estado.tipoCompania,
            comprasOtraTienda = estado.comprasOtraTienda,
            fecha = fechaActual,
            hora = horaActual,
            observador = correoObservador
        )

        guardando = true

        _uiState.update {
            it.copy(
                mensaje = "Guardando observacion...",
                registroExitoso = false
            )
        }

        viewModelScope.launch {

            try {

                val token = autorizacion(getApplication())

                val response = RetrofitClient.registrosApi
                    .guardarRegistro(token, registro)

                if (response.isSuccessful) {

                    _uiState.value = FormularioUiState(
                        mensaje = "Observacion guardada correctamente",
                        registroExitoso = true
                    )

                } else {

                    val mensaje = when (response.code()) {

                        400 -> "Los datos ingresados no son validos"

                        401 -> "Sesion expirada. Inicie sesion nuevamente"

                        403 -> "No tiene permisos para registrar"

                        404 -> "Servicio de registros no encontrado"

                        500 -> "Error interno del servidor"

                        503 -> "Servicio no disponible"

                        else -> "Error del servidor: ${response.code()}"
                    }

                    mostrarError(mensaje)
                }

            } catch (e: CancellationException) {

                throw e

            } catch (e: IllegalArgumentException) {

                mostrarError("No existe una sesion activa")

            } catch (e: Exception) {

                mostrarError("Error de conexion con el servidor")

            } finally {

                guardando = false
            }
        }
    }

    private fun mostrarError(mensaje: String) {

        _uiState.update {
            it.copy(
                mensaje = mensaje,
                registroExitoso = false
            )
        }
    }

    fun limpiarFormulario() {

        if (guardando) return

        _uiState.value = FormularioUiState()
    }
}

