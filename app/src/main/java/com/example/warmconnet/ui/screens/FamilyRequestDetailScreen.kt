package com.example.warmconnet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.db.HelpRequestEntity
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.AnnotationCanvas
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun FamilyRequestDetailScreen(
    userProfile: UserProfile,
    request: HelpRequestEntity,
    replyText: String,
    replyAudioPath: String?,
    isRecording: Boolean,
    isPlayingAudio: Boolean,
    onUpdateReplyText: (String) -> Unit,
    onStartRecordingReply: () -> Unit,
    onStopRecordingReply: () -> Unit,
    onPlayAudio: (String?) -> Unit,
    onStopAudio: () -> Unit,
    onSubmitReply: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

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
                text = "回覆長輩求助",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "📌 長輩求助內容說明",
                        color = customColors.highlightText,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = request.description,
                        color = customColors.textPrimary,
                        fontSize = (18 * scale).sp
                    )

                    if (!request.audioPath.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        SeniorButton(
                            text = if (isPlayingAudio) "播放中..." else "播放長輩語音留言",
                            icon = Icons.Default.PlayArrow,
                            onClick = { onPlayAudio(request.audioPath) },
                            backgroundColor = customColors.primaryButton,
                            minHeight = 56.dp,
                            baseFontSize = 16.sp
                        )
                    }
                }
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "✍️ 標註截圖指導 (畫筆標記)",
                        color = customColors.highlightText,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "您可以在下方畫布繪製箭頭或圈出重點，指導長輩如何操作：",
                        color = customColors.textSecondary,
                        fontSize = (16 * scale).sp
                    )
                    AnnotationCanvas()
                }
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "💬 文字回覆說明",
                        color = customColors.highlightText,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = replyText,
                        onValueChange = onUpdateReplyText,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp),
                        placeholder = {
                            Text(
                                text = "請在此輸入指導文字，例如：請點擊右上角的按鈕...",
                                color = customColors.textSecondary.copy(alpha = 0.6f),
                                fontSize = (18 * scale).sp
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = customColors.textPrimary,
                            unfocusedTextColor = customColors.textPrimary,
                            focusedBorderColor = customColors.highlightText,
                            unfocusedBorderColor = customColors.textSecondary
                        ),
                        textStyle = TextStyle(fontSize = (18 * scale).sp)
                    )
                }
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "🎙️ 錄製真人語音回覆 (選填)",
                        color = customColors.highlightText,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!isRecording) {
                            SeniorButton(
                                text = "開始錄音回覆",
                                icon = Icons.Default.Mic,
                                onClick = onStartRecordingReply,
                                backgroundColor = customColors.primaryButton,
                                minHeight = 60.dp,
                                baseFontSize = 16.sp,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            SeniorButton(
                                text = "停止錄音",
                                icon = Icons.Default.Stop,
                                onClick = onStopRecordingReply,
                                backgroundColor = Color(0xFFC62828),
                                contentColor = Color.White,
                                minHeight = 60.dp,
                                baseFontSize = 16.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (replyAudioPath != null) {
                            SeniorButton(
                                text = "試聽回覆",
                                icon = Icons.Default.PlayArrow,
                                onClick = { onPlayAudio(replyAudioPath) },
                                backgroundColor = customColors.cardBackground,
                                contentColor = customColors.highlightText,
                                minHeight = 60.dp,
                                baseFontSize = 16.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            SeniorButton(
                text = "儲存回覆並更新狀態",
                icon = Icons.Default.Check,
                onClick = onSubmitReply,
                backgroundColor = customColors.highlightText,
                contentColor = customColors.appBackground,
                minHeight = 76.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )
        }
    }
}