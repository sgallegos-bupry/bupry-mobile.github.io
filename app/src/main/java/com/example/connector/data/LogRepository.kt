package com.example.connector.data

import com.example.connector.api.ApiService
import com.example.connector.model.DataSourceLog
import com.example.connector.model.PerformanceLog
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.firstOrNull
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import java.net.ConnectException
import java.net.SocketTimeoutException

class LogRepository(private val configDao: ConfigDao) {
    private val gson = Gson()

    private fun createRetrofit(baseUrl: String, timeoutMinutes: Int): Retrofit {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(timeoutMinutes.toLong(), TimeUnit.MINUTES)
            .readTimeout(timeoutMinutes.toLong(), TimeUnit.MINUTES)
            .build()

        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    suspend fun fetchData(): Result<List<DataSourceLog>> {
        val config = configDao.getConfig().firstOrNull() 
            ?: return Result.failure(Exception("Configuración no encontrada. Ve a Ajustes."))

        val urlParts: List<String> = try {
            gson.fromJson(config.urlPartsJson, object : TypeToken<List<String>>() {}.type)
        } catch (e: Exception) { emptyList() }
        
        val rawHeaders: Map<String, String> = try {
            gson.fromJson(config.headersJson, object : TypeToken<Map<String, String>>() {}.type)
        } catch (e: Exception) { emptyMap() }
        
        val fullUrl = urlParts.joinToString("") { it.trim() }.trim()
        val cleanHeaders = rawHeaders.filter { it.key.isNotBlank() }.mapValues { it.value.trim() }

        if (fullUrl.isBlank()) return Result.failure(Exception("La URL está vacía. Configúrala en Ajustes."))

        return try {
            val baseUrl = if (fullUrl.contains("://")) {
                val protoEnd = fullUrl.indexOf("://") + 3
                val pathStart = fullUrl.indexOf("/", protoEnd)
                if (pathStart != -1) fullUrl.substring(0, pathStart + 1) else "$fullUrl/"
            } else "http://localhost/"

            val service = createRetrofit(baseUrl, config.timeoutMinutes).create(ApiService::class.java)
            val response = service.getDataSourceLastLog(fullUrl, cleanHeaders)
            Result.success(response)
        } catch (e: retrofit2.HttpException) {
            val code = e.code()
            val errorBody = e.response()?.errorBody()?.string() ?: ""
            val message = when(code) {
                401 -> "Error 401: No autorizado. Verifica el Token."
                404 -> "Error 404: Ruta no encontrada."
                500 -> "Error 500: Error interno del servidor. GeneXus reportó: $errorBody"
                else -> "Error servidor ($code): ${e.message()}"
            }
            Result.failure(Exception(message))
        } catch (e: Exception) {
            Result.failure(Exception("Error técnico: ${e.localizedMessage}"))
        }
    }

    suspend fun fetchPerformanceLogs(id: String): Result<List<PerformanceLog>> {
        // Specifically for the requested ID, we use the provided GitHub raw URL
        val targetUrl = "https://raw.githubusercontent.com/sgallegos-bupry/bupry-mobile.github.io/main/me2lv2.json"
        
        return try {
            val retrofit = createRetrofit("https://raw.githubusercontent.com/", 1)
            val service = retrofit.create(ApiService::class.java)
            val response = service.getPerformanceLogs(targetUrl)
            Result.success(response.filter { it.fuenteDatoId == id })
        } catch (e: Exception) {
            Result.failure(Exception("Error al cargar rendimiento: ${e.localizedMessage}"))
        }
    }
    
    suspend fun saveConfig(urlParts: List<String>, headers: Map<String, String>, timeout: Int) {
        val config = AppConfig(
            urlPartsJson = gson.toJson(urlParts),
            headersJson = gson.toJson(headers),
            timeoutMinutes = timeout
        )
        configDao.saveConfig(config)
    }
    
    fun getConfig() = configDao.getConfig()
}
