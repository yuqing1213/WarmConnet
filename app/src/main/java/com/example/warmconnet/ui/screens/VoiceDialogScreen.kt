package com.example.warmconnet.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.warmconnet.data.VoiceCommandResult
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale
import com.example.warmconnet.ui.viewmodel.VoiceState

@Composable
fun VoiceDialogScreen(
    userProfile: UserProfile,
    voiceState: VoiceState,
    recognizedText: String,
    commandResult: VoiceCommandResult?,
    errorMessage: String?,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onProcessRecognizedText: (String) -> Unit,
    onConfirmCommand: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            onStartListening()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .padding(20.dp),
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
                when (voiceState) {
                    VoiceState.IDLE -> {
                        Icon(
                            imageVector = Icons.Default.Mic,
                            contentDescription = "語音助手",
                            tint = customColors.highlightText,
                            modifier = Modifier.size(64.dp)
                        )

                        Text(
                            text = "暖心語音助手",
                            color = customColors.highlightText,
                            fontSize = (26 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "請按下按鈕開始對手機說話，或直接點擊下方常用指令",
                            color = customColors.textPrimary,
                            fontSize = (18 * scale).sp,
                            textAlign = TextAlign.Center
                        )

                        SeniorButton(
                            text = "開始說話",
                            icon = Icons.Default.Mic,
                            onClick = {
                                if (hasMicPermission) {
                                    onStartListening()
                                } else {
                                    launcher.launch(Manifest.permission.RECORD_AUDIO)
                                }
                            },
                            backgroundColor = customColors.highlightText,
                            contentColor = customColors.appBackground,
                            minHeight = 72.dp,
                            baseFontSize = 22.sp,
                            antiDebounceMs = userProfile.antiDebounceMs,
                            vibrationEnabled = userProfile.vibrationEnabled
                        )

                        Text(
                            text = "常用快速指令：",
                            color = customColors.textSecondary,
                            fontSize = (16 * scale).sp
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SeniorButton(
                                text = "掛號",
                                onClick = { onProcessRecognizedText("我要看病掛號") },
                                backgroundColor = customColors.primaryButton,
                                minHeight = 50.dp,
                                baseFontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            SeniorButton(
                                text = "叫車",
                                onClick = { onProcessRecognizedText("我要叫車") },
                                backgroundColor = customColors.primaryButton,
                                minHeight = 50.dp,
                                baseFontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            SeniorButton(
                                text = "防詐",
                                onClick = { onProcessRecognizedText("這是不是詐騙") },
                                backgroundColor = customColors.primaryButton,
                                minHeight = 50.dp,
                                baseFontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        SeniorButton(
                            text = "取消關閉",
                            icon = Icons.Default.Close,
                            onClick = onCancel,
                            backgroundColor = customColors.cardBackground,
                            contentColor = customColors.textSecondary,
                            minHeight = 54.dp,
                            baseFontSize = 18.sp
                        )
                    }

                    VoiceState.LISTENING -> {
                        Box(
                            modifier = Modifier
                                .size(90.dp)
                                .background(customColors.highlightText, RoundedCornerShape(45.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.GraphicEq,
                                contentDescription = "正在聽您說話",
                                tint = customColors.appBackground,
                                modifier = Modifier.size(54.dp)
                            )
                        }

                        Text(
                            text = "正在聽您說話...",
                            color = customColors.highlightText,
                            fontSize = (26 * scale).sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        if (recognizedText.isNotBlank()) {
                            Text(
                                text = "即時辨識：「$recognizedText」",
                                color = customColors.highlightText,
                                fontSize = (20 * scale).sp,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }

                        Text(
                            text = "請對著麥克風說話，或點擊「說完了」",
                            color = customColors.textPrimary,
                            fontSize = (18 * scale).sp,
                            textAlign = TextAlign.Center
                        )

                        SeniorButton(
                            text = "說完了 (完成收音)",
                            icon = Icons.Default.Check,
                            onClick = onStopListening,
                            backgroundColor = customColors.primaryButton,
                            contentColor = customColors.textPrimary,
                            minHeight = 72.dp,
                            baseFontSize = 22.sp,
                            antiDebounceMs = userProfile.antiDebounceMs,
                            vibrationEnabled = userProfile.vibrationEnabled
                        )

                        SeniorButton(
                            text = "取消",
                            icon = Icons.Default.Close,
                            onClick = onCancel,
                            backgroundColor = customColors.cardBackground,
                            contentColor = customColors.textSecondary,
                            minHeight = 54.dp,
                            baseFontSize = 18.sp
                        )
                    }

                    VoiceState.ANALYZING -> {
                        CircularProgressIndicator(
                            color = customColors.highlightText,
                            modifier = Modifier.size(56.dp)
                        )

                        Text(
                            text = "正在確認您的需求...",
                            color = customColors.highlightText,
                            fontSize = (24 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    VoiceState.CONFIRMING -> {
                        Text(
                            text = "需求確認",
                            color = customColors.highlightText,
                            fontSize = (24 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = "我聽到您說：「${recognizedText.ifBlank { "看病掛號" }}」",
                            color = customColors.textSecondary,
                            fontSize = (18 * scale).sp,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = commandResult?.confirmationText ?: "想進入「看病掛號」，對嗎？",
                            color = customColors.textPrimary,
                            fontSize = (22 * scale).sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            lineHeight = (30 * scale).sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            SeniorButton(
                                text = "好",
                                icon = Icons.Default.Check,
                                onClick = onConfirmCommand,
                                backgroundColor = customColors.highlightText,
                                contentColor = customColors.appBackground,
                                minHeight = 72.dp,
                                baseFontSize = 24.sp,
                                antiDebounceMs = userProfile.antiDebounceMs,
                                vibrationEnabled = userProfile.vibrationEnabled,
                                modifier = Modifier.weight(1f)
                            )

                            SeniorButton(
                                text = "重新說",
                                icon = Icons.Default.Refresh,
                                onClick = onStartListening,
                                backgroundColor = Color(0xFF9E2A2B),
                                contentColor = Color.White,
                                minHeight = 72.dp,
                                baseFontSize = 22.sp,
                                antiDebounceMs = userProfile.antiDebounceMs,
                                vibrationEnabled = userProfile.vibrationEnabled,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    VoiceState.ERROR -> {
                        Text(
                            text = "語音提示",
                            color = customColors.highlightText,
                            fontSize = (24 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = errorMessage ?: "沒有聽到聲音或模擬器未支援語音服務",
                            color = customColors.textPrimary,
                            fontSize = (18 * scale).sp,
                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = "請直接點擊下方常用指令操作：",
                            color = customColors.textSecondary,
                            fontSize = (16 * scale).sp
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            SeniorButton(
                                text = "掛號",
                                onClick = { onProcessRecognizedText("我要看病掛號") },
                                backgroundColor = customColors.primaryButton,
                                minHeight = 52.dp,
                                baseFontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            SeniorButton(
                                text = "叫車",
                                onClick = { onProcessRecognizedText("我要叫車") },
                                backgroundColor = customColors.primaryButton,
                                minHeight = 52.dp,
                                baseFontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                            SeniorButton(
                                text = "防詐",
                                onClick = { onProcessRecognizedText("這是不是詐騙") },
                                backgroundColor = customColors.primaryButton,
                                minHeight = 52.dp,
                                baseFontSize = 14.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        SeniorButton(
                            text = "重新說一次",
                            icon = Icons.Default.Refresh,
                            onClick = onStartListening,
                            backgroundColor = customColors.highlightText,
                            contentColor = customColors.appBackground,
                            minHeight = 64.dp,
                            baseFontSize = 20.sp
                        )

                        SeniorButton(
                            text = "取消",
                            icon = Icons.Default.Close,
                            onClick = onCancel,
                            backgroundColor = customColors.cardBackground,
                            contentColor = customColors.textSecondary,
                            minHeight = 54.dp,
                            baseFontSize = 18.sp
                        )
                    }
                }
            }
        }
    }
}