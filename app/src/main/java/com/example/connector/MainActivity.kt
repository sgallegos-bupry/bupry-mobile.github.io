package com.example.connector

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.connector.data.AppDatabase
import com.example.connector.data.LogRepository
import com.example.connector.model.DataSourceLog
import com.example.connector.model.PerformanceLog
import com.example.connector.ui.LogViewModel
import com.example.connector.ui.theme.ConnectorTheme
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottomAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStartAxis
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.lineSeries
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : ComponentActivity() {
    
    private lateinit var viewModel: LogViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        
        // Inicialización rápida de datos
        val db = AppDatabase.getDatabase(applicationContext)
        val repository = LogRepository(db.configDao())
        viewModel = LogViewModel(repository)

        enableEdgeToEdge()
        
        setContent {
            ConnectorTheme {
                val snackbarHostState = remember { SnackbarHostState() }
                val navController = rememberNavController()
                val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
                val scope = rememberCoroutineScope()
                
                val logs by viewModel.logs.collectAsState()
                val currentUser = logs.firstOrNull()

                LaunchedEffect(Unit) {
                    viewModel.uiEvent.collectLatest { event ->
                        when(event) {
                            is LogViewModel.UiEvent.ShowSnackbar -> {
                                snackbarHostState.showSnackbar(event.message)
                            }
                        }
                    }
                }

                ModalNavigationDrawer(
                    drawerState = drawerState,
                    drawerContent = {
                        ModalDrawerSheet {
                            DrawerHeader(currentUser)
                            HorizontalDivider()
                            NavigationDrawerItem(
                                label = { Text("Inicio") },
                                selected = false,
                                onClick = { 
                                    scope.launch { drawerState.close() }
                                    navController.navigate("home") {
                                        popUpTo("home") { inclusive = true }
                                    }
                                },
                                icon = { Icon(Icons.Default.Home, contentDescription = null) }
                            )
                            NavigationDrawerItem(
                                label = { Text("Configuración") },
                                selected = false,
                                onClick = { 
                                    scope.launch { drawerState.close() }
                                    navController.navigate("settings") 
                                },
                                icon = { Icon(Icons.Default.Settings, contentDescription = null) }
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            NavigationDrawerItem(
                                label = { Text("Cerrar sesión") },
                                selected = false,
                                onClick = { 
                                    scope.launch { drawerState.close() }
                                    navController.navigate("login") {
                                        popUpTo(0)
                                    }
                                },
                                icon = { Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null) }
                            )
                        }
                    }
                ) {
                    Scaffold(
                        modifier = Modifier.fillMaxSize(),
                        snackbarHost = { SnackbarHost(snackbarHostState) },
                        containerColor = Color.White
                    ) { innerPadding ->
                        NavHost(
                            navController = navController,
                            startDestination = "login",
                            modifier = Modifier.padding(innerPadding)
                        ) {
                            composable("login") {
                                LoginScreen(
                                    onLoginSuccess = {
                                        navController.navigate("home") {
                                            popUpTo("login") { inclusive = true }
                                        }
                                    },
                                    onShowSnackbar = { message ->
                                        scope.launch { snackbarHostState.showSnackbar(message) }
                                    }
                                )
                            }
                            composable("home") {
                                MainScreen(
                                    viewModel = viewModel,
                                    onOpenDrawer = { scope.launch { drawerState.open() } },
                                    onShowSnackbar = { message ->
                                        scope.launch { snackbarHostState.showSnackbar(message) }
                                    },
                                    onViewPerformance = { id ->
                                        navController.navigate("performance/$id")
                                    }
                                )
                            }
                            composable("settings") {
                                SettingsScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                            composable("performance/{id}") { backStackEntry ->
                                val id = backStackEntry.arguments?.getString("id") ?: ""
                                PerformanceScreen(
                                    id = id,
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var rememberMe by remember { mutableStateOf(false) }

    val isFormValid = email.isNotBlank() && password.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_bupry_inicio),
            contentDescription = "Bupry Logo",
            modifier = Modifier
                .width(200.dp)
                .height(100.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(32.dp))

        TextField(
            value = email,
            onValueChange = { email = it },
            placeholder = { Text("Email", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF5F5F5),
                unfocusedContainerColor = Color(0xFFF5F5F5),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(4.dp),
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
        )

        Spacer(modifier = Modifier.height(12.dp))

        TextField(
            value = password,
            onValueChange = { password = it },
            placeholder = { Text("Contraseña", color = Color.Gray) },
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = {
                if (isFormValid && email == "admin" && password == "admin123") onLoginSuccess()
            }),
            trailingIcon = {
                val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(imageVector = image, contentDescription = null, tint = Color.Gray)
                }
            },
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF5F5F5),
                unfocusedContainerColor = Color(0xFFF5F5F5),
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            shape = RoundedCornerShape(4.dp),
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "¿Se te olvidó tu contraseña?",
            color = MaterialTheme.colorScheme.primary,
            fontSize = 14.sp,
            modifier = Modifier
                .align(Alignment.Start)
                .clickable { /* Acción de recuperación */ }
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.Start)
        ) {
            Checkbox(
                checked = rememberMe,
                onCheckedChange = { rememberMe = it },
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
            )
            Text(text = "Mantenme logueado", color = Color.Gray, fontSize = 14.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (email == "admin" && password == "admin123") {
                    onLoginSuccess()
                } else {
                    onShowSnackbar("Credenciales incorrectas")
                }
            },
            enabled = isFormValid,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = RoundedCornerShape(24.dp)
        ) {
            Text("Iniciar sesión", fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = "O inicie con ", color = Color.Black, fontSize = 14.sp)
            Spacer(modifier = Modifier.width(4.dp))
            Surface(
                modifier = Modifier.size(24.dp),
                color = Color.White,
                shadowElevation = 1.dp
            ) {
                Column(modifier = Modifier.padding(2.dp)) {
                    Row(modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFFF25022)))
                        Spacer(modifier = Modifier.width(1.dp))
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF7FBA00)))
                    }
                    Spacer(modifier = Modifier.height(1.dp))
                    Row(modifier = Modifier.weight(1f)) {
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFF00A4EF)))
                        Spacer(modifier = Modifier.width(1.dp))
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color(0xFFFFB900)))
                    }
                }
            }
        }
    }
}

@Composable
fun BupryLoadingIndicator(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Icon(
        painter = painterResource(id = R.drawable.ic_loading_bupry),
        contentDescription = "Cargando...",
        tint = Color.Unspecified,
        modifier = modifier.size(48.dp).rotate(angle)
    )
}

@Composable
fun DrawerHeader(user: DataSourceLog?) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
            .padding(24.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = user?.usuarioNombre ?: "Usuario no identificado",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = user?.usuarioEmail ?: "Inicie sesión para ver detalles",
            color = Color.White.copy(alpha = 0.8f),
            fontSize = 14.sp
        )
    }
}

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
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE0E0E0))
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
