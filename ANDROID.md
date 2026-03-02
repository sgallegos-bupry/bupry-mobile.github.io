# Bupry Connector - Android

**Paquete:** `com.example.connector`
**Version:** 1.0 (versionCode 1)
**Min SDK:** 24 (Android 7.0) | **Target SDK:** 35 (Android 15)

---

## Descripcion

Aplicacion Android nativa para **monitoreo de fuentes de datos SAP**. Permite visualizar el estado de procesos de integracion (data sources), revisar logs de rendimiento y configurar dinamicamente la conexion al backend.

---

## Stack Tecnologico

| Componente | Tecnologia | Version |
|---|---|---|
| Lenguaje | Kotlin | 2.0.21 |
| UI | Jetpack Compose + Material 3 | BOM 2024.09.00 |
| Navegacion | Navigation Compose | 2.8.3 |
| HTTP Client | Retrofit 2 + OkHttp | 2.9.0 |
| Serializacion | Gson | via Retrofit |
| Base de datos | Room | 2.6.1 |
| Graficas | Vico | 2.0.0-alpha.28 |
| Splash Screen | AndroidX SplashScreen | 1.0.1 |
| Build System | Gradle (Kotlin DSL) | AGP 8.13.2 |

---

## Estructura del Proyecto

```
app/src/main/java/com/example/connector/
├── MainActivity.kt              # Activity + NavHost + Drawer
├── api/
│   └── ApiService.kt            # Interface Retrofit (2 endpoints)
├── data/
│   ├── AppConfig.kt             # Entidad Room (configuracion)
│   ├── AppDatabase.kt           # Base de datos Room (version 2)
│   ├── ConfigDao.kt             # DAO para configuracion
│   └── LogRepository.kt         # Repositorio con logica de red
├── model/
│   ├── DataSourceLog.kt         # Modelo de log de fuente de datos
│   └── PerformanceLog.kt        # Modelo de log de rendimiento
└── ui/
    ├── LogViewModel.kt          # ViewModel principal
    ├── components/
    │   ├── BupryLoadingIndicator.kt  # Indicador de carga rotatorio
    │   └── DrawerHeader.kt           # Cabecera del Navigation Drawer
    ├── screens/
    │   ├── LoginScreen.kt        # Pantalla de login
    │   ├── MainScreen.kt         # Dashboard + StatusCard
    │   ├── PerformanceScreen.kt  # Graficas de rendimiento (Vico)
    │   └── SettingsScreen.kt     # Configuracion de URL/headers/timeout
    └── theme/
        ├── Color.kt              # Paleta de colores Bupry
        ├── Theme.kt              # Tema Material3 (claro/oscuro)
        └── Type.kt               # Tipografia
```

---

## Pantallas

| Pantalla | Archivo | Descripcion |
|---|---|---|
| Login | `ui/screens/LoginScreen.kt` | Email + password, credenciales hardcoded por ahora |
| Dashboard | `ui/screens/MainScreen.kt` | Lista de data sources con estado, colores e indicador parpadeante |
| Rendimiento | `ui/screens/PerformanceScreen.kt` | Grafica de linea (Vico) + historial de ejecuciones |
| Configuracion | `ui/screens/SettingsScreen.kt` | URL por partes, headers dinamicos, timeout, persistido en Room |

---

## Compilar y Ejecutar

```bash
# Debug build
./gradlew assembleDebug

# Instalar en dispositivo conectado
./gradlew installDebug
```

---

## Arquitectura

- **Patron:** Repository + ViewModel + Compose
- **Navegacion:** Navigation Compose con NavHost (login, home, settings, performance/{id})
- **Persistencia:** Room para configuracion (URL, headers, timeout)
- **Red:** Retrofit 2 con OkHttp, URL construida dinamicamente desde la configuracion guardada
