
package com.spoilershield.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.spoilershield.app.database.DatabaseProvider
import com.spoilershield.app.detection.MediaCaptureManager
import com.spoilershield.app.repository.ProtectedMediaRepository
import com.spoilershield.app.ui.theme.SpoilerShieldTheme
import com.spoilershield.app.viewmodel.ProtectedMediaViewModel
import com.spoilershield.app.viewmodel.ViewModelFactory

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

    val context = LocalContext.current

    // BASE DE DATOS Y VIEWMODEL

    val database = remember {
        DatabaseProvider.getDatabase(context)
    }

    val repository = remember {
        ProtectedMediaRepository(database.protectedMediaDao())
    }

    val factory = remember {
        ViewModelFactory(repository)
    }

    val mediaViewModel: ProtectedMediaViewModel = viewModel(
        factory = factory
    )

    val mediaList by mediaViewModel.mediaList.collectAsState()

    // CAPTURA DE PANTALLA

    val captureManager = remember {
        MediaCaptureManager(context)
    }

    var isProtectionActive by remember {
        mutableStateOf(false)
    }

    var statusMessage by remember {
        mutableStateOf("Esperando autorización")
    }

    // FORMULARIO

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var newTitle by remember {
        mutableStateOf("")
    }

    var selectedType by remember {
        mutableStateOf("MOVIE")
    }

    val captureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->

        if (
            result.resultCode == Activity.RESULT_OK &&
            result.data != null
        ) {

            captureManager.startCapture(
                result.resultCode,
                result.data!!
            )

            isProtectionActive = true
            statusMessage = "Sesión de captura iniciada"

        } else {

            isProtectionActive = false
            statusMessage = "Autorización no concedida"
        }
    }

    Scaffold(
        containerColor = DarkBackground,

        bottomBar = {

            NavigationBar(
                containerColor = CardBackground
            ) {

                NavigationBarItem(
                    selected = true,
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

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(DarkBackground)
                .padding(innerPadding)
                .padding(20.dp),

            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {

            // ENCABEZADO

            item {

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
            }

            // BIENVENIDA

            item {

                Column {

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
                }
            }

            // ESTADO DE CAPTURA

            item {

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
                                text = if (isProtectionActive) "🛡️" else "🔒",
                                fontSize = 27.sp
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {

                                Text(
                                    text = if (isProtectionActive)
                                        "Sesión de captura activa"
                                    else
                                        "Protección no activada",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )

                                Text(
                                    text = statusMessage,
                                    color = SecondaryText,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        Button(
                            onClick = {

                                if (!isProtectionActive) {

                                    captureLauncher.launch(
                                        captureManager.createCaptureIntent()
                                    )

                                } else {

                                    captureManager.stopCapture()

                                    isProtectionActive = false
                                    statusMessage = "Sesión detenida"
                                }
                            },

                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),

                            shape = RoundedCornerShape(12.dp),

                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isProtectionActive)
                                    Color(0xFFDC2626)
                                else
                                    AccentGreen
                            )

                        ) {

                            Text(
                                text = if (isProtectionActive)
                                    "Detener captura"
                                else
                                    "Activar protección",

                                color = if (isProtectionActive)
                                    Color.White
                                else
                                    DarkBackground,

                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // TITULOS REGISTRADOS

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Mis películas y series",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "${mediaList.size} títulos",
                        color = AccentGreen,
                        fontSize = 12.sp
                    )
                }
            }

            if (mediaList.isEmpty()) {

                item {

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
                }

            } else {

                items(
                    items = mediaList,
                    key = { it.id }
                ) { media ->

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = CardBackground
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {

                                    Text(
                                        text = media.title,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )

                                    Text(
                                        text = if (media.mediaType == "MOVIE")
                                            "Película"
                                        else
                                            "Serie",
                                        color = SecondaryText,
                                        fontSize = 12.sp
                                    )
                                }

                                Switch(
                                    checked = media.isActive,
                                    onCheckedChange = { active ->
                                        mediaViewModel.updateProtection(
                                            media.id,
                                            active
                                        )
                                    }
                                )
                            }

                            TextButton(
                                onClick = {
                                    mediaViewModel.deleteMedia(media)
                                }
                            ) {

                                Text(
                                    text = "Eliminar título",
                                    color = Color(0xFFF87171)
                                )
                            }
                        }
                    }
                }
            }

            // BOTON AGREGAR

            item {

                Button(
                    onClick = {
                        newTitle = ""
                        selectedType = "MOVIE"
                        showAddDialog = true
                    },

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

    // VENTANA PARA AGREGAR TITULOS

    if (showAddDialog) {

        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
            },

            containerColor = CardBackground,

            title = {
                Text(
                    text = "Agregar contenido",
                    color = Color.White
                )
            },

            text = {

                Column {

                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = {
                            newTitle = it
                        },
                        label = {
                            Text("Nombre de la película o serie")
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(15.dp))

                    Text(
                        text = "Tipo de contenido",
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {

                        RadioButton(
                            selected = selectedType == "MOVIE",
                            onClick = {
                                selectedType = "MOVIE"
                            }
                        )

                        Text(
                            text = "Película",
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.width(12.dp))

                        RadioButton(
                            selected = selectedType == "SERIES",
                            onClick = {
                                selectedType = "SERIES"
                            }
                        )

                        Text(
                            text = "Serie",
                            color = Color.White
                        )
                    }
                }
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        if (newTitle.isNotBlank()) {

                            mediaViewModel.addMedia(
                                newTitle,
                                selectedType
                            )

                            showAddDialog = false
                        }
                    }
                ) {

                    Text(
                        text = "Guardar",
                        color = AccentGreen
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showAddDialog = false
                    }
                ) {

                    Text(
                        text = "Cancelar",
                        color = SecondaryText
                    )
                }
            }
        )
    }
}
