
package com.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.model.Turno
import com.viewmodel.TurnoViewModel
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun AsignarTurnoScreen(
    onVolver: () -> Unit,
    viewModel: TurnoViewModel = viewModel()
) {

    val context = LocalContext.current

    val turnos by viewModel.turnos.collectAsState()

    var correo by remember { mutableStateOf("") }

    var acceso by remember { mutableStateOf("") }

    var fecha by remember { mutableStateOf("") }

    var horaInicio by remember { mutableStateOf("") }

    var horaFin by remember { mutableStateOf("") }

    var mensaje by remember { mutableStateOf("") }

    var guardadoExitoso by remember {
        mutableStateOf(false)
    }

    var turnoSeleccionado by remember {
        mutableStateOf<Turno?>(null)
    }

    var ahora by remember {
        mutableStateOf(Date())
    }

    val zonaHoraria =
        TimeZone.getTimeZone("America/Santiago")

    LaunchedEffect(Unit) {

        while (true) {

            ahora = Date()

            delay(1000L)
        }
    }

    fun limpiarFormulario() {

        correo = ""
        acceso = ""
        fecha = ""
        horaInicio = ""
        horaFin = ""
    }

    fun seleccionarHora(
        alSeleccionar: (String) -> Unit
    ) {

        val calendario =
            Calendar.getInstance(zonaHoraria)

        TimePickerDialog(
            context,
            { _, hora, minuto ->

                alSeleccionar(
                    String.format(
                        Locale.US,
                        "%02d:%02d",
                        hora,
                        minuto
                    )
                )
            },
            calendario.get(Calendar.HOUR_OF_DAY),
            calendario.get(Calendar.MINUTE),
            true
        ).show()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Asignar turno",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            "Asignacion de horarios para observadores"
        )

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = correo,
                    onValueChange = {

                        correo = it
                        mensaje = ""
                    },
                    label = {
                        Text("Correo del observador")
                    },
                    placeholder = {
                        Text("observador@correo.cl")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Seleccionar acceso")

                Row(
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    listOf(
                        "A1",
                        "A2",
                        "A3",
                        "A4"
                    ).forEach { opcion ->

                        if (acceso == opcion) {

                            Button(
                                onClick = {

                                    acceso = opcion
                                    mensaje = ""
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(4.dp)
                            ) {

                                Text(opcion)
                            }

                        } else {

                            OutlinedButton(
                                onClick = {

                                    acceso = opcion
                                    mensaje = ""
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(4.dp)
                            ) {

                                Text(opcion)
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {

                        val calendario =
                            Calendar.getInstance(zonaHoraria)

                        val selector = DatePickerDialog(
                            context,
                            { _, anio, mes, dia ->

                                fecha = String.format(
                                    Locale.US,
                                    "%02d/%02d/%04d",
                                    dia,
                                    mes + 1,
                                    anio
                                )

                                mensaje = ""
                            },
                            calendario.get(Calendar.YEAR),
                            calendario.get(Calendar.MONTH),
                            calendario.get(Calendar.DAY_OF_MONTH)
                        )

                        val fechaMinima =
                            Calendar.getInstance().apply {

                                set(
                                    calendario.get(Calendar.YEAR),
                                    calendario.get(Calendar.MONTH),
                                    calendario.get(Calendar.DAY_OF_MONTH),
                                    0,
                                    0,
                                    0
                                )

                                set(Calendar.MILLISECOND, 0)
                            }

                        selector.datePicker.minDate =
                            fechaMinima.timeInMillis

                        selector.show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (fecha.isBlank()) {

                            "Seleccionar fecha"

                        } else {

                            "Fecha: $fecha"
                        }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    OutlinedButton(
                        onClick = {

                            seleccionarHora {

                                horaInicio = it
                                mensaje = ""
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            if (horaInicio.isBlank()) {

                                "Hora inicio"

                            } else {

                                "Inicio: $horaInicio"
                            }
                        )
                    }

                    OutlinedButton(
                        onClick = {

                            seleccionarHora {

                                horaFin = it
                                mensaje = ""
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            if (horaFin.isBlank()) {

                                "Hora termino"

                            } else {

                                "Termino: $horaFin"
                            }
                        )
                    }
                }

                Button(
                    onClick = {

                        val guardado = viewModel.asignarTurno(
                            correoObservador = correo,
                            acceso = acceso,
                            fecha = fecha,
                            horaInicio = horaInicio,
                            horaFin = horaFin
                        )

                        guardadoExitoso = guardado

                        if (guardado) {

                            mensaje =
                                "Turno asignado temporalmente"

                            limpiarFormulario()

                        } else {

                            mensaje = viewModel.ultimoError
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Asignar turno")
                }

                OutlinedButton(
                    onClick = {

                        limpiarFormulario()
                        mensaje = ""
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Limpiar formulario")
                }

                if (mensaje.isNotBlank()) {

                    Text(
                        text = mensaje,
                        color = if (guardadoExitoso) {

                            MaterialTheme.colorScheme.primary

                        } else {

                            MaterialTheme.colorScheme.error
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        HorizontalDivider()

        Text(
            text = "Turnos asignados (${turnos.size})",
            style = MaterialTheme.typography.titleLarge
        )

        if (turnos.isEmpty()) {

            Text(
                text = "No hay turnos asignados",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        turnos.asReversed().forEach { turno ->

            val estado = viewModel.obtenerEstadoTurno(
                turno,
                ahora
            )

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = turno.correoObservador,
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text("Acceso: ${turno.acceso}")

                    Text("Fecha: ${turno.fecha}")

                    Text(
                        "Horario: ${turno.horaInicio} - ${turno.horaFin}"
                    )

                    Text(
                        text = "Estado: $estado",
                        color = when (estado) {

                            "Vigente" ->
                                MaterialTheme.colorScheme.primary

                            "Proximo" ->
                                MaterialTheme.colorScheme.tertiary

                            "Deshabilitado",
                            "Horario invalido" ->
                                MaterialTheme.colorScheme.error

                            else ->
                                MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )

                    if (
                        turno.activo &&
                        estado in listOf("Proximo", "Vigente")
                    ) {

                        HorizontalDivider()

                        TextButton(
                            onClick = {

                                turnoSeleccionado = turno
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                text = "Desactivar turno",
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Volver al menu")
        }
    }

    turnoSeleccionado?.let { turno ->

        AlertDialog(
            onDismissRequest = {

                turnoSeleccionado = null
            },
            title = {

                Text("Desactivar turno")
            },
            text = {

                Text(
                    "Desea desactivar el turno de ${turno.correoObservador} del dia ${turno.fecha} en el acceso ${turno.acceso}?"
                )
            },
            confirmButton = {

                Button(
                    onClick = {

                        viewModel.desactivarTurno(turno.id)

                        turnoSeleccionado = null

                        guardadoExitoso = true

                        mensaje = "Turno desactivado temporalmente"
                    }
                ) {

                    Text("Confirmar")
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        turnoSeleccionado = null
                    }
                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

