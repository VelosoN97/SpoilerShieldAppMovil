package com.spoilershield.app

import android.R
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.spoilershield.app.ui.theme.SpoilerShieldTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            SpoilerShieldTheme {
                SpoilerShieldApp()
            }
        }
    }
}

private val DarkBackground = Color(0xFF101827)
private val CardBackground = Color(0xFF1E293B)
private val AccentGreen = Color(0xFF4ADE80)
private val SecondaryText = Color(0xFF94A3B8)

@Composable
fun SpoilerShieldApp() {

    Scaffold(
        containerColor = DarkBackground,
        bottomBar = {
            NavigationBar(
                containerColor = CardBackground
            ) {
                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Text("⌂", fontSize = 22.sp) },
                    label = { Text("Inicio") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Text("🎬") },
                    label = { Text("Contenido") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Text("🛡️") },
                    label = { Text("Protección") }
                )

                NavigationBarItem(
                    selected = false,
                    onClick = {},
                    icon = { Text("⚙") },
                    label = { Text("Ajustes") }
                )
            }
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(innerPadding)
                .padding(20.dp)
        ) {
            //encabezado

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SPOILER",
                        color = Color.White,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "SHIELD",
                        color = AccentGreen,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = "🛡️",
                    fontSize = 38.sp
                )
            }
            Spacer(modifier = Modifier.height(30.dp))

            //bienvenida

            Text(
                text = "¡Hola! 👋",
                color = Color.White,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Tu protección contra spoilers comienza aquí.",
                color = SecondaryText,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(25.dp))

            //estado de proteccion

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardBackground
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        text = "ESTADO DE PROTECCIÓN",
                        color = SecondaryText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🛡️",
                            fontSize = 27.sp
                        )
                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "Protección no activada",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Configura tus contenidos para comenzar.",
                                color = SecondaryText,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(30.dp))

            //contenidos protegidos

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mis películas y series.",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "0 títulos",
                    color = AccentGreen,
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.height(15.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = CardBackground
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(25.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🎬",
                        fontSize = 42.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Todavía no tienes títulos",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Agrega una película o serie para protegerla.",
                        color = SecondaryText,
                        fontSize = 12.sp
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            //boton agregar

            Button(
                onClick = {},
                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentGreen
                )
            ) {
                Text(
                    text = "+  Agregar película o serie",
                    color = DarkBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}