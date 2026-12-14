package com.example.warmconnet.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.ScamAnalysisResult
import com.example.warmconnet.data.ScamRiskLevel
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun ScamResultScreen(
    userProfile: UserProfile,
    result: ScamAnalysisResult,
    onReplayVoice: () -> Unit,
    onRecheck: () -> Unit,
    onSendToFamilyHelp: () -> Unit,
    onShareViaOtherApps: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    var showShareOptionsDialog by remember { mutableStateOf(false) }

    val (badgeColor, titleText, subtitleText, iconVector) = when (result.riskLevel) {
        ScamRiskLevel.HIGH_RISK -> Quadruple(
            Color(0xFF9E2A2B),
            "請先不要點擊！",
            "這則訊息可能有詐騙風險。",
            Icons.Default.Warning
        )
        ScamRiskLevel.SUSPICIOUS -> Quadruple(
            Color(0xFFB76E00),
            "這則訊息有可疑的地方。",
            "建議先確認來源，再進行下一步。",
            Icons.Default.Warning
        )
        ScamRiskLevel.INDETERMINATE -> Quadruple(
            Color(0xFF5C6B67),
            "目前無法確認這則訊息是否安全。",
            "請透過官方管道進一步查證。",
            Icons.Default.Help
        )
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
            Text(
                text = "防詐分析結果",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            SeniorCard(
                backgroundColor = badgeColor,
                borderColor = Color.White.copy(alpha = 0.4f),
                contentPadding = 20.dp
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = "風險標誌",
                        tint = Color.White,
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.size(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = titleText,
                            color = Color.White,
                            fontSize = (26 * scale).sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = subtitleText,
                            color = Color.White.copy(alpha = 0.95f),
                            fontSize = (20 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🔍 經檢測發生的可疑原因：",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    result.reasons.forEachIndexed { idx, reason ->
                        Text(
                            text = "${idx + 1}. $reason",
                            color = customColors.textPrimary,
                            fontSize = (20 * scale).sp,
                            lineHeight = (28 * scale).sp
                        )
                    }
                }
            }

            if (result.detectedUrls.isNotEmpty()) {
                SeniorCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "🔗 偵測到的網址 (已被停用點擊以維護安全)：",
                            color = customColors.highlightText,
                            fontSize = (20 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                        result.detectedUrls.forEach { url ->
                            Text(
                                text = url,
                                color = customColors.textSecondary,
                                fontSize = (18 * scale).sp,
                                fontWeight = FontWeight.Normal
                            )
                        }
                    }
                }
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🛡️ 小助建議處理方式：",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    result.recommendations.forEach { rec ->
                        Text(
                            text = "• $rec",
                            color = customColors.textPrimary,
                            fontSize = (20 * scale).sp,
                            lineHeight = (28 * scale).sp
                        )
                    }
                }
            }

            SeniorButton(
                text = "再聽一次",
                icon = Icons.AutoMirrored.Filled.VolumeUp,
                onClick = onReplayVoice,
                backgroundColor = customColors.primaryButton,
                minHeight = 72.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SeniorButton(
                    text = "重新檢查",
                    icon = Icons.Default.Refresh,
                    onClick = onRecheck,
                    backgroundColor = customColors.cardBackground,
                    contentColor = customColors.textPrimary,
                    minHeight = 72.dp,
                    baseFontSize = 20.sp,
                    antiDebounceMs = userProfile.antiDebounceMs,
                    vibrationEnabled = userProfile.vibrationEnabled,
                    modifier = Modifier.weight(1f)
                )

                SeniorButton(
                    text = "傳給家人看",
                    icon = Icons.Default.Share,
                    onClick = { showShareOptionsDialog = true },
                    backgroundColor = customColors.cardBackground,
                    contentColor = customColors.highlightText,
                    minHeight = 72.dp,
                    baseFontSize = 20.sp,
                    antiDebounceMs = userProfile.antiDebounceMs,
                    vibrationEnabled = userProfile.vibrationEnabled,
                    modifier = Modifier.weight(1f)
                )
            }

            SeniorButton(
                text = "撥打 165 反詐騙專線",
                icon = Icons.Default.PhoneInTalk,
                onClick = {
                    try {
                        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:165"))
                        context.startActivity(dialIntent)
                    } catch (_: Exception) {
                    }
                },
                backgroundColor = Color(0xFFC62828),
                contentColor = Color.White,
                minHeight = 76.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )
        }
    }

    if (showShareOptionsDialog) {
        AlertDialog(
            onDismissRequest = { showShareOptionsDialog = false },
            containerColor = customColors.cardBackground,
            title = {
                Text(
                    text = "將防詐檢測結果傳給家人",
                    color = customColors.highlightText,
                    fontSize = (22 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "請選擇您要使用的方式：",
                        color = customColors.textPrimary,
                        fontSize = (18 * scale).sp
                    )
                    SeniorButton(
                        text = "1. 向家人求助 (內建求助系統)",
                        onClick = {
                            showShareOptionsDialog = false
                            onSendToFamilyHelp()
                        },
                        backgroundColor = customColors.primaryButton,
                        minHeight = 64.dp,
                        baseFontSize = 16.sp
                    )
                    SeniorButton(
                        text = "2. 透過其他 App 分享 (LINE/簡訊)",
                        onClick = {
                            showShareOptionsDialog = false
                            onShareViaOtherApps()
                        },
                        backgroundColor = customColors.primaryButton,
                        minHeight = 64.dp,
                        baseFontSize = 16.sp
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                SeniorButton(
                    text = "取消",
                    onClick = { showShareOptionsDialog = false },
                    backgroundColor = customColors.cardBackground,
                    contentColor = customColors.textSecondary,
                    minHeight = 48.dp,
                    baseFontSize = 16.sp
                )
            }
        )
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)