package com.rentdesk.app.ui.screens.details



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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.rentdesk.app.data.model.RentPayment
import com.rentdesk.app.data.model.Tenant
import com.rentdesk.app.ui.components.*
import com.rentdesk.app.ui.screens.dashboard.INR
import com.rentdesk.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TenantDetailsScreen(
    tenant: Tenant,
    onBack: () -> Unit,
    onChatClick: () -> Unit,
    onEmailClick: () -> Unit,
    viewModel: TenantDetailsViewModel = hiltViewModel()
) {
    val payments by viewModel.payments.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var showMarkPaidDialog by remember { mutableStateOf(false) }

    LaunchedEffect(tenant.id) { viewModel.loadPayments(tenant.id) }

    Scaffold(containerColor = Color(0xFFF5F6FA)) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            // Hero header
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.verticalGradient(listOf(NavyPrimary, Color(0xFF3949AB))))
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    Column {
                        // Back button
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }

                        Spacer(Modifier.height(8.dp))

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarInitials(
                                initials = tenant.initials,
                                size = 56,
                                bgColor = Color.White.copy(alpha = 0.2f),
                                textColor = Color.White
                            )
                            Column {
                                Text(tenant.name, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                Text("Unit ${tenant.unitNumber}", color = Color.White.copy(0.75f), fontSize = 13.sp)
                                Text(tenant.address, color = Color.White.copy(0.6f), fontSize = 12.sp)
                            }
                        }

                        Spacer(Modifier.height(16.dp))

                        // Amount due card
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    INR.format(if (tenant.amountDue > 0) tenant.amountDue else tenant.monthlyRent),
                                    color = Color.White,
                                    fontSize = 30.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    if (tenant.daysOverdue > 0) "${tenant.daysOverdue} days overdue"
                                    else "Due this month",
                                    color = if (tenant.daysOverdue > 0) Color(0xFFFF8A80) else Color.White.copy(0.7f),
                                    fontSize = 13.sp
                                )
                            }
                            StatusBadge(tenant.rentStatus)
                        }
                    }
                }
            }

            // Contact info row
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(0.dp),
                    border = BorderStroke(1.dp, DividerColor)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ContactInfo(Icons.Default.Email, tenant.email)
                        VerticalDivider(modifier = Modifier.height(40.dp))
                        ContactInfo(Icons.Default.Phone, tenant.phone)
                    }
                }
            }

            // Action buttons
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ActionButton(
                        label = "Chat",
                        icon = { Icon(Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp), tint = GreenPaid) },
                        bgColor = GreenPaidBg,
                        textColor = GreenPaid,
                        onClick = onChatClick,
                        modifier = Modifier.weight(1f)
                    )
                    ActionButton(
                        label = "Email",
                        icon = { Icon(Icons.Default.Email, contentDescription = null, modifier = Modifier.size(16.dp), tint = NavyPrimary) },
                        bgColor = NavyContainer,
                        textColor = NavyPrimary,
                        onClick = onEmailClick,
                        modifier = Modifier.weight(1f)
                    )
                    ActionButton(
                        label = "Call",
                        icon = { Icon(Icons.Default.Phone, contentDescription = null, modifier = Modifier.size(16.dp), tint = AmberPending) },
                        bgColor = AmberPendingBg,
                        textColor = AmberPending,
                        onClick = { /* dial */ },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))

                // Mark as paid
                if (tenant.rentStatus != "paid") {
                    Button(
                        onClick = { showMarkPaidDialog = true },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary)
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Mark as Paid", fontWeight = FontWeight.SemiBold)
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }

            // Payment history header
            item {
                SectionHeader(title = "Payment History")
            }

            if (isLoading) {
                item {
                    Box(Modifier.fillMaxWidth().padding(24.dp), Alignment.Center) {
                        CircularProgressIndicator(color = NavyPrimary, modifier = Modifier.size(28.dp))
                    }
                }
            }

            // Payment rows
            items(payments) { payment ->
                PaymentHistoryRow(payment)
            }
        }
    }

    // Mark paid dialog
    if (showMarkPaidDialog) {
        AlertDialog(
            onDismissRequest = { showMarkPaidDialog = false },
            title = { Text("Mark as Paid?") },
            text = { Text("Mark this month's rent as paid for ${tenant.name}?") },
            confirmButton = {
                TextButton(onClick = {
                    val unpaid = payments.firstOrNull { it.status != "paid" }
                    unpaid?.let { viewModel.markPaid(it.id) }
                    showMarkPaidDialog = false
                }) { Text("Confirm", color = NavyPrimary) }
            },
            dismissButton = {
                TextButton(onClick = { showMarkPaidDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
fun ContactInfo(icon: ImageVector, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = NavyPrimary, modifier = Modifier.size(18.dp))
        Spacer(Modifier.height(4.dp))
        Text(value, fontSize = 12.sp, color = TextSecondary)
    }
}

@Composable
fun PaymentHistoryRow(payment: RentPayment) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 5.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White)
            .border(1.dp, DividerColor, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(payment.monthLabel, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(
                if (payment.paidDate.isNotEmpty()) "Paid ${payment.paidDate}" else payment.dueDate,
                fontSize = 12.sp,
                color = TextSecondary
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(INR.format(payment.amount), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            StatusBadge(payment.status)
        }
    }
}