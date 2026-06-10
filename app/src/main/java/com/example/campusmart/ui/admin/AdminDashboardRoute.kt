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
fun AdminDashboardRoute(
    onLogoutClick: () -> Unit,
    onLogsClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AdminDashboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        AdminDashboardScreen(
            uiState = uiState,
            onLogoutClick = onLogoutClick,
            onRefreshClick = viewModel::loadDashboardData,
            onPeriodChanged = viewModel::onPeriodChanged,
            onLogsClick = onLogsClick,
            modifier = Modifier,
            onToggleLogoutDialog = { show -> viewModel.toggleLogoutDialog(show) }
        )

        SnackbarHost(hostState = snackbarHostState)
    }
}
