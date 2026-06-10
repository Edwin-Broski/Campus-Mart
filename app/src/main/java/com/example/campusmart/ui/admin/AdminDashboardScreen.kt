package com.example.campusmart.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.campusmart.data.model.SystemLog

@Composable
fun AdminDashboardScreen(
    uiState: AdminDashboardUiState,
    onLogoutClick: () -> Unit,
    onRefreshClick: () -> Unit,
    onPeriodChanged: (TimePeriod) -> Unit,
    onLogsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleLogoutDialog: (Boolean) -> Unit = {}
) {
    if (uiState.isLoading) {
        Box(modifier = modifier.fillMaxSize().background(Color(0xFFEAF5F1)), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF1ABC9C))
        }
    } else {
        Box(modifier = modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFEAF5F1))
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .background(
                            color = Color(0xFF1ABC9C),
                            shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                        )
                        .padding(24.dp)
                ) {
                    Column {
                        Text("Admin Console", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = Color.White)
                        Text("System monitoring and controls", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.8f))
                    }
                    Surface(
                        modifier = Modifier.align(Alignment.TopEnd).size(60.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White.copy(alpha = 0.2f)
                    ) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("🔒 Admin", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }

                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Period Selector
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TimePeriod.entries.forEach { period ->
                            FilterChip(
                                selected = uiState.selectedPeriod == period,
                                onClick = { onPeriodChanged(period) },
                                label = { Text(period.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF1ABC9C),
                                    selectedLabelColor = Color.White,
                                    labelColor = Color(0xFF1ABC9C)
                                )
                            )
                        }
                    }

                    // Stats Grid
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(Icons.Default.People, "Total Users", uiState.totalUsers.toString(), Color(0xFF1ABC9C), Modifier.weight(1f))
                        StatCard(Icons.Default.Store, "Active Sellers", uiState.activeSellers.toString(), Color(0xFF4CAF50), Modifier.weight(1f))
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatCard(Icons.Default.Person, "Active Buyers", uiState.activeBuyers.toString(), Color(0xFF4A90E2), Modifier.weight(1f))
                        StatCard(Icons.Default.PriorityHigh, "Risks", "0", Color(0xFFF44336), Modifier.weight(1f))
                    }

                    // System Logs Card (Lead to Full View)
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable { onLogsClick() },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.ListAlt, null, tint = Color(0xFF1ABC9C), modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(8.dp))
                                    Text("Recent System Logs", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                }
                                Icon(Icons.Default.ChevronRight, null, tint = Color.Gray)
                            }
                            
                            Spacer(Modifier.height(12.dp))
                            
                            // Show a placeholder message for logs
                            Text(
                                "Tap to view detailed logs, invalid logins, and product uploads.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.Gray
                            )
                        }
                    }

                    // Latest Signups Section
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("Latest Signups", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                TextButton(onClick = onRefreshClick) { Text("Refresh", color = Color(0xFF1ABC9C)) }
                            }
                            if (uiState.recentNewAccounts.isEmpty()) {
                                Text("No recent signups", color = Color.Gray, modifier = Modifier.padding(vertical = 16.dp))
                            } else {
                                uiState.recentNewAccounts.forEach { account ->
                                    AccountListItem(account)
                                    if (account != uiState.recentNewAccounts.last()) HorizontalDivider(color = Color(0xFFF1F1F1))
                                }
                            }
                        }
                    }

                    // Logout Button
                    Button(
                        onClick = { onToggleLogoutDialog(true) },
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(16.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFF1F1F1))
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Filled.Logout, null, tint = Color.Red)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Logout", color = Color.Red, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (uiState.showLogoutDialog) {
                AlertDialog(
                    onDismissRequest = { onToggleLogoutDialog(false) },
                    title = { Text("Logout", fontWeight = FontWeight.Bold) },
                    text = { Text("Are you sure you want to log out from the Admin Console?") },
                    confirmButton = {
                        Button(
                            onClick = {
                                onToggleLogoutDialog(false)
                                onLogoutClick()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                        ) {
                            Text("Logout", color = Color.White)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { onToggleLogoutDialog(false) }) {
                            Text("Cancel", color = Color.Gray)
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun StatCard(icon: ImageVector, label: String, value: String, iconColor: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(label, fontSize = 12.sp, color = Color.Gray)
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun AccountListItem(account: RecentAccount) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(account.fullName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(account.role, fontSize = 12.sp, color = Color.Gray)
        }
        Text(account.createdAt, fontSize = 12.sp, color = Color.LightGray)
    }
}
