
package com.ui.screens

import android.util.Patterns
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.model.CrearUsuarioRequest
import com.viewmodel.LoginViewModel

@Composable
fun NuevaCuentaScreen(
    viewModel: LoginViewModel =
        androidx.lifecycle.viewmodel.compose.viewModel(),
    onVolver: () -> Unit,
    onRegistroExitoso: () -> Unit
) {

    var rut by remember { mutableStateOf("") }
    var nombres by remember { mutableStateOf("") }
    var apellidos by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }
    var registrando by remember { mutableStateOf(false) }

    val rutValido = validarRut(rut)

    val correoValido = Patterns.EMAIL_ADDRESS
        .matcher(correo.trim())
        .matches()

    val telefonoValido = telefono.matches(
        Regex("^(\\+56)?9[0-9]{8}$")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "Registrar usuario",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Ingrese los datos del nuevo observador",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = rut,
                    onValueChange = {

                        rut = it.uppercase()
                            .filter { caracter ->
                                caracter in '0'..'9' ||
                                        caracter == 'K' ||
                                        caracter == '-' ||
                                        caracter == '.'
                            }
                            .take(12)

                        mensajeError = ""
                    },
                    label = { Text("RUT") },
                    placeholder = { Text("12345678-5") },
                    singleLine = true,
                    enabled = !registrando,
                    isError = rut.isNotBlank() && !rutValido,
                    supportingText = {

                        if (rut.isNotBlank() && !rutValido) {
                            Text("Ingrese un RUT valido")
                        }
                    },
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
                    enabled = !registrando,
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
                    enabled = !registrando,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = correo,
                    onValueChange = {

                        correo = it
                        mensajeError = ""
                    },
                    label = { Text("Correo electronico") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    singleLine = true,
                    enabled = !registrando,
                    isError = correo.isNotBlank() && !correoValido,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = telefono,
                    onValueChange = {

                        telefono = it.filter { caracter ->
                            caracter in '0'..'9' ||
                                    caracter == '+'
                        }.take(12)

                        mensajeError = ""
                    },
                    label = { Text("Telefono") },
                    placeholder = { Text("+56912345678") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    ),
                    singleLine = true,
                    enabled = !registrando,
                    isError = telefono.isNotBlank() &&
                            !telefonoValido,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = direccion,
                    onValueChange = {

                        direccion = it
                        mensajeError = ""
                    },
                    label = { Text("Direccion") },
                    singleLine = true,
                    enabled = !registrando,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = "OBSERVADOR",
                    onValueChange = {},
                    label = { Text("Rol") },
                    readOnly = true,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider()

                Text(
                    text = "Contrasena automatica",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "El servidor generara una contrasena temporal y la enviara al correo del usuario.",
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = "El usuario debera cambiar su contrasena temporal antes de utilizar la aplicacion.",
                    style = MaterialTheme.typography.bodySmall
                )

                if (mensajeError.isNotBlank()) {

                    Text(
                        text = mensajeError,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = {

                        mensajeError = when {

                            !rutValido ->
                                "Ingrese un RUT valido"

                            nombres.isBlank() ->
                                "Ingrese los nombres"

                            apellidos.isBlank() ->
                                "Ingrese los apellidos"

                            !correoValido ->
                                "Ingrese un correo valido"

                            !telefonoValido ->
                                "Ingrese un telefono movil valido"

                            direccion.isBlank() ->
                                "Ingrese la direccion"

                            else -> ""
                        }

                        if (mensajeError.isBlank()) {

                            registrando = true

                            val request = CrearUsuarioRequest(
                                rut = normalizarRut(rut),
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
                                direccion = direccion.trim(),
                                rol = "OBSERVADOR"
                            )

                            viewModel.registrarUsuario(
                                request
                            ) { exito, mensaje ->

                                registrando = false

                                if (exito) {

                                    rut = ""
                                    nombres = ""
                                    apellidos = ""
                                    correo = ""
                                    telefono = ""
                                    direccion = ""

                                    onRegistroExitoso()

                                } else {

                                    mensajeError = mensaje
                                }
                            }
                        }
                    },
                    enabled = !registrando,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    if (registrando) {

                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Text("Registrando...")

                    } else {

                        Text("Registrar observador")
                    }
                }

                TextButton(
                    onClick = onVolver,
                    enabled = !registrando,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Volver")
                }
            }
        }
    }
}

private fun normalizarRut(rut: String): String {

    val limpio = rut.uppercase()
        .replace(".", "")
        .replace("-", "")
        .trim()

    if (limpio.length < 2) return limpio

    return limpio.dropLast(1) + "-" + limpio.last()
}

private fun validarRut(rut: String): Boolean {

    val limpio = rut.uppercase()
        .replace(".", "")
        .replace("-", "")
        .trim()

    if (limpio.length !in 7..9) return false

    val numero = limpio.dropLast(1)

    val digito = limpio.last()

    if (numero.any { it !in '0'..'9' }) return false

    if (numero.toLongOrNull() == null) return false

    if (numero.toLong() <= 0) return false

    var suma = 0

    var multiplicador = 2

    for (caracter in numero.reversed()) {

        suma += caracter.digitToInt() * multiplicador

        multiplicador++

        if (multiplicador > 7) {
            multiplicador = 2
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
