package com.example.warmconnet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.ui.theme.LocalCustomColors

@Composable
fun GlobalBottomBar(
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier,
    antiDebounceMs: Long = 300L,
    vibrationEnabled: Boolean = true
) {
    val customColors = LocalCustomColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(customColors.cardBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        SeniorButton(
            text = "回客廳",
            icon = Icons.Default.Home,
            onClick = onReturnHome,
            backgroundColor = customColors.highlightText,
            contentColor = Color(0xFF172D2A),
            minHeight = 72.dp,
            baseFontSize = 24.sp,
            antiDebounceMs = antiDebounceMs,
            vibrationEnabled = vibrationEnabled
        )
    }
}