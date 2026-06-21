package com.example.appderecetas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                RecetasApp()
            }
        }
    }
}

data class Receta(
    val id: Int,
    val nombre: String,
    val ingredientes: List<String>,
    val preparacion: String
)

val recetasEjemplo = listOf(
    Receta(
        id = 1,
        nombre = "Tacos de pollo",
        ingredientes = listOf("Tortillas", "Pollo", "Cebolla", "Cilantro", "Salsa"),
        preparacion = "Cocina el pollo, desmenúzalo y sírvelo en tortillas con cebolla, cilantro y salsa."
    ),
    Receta(
        id = 2,
        nombre = "Ensalada César",
        ingredientes = listOf("Lechuga", "Pollo", "Crutones", "Queso parmesano", "Aderezo César"),
        preparacion = "Mezcla la lechuga con pollo, crutones, queso parmesano y aderezo."
    ),
    Receta(
        id = 3,
        nombre = "Hot cakes",
        ingredientes = listOf("Harina", "Leche", "Huevo", "Azúcar", "Mantequilla"),
        preparacion = "Mezcla los ingredientes y cocina porciones de masa en un sartén caliente."
    ),
    Receta(
        id = 4,
        nombre = "Pasta Alfredo",
        ingredientes = listOf("Pasta", "Crema", "Queso parmesano", "Mantequilla", "Ajo"),
        preparacion = "Cuece la pasta y mézclala con una salsa de crema, queso, mantequilla y ajo."
    )
)

data class RecetasUiState(
    val recetas: List<Receta> = recetasEjemplo,
    val recetaSeleccionada: Receta? = recetasEjemplo.first()
)

class RecetasViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(RecetasUiState())
    val uiState: StateFlow<RecetasUiState> = _uiState.asStateFlow()

    fun seleccionarReceta(id: Int) {
        _uiState.update { estado ->
            estado.copy(
                recetaSeleccionada = estado.recetas.firstOrNull { it.id == id }
            )
        }
    }
}

@Composable
fun RecetasApp(
    viewModel: RecetasViewModel = viewModel()
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxSize()
    ) {
        if (maxWidth >= 600.dp) {
            PantallaAdaptable(viewModel = viewModel)
        } else {
            NavegacionRecetas(viewModel = viewModel)
        }
    }
}

@Composable
fun NavegacionRecetas(
    viewModel: RecetasViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {
        composable("home") {
            val estado by viewModel.uiState.collectAsStateWithLifecycle()

            ListaRecetasScreen(
                recetas = estado.recetas,
                onRecetaClick = { id ->
                    viewModel.seleccionarReceta(id)
                    navController.navigate("detail/$id")
                }
            )
        }

        composable(
            route = "detail/{recetaId}",
            arguments = listOf(
                navArgument("recetaId") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val recetaId = backStackEntry.arguments?.getInt("recetaId") ?: 1

            LaunchedEffect(recetaId) {
                viewModel.seleccionarReceta(recetaId)
            }

            val estado by viewModel.uiState.collectAsStateWithLifecycle()

            DetalleRecetaScreen(
                receta = estado.recetaSeleccionada,
                onBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}

@Composable
fun PantallaAdaptable(
    viewModel: RecetasViewModel
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Row(
        modifier = Modifier.fillMaxSize()
    ) {
        ListaRecetasScreen(
            recetas = estado.recetas,
            onRecetaClick = { id ->
                viewModel.seleccionarReceta(id)
            },
            modifier = Modifier.weight(1f)
        )

        DetalleRecetaScreen(
            receta = estado.recetaSeleccionada,
            onBack = null,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun ListaRecetasScreen(
    recetas: List<Receta>,
    onRecetaClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Lista de Recetas",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(recetas) { receta ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clickable {
                            onRecetaClick(receta.id)
                        },
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = receta.nombre,
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Toca para ver detalles",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DetalleRecetaScreen(
    receta: Receta?,
    onBack: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        if (onBack != null) {
            Button(
                onClick = onBack
            ) {
                Text(text = "Regresar")
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        if (receta == null) {
            Text(
                text = "No se encontró la receta.",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            Text(
                text = "Detalle de Receta",
                style = MaterialTheme.typography.headlineMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = receta.nombre,
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Ingredientes:",
                style = MaterialTheme.typography.titleMedium
            )

            receta.ingredientes.forEach {
                Text(text = "• $it")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Preparación:",
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = receta.preparacion,
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}