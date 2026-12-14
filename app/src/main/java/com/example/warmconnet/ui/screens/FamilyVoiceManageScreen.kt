package com.example.warmconnet.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.core.content.ContextCompat
import com.example.warmconnet.data.db.FamilyVoicePromptEntity
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

val standardVoicePhrases = listOf(
    "加油，你做得很好。",
    "不用急，慢慢來。",
    "請按下綠色按鈕。",
    "有問題可以傳給我。",
    "你已經完成了。"
)

@Composable
fun FamilyVoiceManageScreen(
    userProfile: UserProfile,
    voicePrompts: List<FamilyVoicePromptEntity>,
    audioFilePath: String?,
    isRecording: Boolean,
    isPlayingAudio: Boolean,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPlayAudio: (String?) -> Unit,
    onSavePrompt: (String, String) -> Unit,
    onDeletePrompt: (Long) -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    var selectedPhrase by remember { mutableStateOf(standardVoicePhrases.first()) }
    var consentGranted by remember { mutableStateOf(false) }

    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasMicPermission = granted
        if (granted) {
            onStartRecording()
        }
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
                text = "家人真人語音錄製管理",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "🎙️ 錄製親切鼓勵語音",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "當長輩完成練習或求助回覆時，將優先播放您親自錄製的聲音（非AI合成），給長輩最溫暖的陪伴：",
                        color = customColors.textPrimary,
                        fontSize = (18 * scale).sp
                    )
                }
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "1. 選擇要錄製的指定語句",
                        color = customColors.highlightText,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )

                    standardVoicePhrases.forEach { phrase ->
                        val isSelected = selectedPhrase == phrase
                        SeniorButton(
                            text = phrase,
                            onClick = { selectedPhrase = phrase },
                            backgroundColor = if (isSelected) customColors.highlightText else customColors.primaryButton,
                            contentColor = if (isSelected) customColors.appBackground else customColors.textPrimary,
                            minHeight = 60.dp,
                            baseFontSize = 18.sp
                        )
                    }
                }
            }

            SeniorCard(backgroundColor = Color(0xFF1E3833)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = consentGranted,
                        onCheckedChange = { consentGranted = it },
                        colors = CheckboxDefaults.colors(checkedColor = customColors.highlightText)
                    )
                    Text(
                        text = "我同意本人親自錄製真人聲音並儲存於本機 App 中（絕不使用 AI 語音模仿）",
                        color = customColors.textPrimary,
                        fontSize = (16 * scale).sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "2. 開始錄音與試聽",
                        color = customColors.highlightText,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!isRecording) {
                            SeniorButton(
                                text = "開始錄音",
                                icon = Icons.Default.Mic,
                                onClick = {
                                    if (!consentGranted) {
                                        return@SeniorButton
                                    }
                                    if (hasMicPermission) {
                                        onStartRecording()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                backgroundColor = if (consentGranted) customColors.primaryButton else Color.Gray,
                                minHeight = 60.dp,
                                baseFontSize = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            SeniorButton(
                                text = "停止錄音",
                                icon = Icons.Default.Stop,
                                onClick = onStopRecording,
                                backgroundColor = Color(0xFFC62828),
                                contentColor = Color.White,
                                minHeight = 60.dp,
                                baseFontSize = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (audioFilePath != null) {
                            SeniorButton(
                                text = if (isPlayingAudio) "播放中..." else "試聽錄音",
                                icon = Icons.Default.PlayArrow,
                                onClick = { onPlayAudio(audioFilePath) },
                                backgroundColor = customColors.cardBackground,
                                contentColor = customColors.highlightText,
                                minHeight = 60.dp,
                                baseFontSize = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    if (audioFilePath != null && consentGranted) {
                        Spacer(modifier = Modifier.height(4.dp))
                        SeniorButton(
                            text = "儲存此語音錄製",
                            icon = Icons.Default.Check,
                            onClick = {
                                onSavePrompt(selectedPhrase, audioFilePath)
                            },
                            backgroundColor = customColors.highlightText,
                            contentColor = customColors.appBackground,
                            minHeight = 68.dp,
                            baseFontSize = 20.sp
                        )
                    }
                }
            }

            Text(
                text = "已錄製的真人語音清單",
                color = customColors.highlightText,
                fontSize = (22 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            if (voicePrompts.isEmpty()) {
                SeniorCard {
                    Text(
                        text = "目前尚未錄製自訂語音，將預設使用系統語音朗讀。",
                        color = customColors.textSecondary,
                        fontSize = (18 * scale).sp
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    voicePrompts.forEach { prompt ->
                        SeniorCard(contentPadding = 16.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "「${prompt.phraseText}」",
                                        color = customColors.highlightText,
                                        fontSize = (20 * scale).sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "真人錄音檔案已儲存",
                                        color = customColors.textSecondary,
                                        fontSize = (16 * scale).sp
                                    )
                                }

                                Row {
                                    IconButton(
                                        onClick = { onPlayAudio(prompt.audioPath) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "播放語音",
                                            tint = customColors.highlightText
                                        )
                                    }

                                    IconButton(
                                        onClick = { onDeletePrompt(prompt.id) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "刪除語音",
                                            tint = Color(0xFFFF6B6B)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}