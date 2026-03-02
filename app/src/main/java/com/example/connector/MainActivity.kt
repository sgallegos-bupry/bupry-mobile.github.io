package com.example.connector

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.connector.data.AppDatabase
import com.example.connector.data.LogRepository
import com.example.connector.ui.LogViewModel
import com.example.connector.ui.components.DrawerHeader
import com.example.connector.ui.screens.LoginScreen
import com.example.connector.ui.screens.MainScreen
import com.example.connector.ui.screens.PerformanceScreen
import com.example.connector.ui.screens.SettingsScreen
import com.example.connector.ui.theme.ConnectorTheme
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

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
