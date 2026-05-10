package com.example.buscadordepersonajesdestarwarsgasparianoalvarezismael

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MiAppDeTarea()
        }
    }
}

data class Persona(
    val id: Int,
    val name: String
)

interface CosasDeInternet {
    @GET("users")
    suspend fun traerUsuarios(): List<Persona>
}

object Conexion {
    val api: CosasDeInternet by lazy {
        Retrofit.Builder()
            .baseUrl("https://jsonplaceholder.typicode.com/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CosasDeInternet::class.java)
    }
}

@Composable
fun MiAppDeTarea() {
    var comoVaLaCarga by remember { mutableStateOf("cargando") }
    var listaDeGente by remember { mutableStateOf(emptyList<Persona>()) }

    LaunchedEffect(Unit) {
        try {
            delay(2000)
            listaDeGente = Conexion.api.traerUsuarios()
            comoVaLaCarga = "listo"
        } catch (e: Exception) {
            comoVaLaCarga = "fallo"
        }
    }

    Surface(modifier = Modifier.fillMaxSize()) {
        when (comoVaLaCarga) {
            "cargando" -> PantallaDeCarga()
            "fallo" -> PantallaQueFalla()
            "listo" -> PantallaConLosDatos(listaDeGente)
        }
    }
}

@Composable
fun PantallaDeCarga() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator()
            Spacer(modifier = Modifier.height(20.dp))
            Text("Cargando datos...")
        }
    }
}

@Composable
fun PantallaQueFalla() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("No hay internet o algo falló", color = Color.Red, fontSize = 20.sp)
    }
}

@Composable
fun PantallaConLosDatos(personas: List<Persona>) {
    LazyColumn(modifier = Modifier.fillMaxSize()) {
        items(personas) { persona ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(15.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AsyncImage(
                        model = "https://robohash.org/${persona.id}?set=set2",
                        contentDescription = "Foto del usuario",
                        modifier = Modifier.size(70.dp)
                    )

                    Spacer(modifier = Modifier.width(15.dp))

                    Text(
                        text = persona.name,
                        fontSize = 22.sp
                    )
                }
            }
        }
    }
}