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
import androidx.compose.material.icons.filled.LocalHospital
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
fun HospitalScreen(
    userProfile: UserProfile,
    step: Int,
    selectedHospital: String,
    selectedDept: String,
    selectedDate: String,
    onSelectHospital: (String) -> Unit,
    onSelectDept: (String) -> Unit,
    onConfirm: () -> Unit,
    onReset: () -> Unit,
    onSpeak: (String) -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    val hospitals = listOf("暖心市立總醫院", "仁愛長青醫院", "幸福綜合醫院")
    val depts = listOf("家庭醫學科", "內科", "骨科", "眼科", "耳鼻喉科")

    val stepText = when (step) {
        1 -> "第一步：請選擇看診醫院"
        2 -> "第二步：請選擇看診科別"
        3 -> "第三步：確認掛號資料"
        else -> "完成掛號練習！"
    }

    LaunchedEffect(step) {
        val guidance = when (step) {
            1 -> "請點擊選擇您想看診的示範醫院。"
            2 -> "請選擇科別，例如家庭醫學科或內科。"
            3 -> "請確認看診醫院與科別，若正確請點擊好。"
            else -> "恭喜您已完成掛號練習！"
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
                    text = "⚠️ 練習模式：本畫面為模擬教學，不會真的送出資料",
                    color = Color.White,
                    fontSize = (18 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "看病掛號練習",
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
                        text = "跟著畫面引導練習手機掛號流程",
                        color = customColors.textSecondary,
                        fontSize = (18 * scale).sp
                    )
                }
            }

            when (step) {
                1 -> {
                    hospitals.forEach { h ->
                        SeniorButton(
                            text = h,
                            icon = Icons.Default.LocalHospital,
                            onClick = { onSelectHospital(h) },
                            backgroundColor = customColors.primaryButton,
                            minHeight = 76.dp,
                            baseFontSize = 24.sp,
                            antiDebounceMs = userProfile.antiDebounceMs,
                            vibrationEnabled = userProfile.vibrationEnabled
                        )
                    }
                }

                2 -> {
                    Text(
                        text = "已選擇醫院：$selectedHospital",
                        color = customColors.highlightText,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )

                    depts.forEach { d ->
                        SeniorButton(
                            text = d,
                            icon = Icons.Default.LocalHospital,
                            onClick = { onSelectDept(d) },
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
                                text = "看診預約明細",
                                color = customColors.highlightText,
                                fontSize = (22 * scale).sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "醫院：$selectedHospital",
                                color = customColors.textPrimary,
                                fontSize = (20 * scale).sp
                            )
                            Text(
                                text = "科別：$selectedDept",
                                color = customColors.textPrimary,
                                fontSize = (20 * scale).sp
                            )
                            Text(
                                text = "日期時間：$selectedDate",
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
                                text = "🎉 您已完成掛號練習！",
                                color = customColors.highlightText,
                                fontSize = (26 * scale).sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "預約醫院：$selectedHospital\n科別：$selectedDept\n掛號號碼：12 號\n預計看診時間：$selectedDate",
                                color = customColors.textPrimary,
                                fontSize = (20 * scale).sp,
                                lineHeight = (28 * scale).sp
                            )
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
                        1 -> "第一步，請點擊選擇您想看診的示範醫院。"
                        2 -> "第二步，請選擇門診科別。"
                        3 -> "第三步，請確認看診醫院與科別，若正確請點擊好。"
                        else -> "恭喜您已完成掛號練習！"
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