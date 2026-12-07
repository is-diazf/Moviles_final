package com.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.viewmodel.LoginViewModel

@Composable
fun CambiarClaveInicialScreen(
    viewModel: LoginViewModel,
    onCambioExitoso: () -> Unit,
    onCerrarSesion: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()
    var contrasenaActual by remember { mutableStateOf("") }
    var nuevaContrasena by remember { mutableStateOf("") }
    var repetirContrasena by remember { mutableStateOf("") }
    var mostrarActual by remember { mutableStateOf(false) }
    var mostrarNueva by remember { mutableStateOf(false) }
    var mostrarRepetir by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf("") }

    val longitudValida = nuevaContrasena.length >= 8
    val tieneMayuscula = nuevaContrasena.any { it.isUpperCase() }
    val tieneMinuscula = nuevaContrasena.any { it.isLowerCase() }
    val tieneNumero = nuevaContrasena.any { it.isDigit() }
    val tieneEspecial = nuevaContrasena.any {
        !it.isLetterOrDigit() && !it.isWhitespace()
    }

    val coinciden = nuevaContrasena.isNotBlank() &&
            nuevaContrasena == repetirContrasena

    val diferente = nuevaContrasena.isNotBlank() &&
            contrasenaActual != nuevaContrasena

    val formularioValido = contrasenaActual.isNotBlank() &&
            viewModel.validarContrasena(nuevaContrasena) &&
            coinciden && diferente

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Rincon Sur",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Cambio obligatorio de contrasena",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Por seguridad, debe cambiar su contrasena temporal antes de ingresar a la aplicacion.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = contrasenaActual,
                    onValueChange = {
                        contrasenaActual = it
                        mensaje = ""
                    },
                    label = { Text("Contrasena temporal") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !estado.cambiandoContrasena,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    visualTransformation = if (mostrarActual) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(onClick = {
                            mostrarActual = !mostrarActual
                        }) {
                            Text(if (mostrarActual) "Ocultar" else "Mostrar")
                        }
                    }
                )

                OutlinedTextField(
                    value = nuevaContrasena,
                    onValueChange = {
                        nuevaContrasena = it
                        mensaje = ""
                    },
                    label = { Text("Nueva contrasena") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !estado.cambiandoContrasena,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    visualTransformation = if (mostrarNueva) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(onClick = {
                            mostrarNueva = !mostrarNueva
                        }) {
                            Text(if (mostrarNueva) "Ocultar" else "Mostrar")
                        }
                    }
                )

                OutlinedTextField(
                    value = repetirContrasena,
                    onValueChange = {
                        repetirContrasena = it
                        mensaje = ""
                    },
                    label = { Text("Repetir contrasena") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    enabled = !estado.cambiandoContrasena,
                    isError = repetirContrasena.isNotEmpty() && !coinciden,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    visualTransformation = if (mostrarRepetir) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    trailingIcon = {
                        TextButton(onClick = {
                            mostrarRepetir = !mostrarRepetir
                        }) {
                            Text(if (mostrarRepetir) "Ocultar" else "Mostrar")
                        }
                    }
                )

                HorizontalDivider()

                Text(
                    text = "Requisitos de seguridad",
                    style = MaterialTheme.typography.titleMedium
                )

                ReglaClaveInicial("Minimo 8 caracteres", longitudValida)
                ReglaClaveInicial("Una letra mayuscula", tieneMayuscula)
                ReglaClaveInicial("Una letra minuscula", tieneMinuscula)
                ReglaClaveInicial("Un numero", tieneNumero)
                ReglaClaveInicial("Un caracter especial", tieneEspecial)

                HorizontalDivider()

                ReglaClaveInicial("Las contrasenas coinciden", coinciden)
                ReglaClaveInicial("Diferente de la contrasena temporal", diferente)

                if (mensaje.isNotBlank()) {
                    Text(
                        text = mensaje,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = {
                        viewModel.cambiarClaveInicial(
                            contrasenaActual = contrasenaActual,
                            nuevaContrasena = nuevaContrasena,
                            repetirContrasena = repetirContrasena
                        ) { exito, resultado ->
                            if (exito) {
                                contrasenaActual = ""
                                nuevaContrasena = ""
                                repetirContrasena = ""
                                onCambioExitoso()
                            } else {
                                mensaje = resultado
                            }
                        }
                    },
                    enabled = formularioValido && !estado.cambiandoContrasena,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (estado.cambiandoContrasena) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Actualizando...")
                    } else {
                        Text("Cambiar contrasena")
                    }
                }

                OutlinedButton(
                    onClick = {
                        viewModel.cerrarSesion()
                        onCerrarSesion()
                    },
                    enabled = !estado.cambiandoContrasena,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar sesion")
                }
            }
        }
    }
}

@Composable
private fun ReglaClaveInicial(texto: String, cumplida: Boolean) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = if (cumplida) "\u2713" else "\u2717",
            color = if (cumplida) {
                Color(0xFF2E7D32)
            } else {
                MaterialTheme.colorScheme.error
            }
        )
        Text(
            text = texto,
            color = if (cumplida) {
                Color(0xFF2E7D32)
            } else {
                MaterialTheme.colorScheme.error
            },
            style = MaterialTheme.typography.bodySmall
        )
    }
}