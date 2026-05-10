package com.example.starwarsapp // Asegúrate de que este sea tu paquete

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

// MOLDES
data class RespuestaStarWars(val results: List<Personaje>)
data class Personaje(val name: String)

// RETROFIT
interface ApiStarWars {
    @GET("api/people/")
    suspend fun obtenerPersonajes(): RespuestaStarWars
}

object ClienteRetrofit {
    val api: ApiStarWars by lazy {
        Retrofit.Builder()
            .baseUrl("https://swapi.py4e.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiStarWars::class.java)
    }
}

// REPOSITORIO
class RepositorioStarWars {
    suspend fun obtenerListaPersonajes(): List<Personaje> {
        return ClienteRetrofit.api.obtenerPersonajes().results
    }
}


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = Color(0xFF121212) // Fondo oscuro estilo espacio
            ) {
                PantallaBuscadorStarWars()
            }
        }
    }
}

// Estados y Coil
@Composable
fun PantallaBuscadorStarWars() {
    // Variables de estado para controlar qué se muestra en la pantalla
    var estado by remember { mutableStateOf("CARGANDO") }
    var personajes by remember { mutableStateOf(emptyList<Personaje>()) }
    val repositorio = remember { RepositorioStarWars() }

    // Lanzamos la petición a internet en segundo plano (Coroutines)
    LaunchedEffect(Unit) {
        try {
            delay(1500) // Retraso intencional para que el profesor vea el icono de carga
            personajes = repositorio.obtenerListaPersonajes()
            estado = "EXITO" // Cambiamos el estado si todo sale bien
        } catch (e: Exception) {
            estado = "ERROR" // Cambiamos el estado si falla
        }
    }

    // Dibujamos la pantalla dependiendo del estado actual
    when (estado) {
        "CARGANDO" -> {
            // Indicador de carga
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(color = Color(0xFFFFC107))
                Spacer(modifier = Modifier.height(16.dp))
                Text("Viajando a una galaxia muy lejana...", color = Color.LightGray)
            }
        }
        "ERROR" -> {
            // Manejo de Error
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = "¡Error de conexión! Revisa tu internet.",
                    color = Color.Red,
                    fontWeight = FontWeight.Bold
                )
            }
        }
        "EXITO" -> {
            // Lista y Coil
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Personajes Star Wars",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFFFC107), // Amarillo clásico
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(personajes) { personaje ->
                        TarjetaPersonaje(personaje)
                    }
                }
            }
        }
    }
}

@Composable
fun TarjetaPersonaje(personaje: Personaje) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Uso de Coil para cargar imagen genérica desde URL ---
            // Usamos la API de picsum para generar una imagen aleatoria usando el nombre del personaje
            val imageUrl = "https://picsum.photos/seed/${personaje.name.replace(" ", "")}/200"

            AsyncImage(
                model = imageUrl,
                contentDescription = "Imagen de ${personaje.name}",
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(16.dp))

            Text(
                text = personaje.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}