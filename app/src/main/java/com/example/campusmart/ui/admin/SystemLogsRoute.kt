package com.example.campusmart.ui.admin

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SystemLogsRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SystemLogsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        SystemLogsScreen(
            uiState = uiState,
            onBackClick = onBackClick,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            onFilterChange = viewModel::onFilterChange,
            onLogClick = viewModel::toggleLogSelection,
            onLogLongClick = viewModel::toggleLogSelection,
            onDeleteSelected = viewModel::deleteSelectedLogs,
            onDeleteAll = viewModel::deleteAllLogs,
            onClearSelection = viewModel::clearSelection
        )

        SnackbarHost(hostState = snackbarHostState)
    }
}
