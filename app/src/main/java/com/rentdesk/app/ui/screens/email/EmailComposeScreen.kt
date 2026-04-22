package com.rentdesk.app.ui.screens.email
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import com.rentdesk.app.data.model.EmailRequest
import com.rentdesk.app.data.model.Tenant
import com.rentdesk.app.ui.components.StatusBadge
import com.rentdesk.app.ui.screens.dashboard.INR
import com.rentdesk.app.ui.theme.*

private data class EmailTemplate(val label: String, val subject: String, val body: String)

private val templates = listOf(
    EmailTemplate(
        label   = "Gentle Reminder",
        subject = "Rent Payment Reminder",
        body    = "This is a friendly reminder that your rent payment is due. Kindly make the payment at your earliest convenience to avoid any late fees."
    ),
    EmailTemplate(
        label   = "Final Notice",
        subject = "Final Notice — Rent Payment Overdue",
        body    = "Despite our previous reminders, your rent payment remains outstanding. This is a final notice. Please make the payment immediately to avoid further action."
    ),
    EmailTemplate(
        label   = "Legal Warning",
        subject = "Legal Notice — Overdue Rent",
        body    = "We regret to inform you that your tenancy agreement may be at risk due to non-payment of rent. Legal proceedings may commence if payment is not received within 7 days."
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmailComposeScreen(
    tenant: Tenant,
    brokerName: String,
    onBack: () -> Unit,
    viewModel: EmailViewModel = hiltViewModel()
) {
    val isSending by viewModel.isSending.collectAsState()
    val result by viewModel.result.collectAsState()

    var selectedTemplate by remember { mutableStateOf(0) }
    var subject by remember { mutableStateOf(templates[0].subject) }
    var body by remember { mutableStateOf(templates[0].body) }
    var toEmail by remember { mutableStateOf(tenant.email) }

    LaunchedEffect(result) {
        if (result == true) onBack()
    }

    Scaffold(containerColor = Color(0xFFF5F6FA)) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(NavyPrimary, NavyLight)))
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                        }
                        Text("Compose Email", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                    }
                    // Tenant info in header
                    Row(
                        modifier = Modifier.padding(start = 16.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(tenant.initials, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                        Column {
                            Text(tenant.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(tenant.email, color = Color.White.copy(0.7f), fontSize = 12.sp)
                        }
                        Spacer(Modifier.weight(1f))
                        StatusBadge(tenant.rentStatus)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Amount due info card
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = RedOverdueBg),
                border = BorderStroke(1.dp, RedOverdue.copy(alpha = 0.2f)),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,

                ) {
                    Column {
                        Text("Amount Due", fontSize = 12.sp, color = RedOverdue.copy(0.75f))
                        Text(
                            INR.format(if (tenant.amountDue > 0) tenant.amountDue else tenant.monthlyRent),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = RedOverdue
                        )
                    }
                    if (tenant.daysOverdue > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(RedOverdue.copy(0.12f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text("${tenant.daysOverdue} days late", color = RedOverdue, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Template selector
            Text(
                "Templates",
                modifier = Modifier.padding(horizontal = 16.dp),
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                templates.forEachIndexed { index, template ->
                    val isSelected = selectedTemplate == index
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (isSelected) NavyPrimary else NavyContainer)
                            .border(
                                1.dp,
                                if (isSelected) NavyPrimary else DividerColor,
                                RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                selectedTemplate = index
                                subject = template.subject
                                body = template.body
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            template.label,
                            color = if (isSelected) Color.White else NavyPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Email form
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(0.dp),
                border = BorderStroke(1.dp, DividerColor)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    EmailFormField(label = "To") {
                        OutlinedTextField(
                            value = toEmail,
                            onValueChange = { toEmail = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyPrimary,
                                unfocusedBorderColor = DividerColor
                            ),
                            singleLine = true
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    EmailFormField(label = "Subject") {
                        OutlinedTextField(
                            value = subject,
                            onValueChange = { subject = it },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyPrimary,
                                unfocusedBorderColor = DividerColor
                            ),
                            singleLine = true
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    EmailFormField(label = "Message") {
                        OutlinedTextField(
                            value = body,
                            onValueChange = { body = it },
                            modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NavyPrimary,
                                unfocusedBorderColor = DividerColor
                            ),
                            minLines = 4
                        )
                    }
                }
            }

            Spacer(Modifier.height(20.dp))

            // Send button
            Button(
                onClick = {
                    viewModel.sendEmail(
                        EmailRequest(
                            to          = toEmail,
                            subject     = subject,
                            body        = body,
                            tenantName  = tenant.name,
                            amount      = if (tenant.amountDue > 0) tenant.amountDue else tenant.monthlyRent,
                            daysOverdue = tenant.daysOverdue,
                            brokerName  = brokerName
                        )
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NavyPrimary),
                enabled = !isSending
            ) {
                if (isSending) {
                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(10.dp))
                    Text("Sending…", fontWeight = FontWeight.SemiBold)
                } else {
                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(10.dp))
                    Text("Send Email", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                }
            }

            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun EmailFormField(label: String, content: @Composable () -> Unit) {
    Column {
        Text(label, fontSize = 12.sp, color = TextSecondary, fontWeight = FontWeight.Medium)
        Spacer(Modifier.height(4.dp))
        content()
    }
}