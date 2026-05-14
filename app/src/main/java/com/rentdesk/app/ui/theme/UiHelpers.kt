package com.rentdesk.app.ui.theme

import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun authFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor   = NavyPrimary,
    unfocusedBorderColor = DividerColor,
    focusedLabelColor    = NavyPrimary,
    focusedContainerColor   = Color.White,
    unfocusedContainerColor = Color.White
)