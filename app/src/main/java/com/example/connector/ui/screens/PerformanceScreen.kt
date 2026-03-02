package com.example.connector.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.connector.ui.LogViewModel
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerformanceScreen(
    id: String,
    viewModel: LogViewModel,
    onNavigateBack: () -> Unit
) {
    val performanceLogs by viewModel.performanceLogs.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.errorMessage.collectAsState()

    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(id) {
        viewModel.fetchPerformance(id)
    }

    LaunchedEffect(performanceLogs) {
        if (performanceLogs.isNotEmpty()) {
            modelProducer.runTransaction {
                lineSeries {
                    series(performanceLogs.map { log ->
                        val timeParts = log.tiempoEjecucion.split(":")
                        if (timeParts.size == 3) {
                            timeParts[0].toFloat() * 3600 + timeParts[1].toFloat() * 60 + timeParts[2].toFloat()
                        } else {
                            log.tiempoEjecucion.replace(",", ".").toFloatOrNull() ?: 0f
                        }
                    })
                }
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Rendimiento del Proceso", color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)) {
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (error != null) {
                Text("Error: $error", color = Color.Red)
            } else if (performanceLogs.isEmpty()) {
                Text("No hay datos de rendimiento disponibles para este ID.")
            } else {
                Text(
                    "Evolución del Tiempo de Ejecución",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))

                CartesianChartHost(
                    chart = rememberCartesianChart(
                        rememberLineCartesianLayer(),
                        startAxis = rememberStartAxis(),
                        bottomAxis = rememberBottomAxis(),
                    ),
                    modelProducer = modelProducer,
                    modifier = Modifier.fillMaxWidth().height(250.dp)
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text("Historial de Ejecuciones", fontWeight = FontWeight.Bold)
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(performanceLogs) { log ->
                        ListItem(
                            headlineContent = { Text("Fecha: ${log.fechaInicio.take(16).replace("T", " ")}") },
                            supportingContent = { Text("Registros: ${log.cantidadRegistros}") },
                            trailingContent = { Text("${log.tiempoEjecucion} s", fontWeight = FontWeight.Bold) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
