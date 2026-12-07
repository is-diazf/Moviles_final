
package com.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.data.Registro
import com.data.RetrofitClient
import com.data.autorizacion
import com.model.Rol
import kotlinx.coroutines.CancellationException
import java.util.Calendar
import java.util.Locale

@Composable
fun RegistrosScreen(
    rol: Rol,
    correoUsuario: String,
    onVolver: () -> Unit
) {

    val context = LocalContext.current

    var registros by remember(rol, correoUsuario) {
        mutableStateOf<List<Registro>>(emptyList())
    }

    var mostrarTodos by remember {
        mutableStateOf(false)
    }

    var fechaFiltro by remember {
        mutableStateOf("")
    }

    var cargando by remember {
        mutableStateOf(true)
    }

    var mensajeError by remember {
        mutableStateOf("")
    }

    var actualizar by remember {
        mutableStateOf(0)
    }

    val calendario = Calendar.getInstance()

    val selectorFecha = DatePickerDialog(
        context,
        { _, anio, mes, dia ->

            fechaFiltro = String.format(
                Locale.US,
                "%02d/%02d/%04d",
                dia,
                mes + 1,
                anio
            )

            mostrarTodos = false
        },
        calendario.get(Calendar.YEAR),
        calendario.get(Calendar.MONTH),
        calendario.get(Calendar.DAY_OF_MONTH)
    )

    LaunchedEffect(rol, correoUsuario, actualizar) {

        cargando = true
        mensajeError = ""
        registros = emptyList()

        try {

            val token = autorizacion(context)

            val response = if (rol == Rol.SUPERVISOR) {

                RetrofitClient.registrosApi.listar(token)

            } else {

                RetrofitClient.registrosApi.misRegistros(token)
            }

            if (response.isSuccessful) {

                val datos = response.body().orEmpty()

                registros = if (rol == Rol.SUPERVISOR) {

                    datos.sortedByDescending { it.id }

                } else {

                    datos.filter {
                        it.observador.equals(
                            correoUsuario,
                            ignoreCase = true
                        )
                    }.sortedByDescending { it.id }
                }

            } else {

                mensajeError = when (response.code()) {

                    401 -> "Sesion expirada. Inicie sesion nuevamente"

                    403 -> "No tiene permisos para consultar registros"

                    404 -> "Servicio de registros no encontrado"

                    500 -> "Error interno del servidor"

                    503 -> "Servicio no disponible"

                    else -> "Error del servidor: ${response.code()}"
                }
            }

        } catch (e: CancellationException) {

            throw e

        } catch (e: IllegalArgumentException) {

            mensajeError = "No existe una sesion activa"

        } catch (e: Exception) {

            mensajeError = "No se pudo conectar con el servidor"

        } finally {

            cargando = false
        }
    }

    val registrosFiltrados = registros.filter { registro ->

        fechaFiltro.isBlank() ||
                formatearFechaRegistro(registro.fecha) == fechaFiltro
    }

    val registrosVisibles = if (mostrarTodos) {

        registrosFiltrados

    } else {

        registrosFiltrados.take(3)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Text(
            text = if (rol == Rol.SUPERVISOR) {
                "Ver registros"
            } else {
                "Mis registros"
            },
            style = MaterialTheme.typography.headlineMedium
        )

        Text("Historial de observaciones")

        Text(
            text = "Filtrar por fecha",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedButton(
            onClick = {
                selectorFecha.show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {

            Text(
                text = if (fechaFiltro.isBlank()) {
                    "Seleccionar fecha (DD/MM/YYYY)"
                } else {
                    "Fecha seleccionada: $fechaFiltro"
                }
            )
        }

        OutlinedButton(
            onClick = {

                fechaFiltro = ""
                mostrarTodos = false
                actualizar++

            },
            enabled = !cargando,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Limpiar filtro y actualizar")
        }

        Text(
            text = "Total de registros: ${registrosFiltrados.size}",
            style = MaterialTheme.typography.bodyMedium
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (cargando) {

                item {

                    CircularProgressIndicator()

                    Text("Cargando registros...")
                }

            } else if (mensajeError.isNotBlank()) {

                item {

                    Text(
                        text = mensajeError,
                        color = MaterialTheme.colorScheme.error
                    )

                    OutlinedButton(
                        onClick = {
                            actualizar++
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Reintentar")
                    }
                }

            } else if (registrosVisibles.isEmpty()) {

                item {

                    Text(
                        text = "No se encontraron registros",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }

            } else {

                items(
                    items = registrosVisibles,
                    key = { it.id }
                ) { registro ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {

                            Text(
                                text = "Registro #${registro.id}",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                "Fecha: ${formatearFechaRegistro(registro.fecha)}"
                            )

                            Text("Hora: ${registro.hora}")

                            Text("Acceso: ${registro.acceso}")

                            Text("Clasificacion: ${registro.clasificacion}")

                            Text("Rango etario: ${registro.rangoEtario}")

                            Text("Tipo de compania: ${registro.tipoCompania}")

                            Text(
                                text = "Compras de otra tienda: " +
                                        if (registro.comprasOtraTienda) {
                                            "Si"
                                        } else {
                                            "No"
                                        }
                            )

                            if (rol == Rol.SUPERVISOR) {

                                Text(
                                    "Observador: ${registro.observador}"
                                )
                            }
                        }
                    }
                }
            }
        }

        if (!cargando &&
            mensajeError.isBlank() &&
            registrosFiltrados.size > 3
        ) {

            OutlinedButton(
                onClick = {
                    mostrarTodos = !mostrarTodos
                },
                modifier = Modifier.fillMaxWidth()
            ) {

                Text(
                    if (mostrarTodos) {
                        "Mostrar ultimos 3"
                    } else {
                        "Ver todos los registros"
                    }
                )
            }
        }

        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Volver al menu")
        }
    }
}

private fun formatearFechaRegistro(fecha: String): String {

    val partes = fecha.split("-")

    return if (
        partes.size == 3 &&
        partes[0].length == 4
    ) {

        "${partes[2]}/${partes[1]}/${partes[0]}"

    } else {

        fecha
    }
}

