
package com.ui.screens

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.viewmodel.LoginViewModel
import com.example.accesosur.R

@Composable
fun LoginScreen(
    viewModel: LoginViewModel = viewModel(),
    onLoginExitoso: () -> Unit
) {

    val estado by viewModel.uiState.collectAsState()

    var mostrarContrasena by remember {
        mutableStateOf(false)
    }

    var mostrarRecuperacion by remember {
        mutableStateOf(false)
    }

    var correoRecuperacion by remember {
        mutableStateOf("")
    }

    var codigoRecuperacion by remember {
        mutableStateOf("")
    }

    var nuevaContrasena by remember {
        mutableStateOf("")
    }

    var repetirContrasena by remember {
        mutableStateOf("")
    }

    var codigoSolicitado by remember {
        mutableStateOf(false)
    }

    var procesando by remember {
        mutableStateOf(false)
    }

    var mensajeRecuperacion by remember {
        mutableStateOf("")
    }

    var recuperacionExitosa by remember {
        mutableStateOf(false)
    }

    val correoValido = Patterns.EMAIL_ADDRESS
        .matcher(correoRecuperacion.trim())
        .matches()

    val longitudValida = nuevaContrasena.length >= 8

    val tieneMayuscula = nuevaContrasena.any {
        it.isUpperCase()
    }

    val tieneMinuscula = nuevaContrasena.any {
        it.isLowerCase()
    }

    val tieneNumero = nuevaContrasena.any {
        it.isDigit()
    }

    val tieneEspecial = nuevaContrasena.any {
        !it.isLetterOrDigit() && !it.isWhitespace()
    }

    val contrasenasCoinciden =
        nuevaContrasena.isNotEmpty() &&
                nuevaContrasena == repetirContrasena

    val contrasenaSegura =
        viewModel.validarContrasena(nuevaContrasena)

    fun limpiarRecuperacion() {

        correoRecuperacion = ""
        codigoRecuperacion = ""
        nuevaContrasena = ""
        repetirContrasena = ""
        codigoSolicitado = false
        procesando = false
        mensajeRecuperacion = ""
        recuperacionExitosa = false
    }

    LaunchedEffect(estado.inicioExitoso) {

        if (estado.inicioExitoso) {
            onLoginExitoso()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Image(
            painter = painterResource(
                id = R.drawable.logo_rincon_sur
            ),
            contentDescription = "Logo Rincon Sur",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .size(220.dp)
                .padding(bottom = 6.dp)
        )

        Text(
            text = "Rincon Sur",
            style = MaterialTheme.typography.headlineLarge
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (mostrarRecuperacion) {
                "Recuperar contrasena"
            } else {
                "Inicio de sesion"
            },
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth()
        ) {

            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                if (!mostrarRecuperacion) {

                    OutlinedTextField(
                        value = estado.usuario,
                        onValueChange = {
                            viewModel.onUsuarioChange(it)
                        },
                        label = {
                            Text("Correo electronico")
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),
                        singleLine = true,
                        isError = estado.errorUsuario != null,
                        supportingText = {
                            estado.errorUsuario?.let {
                                Text(it)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = estado.contrasena,
                        onValueChange = {
                            viewModel.onContrasenaChange(it)
                        },
                        label = {
                            Text("Contrasena")
                        },
                        singleLine = true,
                        isError = estado.errorContrasena != null,
                        visualTransformation =
                            if (mostrarContrasena) {
                                VisualTransformation.None
                            } else {
                                PasswordVisualTransformation()
                            },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        trailingIcon = {

                            TextButton(
                                onClick = {
                                    mostrarContrasena =
                                        !mostrarContrasena
                                }
                            ) {

                                Text(
                                    if (mostrarContrasena) {
                                        "Ocultar"
                                    } else {
                                        "Mostrar"
                                    }
                                )
                            }
                        },
                        supportingText = {

                            estado.errorContrasena?.let {
                                Text(it)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (estado.mensaje.isNotEmpty()) {

                        Text(
                            text = estado.mensaje,
                            color = if (estado.inicioExitoso) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        )
                    }

                    Button(
                        onClick = {

                            mensajeRecuperacion = ""
                            recuperacionExitosa = false

                            viewModel.iniciarSesion()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Iniciar sesion")
                    }

                    if (
                        recuperacionExitosa &&
                        mensajeRecuperacion.isNotBlank()
                    ) {

                        Text(
                            text = mensajeRecuperacion,
                            color = Color(0xFF2E7D32)
                        )
                    }

                    TextButton(
                        onClick = {

                            limpiarRecuperacion()

                            correoRecuperacion = estado.usuario

                            viewModel.onContrasenaChange("")

                            mostrarContrasena = false

                            mostrarRecuperacion = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Olvidaste tu contrasena?")
                    }

                } else {

                    Text(
                        text = if (codigoSolicitado) {
                            "Ingrese el codigo recibido en su correo y su nueva contrasena."
                        } else {
                            "Ingrese su correo para solicitar un codigo de recuperacion."
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )

                    OutlinedTextField(
                        value = correoRecuperacion,
                        onValueChange = {

                            correoRecuperacion = it

                            mensajeRecuperacion = ""
                        },
                        label = {
                            Text("Correo electronico")
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email
                        ),
                        singleLine = true,
                        enabled = !codigoSolicitado && !procesando,
                        isError = correoRecuperacion.isNotEmpty() &&
                                !correoValido,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!codigoSolicitado) {

                        Button(
                            onClick = {

                                procesando = true
                                mensajeRecuperacion = ""

                                viewModel.solicitarCodigoRecuperacion(
                                    correo = correoRecuperacion
                                ) { exito, mensaje ->

                                    procesando = false

                                    mensajeRecuperacion = mensaje

                                    recuperacionExitosa = exito

                                    if (exito) {
                                        codigoSolicitado = true
                                    }
                                }
                            },
                            enabled = correoValido && !procesando,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                if (procesando) {
                                    "Solicitando codigo..."
                                } else {
                                    "Enviar codigo"
                                }
                            )
                        }

                    } else {

                        OutlinedTextField(
                            value = codigoRecuperacion,
                            onValueChange = {

                                codigoRecuperacion = it
                                    .filter { caracter ->
                                        caracter in '0'..'9'
                                    }
                                    .take(6)

                                mensajeRecuperacion = ""
                            },
                            label = {
                                Text("Codigo de recuperacion")
                            },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number
                            ),
                            singleLine = true,
                            enabled = !procesando,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = nuevaContrasena,
                            onValueChange = {

                                nuevaContrasena = it

                                mensajeRecuperacion = ""
                            },
                            label = {
                                Text("Nueva contrasena")
                            },
                            visualTransformation =
                                PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password
                            ),
                            singleLine = true,
                            enabled = !procesando,
                            isError = nuevaContrasena.isNotEmpty() &&
                                    !contrasenaSegura,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Requisitos de seguridad",
                            style = MaterialTheme.typography.titleMedium
                        )

                        ReglaRecuperacion(
                            texto = "Minimo 8 caracteres",
                            cumple = longitudValida
                        )

                        ReglaRecuperacion(
                            texto = "Al menos una mayuscula",
                            cumple = tieneMayuscula
                        )

                        ReglaRecuperacion(
                            texto = "Al menos una minuscula",
                            cumple = tieneMinuscula
                        )

                        ReglaRecuperacion(
                            texto = "Al menos un numero",
                            cumple = tieneNumero
                        )

                        ReglaRecuperacion(
                            texto = "Al menos un caracter especial",
                            cumple = tieneEspecial
                        )

                        OutlinedTextField(
                            value = repetirContrasena,
                            onValueChange = {

                                repetirContrasena = it

                                mensajeRecuperacion = ""
                            },
                            label = {
                                Text("Repetir contrasena")
                            },
                            visualTransformation =
                                PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Password
                            ),
                            singleLine = true,
                            enabled = !procesando,
                            isError = repetirContrasena.isNotEmpty() &&
                                    !contrasenasCoinciden,
                            modifier = Modifier.fillMaxWidth()
                        )

                        if (repetirContrasena.isNotEmpty()) {

                            ReglaRecuperacion(
                                texto = "Las contrasenas coinciden",
                                cumple = contrasenasCoinciden
                            )
                        }

                        Button(
                            onClick = {

                                procesando = true

                                mensajeRecuperacion = ""

                                viewModel.restablecerContrasena(
                                    correo = correoRecuperacion,
                                    codigo = codigoRecuperacion,
                                    nuevaContrasena = nuevaContrasena,
                                    repetirContrasena = repetirContrasena
                                ) { exito, mensaje ->

                                    procesando = false

                                    if (exito) {

                                        limpiarRecuperacion()

                                        mostrarRecuperacion = false

                                        mostrarContrasena = false

                                        recuperacionExitosa = true

                                        mensajeRecuperacion = mensaje

                                    } else {

                                        recuperacionExitosa = false

                                        mensajeRecuperacion = mensaje
                                    }
                                }
                            },
                            enabled = codigoRecuperacion.length == 6 &&
                                    contrasenaSegura &&
                                    contrasenasCoinciden &&
                                    !procesando,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text(
                                if (procesando) {
                                    "Restableciendo..."
                                } else {
                                    "Restablecer contrasena"
                                }
                            )
                        }

                        TextButton(
                            onClick = {

                                procesando = true

                                mensajeRecuperacion = ""

                                viewModel.solicitarCodigoRecuperacion(
                                    correo = correoRecuperacion
                                ) { exito, mensaje ->

                                    procesando = false

                                    recuperacionExitosa = exito

                                    mensajeRecuperacion = mensaje

                                    if (exito) {
                                        codigoRecuperacion = ""
                                    }
                                }
                            },
                            enabled = !procesando,
                            modifier = Modifier.fillMaxWidth()
                        ) {

                            Text("Reenviar codigo")
                        }
                    }

                    if (mensajeRecuperacion.isNotBlank()) {

                        Text(
                            text = mensajeRecuperacion,
                            color = if (recuperacionExitosa) {
                                Color(0xFF2E7D32)
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        )
                    }

                    TextButton(
                        onClick = {

                            limpiarRecuperacion()

                            mostrarRecuperacion = false

                            mostrarContrasena = false

                            viewModel.onContrasenaChange("")
                        },
                        enabled = !procesando,
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Text("Regresar al inicio de sesion")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReglaRecuperacion(
    texto: String,
    cumple: Boolean
) {

    Text(
        text = if (cumple) {
            "\u2713 $texto"
        } else {
            "\u2717 $texto"
        },
        color = if (cumple) {
            Color(0xFF2E7D32)
        } else {
            MaterialTheme.colorScheme.error
        },
        style = MaterialTheme.typography.bodyMedium
    )
}

