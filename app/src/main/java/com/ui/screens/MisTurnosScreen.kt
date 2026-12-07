
package com.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.viewmodel.TurnoViewModel
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun MisTurnosScreen(
    correoObservador: String,
    viewModel: TurnoViewModel,
    onVolver: () -> Unit
) {

    val context = LocalContext.current

    val turnos by viewModel.turnos.collectAsState()

    var fechaFiltro by remember {
        mutableStateOf("")
    }

    var accesoFiltro by remember {
        mutableStateOf("Todos")
    }

    var estadoFiltro by remember {
        mutableStateOf("Todos")
    }

    var ahora by remember {
        mutableStateOf(Date())
    }

    LaunchedEffect(Unit) {

        while (true) {

            ahora = Date()

            delay(1000L)
        }
    }

    val misTurnos = remember(
        turnos,
        correoObservador
    ) {

        viewModel.obtenerTurnosObservador(
            correoObservador
        )
    }

    val turnosFiltrados = remember(
        turnos,
        correoObservador,
        fechaFiltro,
        accesoFiltro,
        estadoFiltro,
        ahora
    ) {

        viewModel.filtrarTurnosObservador(
            correoObservador = correoObservador,
            fecha = fechaFiltro,
            acceso = accesoFiltro,
            estado = estadoFiltro,
            ahora = ahora
        )
    }

    val turnoActual = misTurnos.firstOrNull {

        viewModel.obtenerEstadoTurno(
            it,
            ahora
        ) == "Vigente"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        Text(
            text = "Mis turnos",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = correoObservador,
            style = MaterialTheme.typography.bodyMedium
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = if (turnoActual != null) {

                    MaterialTheme.colorScheme.primaryContainer

                } else {

                    MaterialTheme.colorScheme.surfaceVariant
                }
            )
        ) {

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = "Turno actual",
                    style = MaterialTheme.typography.titleMedium
                )

                if (turnoActual != null) {

                    Text("Acceso asignado: ${turnoActual.acceso}")

                    Text(
                        "Horario: ${turnoActual.horaInicio} - ${turnoActual.horaFin}"
                    )

                    Text(
                        text = "Turno vigente",
                        color = MaterialTheme.colorScheme.primary
                    )

                } else {

                    Text("No tiene un turno vigente")
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Filtros",
                    style = MaterialTheme.typography.titleMedium
                )

                OutlinedButton(
                    onClick = {

                        val calendario = Calendar.getInstance(
                            TimeZone.getTimeZone("America/Santiago")
                        )

                        DatePickerDialog(
                            context,
                            { _, anio, mes, dia ->

                                fechaFiltro = String.format(
                                    Locale.US,
                                    "%02d/%02d/%04d",
                                    dia,
                                    mes + 1,
                                    anio
                                )
                            },
                            calendario.get(Calendar.YEAR),
                            calendario.get(Calendar.MONTH),
                            calendario.get(Calendar.DAY_OF_MONTH)
                        ).show()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text(
                        if (fechaFiltro.isBlank()) {

                            "Seleccionar fecha"

                        } else {

                            "Fecha: $fechaFiltro"
                        }
                    )
                }

                FiltroTurnosMenu(
                    titulo = "Acceso",
                    seleccionado = accesoFiltro,
                    opciones = listOf(
                        "Todos",
                        "A1",
                        "A2",
                        "A3",
                        "A4"
                    ),
                    onSeleccionar = {
                        accesoFiltro = it
                    }
                )

                FiltroTurnosMenu(
                    titulo = "Estado",
                    seleccionado = estadoFiltro,
                    opciones = listOf(
                        "Todos",
                        "Proximo",
                        "Vigente",
                        "Finalizado",
                        "Deshabilitado",
                        "Horario invalido"
                    ),
                    onSeleccionar = {
                        estadoFiltro = it
                    }
                )

                TextButton(
                    onClick = {

                        fechaFiltro = ""
                        accesoFiltro = "Todos"
                        estadoFiltro = "Todos"
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Limpiar filtros")
                }
            }
        }

        Text(
            text = "Turnos encontrados: ${turnosFiltrados.size} de ${misTurnos.size}",
            style = MaterialTheme.typography.titleMedium
        )

        if (turnosFiltrados.isEmpty()) {

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {

                Text(
                    text = if (misTurnos.isEmpty()) {

                        "No tiene turnos asignados"

                    } else {

                        "No hay turnos que coincidan con los filtros"
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

        } else {

            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                items(
                    items = turnosFiltrados,
                    key = { it.id }
                ) { turno ->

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
                                text = "Acceso ${turno.acceso}",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Fecha: ${turno.fecha}")

                            Text(
                                "Inicio: ${turno.horaInicio}"
                            )

                            Text(
                                "Termino: ${turno.horaFin}"
                            )

                            HorizontalDivider()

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
                        }
                    }
                }
            }
        }

        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Volver al menu principal")
        }
    }
}

@Composable
private fun FiltroTurnosMenu(
    titulo: String,
    seleccionado: String,
    opciones: List<String>,
    onSeleccionar: (String) -> Unit
) {

    var expandido by remember {
        mutableStateOf(false)
    }

    Box(
        modifier = Modifier.fillMaxWidth()
    ) {

        OutlinedButton(
            onClick = {
                expandido = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("$titulo: $seleccionado")
        }

        DropdownMenu(
            expanded = expandido,
            onDismissRequest = {
                expandido = false
            }
        ) {

            opciones.forEach { opcion ->

                DropdownMenuItem(
                    text = {
                        Text(opcion)
                    },
                    onClick = {

                        onSeleccionar(opcion)

                        expandido = false
                    }
                )
            }
        }
    }
}
