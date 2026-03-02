package com.example.connector.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.connector.R
import com.example.connector.model.DataSourceLog
import com.example.connector.ui.LogViewModel
import com.example.connector.ui.components.BupryLoadingIndicator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: LogViewModel,
    onOpenDrawer: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    onViewPerformance: (String) -> Unit
) {
    val logs by viewModel.logs.collectAsState()
    val error by viewModel.errorMessage.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val clipboardManager = LocalClipboardManager.current

    LaunchedEffect(Unit) {
        if (logs.isEmpty()) {
            viewModel.fetchLogs()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "bupry",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                    Text(
                        ".ai",
                        color = Color(0xFF00E5FF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onOpenDrawer) {
                    Icon(Icons.Default.Menu, contentDescription = "Menú", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = MaterialTheme.colorScheme.primary
            ),
            actions = {
                IconButton(onClick = { viewModel.fetchLogs() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Actualizar", tint = Color.White)
                }
            }
        )

        if (isLoading) {
            Box(modifier = Modifier.fillMaxWidth().height(4.dp), contentAlignment = Alignment.Center) {
                BupryLoadingIndicator(modifier = Modifier.offset(y = 40.dp))
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Administrador de SAP",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }

        error?.let { errorMessage ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.padding(16.dp).fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "Error: $errorMessage", color = MaterialTheme.colorScheme.onErrorContainer, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                    IconButton(onClick = {
                        clipboardManager.setText(AnnotatedString(errorMessage))
                        onShowSnackbar("Error copiado")
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copiar", tint = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }
        }

        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            items(logs) { log ->
                StatusCard(log, onShowSnackbar, onViewPerformance)
            }
        }
    }
}

@Composable
fun StatusCard(
    log: DataSourceLog,
    onShowSnackbar: (String) -> Unit,
    onViewPerformance: (String) -> Unit
) {
    val clipboardManager = LocalClipboardManager.current

    val statusColor = when (log.estado.lowercase()) {
        "error" -> Color.Red
        "complete" -> Color(0xFF4CAF50)
        "active" -> Color(0xFFFFC107)
        "stoped" -> Color(0xFF2196F3)
        else -> Color.Gray
    }

    val shouldBlink = log.estado.lowercase() == "error" || log.estado.lowercase() == "active"

    val infiniteTransition = rememberInfiniteTransition(label = "blink")
    val alpha by if (shouldBlink) {
        infiniteTransition.animateFloat(
            initialValue = 1f,
            targetValue = 0.3f,
            animationSpec = infiniteRepeatable(
                animation = tween(800, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "alpha"
        )
    } else {
        remember { mutableStateOf(1f) }
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        border = BorderStroke(1.dp, Color(0xFFE0E0E0))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_medapps),
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier
                        .size(32.dp)
                        .alpha(alpha)
                )
                Spacer(modifier = Modifier.size(12.dp))
                Text(
                    text = log.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f),
                    fontWeight = FontWeight.Bold
                )
                Row {
                    IconButton(onClick = { onViewPerformance(log.id) }) {
                        Icon(Icons.Default.Insights, contentDescription = "Rendimiento", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = {
                        val textToCopy = "Log: ${log.nombre}\nEstado: ${log.estado}\nMensaje: ${log.mensaje}"
                        clipboardManager.setText(AnnotatedString(textToCopy))
                        onShowSnackbar("Log copiado")
                    }) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copiar", modifier = Modifier.size(18.dp))
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = log.configuracion,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color(0xFFE0E0E0))
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = log.estado.uppercase(),
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = log.fechaInicio.take(16).replace("T", " "),
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.Gray
                )
            }
        }
    }
}
