# Diagnostico del Proyecto: Connector

**Fecha:** 2026-02-27
**Paquete:** `com.example.connector`
**Version:** 1.0 (versionCode 1)

---

## 1. Resumen Ejecutivo

Connector es una aplicacion Android nativa desarrollada en Kotlin con Jetpack Compose. Su proposito es servir como **monitor de fuentes de datos SAP**, permitiendo visualizar el estado de procesos de integracion (data sources), revisar logs de rendimiento y configurar dinamicamente la conexion al backend (URL, headers, timeout).

El proyecto esta en una **fase inicial funcional** (un solo commit "Initial commit"). La estructura es limpia y sigue convenciones modernas de Android, pero concentra toda la UI en un unico archivo (`MainActivity.kt` con 850 lineas), carece de tests reales y tiene varios puntos de mejora en seguridad y arquitectura.

---

## 2. Estructura del Proyecto

```
Connector/
├── app/
│   └── src/main/java/com/example/connector/
│       ├── MainActivity.kt          # Activity + NavHost + Drawer (~130 lineas)
│       ├── api/
│       │   └── ApiService.kt        # Interface Retrofit (2 endpoints)
│       ├── data/
│       │   ├── AppConfig.kt         # Entidad Room (configuracion)
│       │   ├── AppDatabase.kt       # Base de datos Room (version 2)
│       │   ├── ConfigDao.kt         # DAO para configuracion
│       │   └── LogRepository.kt     # Repositorio con logica de red
│       ├── model/
│       │   ├── DataSourceLog.kt     # Modelo de log de fuente de datos
│       │   └── PerformanceLog.kt    # Modelo de log de rendimiento
│       └── ui/
│           ├── LogViewModel.kt      # ViewModel principal
│           ├── components/
│           │   ├── BupryLoadingIndicator.kt  # Indicador de carga rotatorio
│           │   └── DrawerHeader.kt           # Cabecera del Navigation Drawer
│           ├── screens/
│           │   ├── LoginScreen.kt        # Pantalla de login
│           │   ├── MainScreen.kt         # Dashboard + StatusCard
│           │   ├── PerformanceScreen.kt  # Graficas de rendimiento (Vico)
│           │   └── SettingsScreen.kt     # Configuracion de URL/headers/timeout
│           └── theme/
│               ├── Color.kt         # Paleta de colores Bupry
│               ├── Theme.kt         # Tema Material3 (claro/oscuro)
│               └── Type.kt          # Tipografia
├── migration/                       # Codigo Flutter original (referencia)
│   └── lib/                         # main.dart, screens/, services/, etc.
├── build.gradle.kts
├── settings.gradle.kts
└── gradle/libs.versions.toml        # Version catalog
```

**Total de archivos Kotlin fuente:** 18
**Lineas de codigo principal:** ~1,100 (estimado)

---

## 3. Funcionalidades Implementadas

| Funcionalidad | Estado | Descripcion |
|---|---|---|
| Splash Screen | Completa | Usa SplashScreen API de Android 12+ con icono y color Bupry |
| Login | Basica | Pantalla con email/password, credenciales hardcoded (`admin`/`admin123`) |
| Dashboard principal | Completa | Lista de data sources con estado, colores e indicador parpadeante |
| Navigation Drawer | Completa | Menu lateral con Inicio, Configuracion y Cerrar sesion |
| Configuracion | Completa | URL por partes, headers dinamicos, timeout configurable, persistido en Room |
| Rendimiento | Completa | Grafica de linea (Vico) + historial de ejecuciones por data source |
| Manejo de errores | Parcial | Errores HTTP mapeados, card de error con opcion de copiar |
| Indicador de carga | Completa | Icono Bupry rotatorio personalizado |
| Copiar al portapapeles | Completa | En cards de log y en errores |

---

## 4. Stack Tecnologico

| Componente | Tecnologia | Version |
|---|---|---|
| Lenguaje | Kotlin | 2.0.21 |
| UI | Jetpack Compose + Material 3 | BOM 2024.09.00 |
| Navegacion | Navigation Compose | 2.8.3 |
| HTTP Client | Retrofit 2 + OkHttp | 2.9.0 |
| Serializacion | Gson | (via Retrofit) |
| Base de datos | Room | 2.6.1 |
| Procesador de anotaciones | KSP | 2.0.21-1.0.27 |
| Graficas | Vico | 2.0.0-alpha.28 |
| Splash Screen | AndroidX SplashScreen | 1.0.1 |
| Build System | Gradle (Kotlin DSL) | AGP 8.13.2 |
| Min SDK | 24 (Android 7.0) | |
| Target/Compile SDK | 35 (Android 15) | |

---

## 5. Hallazgos Positivos

1. **Arquitectura base correcta:** Sigue el patron Repository + ViewModel + Compose, separando datos de UI.
2. **Version Catalog:** Usa `libs.versions.toml` para gestionar dependencias de forma centralizada.
3. **Kotlin DSL:** Archivos Gradle en `.kts`, que es la practica recomendada actual.
4. **Configuracion dinamica:** La URL del backend se construye por partes y se persiste en Room, lo que permite al usuario cambiar el endpoint sin recompilar.
5. **Manejo de errores HTTP:** Mapea codigos de error (401, 404, 500) a mensajes descriptivos en espanol.
6. **UX cuidada:** Indicador de carga personalizado, estados visuales (colores + parpadeo) para los data sources, soporte de copiar al portapapeles.
7. **Tema personalizado:** Paleta de colores corporativa (Bupry) con soporte para modo claro y oscuro.
8. **Edge-to-edge:** Implementa `enableEdgeToEdge()` para aprovechar toda la pantalla.

---

## 6. Problemas y Areas de Mejora

### Criticos

| # | Problema | Ubicacion | Detalle |
|---|---|---|---|
| 1 | **Credenciales hardcoded** | `MainActivity.kt:256,303` | Login valida contra `"admin"` / `"admin123"` en texto plano. Cualquier usuario puede leer estas credenciales descompilando el APK. |
| 2 | **Cleartext traffic habilitado** | `AndroidManifest.xml:17` | `android:usesCleartextTraffic="true"` permite comunicacion HTTP sin cifrar, exponiendo datos en transito. |
| 3 | **Sin ProGuard/R8 en release** | `app/build.gradle.kts:24` | `isMinifyEnabled = false` deja el codigo sin ofuscar ni optimizar en builds de release. |

### Altos

| # | Problema | Ubicacion | Detalle |
|---|---|---|---|
| 4 | ~~**MainActivity monolitica (850 lineas)**~~ **RESUELTO** | `MainActivity.kt` | ~~Contiene LoginScreen, MainScreen, StatusCard, PerformanceScreen, SettingsScreen, DrawerHeader y BupryLoadingIndicator.~~ Refactorizado: cada pantalla y componente extraido a `ui/screens/` y `ui/components/`. MainActivity reducida a ~130 lineas. |
| 5 | **Sin inyeccion de dependencias** | `MainActivity.kt:72-74` | ViewModel se crea manualmente sin Hilt/Koin ni ViewModelProvider.Factory, lo que impide testing y viola el principio de inversion de dependencias. |
| 6 | **URL hardcoded para performance** | `LogRepository.kt:82` | `fetchPerformanceLogs()` usa una URL fija de GitHub Raw en lugar de derivarla de la configuracion. |
| 7 | **fallbackToDestructiveMigration()** | `AppDatabase.kt:23` | Destruye la base de datos al cambiar el esquema. En produccion esto haria perder la configuracion del usuario. |
| 8 | **Sin tests** | `test/`, `androidTest/` | Solo existen los tests generados por el template de Android Studio (`ExampleUnitTest`, `ExampleInstrumentedTest`). No hay tests del ViewModel, Repository ni UI. |

### Medios

| # | Problema | Ubicacion | Detalle |
|---|---|---|---|
| 9 | **Logging interceptor en produccion** | `LogRepository.kt:21-23` | `HttpLoggingInterceptor` con nivel `BODY` imprime todo el trafico HTTP en Logcat, incluyendo headers sensibles. Solo deberia estar en debug. |
| 10 | **Sin gestion del ciclo de vida de Retrofit** | `LogRepository.kt:20-36` | Se crea una nueva instancia de Retrofit en cada llamada a `fetchData()`. Deberia ser singleton. |
| 11 | **Colores hardcoded en Composables** | `MainActivity.kt` | Multiples usos de `Color(0xFF...)` directamente en lugar de usar el tema (`MaterialTheme.colorScheme`). Ejemplo: `Color.White` forzado como fondo en el Scaffold. |
| 12 | **Sin soporte offline** | General | No hay cache local de logs. Si no hay red, la app muestra error sin datos previos. |
| 13 | **Tipografia incorrecta ("stoped")** | `MainActivity.kt:519` | El estado `"stoped"` deberia ser `"stopped"`. Depende del backend pero la app lo mapea asi. |

### Bajos

| # | Problema | Ubicacion | Detalle |
|---|---|---|---|
| 14 | **Paquete ejemplo** | `build.gradle.kts:9,13` | `com.example.connector` no es un paquete apropiado para produccion. |
| 15 | **Sin .gitignore robusto** | Raiz | El directorio `.idea/` y `local.properties` podrian estar versionados (`.idea/vcs.xml` aparece como untracked). |
| 16 | **Directorio migration sin integrar** | `migration/` | Contiene codigo Flutter que parece ser la version original. Deberia documentarse o eliminarse si ya no es necesario. |
| 17 | **Sin internacionalizacion** | `strings.xml` | Solo contiene `app_name`. Todos los textos estan hardcoded en espanol dentro de los Composables. |
| 18 | **PerformanceScreen comparte isLoading con MainScreen** | `LogViewModel.kt` | Un unico `_isLoading` para ambas operaciones puede causar estados visuales incorrectos si se ejecutan en paralelo. |

---

## 7. Recomendaciones

### Inmediatas (antes de cualquier release)

1. **Implementar autenticacion real** - Conectar el login a un endpoint del backend con tokens (OAuth2 / JWT). Nunca dejar credenciales en el codigo fuente.
2. **Deshabilitar cleartext traffic** - Configurar `android:usesCleartextTraffic="false"` y usar solo HTTPS. Si se necesita HTTP para desarrollo, usar `network_security_config.xml` con excepciones por dominio.
3. **Habilitar minificacion en release** - Activar `isMinifyEnabled = true` y configurar reglas ProGuard/R8.

### A corto plazo

4. **Separar la UI en archivos** - Mover cada pantalla a su propio archivo en `ui/screens/` y los componentes reutilizables a `ui/components/`.
5. **Inyeccion de dependencias** - Integrar Hilt para inyectar Repository y ViewModel de forma testeable.
6. **Escribir tests unitarios** - Cubrir al menos `LogRepository`, `LogViewModel` y la logica de parseo de URLs.
7. **Migrar a migraciones Room reales** - Reemplazar `fallbackToDestructiveMigration()` con `Migration` objects que preserven datos del usuario.

### A mediano plazo

8. **Cache offline con Room** - Persistir los logs de data sources para mostrar datos previos cuando no haya conexion.
9. **Condicionar el logging** - Solo habilitar `HttpLoggingInterceptor` en builds de tipo debug.
10. **Singleton de Retrofit** - Crear la instancia de Retrofit una sola vez y reutilizarla.
11. **Derivar URL de performance de la configuracion** - Eliminar la URL hardcoded de GitHub y construirla a partir de la base configurada.
12. **Cambiar el paquete** - Migrar de `com.example.connector` a un paquete corporativo antes de publicar.
13. **Limpiar o documentar el directorio `migration/`** - Si es codigo historico Flutter, documentar su proposito o eliminarlo.

---

## 8. Resumen de Metricas

| Metrica | Valor |
|---|---|
| Archivos Kotlin (src) | 18 |
| Lineas de codigo (estimado) | ~1,100 |
| Pantallas | 4 (Login, Home, Settings, Performance) |
| Endpoints API | 2 |
| Entidades Room | 1 (AppConfig) |
| Tests unitarios | 0 (solo templates) |
| Tests instrumentados | 0 (solo templates) |
| Problemas criticos | 3 |
| Problemas altos | 5 (1 resuelto) |
| Problemas medios | 5 |
| Problemas bajos | 5 |
