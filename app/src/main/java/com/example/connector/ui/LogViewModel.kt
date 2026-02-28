package com.example.connector.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.connector.data.LogRepository
import com.example.connector.model.DataSourceLog
import com.example.connector.model.PerformanceLog
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LogViewModel(private val repository: LogRepository) : ViewModel() {

    private val _logs = MutableStateFlow<List<DataSourceLog>>(emptyList())
    val logs: StateFlow<List<DataSourceLog>> = _logs.asStateFlow()

    private val _performanceLogs = MutableStateFlow<List<PerformanceLog>>(emptyList())
    val performanceLogs: StateFlow<List<PerformanceLog>> = _performanceLogs.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _uiEvent = MutableSharedFlow<UiEvent>()
    val uiEvent: SharedFlow<UiEvent> = _uiEvent.asSharedFlow()

    val config = repository.getConfig()

    fun fetchLogs() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.fetchData()
                .onSuccess { _logs.value = it }
                .onFailure { _errorMessage.value = it.message }
            _isLoading.value = false
        }
    }

    fun fetchPerformance(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            repository.fetchPerformanceLogs(id)
                .onSuccess { _performanceLogs.value = it }
                .onFailure { _errorMessage.value = it.message }
            _isLoading.value = false
        }
    }

    fun saveConfig(urlParts: List<String>, headers: Map<String, String>, timeout: Int) {
        viewModelScope.launch {
            try {
                repository.saveConfig(urlParts, headers, timeout)
                _uiEvent.emit(UiEvent.ShowSnackbar("Configuración guardada exitosamente"))
            } catch (e: Exception) {
                _uiEvent.emit(UiEvent.ShowSnackbar("Error al guardar: ${e.message}"))
            }
        }
    }

    sealed class UiEvent {
        data class ShowSnackbar(val message: String) : UiEvent()
    }
}
