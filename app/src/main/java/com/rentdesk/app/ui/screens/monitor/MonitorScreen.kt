package com.rentdesk.app.ui.screens.monitor




import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import com.rentdesk.app.data.model.Tenant
import com.rentdesk.app.ui.components.*
import com.rentdesk.app.ui.screens.dashboard.INR
import com.rentdesk.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonitorScreen(
    onBack: () -> Unit,
    onChatClick: (Tenant) -> Unit,
    onEmailClick: (Tenant) -> Unit,
    viewModel: MonitorViewModel = hiltViewModel()
) {
    val tenants by viewModel.tenants.collectAsState()
    val summary by viewModel.summary.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var selectedFilter by remember { mutableStateOf("all") }

    Scaffold(
        containerColor = Color(0xFFF5F6FA),
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(NavyPrimary, NavyLight)))
                    .statusBarsPadding()
                    .padding(8.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, "Back", tint = Color.White)
                        }
                        Column {
                            Text("Rent Monitor", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(
                                "April 2026 · ${tenants.size} properties",
                                color = Color.White.copy(0.7f), fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))

                    // Big summary chips
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MonitorStatChip(
                            value = "${summary?.overdueCount ?: 0}",
                            label = "Overdue",
                            bgColor = RedOverdueBg,
                            textColor = RedOverdue,
                            modifier = Modifier.weight(1f)
                        )
                        MonitorStatChip(
                            value = "${summary?.pendingCount ?: 0}",
                            label = "Pending",
                            bgColor = AmberPendingBg,
                            textColor = AmberPending,
                            modifier = Modifier.weight(1f)
                        )
                        MonitorStatChip(
                            value = "${summary?.paidCount ?: 0}",
                            label = "Paid",
                            bgColor = GreenPaidBg,
                            textColor = GreenPaid,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Filter row
            item {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("All", "Overdue", "Pending", "Partial", "Paid").forEach { f ->
                        val key = f.lowercase()
                        val isSelected = selectedFilter == key
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedFilter = key
                                viewModel.filter(if (key == "all") "all" else key)
                            },
                            label = { Text(f, fontSize = 12.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = NavyPrimary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            if (isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(32.dp), Alignment.Center) {
                        CircularProgressIndicator(color = NavyPrimary)
                    }
                }
            }

            items(tenants, key = { it.id }) { tenant ->
                MonitorTenantCard(
                    tenant = tenant,
                    onChat = { onChatClick(tenant) },
                    onEmail = { onEmailClick(tenant) },
                    onMarkPaid = { viewModel.markPaid(tenant) }
                )
            }
        }
    }
}

@Composable
fun MonitorStatChip(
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
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = textColor)
            Text(label, fontSize = 10.sp, color = textColor.copy(0.75f))
        }
    }
}

@Composable
fun MonitorTenantCard(
    tenant: Tenant,
    onChat: () -> Unit,
    onEmail: () -> Unit,
    onMarkPaid: () -> Unit
) {
    var showDialog by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp),
        border = BorderStroke(
            width = if (tenant.rentStatus == "overdue") 1.5.dp else 1.dp,
            color = if (tenant.rentStatus == "overdue") RedOverdue.copy(0.3f) else DividerColor
        )
    ) {
        Column {
            // Top row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AvatarInitials(
                    initials = tenant.initials,
                    size = 40,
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

                Column(modifier = Modifier.weight(1f)) {
                    Text(tenant.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(
                        "Unit ${tenant.unitNumber}",
                        fontSize = 12.sp, color = TextSecondary
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        INR.format(if (tenant.amountDue > 0) tenant.amountDue else tenant.monthlyRent),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = if (tenant.rentStatus == "overdue") RedOverdue else NavyPrimary
                    )
                    if (tenant.daysOverdue > 0) {
                        Text("${tenant.daysOverdue} days late", fontSize = 11.sp, color = RedOverdue)
                    }
                }
            }

            // Divider + action buttons
            HorizontalDivider(color = DividerColor)

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Email button
                TextButton(
                    onClick = onEmail,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColors(contentColor = NavyPrimary)
                ) {
                    Icon(Icons.Default.Email, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Mail", fontSize = 12.sp)
                }

                // Chat button
                TextButton(
                    onClick = onChat,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColors(contentColor = GreenPaid)
                ) {
                    Icon(Icons.Default.Chat, null, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Chat", fontSize = 12.sp)
                }

                // Mark paid
                if (tenant.rentStatus != "paid") {
                    TextButton(
                        onClick = { showDialog = true },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Mark Paid", fontSize = 12.sp)
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Mark as Paid?") },
            text = { Text("Confirm rent payment for ${tenant.name}?") },
            confirmButton = {
                TextButton(onClick = { onMarkPaid(); showDialog = false }) {
                    Text("Confirm", color = NavyPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}