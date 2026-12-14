package com.example.warmconnet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun TaxiScreen(
    userProfile: UserProfile,
    step: Int,
    pickupLocation: String,
    destination: String,
    estimatedFare: Int,
    estimatedWaitMin: Int,
    onSelectPickup: (String) -> Unit,
    onSelectDestination: (String) -> Unit,
    onConfirm: () -> Unit,
    onReset: () -> Unit,
    onSpeak: (String) -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    val pickups = listOf("我的家 (暖心路100號)", "社區活動中心", "醫院", "其他地點")
    val destinations = listOf("醫院", "火車站", "菜市場", "社區活動中心", "公園")

    val stepText = when (step) {
        1 -> "第一步：請選擇上車地點"
        2 -> "第二步：請選擇目的地"
        3 -> "第三步：確認叫車資訊"
        else -> "完成叫車練習！"
    }

    LaunchedEffect(step) {
        val guidance = when (step) {
            1 -> "請點擊選擇您的上車地點。"
            2 -> "請選擇目的地，例如醫院或火車站。"
            3 -> "請確認上車地點與目的地，若正確請點擊好。"
            else -> "您已完成叫車練習！本次不會派出真實車輛，也不會產生費用。"
        }
        onSpeak(guidance)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = customColors.appBackground,
        bottomBar = {
            GlobalBottomBar(
                onReturnHome = onReturnHome,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFB76E00), RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "⚠️ 練習模式：不會派真實車輛，不會產生費用",
                    color = Color.White,
                    fontSize = (18 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "我要叫車練習",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = stepText,
                        color = customColors.textPrimary,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "輕鬆練習手機預約計程車",
                        color = customColors.textSecondary,
                        fontSize = (18 * scale).sp
                    )
                }
            }

            when (step) {
                1 -> {
                    pickups.forEach { loc ->
                        SeniorButton(
                            text = loc,
                            icon = Icons.Default.Place,
                            onClick = { onSelectPickup(loc) },
                            backgroundColor = customColors.primaryButton,
                            minHeight = 74.dp,
                            baseFontSize = 22.sp,
                            antiDebounceMs = userProfile.antiDebounceMs,
                            vibrationEnabled = userProfile.vibrationEnabled
                        )
                    }
                }

                2 -> {
                    Text(
                        text = "上車地點：$pickupLocation",
                        color = customColors.highlightText,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )

                    destinations.forEach { dest ->
                        SeniorButton(
                            text = dest,
                            icon = Icons.Default.DirectionsCar,
                            onClick = { onSelectDestination(dest) },
                            backgroundColor = customColors.primaryButton,
                            minHeight = 74.dp,
                            baseFontSize = 22.sp,
                            antiDebounceMs = userProfile.antiDebounceMs,
                            vibrationEnabled = userProfile.vibrationEnabled
                        )
                    }
                }

                3 -> {
                    SeniorCard(borderColor = customColors.highlightText) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "🚕 預約乘車明細",
                                color = customColors.highlightText,
                                fontSize = (22 * scale).sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "上車地點：$pickupLocation",
                                color = customColors.textPrimary,
                                fontSize = (20 * scale).sp
                            )
                            Text(
                                text = "目的地：$destination",
                                color = customColors.textPrimary,
                                fontSize = (20 * scale).sp
                            )
                            Text(
                                text = "預估車資：約 $estimatedFare 元",
                                color = customColors.textPrimary,
                                fontSize = (20 * scale).sp
                            )
                            Text(
                                text = "預計等待：約 $estimatedWaitMin 分鐘",
                                color = customColors.textPrimary,
                                fontSize = (20 * scale).sp
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        SeniorButton(
                            text = "好",
                            icon = Icons.Default.Check,
                            onClick = onConfirm,
                            backgroundColor = customColors.highlightText,
                            contentColor = customColors.appBackground,
                            minHeight = 76.dp,
                            baseFontSize = 26.sp,
                            antiDebounceMs = userProfile.antiDebounceMs,
                            vibrationEnabled = userProfile.vibrationEnabled,
                            modifier = Modifier.weight(1f)
                        )

                        SeniorButton(
                            text = "不要",
                            icon = Icons.Default.Close,
                            onClick = onReset,
                            backgroundColor = Color(0xFF9E2A2B),
                            contentColor = Color.White,
                            minHeight = 76.dp,
                            baseFontSize = 24.sp,
                            antiDebounceMs = userProfile.antiDebounceMs,
                            vibrationEnabled = userProfile.vibrationEnabled,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                4 -> {
                    SeniorCard(borderColor = customColors.highlightText, contentPadding = 24.dp) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "🎉 您已完成叫車練習！",
                                color = customColors.highlightText,
                                fontSize = (26 * scale).sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "模擬車輛：T-8899 (藍色計程車)\n駕駛姓名：陳司機\n預計到達上車地點：$estimatedWaitMin 分鐘",
                                color = customColors.textPrimary,
                                fontSize = (20 * scale).sp,
                                lineHeight = (28 * scale).sp
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(customColors.primaryButton.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                    .padding(10.dp)
                            ) {
                                Text(
                                    text = "💡 提醒您：本次為叫車練習，不會派出真實車輛，也不會產生任何費用。",
                                    color = customColors.highlightText,
                                    fontSize = (18 * scale).sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    SeniorButton(
                        text = "再練習一次",
                        icon = Icons.Default.Refresh,
                        onClick = onReset,
                        backgroundColor = customColors.primaryButton,
                        minHeight = 72.dp,
                        baseFontSize = 24.sp,
                        antiDebounceMs = userProfile.antiDebounceMs,
                        vibrationEnabled = userProfile.vibrationEnabled
                    )
                }
            }

            SeniorButton(
                text = "再聽一次語音說明",
                icon = Icons.Default.VolumeUp,
                onClick = {
                    val guidance = when (step) {
                        1 -> "第一步，請點擊選擇您的上車地點。"
                        2 -> "第二步，請選擇目的地。"
                        3 -> "第三步，請確認叫車資訊，若正確請點擊好。"
                        else -> "您已完成叫車練習！本次不會派出真實車輛，也不會產生費用。"
                    }
                    onSpeak(guidance)
                },
                backgroundColor = customColors.cardBackground,
                contentColor = customColors.textPrimary,
                minHeight = 64.dp,
                baseFontSize = 20.sp
            )
        }
    }
}