package com.example.campusmart.ui.admin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.campusmart.data.model.SystemLog
import com.example.campusmart.data.repository.SystemLogRepository
import com.example.campusmart.data.repository.SystemLogRepositoryImpl
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class SystemLogsViewModel(
    private val systemLogRepository: SystemLogRepository = SystemLogRepositoryImpl()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SystemLogsUiState())
    val uiState: StateFlow<SystemLogsUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        loadLogs()
    }

    fun loadLogs() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = systemLogRepository.getAllLogs()
            result.onSuccess { logs ->
                _uiState.update { it.copy(logs = logs, isLoading = false) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false) }
                _messages.emit("Failed to load logs: ${e.localizedMessage}")
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onFilterChange(filter: LogFilter) {
        _uiState.update { it.copy(selectedFilter = filter) }
    }

    fun toggleLogSelection(logId: String) {
        _uiState.update { state ->
            val currentSelected = state.selectedLogIds.toMutableSet()
            if (currentSelected.contains(logId)) {
                currentSelected.remove(logId)
            } else {
                currentSelected.add(logId)
            }
            state.copy(
                selectedLogIds = currentSelected,
                isMultiSelectMode = currentSelected.isNotEmpty()
            )
        }
    }

    fun clearSelection() {
        _uiState.update { it.copy(selectedLogIds = emptySet(), isMultiSelectMode = false) }
    }

    fun deleteSelectedLogs() {
        val selectedIds = _uiState.value.selectedLogIds.toList()
        if (selectedIds.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = systemLogRepository.deleteLogs(selectedIds)
            
            _uiState.update { it.copy(isLoading = false) }
            result.onSuccess {
                _messages.emit("${selectedIds.size} logs deleted")
                clearSelection()
                loadLogs()
            }.onFailure {
                _messages.emit("Failed to delete selected logs")
            }
        }
    }

    fun deleteAllLogs() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = systemLogRepository.deleteAllLogs()
            _uiState.update { it.copy(isLoading = false) }
            
            result.onSuccess {
                _messages.emit("All logs cleared")
                loadLogs()
            }.onFailure {
                _messages.emit("Failed to clear logs")
            }
        }
    }
}
