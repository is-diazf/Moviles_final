package com

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.model.Rol
import com.ui.screens.*
import com.ui.theme.MiRegistroTheme
import com.viewmodel.LoginViewModel
import com.viewmodel.TurnoViewModel

class MainActivity : ComponentActivity() {

    private val loginViewModel: LoginViewModel by viewModels()
    private val turnoViewModel: TurnoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val preferencias = getSharedPreferences(
            "preferencias_app",
            MODE_PRIVATE
        )

        setContent {
            var pantallaActual by rememberSaveable {
                mutableStateOf("login")
            }

            var modoOscuro by rememberSaveable {
                mutableStateOf(
                    preferencias.getBoolean("modo_oscuro", false)
                )
            }

            val estadoLogin by loginViewModel.uiState.collectAsState()
            val usuarioActual = loginViewModel.obtenerUsuarioActual()
            val rolActual = loginViewModel.obtenerRolActual()

            val cambioPendiente = usuarioActual != null &&
                    estadoLogin.cambioContrasenaPendiente == true

            val sesionHabilitada = usuarioActual != null &&
                    estadoLogin.cambioContrasenaPendiente == false &&
                    rolActual != null

            val pantallaSegura = when {
                cambioPendiente -> "cambiar_clave_inicial"

                !sesionHabilitada -> "login"

                pantallaActual == "login" -> "menu"

                pantallaActual == "cambiar_clave_inicial" -> "menu"

                pantallaActual in listOf(
                    "asignar_turnos",
                    "gestion_usuarios",
                    "estadisticas"
                ) && rolActual != Rol.SUPERVISOR -> "menu"

                pantallaActual in listOf(
                    "formulario",
                    "mis_turnos"
                ) && rolActual != Rol.OBSERVADOR -> "menu"

                else -> pantallaActual
            }

            LaunchedEffect(pantallaSegura) {
                if (pantallaActual != pantallaSegura) {
                    pantallaActual = pantallaSegura
                }
            }

            BackHandler(
                enabled = cambioPendiente ||
                        (pantallaSegura != "login" &&
                                pantallaSegura != "menu")
            ) {
                if (!cambioPendiente) {
                    pantallaActual = if (sesionHabilitada) {
                        "menu"
                    } else {
                        "login"
                    }
                }
            }

            MiRegistroTheme(
                darkTheme = modoOscuro,
                dynamicColor = false
            ) {
                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (pantallaSegura) {

                            "login" -> {
                                LoginScreen(
                                    viewModel = loginViewModel,
                                    onLoginExitoso = {
                                        pantallaActual = if (
                                            loginViewModel.requiereCambioContrasena()
                                        ) {
                                            "cambiar_clave_inicial"
                                        } else {
                                            "menu"
                                        }
                                    }
                                )
                            }

                            "cambiar_clave_inicial" -> {
                                CambiarClaveInicialScreen(
                                    viewModel = loginViewModel,
                                    onCambioExitoso = {
                                        pantallaActual = "login"
                                    },
                                    onCerrarSesion = {
                                        loginViewModel.cerrarSesion()
                                        pantallaActual = "login"
                                    }
                                )
                            }

                            "menu" -> {
                                if (rolActual != null && sesionHabilitada) {
                                    MenuScreen(
                                        rol = rolActual,
                                        onRegistrarClientes = {
                                            if (rolActual == Rol.OBSERVADOR) {
                                                pantallaActual = "formulario"
                                            }
                                        },
                                        onVerRegistros = {
                                            pantallaActual = "registros"
                                        },
                                        onEstadisticas = {
                                            if (rolActual == Rol.SUPERVISOR) {
                                                pantallaActual = "estadisticas"
                                            }
                                        },
                                        onCerrarSesion = {
                                            loginViewModel.cerrarSesion()
                                            pantallaActual = "login"
                                        },
                                        modoOscuro = modoOscuro,
                                        onCambiarModo = {
                                            modoOscuro = !modoOscuro
                                            preferencias.edit()
                                                .putBoolean(
                                                    "modo_oscuro",
                                                    modoOscuro
                                                )
                                                .apply()
                                        },
                                        onMiperfil = {
                                            pantallaActual = "perfil"
                                        },
                                        onGestionarUsuarios = {
                                            if (rolActual == Rol.SUPERVISOR) {
                                                pantallaActual = "gestion_usuarios"
                                            }
                                        },
                                        onAsignarTurnos = {
                                            if (rolActual == Rol.SUPERVISOR) {
                                                pantallaActual = "asignar_turnos"
                                            }
                                        },
                                        onMisTurnos = {
                                            if (rolActual == Rol.OBSERVADOR) {
                                                pantallaActual = "mis_turnos"
                                            }
                                        }
                                    )
                                }
                            }

                            "asignar_turnos" -> {
                                if (sesionHabilitada &&
                                    rolActual == Rol.SUPERVISOR
                                ) {
                                    AsignarTurnoScreen(
                                        viewModel = turnoViewModel,
                                        onVolver = {
                                            pantallaActual = "menu"
                                        }
                                    )
                                }
                            }

                            "mis_turnos" -> {
                                if (sesionHabilitada &&
                                    usuarioActual != null &&
                                    rolActual == Rol.OBSERVADOR
                                ) {
                                    MisTurnosScreen(
                                        correoObservador = usuarioActual.correo,
                                        viewModel = turnoViewModel,
                                        onVolver = {
                                            pantallaActual = "menu"
                                        }
                                    )
                                }
                            }

                            "gestion_usuarios" -> {
                                if (sesionHabilitada &&
                                    rolActual == Rol.SUPERVISOR
                                ) {
                                    GestionarUsuarioScreen(
                                        viewModel = loginViewModel,
                                        onVolver = {
                                            pantallaActual = "menu"
                                        }
                                    )
                                }
                            }

                            "perfil" -> {
                                if (sesionHabilitada &&
                                    usuarioActual != null
                                ) {
                                    PerfilScreen(
                                        correo = usuarioActual.correo,
                                        rol = if (
                                            usuarioActual.rol == Rol.OBSERVADOR
                                        ) {
                                            "Observador"
                                        } else {
                                            "Supervisor"
                                        },
                                        loginViewModel = loginViewModel,
                                        onVolver = {
                                            pantallaActual = "menu"
                                        }
                                    )
                                }
                            }

                            "formulario" -> {
                                if (sesionHabilitada &&
                                    usuarioActual != null &&
                                    rolActual == Rol.OBSERVADOR
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        verticalArrangement =
                                            Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                pantallaActual = "menu"
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(8.dp)
                                        ) {
                                            Text("Volver al menu")
                                        }

                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxWidth()
                                        ) {
                                            FormularioScreen(
                                                correoObservador =
                                                    usuarioActual.correo,
                                                turnoViewModel = turnoViewModel
                                            )
                                        }
                                    }
                                }
                            }

                            "registros" -> {
                                if (sesionHabilitada &&
                                    usuarioActual != null
                                ) {
                                    RegistrosScreen(
                                        rol = usuarioActual.rol,
                                        correoUsuario = usuarioActual.correo,
                                        onVolver = {
                                            pantallaActual = "menu"
                                        }
                                    )
                                }
                            }

                            "estadisticas" -> {
                                if (sesionHabilitada &&
                                    usuarioActual != null &&
                                    rolActual == Rol.SUPERVISOR
                                ) {
                                    EstadisticasScreen(
                                        rol = usuarioActual.rol,
                                        correoUsuario = usuarioActual.correo,
                                        onVolver = {
                                            pantallaActual = "menu"
                                        }
                                    )
                                }
                            }

                            else -> {
                                LaunchedEffect(Unit) {
                                    pantallaActual = if (sesionHabilitada) {
                                        "menu"
                                    } else {
                                        "login"
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}