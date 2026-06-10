package com.example.campusmart.ui.admin

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.campusmart.data.model.SystemLog

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun SystemLogsScreen(
    uiState: SystemLogsUiState,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFilterChange: (LogFilter) -> Unit,
    onLogClick: (String) -> Unit,
    onLogLongClick: (String) -> Unit,
    onDeleteSelected: () -> Unit,
    onDeleteAll: () -> Unit,
    onClearSelection: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showFilterMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            if (uiState.isMultiSelectMode) {
                TopAppBar(
                    title = { Text("${uiState.selectedLogIds.size} Selected") },
                    navigationIcon = {
                        IconButton(onClick = onClearSelection) {
                            Icon(Icons.Default.Close, contentDescription = "Clear Selection")
                        }
                    },
                    actions = {
                        IconButton(onClick = onDeleteSelected) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete Selected")
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF1ABC9C),
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            } else {
                CenterAlignedTopAppBar(
                    title = { Text("System Logs", fontWeight = FontWeight.Bold) },
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, null)
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { showFilterMenu = true }) {
                                Icon(Icons.Default.FilterList, contentDescription = "Filter")
                            }
                            DropdownMenu(
                                expanded = showFilterMenu,
                                onDismissRequest = { showFilterMenu = false }
                            ) {
                                LogFilter.entries.forEach { filter ->
                                    DropdownMenuItem(
                                        text = { Text(filter.displayName) },
                                        onClick = {
                                            onFilterChange(filter)
                                            showFilterMenu = false
                                        },
                                        leadingIcon = {
                                            if (uiState.selectedFilter == filter) {
                                                Icon(Icons.Default.Check, contentDescription = null, tint = Color(0xFF1ABC9C))
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color(0xFF1ABC9C),
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    )
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFFEAF5F1))
        ) {
            // Search Bar
            SearchBar(
                query = uiState.searchQuery,
                onQueryChange = onSearchQueryChange
            )

            // Current Filter Chip
            if (uiState.selectedFilter != LogFilter.ALL) {
                Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
                    InputChip(
                        selected = true,
                        onClick = { onFilterChange(LogFilter.ALL) },
                        label = { Text("Filter: ${uiState.selectedFilter.displayName}") },
                        trailingIcon = { Icon(Icons.Default.Close, null, modifier = Modifier.size(16.dp)) },
                        colors = InputChipDefaults.inputChipColors(
                            selectedContainerColor = Color(0xFF1ABC9C).copy(alpha = 0.2f),
                            selectedLabelColor = Color(0xFF1ABC9C)
                        )
                    )
                }
            }

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFF1ABC9C))
                }
            } else if (uiState.filteredLogs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No logs found matching your criteria.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(uiState.filteredLogs, key = { it.id ?: "" }) { log ->
                        val isSelected = uiState.selectedLogIds.contains(log.id)
                        LogItem(
                            log = log,
                            isSelected = isSelected,
                            onClick = { 
                                if (uiState.isMultiSelectMode) onLogClick(log.id!!)
                                else onLogLongClick(log.id!!)
                            },
                            onLongClick = { onLogLongClick(log.id!!) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun LogItem(
    log: SystemLog,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val backgroundColor = if (isSelected) Color(0xFF1ABC9C).copy(alpha = 0.1f) else Color.White
    val elevation = animateDpAsState(if (isSelected) 0.dp else 2.dp, label = "elevation")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation.value)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Status Indicator
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = getStatusColor(log.status).copy(alpha = 0.2f),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = getEventIcon(log.eventType),
                    contentDescription = null,
                    tint = getStatusColor(log.status),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = log.eventType,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = getStatusColor(log.status)
                    )
                    Text(
                        text = log.createdAt?.take(16)?.replace("T", " ") ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                
                Text(
                    text = log.message,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                
                if (log.userEmail != null) {
                    Text(
                        text = log.userEmail,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1ABC9C)
                    )
                }
            }

            if (isSelected) {
                Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Selected",
                    tint = Color(0xFF1ABC9C),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

@Composable
fun SearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 2.dp
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search logs...") },
            leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
            trailingIcon = if (query.isNotEmpty()) {
                {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Default.Close, null, tint = Color.Gray)
                    }
                }
            } else null,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            singleLine = true
        )
    }
}

fun getStatusColor(status: String): Color {
    return when (status.lowercase()) {
        "success" -> Color(0xFF4CAF50)
        "error" -> Color(0xFFF44336)
        "warning" -> Color(0xFFFF9800)
        else -> Color(0xFF4A90E2)
    }
}

fun getEventIcon(eventType: String): ImageVector {
    return when (eventType) {
        "LOGIN_FAIL" -> Icons.Default.Lock
        "PRODUCT_UPLOAD" -> Icons.Default.CloudUpload
        "USER_REGISTER" -> Icons.Default.PersonAdd
        "PWD_RESET_REQ" -> Icons.Default.Refresh
        else -> Icons.Default.Info
    }
}
