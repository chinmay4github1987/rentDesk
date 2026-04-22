package com.rentdesk.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rentdesk.app.ui.theme.*

// ── Status Badge ──────────────────────────────────────────────────────────────
@Composable
fun StatusBadge(status: String, modifier: Modifier = Modifier) {
    val (bg, text, label) = when (status.lowercase()) {
        "paid"    -> Triple(GreenPaidBg,    GreenPaid,    "Paid")
        "overdue" -> Triple(RedOverdueBg,   RedOverdue,   "Overdue")
        "partial" -> Triple(BluePapartialBg, BluePartial, "Partial")
        else      -> Triple(AmberPendingBg, AmberPending, "Pending")
    }
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bg)
            .padding(horizontal = 10.dp, vertical = 3.dp)
    ) {
        Text(label, color = text, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ── Avatar Initials ───────────────────────────────────────────────────────────
@Composable
fun AvatarInitials(
    initials: String,
    size: Int = 44,
    bgColor: Color = NavyContainer,
    textColor: Color = NavyPrimary,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size.dp)
            .clip(CircleShape)
            .background(bgColor)
    ) {
        Text(
            text = initials,
            color = textColor,
            fontSize = (size / 3).sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

// ── Summary Stat Card ─────────────────────────────────────────────────────────
@Composable
fun StatCard(
    value: String,
    label: String,
    valueColor: Color = NavyPrimary,
    bgColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = valueColor)
            Spacer(Modifier.height(2.dp))
            Text(label, fontSize = 11.sp, color = TextSecondary)
        }
    }
}

// ── Section Header ────────────────────────────────────────────────────────────
@Composable
fun SectionHeader(title: String, action: String = "", onAction: () -> Unit = {}) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        if (action.isNotEmpty()) {
            Text(
                action,
                color = NavyPrimary,
                fontSize = 13.sp,
                modifier = Modifier.clickable { onAction() }
            )
        }
    }
}

// ── Filter Chip Row ───────────────────────────────────────────────────────────
@Composable
fun FilterChipRow(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 16.dp)
    ) {
        options.forEach { option ->
            val isSelected = option.lowercase() == selected.lowercase()
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(if (isSelected) NavyPrimary else Color.White)
                    .border(
                        width = if (isSelected) 0.dp else 1.dp,
                        color = if (isSelected) Color.Transparent else DividerColor,
                        shape = RoundedCornerShape(20.dp)
                    )
                    .clickable { onSelect(option.lowercase()) }
                    .padding(horizontal = 14.dp, vertical = 6.dp)
            ) {
                Text(
                    option,
                    color = if (isSelected) Color.White else TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                )
            }
        }
    }
}

// ── Top App Bar ───────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RentDeskTopBar(
    title: String,
    subtitle: String = "",
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    TopAppBar(
        title = {
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 18.sp, color = Color.White)
                if (subtitle.isNotEmpty())
                    Text(subtitle, fontSize = 12.sp, color = Color.White.copy(alpha = 0.7f))
            }
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = androidx.compose.material.icons.Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }
        },
        actions = actions,
        colors = TopAppBarDefaults.topAppBarColors(containerColor = NavyPrimary)
    )
}

// ── Action Button ─────────────────────────────────────────────────────────────
@Composable
fun ActionButton(
    label: String,
    icon: @Composable () -> Unit,
    bgColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(44.dp),
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bgColor),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        icon()
        Spacer(Modifier.width(6.dp))
        Text(label, color = textColor, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}