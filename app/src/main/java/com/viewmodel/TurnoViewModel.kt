
package com.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.model.Turno
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class TurnoViewModel : ViewModel() {

    private val _turnos =
        MutableStateFlow<List<Turno>>(emptyList())

    val turnos = _turnos.asStateFlow()

    var ultimoError: String = ""
        private set

    private val zonaHoraria =
        TimeZone.getTimeZone("America/Santiago")

    private fun formatoFecha(): SimpleDateFormat {

        return SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.US
        ).apply {
            isLenient = false
            timeZone = zonaHoraria
        }
    }

    private fun formatoHora(): SimpleDateFormat {

        return SimpleDateFormat(
            "HH:mm",
            Locale.US
        ).apply {
            isLenient = false
            timeZone = zonaHoraria
        }
    }

    private fun formatoFechaHora(): SimpleDateFormat {

        return SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.US
        ).apply {
            isLenient = false
            timeZone = zonaHoraria
        }
    }

    fun obtenerFechaActual(): String {

        return formatoFecha().format(Date())
    }

    fun obtenerHoraActual(): String {

        return formatoHora().format(Date())
    }

    private fun convertirFecha(fecha: String): Date? {

        if (!fecha.matches(Regex("[0-9]{2}/[0-9]{2}/[0-9]{4}"))) {
            return null
        }

        return try {

            val formato = formatoFecha()
            val resultado = formato.parse(fecha)

            if (
                resultado != null &&
                formato.format(resultado) == fecha
            ) {
                resultado
            } else {
                null
            }

        } catch (e: Exception) {

            null
        }
    }

    private fun convertirFechaHora(
        fecha: String,
        hora: String
    ): Date? {

        if (convertirFecha(fecha) == null) {
            return null
        }

        if (!hora.matches(Regex("[0-9]{2}:[0-9]{2}"))) {
            return null
        }

        return try {

            val formato = formatoFechaHora()
            val texto = "$fecha $hora"
            val resultado = formato.parse(texto)

            if (
                resultado != null &&
                formato.format(resultado) == texto
            ) {
                resultado
            } else {
                null
            }

        } catch (e: Exception) {

            null
        }
    }

    fun asignarTurno(
        correoObservador: String,
        acceso: String,
        fecha: String,
        horaInicio: String,
        horaFin: String
    ): Boolean {

        ultimoError = ""

        val correo = correoObservador
            .trim()
            .lowercase(Locale.ROOT)

        if (
            correo.isBlank() ||
            acceso.isBlank() ||
            fecha.isBlank() ||
            horaInicio.isBlank() ||
            horaFin.isBlank()
        ) {

            ultimoError = "Complete todos los campos"

            return false
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {

            ultimoError = "Ingrese un correo valido"

            return false
        }

        if (acceso !in listOf("A1", "A2", "A3", "A4")) {

            ultimoError = "Seleccione un acceso valido"

            return false
        }

        val fechaTurno = convertirFecha(fecha)

        if (fechaTurno == null) {

            ultimoError = "Fecha no valida"

            return false
        }

        val hoy = convertirFecha(obtenerFechaActual())!!

        if (fechaTurno.before(hoy)) {

            ultimoError =
                "No puede asignar turnos en fechas pasadas"

            return false
        }

        val inicio = convertirFechaHora(
            fecha,
            horaInicio
        )

        val fin = convertirFechaHora(
            fecha,
            horaFin
        )

        if (
            inicio == null ||
            fin == null ||
            !inicio.before(fin)
        ) {

            ultimoError =
                "El horario seleccionado no es valido"

            return false
        }

        if (!inicio.after(Date())) {

            ultimoError =
                "La hora de inicio debe ser futura"

            return false
        }

        val turnoSuperpuesto = _turnos.value.any { turno ->

            turno.activo &&
                    turno.correoObservador.equals(
                        correo,
                        ignoreCase = true
                    ) &&
                    turno.fecha == fecha &&
                    horaInicio < turno.horaFin &&
                    horaFin > turno.horaInicio
        }

        if (turnoSuperpuesto) {

            ultimoError =
                "El observador ya tiene un turno en ese horario"

            return false
        }

        val nuevoId = maxOf(
            System.currentTimeMillis(),
            (_turnos.value.maxOfOrNull { it.id } ?: 0L) + 1L
        )

        val nuevoTurno = Turno(
            id = nuevoId,
            correoObservador = correo,
            acceso = acceso,
            fecha = fecha,
            horaInicio = horaInicio,
            horaFin = horaFin,
            activo = true
        )

        _turnos.update { lista ->

            lista + nuevoTurno
        }

        return true
    }

    fun obtenerTurno(
        correoObservador: String,
        fecha: String,
        horaActual: String
    ): Turno? {

        val momento = convertirFechaHora(
            fecha,
            horaActual
        ) ?: return null

        return _turnos.value.find { turno ->

            val inicio = convertirFechaHora(
                turno.fecha,
                turno.horaInicio
            )

            val fin = convertirFechaHora(
                turno.fecha,
                turno.horaFin
            )

            turno.correoObservador.equals(
                correoObservador.trim(),
                ignoreCase = true
            ) &&
                    turno.activo &&
                    inicio != null &&
                    fin != null &&
                    !momento.before(inicio) &&
                    momento.before(fin)
        }
    }

    fun obtenerTurnoActual(
        correoObservador: String
    ): Turno? {

        return obtenerTurno(
            correoObservador = correoObservador,
            fecha = obtenerFechaActual(),
            horaActual = obtenerHoraActual()
        )
    }

    fun puedeRegistrar(
        correoObservador: String
    ): Boolean {

        return obtenerTurnoActual(
            correoObservador
        ) != null
    }

    fun obtenerAccesoAsignado(
        correoObservador: String
    ): String? {

        return obtenerTurnoActual(
            correoObservador
        )?.acceso
    }

    fun obtenerEstadoTurno(
        turno: Turno,
        ahora: Date = Date()
    ): String {

        if (!turno.activo) {

            return "Deshabilitado"
        }

        val inicio = convertirFechaHora(
            turno.fecha,
            turno.horaInicio
        )

        val fin = convertirFechaHora(
            turno.fecha,
            turno.horaFin
        )

        if (
            inicio == null ||
            fin == null ||
            !inicio.before(fin)
        ) {

            return "Horario invalido"
        }

        return when {

            ahora.before(inicio) ->
                "Proximo"

            !ahora.before(fin) ->
                "Finalizado"

            else ->
                "Vigente"
        }
    }

    fun obtenerTurnosObservador(
        correoObservador: String
    ): List<Turno> {

        if (correoObservador.isBlank()) {
            return emptyList()
        }

        return _turnos.value.filter { turno ->

            turno.correoObservador.equals(
                correoObservador.trim(),
                ignoreCase = true
            )

        }.sortedByDescending { turno ->

            convertirFechaHora(
                turno.fecha,
                turno.horaInicio
            )?.time ?: Long.MIN_VALUE
        }
    }

    fun filtrarTurnosObservador(
        correoObservador: String,
        fecha: String = "",
        acceso: String = "Todos",
        estado: String = "Todos",
        ahora: Date = Date()
    ): List<Turno> {

        return obtenerTurnosObservador(
            correoObservador
        ).filter { turno ->

            val coincideFecha =
                fecha.isBlank() ||
                        turno.fecha == fecha

            val coincideAcceso =
                acceso == "Todos" ||
                        turno.acceso == acceso

            val coincideEstado =
                estado == "Todos" ||
                        obtenerEstadoTurno(
                            turno,
                            ahora
                        ) == estado

            coincideFecha &&
                    coincideAcceso &&
                    coincideEstado
        }
    }

    fun desactivarTurno(id: Long) {

        _turnos.update { lista ->

            lista.map { turno ->

                if (turno.id == id) {

                    turno.copy(activo = false)

                } else {

                    turno
                }
            }
        }
    }
}


