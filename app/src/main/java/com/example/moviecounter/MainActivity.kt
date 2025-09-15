package com.example.moviecounter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.moviecounter.ui.theme.MovieCounterTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MovieCounterTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MovieCounter(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

data class Movie(var title: String, var watched: Boolean = false)

@Composable
fun MovieCounter(modifier: Modifier = Modifier, name: String) {
    var movieName by rememberSaveable { mutableStateOf("") }
    var showOnlyWatched by rememberSaveable { mutableStateOf(false) }

    // Simple in-memory list for demo purposes
    val movies = androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateListOf<Movie>()
    }

    val totalCount = movies.size
    val watchedCount = movies.count { it.watched }

    Column(
        modifier = modifier.padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Has añadido $totalCount películas. Vistas: $watchedCount")
        Spacer(modifier = Modifier.height(16.dp))
        TextField(
            value = movieName,
            onValueChange = { movieName = it },
            label = { Text("Nombre de la película") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = "Caracteres: ${movieName.length}")
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            val title = movieName.trim()
            if (title.isNotEmpty() && movies.none { it.title.equals(title, ignoreCase = true) }) {
                movies.add(Movie(title))
                movieName = ""
            }
        }) {
            Text("Añadir película")
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = {
            movies.clear()
            movieName = ""
        }) {
            Text("Limpiar lista")
        }
        Spacer(modifier = Modifier.height(16.dp))

        // Filtro de visualización
        androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Mostrar solo vistas")
            androidx.compose.material3.Switch(
                checked = showOnlyWatched,
                onCheckedChange = { showOnlyWatched = it }
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        val itemsToShow = if (showOnlyWatched) movies.filter { it.watched } else movies

        // Lista de películas con checkbox de "vista"
        androidx.compose.foundation.lazy.LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 8.dp)
        ) {
            items(itemsToShow.size) { index ->
                val movie = itemsToShow[index]
                androidx.compose.foundation.layout.Row(
                    modifier = Modifier.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.Checkbox(
                        checked = movie.watched,
                        onCheckedChange = { checked ->
                            movie.watched = checked
                            // Forzar recomposición: re-asignamos un elemento para que Compose detecte el cambio
                            val i = movies.indexOfFirst { it.title == movie.title }
                            if (i >= 0) {
                                movies[i] = movies[i].copy(watched = checked)
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = movie.title)
                }
            }
        }
    }
}


@Preview(showBackground = true)
@Composable
fun MovieCounterPreview() {
    MovieCounterTheme {
        MovieCounter(name = "Android")
    }
}