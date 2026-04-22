package com.rentdesk.app.ui.screens.dashboard

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rentdesk.app.data.model.Tenant
import com.rentdesk.app.ui.components.*
import com.rentdesk.app.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

val INR = NumberFormat.getCurrencyInstance(Locale("en", "IN")).apply { maximumFractionDigits = 0 }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    onTenantClick: (Tenant) -> Unit,
    onMonitorClick: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val tenants by viewModel.tenants.collectAsStateWithLifecycle()
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val isLoading by viewModel.isLoading.collectAsStateWithLifecycle()
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("all") }

    Scaffold(
        topBar = {
            // Custom gradient top bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(NavyPrimary, NavyLight))
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                "RentDesk",
                                color = Color.White,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                "Welcome back, Broker 👋",
                                color = Color.White.copy(alpha = 0.75f),
                                fontSize = 13.sp
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = onMonitorClick,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.15f))
                            ) {
                                Icon(Icons.Default.Dashboard, contentDescription = "Monitor",
                                    tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                            IconButton(
                                onClick = {},
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.15f))
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "Notifications",
                                    tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Summary stats row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryStatChip("${summary?.paidCount ?: 0}", "Paid", GreenPaidBg, GreenPaid, Modifier.weight(1f))
                        SummaryStatChip("${summary?.overdueCount ?: 0}", "Overdue", RedOverdueBg, RedOverdue, Modifier.weight(1f))
                        SummaryStatChip("${summary?.pendingCount ?: 0}", "Pending", AmberPendingBg, AmberPending, Modifier.weight(1f))
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { /* navigate to add tenant */ },
                containerColor = NavyPrimary,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = "Add Tenant")
            }
        },
        containerColor = Color(0xFFF5F6FA)
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            // Search bar
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                        viewModel.search(it)
                    },
                    placeholder = { Text("Search tenants or units…", color = TextHint) },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = TextHint)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NavyPrimary,
                        unfocusedBorderColor = DividerColor,
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White
                    ),
                    singleLine = true
                )
            }

            // Filter chips
            item {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 12.dp)
                ) {
                    listOf("All", "Paid", "Overdue", "Pending", "Partial").forEach { filter ->
                        val key = filter.lowercase()
                        val isSelected = selectedFilter == key
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedFilter = key
                                viewModel.applyFilter(if (key == "all") "all" else key)
                            },
                            label = { Text(filter, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            // Section header
            item {
                SectionHeader(
                    title = "All Tenants (${tenants.size})",
                    action = "Sort"
                )
            }

            // Loading
            if (isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                        CircularProgressIndicator(color = NavyPrimary)
                    }
                }
            }

            // Tenant cards
            items(tenants, key = { it.id }) { tenant ->
                TenantCard(
                    tenant = tenant,
                    onClick = { onTenantClick(tenant) }
                )
            }
        }
    }
}

@Composable
fun SummaryStatChip(
    value: String,
    label: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text(label, fontSize = 10.sp, color = textColor.copy(alpha = 0.75f))
        }
    }
}

@Composable
fun TenantCard(tenant: Tenant, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(1.dp, DividerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Avatar
            AvatarInitials(
                initials = tenant.initials,
                size = 46,
                bgColor = when (tenant.rentStatus) {
                    "paid"    -> GreenPaidBg
                    "overdue" -> RedOverdueBg
                    "partial" -> BluePapartialBg
                    else      -> AmberPendingBg
                },
                textColor = when (tenant.rentStatus) {
                    "paid"    -> GreenPaid
                    "overdue" -> RedOverdue
                    "partial" -> BluePartial
                    else      -> AmberPending
                }
            )

            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    tenant.name,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Unit ${tenant.unitNumber}",
                        fontSize = 12.sp,
                        color = TextSecondary
                    )
                    if (tenant.daysOverdue > 0) {
                        Text("•", color = TextHint, fontSize = 12.sp)
                        Text(
                            "${tenant.daysOverdue}d late",
                            fontSize = 11.sp,
                            color = RedOverdue,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Text(
                    INR.format(tenant.monthlyRent),
                    fontSize = 13.sp,
                    color = NavyPrimary,
                    fontWeight = FontWeight.Medium
                )
            }

            // Status + chevron
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusBadge(tenant.rentStatus)
                Icon(
                    Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = TextHint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}