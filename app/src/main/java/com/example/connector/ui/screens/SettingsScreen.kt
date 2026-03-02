package com.example.connector.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.connector.ui.LogViewModel
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: LogViewModel,
    onNavigateBack: () -> Unit
) {
    val savedConfig by viewModel.config.collectAsState(initial = null)

    val gson = remember { Gson() }
    var urlParts by remember { mutableStateOf(mutableListOf<String>()) }
    var headers by remember { mutableStateOf(mutableMapOf<String, String>()) }
    var timeoutInput by remember { mutableStateOf("1") }

    LaunchedEffect(savedConfig) {
        savedConfig?.let {
            urlParts = try {
                gson.fromJson<List<String>>(it.urlPartsJson, object : TypeToken<List<String>>() {}.type).toMutableList()
            } catch(e: Exception) { mutableListOf() }
            headers = try {
                gson.fromJson<Map<String, String>>(it.headersJson, object : TypeToken<Map<String, String>>() {}.type).toMutableMap()
            } catch(e: Exception) { mutableMapOf() }
            timeoutInput = it.timeoutMinutes.toString()
        }
    }

    val fullUrlPreview = urlParts.joinToString("")

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF1E1E1E))) {
        TopAppBar(
            title = { Text("Configuración", color = Color.White) },
            navigationIcon = {
                IconButton(onClick = onNavigateBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = Color.White)
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF2D2D2D))
        )

        LazyColumn(modifier = Modifier.padding(16.dp).weight(1f)) {
            item {
                Text("Partes de la URL", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))

                urlParts.forEachIndexed { index, part ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        TextField(
                            value = part,
                            onValueChange = { newValue ->
                                val newList = urlParts.toMutableList()
                                newList[index] = newValue
                                urlParts = newList
                            },
                            modifier = Modifier.weight(1f),
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF2D2D2D), unfocusedContainerColor = Color(0xFF2D2D2D), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        IconButton(onClick = {
                            val newList = urlParts.toMutableList()
                            newList.removeAt(index)
                            urlParts = newList
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                        }
                    }
                }

                Button(onClick = {
                    val newList = urlParts.toMutableList()
                    newList.add("")
                    urlParts = newList
                }, modifier = Modifier.padding(top = 8.dp)) {
                    Text("Agregar elemento")
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("Vista previa de la URL", color = Color.White, style = MaterialTheme.typography.titleMedium)
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF2D2D2D))) {
                    Text(text = fullUrlPreview, color = Color.White, modifier = Modifier.padding(8.dp), style = MaterialTheme.typography.bodySmall)
                }

                Spacer(modifier = Modifier.height(24.dp))
                Text("Tiempo de espera (minutos)", color = Color.White, style = MaterialTheme.typography.titleMedium)
                TextField(
                    value = timeoutInput,
                    onValueChange = { timeoutInput = it },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF2D2D2D), unfocusedContainerColor = Color(0xFF2D2D2D), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )

                Spacer(modifier = Modifier.height(24.dp))
                Text("Parámetros de encabezado", color = Color.White, style = MaterialTheme.typography.titleMedium)

                headers.forEach { (key, value) ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 4.dp)) {
                        TextField(
                            value = key,
                            onValueChange = { newKey ->
                                if (newKey != key) {
                                    val newMap = headers.toMutableMap()
                                    newMap.remove(key)
                                    newMap[newKey] = value
                                    headers = newMap
                                }
                            },
                            modifier = Modifier.weight(0.4f),
                            label = { Text("Key", color = Color.Gray) },
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF2D2D2D), unfocusedContainerColor = Color(0xFF2D2D2D), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        TextField(
                            value = value,
                            onValueChange = { newValue ->
                                val newMap = headers.toMutableMap()
                                newMap[key] = newValue
                                headers = newMap
                            },
                            modifier = Modifier.weight(0.6f),
                            label = { Text("Value", color = Color.Gray) },
                            colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFF2D2D2D), unfocusedContainerColor = Color(0xFF2D2D2D), focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                        )
                        IconButton(onClick = {
                            val newMap = headers.toMutableMap()
                            newMap.remove(key)
                            headers = newMap
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = Color.Red)
                        }
                    }
                }

                Button(onClick = {
                    val newMap = headers.toMutableMap()
                    newMap["Nuevo_Header_${headers.size + 1}"] = ""
                    headers = newMap
                }, modifier = Modifier.padding(top = 8.dp)) {
                    Text("Agregar encabezado")
                }
            }
        }

        Button(
            onClick = {
                viewModel.saveConfig(urlParts, headers, timeoutInput.toIntOrNull() ?: 1)
                onNavigateBack()
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Guardar y Volver", color = Color.White)
        }
    }
}
