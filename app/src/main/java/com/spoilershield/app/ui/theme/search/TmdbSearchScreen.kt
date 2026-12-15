package com.spoilershield.app.ui.theme.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.spoilershield.app.network.TmdbMedia
import com.spoilershield.app.viewmodel.TmdbViewModel

private val SearchBackground = Color(0xFF101827)
private val SearchCard = Color(0xFF1E293B)
private val SearchGreen = Color(0xFF4ADE80)
private val SearchText = Color(0xFF94A3B8)

@Composable
fun TmdbSearchScreen(
    onMediaSelected: (TmdbMedia) -> Unit,
    onBack: () -> Unit,
    tmdbViewModel: TmdbViewModel = viewModel()
) {

    var query by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("MOVIE") }

    val results by tmdbViewModel.searchResults.collectAsState()
    val isLoading by tmdbViewModel.isLoading.collectAsState()
    val errorMessage by tmdbViewModel.errorMessage.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SearchBackground)
            .padding(20.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {

            TextButton(onClick = onBack) {
                Text("← Volver", color = SearchGreen)
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = "Buscar contenido",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Ej: Avengers, Breaking Bad...")
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Button(
                onClick = {
                    selectedType = "MOVIE"
                    tmdbViewModel.clearResults()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedType == "MOVIE")
                        SearchGreen else SearchCard
                )
            ) {
                Text(
                    "Películas",
                    color = if (selectedType == "MOVIE")
                        SearchBackground else Color.White
                )
            }

            Button(
                onClick = {
                    selectedType = "SERIES"
                    tmdbViewModel.clearResults()
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (selectedType == "SERIES")
                        SearchGreen else SearchCard
                )
            ) {
                Text(
                    "Series",
                    color = if (selectedType == "SERIES")
                        SearchBackground else Color.White
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                if (selectedType == "MOVIE") {
                    tmdbViewModel.searchMovies(query)
                } else {
                    tmdbViewModel.searchSeries(query)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SearchGreen
            )
        ) {
            Text(
                "Buscar",
                color = SearchBackground,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        when {
            isLoading -> {

                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SearchGreen)
                }
            }

            errorMessage != null -> {

                Text(
                    text = errorMessage ?: "",
                    color = Color(0xFFF87171)
                )
            }

            results.isEmpty() -> {

                Text(
                    text = "Busca una película o serie para ver los resultados.",
                    color = SearchText,
                    fontSize = 14.sp
                )
            }

            else -> {

                Text(
                    text = "${results.size} resultados encontrados",
                    color = SearchGreen,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    items(results, key = { it.id }) { media ->

                        MediaSearchItem(
                            media = media,
                            onClick = {
                                onMediaSelected(media)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MediaSearchItem(
    media: TmdbMedia,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = SearchCard
        )
    ) {

        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            AsyncImage(
                model = media.posterPath?.let {
                    "https://image.tmdb.org/t/p/w185$it"
                },
                contentDescription = media.displayTitle,
                modifier = Modifier
                    .width(75.dp)
                    .height(110.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = media.displayTitle,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = media.displayDate.take(4).ifBlank {
                        "Año desconocido"
                    },
                    color = SearchText,
                    fontSize = 13.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Seleccionar contenido",
                    color = SearchGreen,
                    fontSize = 12.sp
                )
            }
        }
    }
}