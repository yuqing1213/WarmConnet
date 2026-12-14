package com.example.warmconnet.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
fun HospitalRegistrationScreen(
    userProfile: UserProfile,
    onLogEvent: (String, String) -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    var selectedDept by remember { mutableStateOf<String?>(null) }
    var isConfirmed by remember { mutableStateOf(false) }

    val departments = listOf("家醫科", "內科", "眼科", "骨科", "心臟科")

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "看病掛號 (模擬流程)",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            if (!isConfirmed) {
                SeniorCard {
                    Column {
                        Text(
                            text = "第一步：請選擇看診科別",
                            color = customColors.textPrimary,
                            fontSize = (22 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "選擇科別後即可為您安排掛號時間",
                            color = customColors.textSecondary,
                            fontSize = (18 * scale).sp
                        )
                    }
                }

                departments.forEach { dept ->
                    val isSelected = selectedDept == dept
                    SeniorButton(
                        text = dept + if (isSelected) " (已選擇)" else "",
                        icon = Icons.Default.LocalHospital,
                        onClick = {
                            selectedDept = dept
                            onLogEvent("掛號選擇", "選擇科別: $dept")
                        },
                        backgroundColor = if (isSelected) customColors.highlightText else customColors.primaryButton,
                        contentColor = if (isSelected) customColors.appBackground else customColors.textPrimary,
                        minHeight = 74.dp,
                        baseFontSize = 24.sp,
                        antiDebounceMs = userProfile.antiDebounceMs,
                        vibrationEnabled = userProfile.vibrationEnabled
                    )
                }

                if (selectedDept != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    SeniorButton(
                        text = "確認掛號 $selectedDept",
                        icon = Icons.Default.CheckCircle,
                        onClick = {
                            isConfirmed = true
                            onLogEvent("完成掛號", "完成模擬掛號: $selectedDept 明天上午")
                        },
                        backgroundColor = customColors.highlightText,
                        contentColor = customColors.appBackground,
                        minHeight = 78.dp,
                        baseFontSize = 26.sp,
                        antiDebounceMs = userProfile.antiDebounceMs,
                        vibrationEnabled = userProfile.vibrationEnabled
                    )
                }
            } else {
                SeniorCard(
                    borderColor = customColors.highlightText,
                    contentPadding = 24.dp
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "🎉 掛號成功完成！",
                            color = customColors.highlightText,
                            fontSize = (26 * scale).sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "預約科別：$selectedDept",
                            color = customColors.textPrimary,
                            fontSize = (22 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "看診時間：明天上午 09:30\n地點：總醫院 第一診察室",
                            color = customColors.textSecondary,
                            fontSize = (20 * scale).sp
                        )
                    }
                }

                SeniorButton(
                    text = "重新預約",
                    onClick = {
                        isConfirmed = false
                        selectedDept = null
                    },
                    backgroundColor = customColors.cardBackground,
                    contentColor = customColors.textPrimary,
                    minHeight = 72.dp,
                    baseFontSize = 22.sp,
                    antiDebounceMs = userProfile.antiDebounceMs,
                    vibrationEnabled = userProfile.vibrationEnabled
                )
            }
        }
    }
}