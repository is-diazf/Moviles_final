
package com.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.model.ClasificacionCliente
import com.viewmodel.FormularioViewModel
import com.viewmodel.TurnoViewModel
import kotlinx.coroutines.delay
import java.util.Date

@Composable
fun FormularioScreen(
    correoObservador: String,
    turnoViewModel: TurnoViewModel,
    viewModel: FormularioViewModel = viewModel()
) {

    val estado by viewModel.uiState.collectAsState()

    val turnos by turnoViewModel.turnos.collectAsState()

    var ahora by remember {
        mutableStateOf(Date())
    }

    LaunchedEffect(Unit) {

        while (true) {

            ahora = Date()

            delay(1000L)
        }
    }

    val turnoActual = remember(
        turnos,
        correoObservador,
        ahora
    ) {

        turnos.firstOrNull { turno ->

            turno.correoObservador.equals(
                correoObservador.trim(),
                ignoreCase = true
            ) &&
                    turnoViewModel.obtenerEstadoTurno(
                        turno,
                        ahora
                    ) == "Vigente"
        }
    }

    val accesoAsignado = turnoActual?.acceso.orEmpty()

    LaunchedEffect(
        correoObservador,
        turnoActual?.id
    ) {

        viewModel.limpiarFormulario()

        viewModel.establecerObservador(
            correoObservador
        )

        if (accesoAsignado.isNotBlank()) {

            viewModel.onAccesoChange(
                accesoAsignado
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Text(
            text = "Rincon Sur",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Registro rapido de clientes",
            style = MaterialTheme.typography.titleMedium
        )

        if (turnoActual == null) {

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor =
                        MaterialTheme.colorScheme.errorContainer
                )
            ) {

                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "Registro no disponible",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )

                    Text(
                        text = "No tiene un turno vigente asignado.",
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )

                    Text(
                        text = "Consulte sus turnos o comuniquese con el supervisor.",
                        color = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            return@Column
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor =
                    MaterialTheme.colorScheme.primaryContainer
            )
        ) {

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = "Turno vigente",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Acceso asignado: $accesoAsignado",
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = "Fecha: ${turnoActual.fecha}"
                )

                Text(
                    text = "Horario: ${turnoActual.horaInicio} - ${turnoActual.horaFin}"
                )

                Text(
                    text = "El acceso es asignado por el supervisor.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Text(
            text = "Clasificacion del cliente",
            style = MaterialTheme.typography.labelLarge
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            ClasificacionCliente.entries.forEach { clasificacion ->

                OpcionCompacta(
                    texto = clasificacion.etiqueta,
                    seleccionado =
                        estado.clasificacion == clasificacion,
                    onClick = {

                        viewModel.onClasificacionChange(
                            clasificacion
                        )
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        estado.errorClasificacion?.let {

            TextoErrorCompacto(it)
        }

        Text(
            text = "Rango etario",
            style = MaterialTheme.typography.labelLarge
        )

        val rangos = listOf(
            "Nino/a",
            "Joven",
            "Adulto/a",
            "Adulto/a mayor"
        )

        rangos.chunked(2).forEach { fila ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {

                fila.forEach { rango ->

                    OpcionCompacta(
                        texto = rango,
                        seleccionado =
                            estado.rangoEtario == rango,
                        onClick = {

                            viewModel.onRangoEtarioChange(
                                rango
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        estado.errorRangoEtario?.let {

            TextoErrorCompacto(it)
        }

        Text(
            text = "Tipo de compania",
            style = MaterialTheme.typography.labelLarge
        )

        val companias = listOf(
            "Solo/a",
            "En pareja",
            "En grupo",
            "Con ninos/as"
        )

        companias.chunked(2).forEach { fila ->

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {

                fila.forEach { compania ->

                    OpcionCompacta(
                        texto = compania,
                        seleccionado =
                            estado.tipoCompania == compania,
                        onClick = {

                            viewModel.onTipoCompaniaChange(
                                compania
                            )
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        estado.errorTipoCompania?.let {

            TextoErrorCompacto(it)
        }

        OpcionCompacta(
            texto = "Lleva compras de otra tienda",
            seleccionado = estado.comprasOtraTienda,
            onClick = {

                viewModel.onComprasOtraTiendaChange(
                    !estado.comprasOtraTienda
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        var errorTurno by remember(turnoActual.id) {

            mutableStateOf("")
        }

        Button(
            onClick = {

                val turnoVigente =
                    turnoViewModel.obtenerTurnoActual(
                        correoObservador
                    )

                if (
                    turnoVigente == null ||
                    turnoVigente.id != turnoActual.id
                ) {

                    errorTurno =
                        "El turno ya no se encuentra vigente"

                } else {

                    errorTurno = ""

                    viewModel.establecerObservador(
                        correoObservador
                    )

                    viewModel.onAccesoChange(
                        turnoVigente.acceso
                    )

                    viewModel.guardarObservacion()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Guardar observacion")
        }

        if (errorTurno.isNotBlank()) {

            TextoErrorCompacto(errorTurno)
        }

        estado.errorAcceso?.let {

            TextoErrorCompacto(it)
        }

        if (estado.mensaje.isNotBlank()) {

            Text(
                text = estado.mensaje,
                color = if (estado.registroExitoso) {

                    MaterialTheme.colorScheme.primary

                } else {

                    MaterialTheme.colorScheme.error
                }
            )
        }

        OutlinedButton(
            onClick = {

                viewModel.limpiarFormulario()

                viewModel.establecerObservador(
                    correoObservador
                )

                viewModel.onAccesoChange(
                    accesoAsignado
                )

                errorTurno = ""
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Limpiar formulario")
        }
    }
}

@Composable
private fun OpcionCompacta(
    texto: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = if (seleccionado) {

            MaterialTheme.colorScheme.primary

        } else {

            MaterialTheme.colorScheme.surface
        },
        contentColor = if (seleccionado) {

            MaterialTheme.colorScheme.onPrimary

        } else {

            MaterialTheme.colorScheme.onSurface
        },
        border = BorderStroke(
            1.dp,
            if (seleccionado) {

                MaterialTheme.colorScheme.primary

            } else {

                MaterialTheme.colorScheme.outline
            }
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 3.dp,
                    vertical = 10.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = texto,
                fontSize = 11.sp,
                lineHeight = 14.sp,
                maxLines = 2,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TextoErrorCompacto(
    mensaje: String
) {

    Text(
        text = mensaje,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall
    )
}


