package com.jarvis.ai.printing3d

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import okhttp3.*
import kotlin.math.cos
import kotlin.math.sin

enum class JarvisState {
    STANDBY, LISTENING, PROCESSING, ALERT
}

class MainActivity : ComponentActivity() {
    private var webSocket: WebSocket? = null
    private val client = OkHttpClient()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Conexión WebSocket directa a la IP de tu PC
        connectToJarvisPC("ws://192.168.100.13:8080/jarvis/")

        setContent {
            MaterialTheme {
                JarvisScreen(onSendMessage = { msg -> webSocket?.send(msg) })
            }
        }
    }

    private fun connectToJarvisPC(url: String) {
        val request = Request.Builder().url(url).build()
        webSocket = client.newWebSocket(request, object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                println("🟢 Conectado al Servidor Maestro de Jarvis en la PC")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                println("📩 Respuesta de Jarvis: $text")
            }
        })
    }
}

@Composable
fun JarvisScreen(onSendMessage: (String) -> Unit) {
    var currentState by remember { mutableStateOf(JarvisState.STANDBY) }

    val primaryColor by animateColorAsState(
        targetValue = when (currentState) {
            JarvisState.STANDBY -> Color(0xFF00E5FF)
            JarvisState.LISTENING -> Color(0xFF0077FF)
            JarvisState.PROCESSING -> Color(0xFFFFD700)
            JarvisState.ALERT -> Color(0xFFFF1744)
        },
        animationSpec = tween(durationMillis = 800)
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E17)),
        contentAlignment = Alignment.Center
    ) {
        JarvisOrbNative(primaryColor = primaryColor)

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "JARVIS 3D - CONECTADO (192.168.100.13)",
                color = primaryColor,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(onClick = { 
                    currentState = JarvisState.LISTENING
                    onSendMessage("Hola Jarvis, estado del laminado")
                }) {
                    Text("Hablar")
                }
                Button(onClick = { currentState = JarvisState.PROCESSING }) {
                    Text("Procesar")
                }
                Button(
                    onClick = { currentState = JarvisState.ALERT },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF1744))
                ) {
                    Text("Alerta")
                }
            }
        }
    }
}

@Composable
fun JarvisOrbNative(primaryColor: Color) {
    val infiniteTransition = rememberInfiniteTransition(label = "Orb")
    
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(4000, easing = LinearEasing)), label = "Rot"
    )

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.85f, targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "Pulse"
    )

    Canvas(modifier = Modifier.size(280.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        val baseRadius = (size.minDimension / 3) * pulseScale

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(primaryColor, primaryColor.copy(alpha = 0.3f), Color.Transparent),
                center = center, radius = baseRadius
            ),
            radius = baseRadius, center = center
        )

        for (i in 0 until 36) {
            val angleRad = Math.toRadians((i * 10 + rotationAngle).toDouble())
            val orbitalRadius = baseRadius * 1.3f
            val x = center.x + (orbitalRadius * cos(angleRad)).toFloat()
            val y = center.y + (orbitalRadius * sin(angleRad)).toFloat()

            drawCircle(
                color = primaryColor.copy(alpha = 0.8f),
                radius = 4.dp.toPx(),
                center = Offset(x, y)
            )
        }
    }
}
