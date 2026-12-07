
package com.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.model.Usuario
import com.model.ActualizarUsuarioRequest
import com.viewmodel.LoginViewModel

@Composable
fun GestionarUsuarioScreen(
    viewModel: LoginViewModel,
    onVolver: () -> Unit
) {

    var mostrarRegistro by remember { mutableStateOf(false) }

    var usuarioSeleccionado by remember {
        mutableStateOf<Usuario?>(null)
    }

    var usuarioEditar by remember {
        mutableStateOf<Usuario?>(null)
    }

    var mensaje by remember { mutableStateOf("") }

    var operacionExitosa by remember { mutableStateOf(false) }

    val observadores = viewModel.listaObservadores

    val procesando = viewModel.gestionandoUsuario

    LaunchedEffect(Unit) {
        viewModel.cargarObservadores()
    }

    if (mostrarRegistro) {

        NuevaCuentaScreen(
            viewModel = viewModel,
            onVolver = {
                mostrarRegistro = false
            },
            onRegistroExitoso = {
                mostrarRegistro = false
                operacionExitosa = true
                mensaje = "Usuario registrado correctamente"
                viewModel.cargarObservadores()
            }
        )

        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Gestion de Observadores",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                mensaje = ""
                mostrarRegistro = true
            },
            enabled = !procesando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Registrar nuevo observador")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Text(
                text = "Observadores (${observadores.size})",
                style = MaterialTheme.typography.titleMedium
            )

            TextButton(
                onClick = {
                    viewModel.cargarObservadores()
                },
                enabled = !viewModel.cargandoObservadores &&
                        !procesando
            ) {
                Text("Actualizar")
            }
        }

        if (viewModel.cargandoObservadores || procesando) {

            LinearProgressIndicator(
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        if (viewModel.errorObservadores.isNotBlank()) {

            Text(
                text = viewModel.errorObservadores,
                color = MaterialTheme.colorScheme.error
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        if (mensaje.isNotBlank()) {

            Text(
                text = mensaje,
                color = if (operacionExitosa) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.error
                }
            )

            Spacer(modifier = Modifier.height(8.dp))
        }

        if (
            observadores.isEmpty() &&
            !viewModel.cargandoObservadores &&
            viewModel.errorObservadores.isBlank()
        ) {

            Text("No hay observadores registrados")
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            items(observadores) { usuario ->

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        val nombreCompleto = listOfNotNull(
                            usuario.nombres,
                            usuario.apellidos
                        ).joinToString(" ").trim()

                        Text(
                            text = nombreCompleto.ifBlank {
                                usuario.nombre ?: "Observador"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )

                        Text("Correo: ${usuario.correo}")

                        Text(
                            "RUT: ${usuario.rut ?: "No registrado"}"
                        )

                        Text(
                            "Telefono: ${usuario.telefono ?: "No registrado"}"
                        )

                        Text(
                            "Direccion: ${usuario.direccion ?: "No registrada"}"
                        )

                        Text(
                            text = when (usuario.activo) {

                                true -> "Estado: Activo"

                                false -> "Estado: Inactivo"

                                null -> "Estado: No informado"
                            },
                            color = when (usuario.activo) {

                                true ->
                                    MaterialTheme.colorScheme.primary

                                false ->
                                    MaterialTheme.colorScheme.error

                                null ->
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )

                        if (
                            usuario.cambioContrasenaPendiente == true
                        ) {

                            Text(
                                text = "Cambio de contrasena pendiente",
                                color = MaterialTheme.colorScheme.tertiary,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        HorizontalDivider()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {

                            TextButton(
                                onClick = {
                                    mensaje = ""
                                    usuarioEditar = usuario
                                },
                                enabled = !procesando &&
                                        !viewModel.cargandoObservadores &&
                                        usuario.id > 0
                            ) {

                                Text("Editar datos")
                            }

                            TextButton(
                                onClick = {
                                    mensaje = ""
                                    usuarioSeleccionado = usuario
                                },
                                enabled = !procesando &&
                                        !viewModel.cargandoObservadores &&
                                        usuario.activo != null &&
                                        usuario.id > 0
                            ) {

                                Text(
                                    text = when (usuario.activo) {

                                        true -> "Deshabilitar"

                                        false -> "Habilitar"

                                        null -> "Sin estado"
                                    },
                                    color = if (usuario.activo == true) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = onVolver,
            enabled = !procesando,
            modifier = Modifier.fillMaxWidth()
        ) {

            Text("Volver al menu principal")
        }
    }

    usuarioSeleccionado?.let { usuario ->

        val nuevoEstado = usuario.activo == false

        AlertDialog(
            onDismissRequest = {
                if (!procesando) {
                    usuarioSeleccionado = null
                }
            },
            title = {

                Text(
                    if (nuevoEstado) {
                        "Habilitar usuario"
                    } else {
                        "Deshabilitar usuario"
                    }
                )
            },
            text = {

                Text(
                    if (nuevoEstado) {

                        "Desea habilitar la cuenta ${usuario.correo}?"

                    } else {

                        "Desea deshabilitar la cuenta ${usuario.correo}? Sus registros se conservaran."
                    }
                )
            },
            confirmButton = {

                Button(
                    onClick = {

                        viewModel.cambiarEstadoUsuario(
                            id = usuario.id,
                            activo = nuevoEstado
                        ) { exito, resultado ->

                            operacionExitosa = exito
                            mensaje = resultado
                            usuarioSeleccionado = null
                        }
                    },
                    enabled = !procesando
                ) {

                    Text(
                        if (procesando) {
                            "Procesando..."
                        } else {
                            "Confirmar"
                        }
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        usuarioSeleccionado = null
                    },
                    enabled = !procesando
                ) {

                    Text("Cancelar")
                }
            }
        )
    }

    usuarioEditar?.let { usuario ->

        EditarObservadorDialog(
            usuario = usuario,
            procesando = procesando,
            onCancelar = {
                usuarioEditar = null
            },
            onGuardar = { request, onResult ->

                viewModel.actualizarUsuario(
                    id = usuario.id,
                    request = request
                ) { exito, resultado ->

                    onResult(exito, resultado)

                    if (exito) {

                        operacionExitosa = true
                        mensaje = resultado
                        usuarioEditar = null
                    }
                }
            }
        )
    }
}

@Composable
private fun EditarObservadorDialog(
    usuario: Usuario,
    procesando: Boolean,
    onCancelar: () -> Unit,
    onGuardar: (
        ActualizarUsuarioRequest,
        (Boolean, String) -> Unit
    ) -> Unit
) {

    var rut by remember(usuario.id) {
        mutableStateOf(usuario.rut.orEmpty())
    }

    var nombres by remember(usuario.id) {
        mutableStateOf(usuario.nombres.orEmpty())
    }

    var apellidos by remember(usuario.id) {
        mutableStateOf(usuario.apellidos.orEmpty())
    }

    var correo by remember(usuario.id) {
        mutableStateOf(usuario.correo)
    }

    var telefono by remember(usuario.id) {
        mutableStateOf(usuario.telefono.orEmpty())
    }

    var direccion by remember(usuario.id) {
        mutableStateOf(usuario.direccion.orEmpty())
    }

    var mensajeError by remember {
        mutableStateOf("")
    }

    val rutValido = validarRutEdicion(rut)

    val correoValido = Patterns.EMAIL_ADDRESS
        .matcher(correo.trim())
        .matches()

    val telefonoValido = telefono.matches(
        Regex("^(\\+56)?9[0-9]{8}$")
    )

    AlertDialog(
        onDismissRequest = {
            if (!procesando) {
                onCancelar()
            }
        },
        title = {
            Text("Editar observador")
        },
        text = {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                OutlinedTextField(
                    value = rut,
                    onValueChange = { valor ->

                        rut = valor.uppercase().filter {
                            it in '0'..'9' ||
                                    it == 'K' ||
                                    it == '-' ||
                                    it == '.'
                        }.take(12)

                        mensajeError = ""
                    },
                    label = { Text("RUT") },
                    singleLine = true,
                    enabled = !procesando,
                    isError = rut.isNotBlank() && !rutValido,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = nombres,
                    onValueChange = {
                        nombres = it
                        mensajeError = ""
                    },
                    label = { Text("Nombres") },
                    singleLine = true,
                    enabled = !procesando,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = apellidos,
                    onValueChange = {
                        apellidos = it
                        mensajeError = ""
                    },
                    label = { Text("Apellidos") },
                    singleLine = true,
                    enabled = !procesando,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = correo,
                    onValueChange = {
                        correo = it
                        mensajeError = ""
                    },
                    label = { Text("Correo") },
                    singleLine = true,
                    enabled = !procesando,
                    isError = correo.isNotBlank() && !correoValido,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = telefono,
                    onValueChange = { valor ->

                        telefono = valor.filter {
                            it in '0'..'9' || it == '+'
                        }.take(12)

                        mensajeError = ""
                    },
                    label = { Text("Telefono") },
                    singleLine = true,
                    enabled = !procesando,
                    isError = telefono.isNotBlank() && !telefonoValido,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = direccion,
                    onValueChange = {
                        direccion = it
                        mensajeError = ""
                    },
                    label = { Text("Direccion") },
                    enabled = !procesando,
                    modifier = Modifier.fillMaxWidth()
                )

                if (mensajeError.isNotBlank()) {

                    Text(
                        text = mensajeError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {

            Button(
                onClick = {

                    mensajeError = when {

                        rut.isBlank() ||
                                nombres.isBlank() ||
                                apellidos.isBlank() ||
                                correo.isBlank() ||
                                telefono.isBlank() ||
                                direccion.isBlank() ->
                            "Todos los campos son obligatorios"

                        !rutValido ->
                            "Ingrese un RUT valido"

                        !correoValido ->
                            "Ingrese un correo valido"

                        !telefonoValido ->
                            "Ingrese un telefono valido"

                        else -> ""
                    }

                    if (mensajeError.isBlank()) {

                        val rutLimpio = rut
                            .replace(".", "")
                            .replace("-", "")
                            .uppercase()

                        val rutNormalizado =
                            "${rutLimpio.dropLast(1)}-${rutLimpio.last()}"

                        val request = ActualizarUsuarioRequest(
                            rut = rutNormalizado,
                            nombres = nombres.trim(),
                            apellidos = apellidos.trim(),
                            correo = correo.trim(),
                            telefono = if (
                                telefono.startsWith("+56")
                            ) {
                                telefono
                            } else {
                                "+56$telefono"
                            },
                            direccion = direccion.trim()
                        )

                        onGuardar(request) { exito, resultado ->

                            if (!exito) {
                                mensajeError = resultado
                            }
                        }
                    }
                },
                enabled = !procesando
            ) {

                Text(
                    if (procesando) {
                        "Guardando..."
                    } else {
                        "Guardar cambios"
                    }
                )
            }
        },
        dismissButton = {

            TextButton(
                onClick = onCancelar,
                enabled = !procesando
            ) {

                Text("Cancelar")
            }
        }
    )
}

private fun validarRutEdicion(rut: String): Boolean {

    val limpio = rut
        .replace(".", "")
        .replace("-", "")
        .trim()
        .uppercase()

    if (limpio.length !in 7..9) return false

    val cuerpo = limpio.dropLast(1)

    val digito = limpio.last()

    if (cuerpo.any { it !in '0'..'9' }) return false

    if ((cuerpo.toLongOrNull() ?: 0L) <= 0L) return false

    var suma = 0

    var multiplicador = 2

    for (numero in cuerpo.reversed()) {

        suma += numero.digitToInt() * multiplicador

        multiplicador = if (multiplicador == 7) {
            2
        } else {
            multiplicador + 1
        }
    }

    val resultado = 11 - (suma % 11)

    val digitoEsperado = when (resultado) {

        11 -> '0'

        10 -> 'K'

        else -> resultado.digitToChar()
    }

    return digito == digitoEsperado
}
