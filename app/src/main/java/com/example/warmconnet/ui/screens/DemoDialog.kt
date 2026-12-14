package com.example.warmconnet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun DemoDialog(
    featureTitle: String,
    userProfile: UserProfile,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        SeniorCard(
            backgroundColor = customColors.cardBackground,
            cornerRadius = 24.dp,
            contentPadding = 24.dp
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "示範功能說明",
                    tint = customColors.highlightText,
                    modifier = Modifier.size(56.dp)
                )

                Text(
                    text = "「$featureTitle」",
                    color = customColors.highlightText,
                    fontSize = (26 * scale).sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "目前此功能為展示範例，後續版本將為您完善完整體驗！",
                    color = customColors.textPrimary,
                    fontSize = (20 * scale).sp,
                    textAlign = TextAlign.Center,
                    lineHeight = (28 * scale).sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                SeniorButton(
                    text = "我知道了",
                    onClick = onDismiss,
                    backgroundColor = customColors.highlightText,
                    contentColor = customColors.appBackground,
                    minHeight = 72.dp,
                    baseFontSize = 24.sp,
                    antiDebounceMs = userProfile.antiDebounceMs,
                    vibrationEnabled = userProfile.vibrationEnabled,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}