package com.rentdesk.app.ui.screens.chat


import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import com.rentdesk.app.data.model.Message
import com.rentdesk.app.data.model.Tenant
import com.rentdesk.app.ui.components.AvatarInitials
import com.rentdesk.app.ui.theme.*

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    tenant: Tenant,
    brokerId: String,
    onBack: () -> Unit,
    viewModel: ChatViewModel = hiltViewModel()
) {
    val messages by viewModel.messages.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    var inputText by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    LaunchedEffect(tenant.id) { viewModel.loadMessages(brokerId, tenant.id) }

    // Auto-scroll to bottom on new message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    Scaffold(
        containerColor = Color(0xFFF0F2FF),
        topBar = {
            // Custom chat top bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(NavyPrimary, NavyLight)))
                    .statusBarsPadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                    AvatarInitials(
                        initials = tenant.initials,
                        size = 38,
                        bgColor = Color.White.copy(alpha = 0.2f),
                        textColor = Color.White
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tenant.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Text("Unit ${tenant.unitNumber} · Active now", color = Color.White.copy(0.65f), fontSize = 11.sp)
                    }
                    IconButton(onClick = { /* call */ }) {
                        Icon(Icons.Default.Call, contentDescription = "Call", tint = Color.White)
                    }
                }
            }
        },
        bottomBar = {
            ChatInputBar(
                value = inputText,
                onValueChange = { inputText = it },
                onSend = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendMessage(
                            Message(
                                brokerId  = brokerId,
                                tenantId  = tenant.id,
                                content   = inputText.trim(),
                                sentBy    = "broker",
                                createdAt = java.time.Instant.now().toString()
                            )
                        )
                        inputText = ""
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Quick reply chips
            QuickReplyChips(tenantName = tenant.name, daysOverdue = tenant.daysOverdue) {
                inputText = it
            }

            if (isLoading) {
                Box(Modifier.fillMaxWidth().padding(16.dp), Alignment.Center) {
                    CircularProgressIndicator(color = NavyPrimary, modifier = Modifier.size(24.dp))
                }
            }

            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Date divider
                item {
                    Box(Modifier.fillMaxWidth(), Alignment.Center) {
                        Text("Today", fontSize = 11.sp, color = TextHint,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White.copy(0.7f))
                                .padding(horizontal = 10.dp, vertical = 3.dp))
                    }
                }

                items(messages, key = { it.id.ifEmpty { it.createdAt } }) { message ->
                    ChatBubble(message = message, isSentByBroker = message.sentBy == "broker")
                }
            }
        }
    }
}

@Composable
fun QuickReplyChips(tenantName: String, daysOverdue: Int, onSelect: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val chips = listOf(
            "Remind payment" to "Hi $tenantName, this is a friendly reminder that your rent is due. Please pay at the earliest.",
            "Final notice"   to "Dear $tenantName, this is a final notice. Your rent is $daysOverdue days overdue. Please pay immediately.",
            "Share receipt"  to "Hi $tenantName, please share the payment screenshot once done. Thank you!"
        )
        items(chips) { (label, message) ->
            SuggestionChip(
                onClick = { onSelect(message) },
                label = { Text(label, fontSize = 12.sp) },
                colors = SuggestionChipDefaults.suggestionChipColors(
                    containerColor = NavyContainer,
                    labelColor = NavyPrimary
                ),
                border = null
            )
        }
    }
}

@Composable
fun ChatBubble(message: Message, isSentByBroker: Boolean) {
    val timeStr = remember(message.createdAt) {
        try {
            val t = message.createdAt.split("T").getOrNull(1) ?: ""
            t.take(5)
        } catch (e: Exception) { "" }
    }

    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (isSentByBroker) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            horizontalAlignment = if (isSentByBroker) Alignment.End else Alignment.Start,
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart = 16.dp, topEnd = 16.dp,
                            bottomStart = if (isSentByBroker) 16.dp else 4.dp,
                            bottomEnd   = if (isSentByBroker) 4.dp else 16.dp
                        )
                    )
                    .background(if (isSentByBroker) NavyPrimary else Color.White)
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = message.content,
                    color = if (isSentByBroker) Color.White else Color(0xFF1A1A2E),
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                )
            }
            Spacer(Modifier.height(2.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(timeStr, fontSize = 10.sp, color = TextHint)
                if (isSentByBroker) {
                    Icon(Icons.Default.DoneAll, contentDescription = null,
                        modifier = Modifier.size(12.dp), tint = NavyPrimary)
                }
            }
        }
    }
}

@Composable
fun ChatInputBar(value: String, onValueChange: (String) -> Unit, onSend: () -> Unit) {
    Surface(
        shadowElevation = 8.dp,
        color = Color.White
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text("Type a message…", color = TextHint, fontSize = 14.sp) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NavyPrimary,
                    unfocusedBorderColor = DividerColor,
                    focusedContainerColor = Color(0xFFF5F6FA),
                    unfocusedContainerColor = Color(0xFFF5F6FA)
                ),
                maxLines = 4,
                textStyle = LocalTextStyle.current.copy(fontSize = 14.sp)
            )
            IconButton(
                onClick = onSend,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (value.isNotBlank()) NavyPrimary else DividerColor)
            ) {
                Icon(
                    Icons.Default.Send,
                    contentDescription = "Send",
                    tint = if (value.isNotBlank()) Color.White else TextHint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}