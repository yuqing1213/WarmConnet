package com.example.warmconnet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.components.triggerVibration
import androidx.compose.ui.platform.LocalContext
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun HomeScreen(
    userProfile: UserProfile,
    onVoiceClick: () -> Unit,
    onFraudClick: () -> Unit,
    onLifeHelperClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    val titleFontSize = (28 * scale).sp
    val subtitleFontSize = (22 * scale).sp

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(customColors.appBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Top Bar: App Title + Personalization Settings Button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "暖心小助",
                    color = customColors.highlightText,
                    fontSize = titleFontSize,
                    fontWeight = FontWeight.ExtraBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                val greeting = if (userProfile.userName.isNotBlank() && userProfile.userName != "長輩") {
                    "${userProfile.userName} 您好，今天想做什麼？"
                } else {
                    "您好，今天想做什麼？"
                }
                Text(
                    text = greeting,
                    color = customColors.textPrimary,
                    fontSize = subtitleFontSize,
                    fontWeight = FontWeight.Medium
                )
            }

            // Settings Button (Top Right)
            val settingsShape = RoundedCornerShape(14.dp)
            Box(
                modifier = Modifier
                    .clip(settingsShape)
                    .background(customColors.cardBackground, settingsShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(bounded = true, color = customColors.highlightText)
                    ) {
                        if (userProfile.vibrationEnabled) {
                            triggerVibration(context)
                        }
                        onSettingsClick()
                    }
                    .padding(14.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "個人化設定",
                        tint = customColors.highlightText,
                        modifier = Modifier.size((28 * scale).dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "設定",
                        color = customColors.highlightText,
                        fontSize = (18 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Main Feature Card Header
        SeniorCard {
            Column {
                Text(
                    text = "語音快捷服務",
                    color = customColors.highlightText,
                    fontSize = (20 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "按下下方大按鈕，直接告訴小助您的需求",
                    color = customColors.textSecondary,
                    fontSize = (18 * scale).sp
                )
            }
        }

        // 1. 按住說話
        SeniorButton(
            text = "按住說話",
            icon = Icons.Default.Mic,
            onClick = onVoiceClick,
            backgroundColor = customColors.highlightText,
            contentColor = customColors.appBackground,
            minHeight = 84.dp,
            baseFontSize = 26.sp,
            antiDebounceMs = userProfile.antiDebounceMs,
            vibrationEnabled = userProfile.vibrationEnabled
        )

        Spacer(modifier = Modifier.height(4.dp))

        // 2. 防詐安心查
        SeniorButton(
            text = "防詐安心查",
            icon = Icons.Default.Security,
            onClick = onFraudClick,
            backgroundColor = customColors.primaryButton,
            contentColor = customColors.textPrimary,
            minHeight = 78.dp,
            baseFontSize = 24.sp,
            antiDebounceMs = userProfile.antiDebounceMs,
            vibrationEnabled = userProfile.vibrationEnabled
        )

        // 3. 生活小幫手
        SeniorButton(
            text = "生活小幫手",
            icon = Icons.Default.VolunteerActivism,
            onClick = onLifeHelperClick,
            backgroundColor = customColors.primaryButton,
            contentColor = customColors.textPrimary,
            minHeight = 78.dp,
            baseFontSize = 24.sp,
            antiDebounceMs = userProfile.antiDebounceMs,
            vibrationEnabled = userProfile.vibrationEnabled
        )
    }
}