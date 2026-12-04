package com.example.termohogar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.termohogar.ui.theme.TermoHogarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            TermoHogarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    AppNavigation()
                }
            }
        }
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "pantalla_titulo") {
        composable("pantalla_titulo") { PantallaTitulo(navController) }
        composable("pantalla_login") { PantallaLogin(navController) }
        composable("pantalla_descripcion") { PantallaDescripcion(navController) }
        composable("pantalla_dashboard") { PantallaDashboard(navController) }
    }
}

// --- INTERFAZ 1: Título e Integrantes (Centrado verticalmente) ---
@Composable
fun PantallaTitulo(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo_termohogar),
            contentDescription = "Fondo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Resorte superior para centrar el bloque de texto
            Spacer(modifier = Modifier.weight(1f))

            Text(
                text = "TermoHogar",
                fontSize = 44.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Proyecto de IoT",
                fontSize = 26.sp,
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Integrantes:\nShariett Reyes E.",
                fontSize = 20.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 28.sp
            )

            // Resorte inferior que equilibra el centrado y empuja el botón al fondo
            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { navController.navigate("pantalla_login") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text("Siguiente", fontSize = 18.sp)
            }
        }
    }
}

// --- INTERFAZ 2: Login (Conectado a SQLite) ---
@Composable
fun PantallaLogin(navController: NavController) {
    var usuario by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensajeError by remember { mutableStateOf("") }

    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo_termohogar),
            contentDescription = "Fondo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))

        Column(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(text = "Control de Acceso", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(modifier = Modifier.height(32.dp))

            OutlinedTextField(
                value = usuario,
                onValueChange = { usuario = it },
                label = { Text("Usuario") },
                singleLine = true,
                modifier = Modifier.background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.background(Color.White.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (mensajeError.isNotEmpty()) {
                Text(text = mensajeError, color = Color(0xFFFFCDD2), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    if (dbHelper.verificarUsuario(usuario, password)) {
                        mensajeError = ""
                        navController.navigate("pantalla_descripcion")
                    } else {
                        mensajeError = "Usuario o contraseña incorrectos"
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.9f), contentColor = Color(0xFF00796B))
            ) {
                Text("Ingresar", fontWeight = FontWeight.Bold)
            }
        }
    }
}

// --- INTERFAZ 3: Descripción (Centrada y en tarjeta translúcida) ---
@Composable
fun PantallaDescripcion(navController: NavController) {
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo_termohogar),
            contentDescription = "Fondo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.2f)))

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.2f)),
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Descripción del Sistema",
                        fontSize = 28.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = "TermoHogar es un sistema IoT basado en un microcontrolador ESP32 y un sensor DHT11 para monitorear la temperatura y humedad ambiental en tiempo real.\n\nLa información se transmite vía Bluetooth a esta aplicación, permitiendo visualizar las últimas 5 lecturas registradas, proteger el ingreso mediante base de datos SQLite y controlar de forma remota un sistema de ventilación a través de un módulo relé.",
                        fontSize = 16.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        lineHeight = 24.sp
                    )
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = { navController.navigate("pantalla_dashboard") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
            ) {
                Text("Siguiente", fontSize = 18.sp)
            }
        }
    }
}

// --- INTERFAZ 4: Dashboard Unificado (Estilo Glassmorphism) ---
@Composable
fun PantallaDashboard(navController: NavController) {
    val context = LocalContext.current
    val bluetoothController = remember { BluetoothController(context) }
    val dbHelper = remember { DatabaseHelper(context) }

    var sistemaEncendido by remember { mutableStateOf(false) }
    var estadoConexion by remember { mutableStateOf("Desconectado") }
    var temperaturaActual by remember { mutableStateOf("--°C") }
    var historialRegistros by remember {
        val guardados = dbHelper.obtenerUltimasLecturas(5)
        mutableStateOf(
            if (guardados.isNotEmpty()) guardados
            else listOf("Esperando sincronización con el sensor...")
        )
    }
    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.fondo_termohogar),
            contentDescription = "Fondo",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.1f)))

        Column(
            modifier = Modifier.fillMaxSize().padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // HEADER: Bluetooth
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Estado BT: $estadoConexion",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
                Button(
                    onClick = {
                        bluetoothController.conectar(
                            nombreDispositivo = "TermoHogar_ESP32",
                            onEstadoCambiado = { nuevoEstado ->
                                estadoConexion = nuevoEstado
                            },
                            onDatoRecibido = { datoRecibido ->
                                dbHelper.guardarLectura(datoRecibido)
                                historialRegistros = dbHelper.obtenerUltimasLecturas(5)

                                if (datoRecibido.contains("Temp:")) {
                                    val soloTemp = datoRecibido.substringAfter("Temp: ").substringBefore(" C").trim()
                                    temperaturaActual = "${soloTemp}°C"
                                }
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Vincular", color = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // CÍRCULO CENTRAL DE TEMPERATURA
            Box(
                modifier = Modifier
                    .size(220.dp)
                    .border(width = 2.dp, color = Color.White.copy(alpha = 0.7f), shape = CircleShape)
                    .background(color = Color.White.copy(alpha = 0.15f), shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "TEMPERATURA",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = "AMBIENTE",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = temperaturaActual,
                        color = Color.White,
                        fontSize = 50.sp,
                        fontWeight = FontWeight.Light
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Cálido y agradable",
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "🌡️", fontSize = 22.sp)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // TARJETA DE REGISTRO DE ACTUALIZACIONES
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Registro de Actualizaciones",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    historialRegistros.forEach { registro ->
                        Text(
                            text = registro,
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = 16.sp,
                            modifier = Modifier.padding(vertical = 3.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // TARJETA DE CONTROL (VENTILACIÓN)
            val colorEstado = if (sistemaEncendido) Color(0xFF4CAF50) else Color(0xFFFF5252)
            val textoEstado = if (sistemaEncendido) "SISTEMA ACTIVO" else "SISTEMA INACTIVO"

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.25f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Módulo de Ventilación",
                        color = Color.White,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = textoEstado,
                        color = colorEstado,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Button(
                            onClick = {
                                sistemaEncendido = true
                                bluetoothController.enviarComando("1")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(width = 110.dp, height = 46.dp)
                        ) {
                            Text("ON", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                        Button(
                            onClick = {
                                sistemaEncendido = false
                                bluetoothController.enviarComando("0")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF5252)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.size(width = 110.dp, height = 46.dp)
                        ) {
                            Text("OFF", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // BOTÓN SALIR (Con margen inferior para no tocar la barra del sistema)
            Button(
                onClick = {
                    bluetoothController.desconectar()
                    navController.navigateUp()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                shape = RoundedCornerShape(50),
                modifier = Modifier
                    .padding(bottom = 18.dp)
                    .border(1.5.dp, Color.White, RoundedCornerShape(50))
            ) {
                Text("<- Salir del Dashboard", color = Color.White, fontSize = 15.sp)
            }
        }
    }
}