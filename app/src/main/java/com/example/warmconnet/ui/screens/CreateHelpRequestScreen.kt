package com.example.warmconnet.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.warmconnet.data.db.FamilyMemberEntity
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun CreateHelpRequestScreen(
    userProfile: UserProfile,
    familyMembers: List<FamilyMemberEntity>,
    selectedMemberId: Long,
    descriptionText: String,
    audioFilePath: String?,
    screenshotPath: String?,
    isRecording: Boolean,
    isPlayingAudio: Boolean,
    onSelectMember: (Long) -> Unit,
    onUpdateDescription: (String) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onPlayAudio: () -> Unit,
    onStopAudio: () -> Unit,
    onSetScreenshotPath: (String?) -> Unit,
    onSubmitRequest: () -> Unit,
    onNavigateToManageMembers: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    var showConfirmDialog by remember { mutableStateOf(false) }
    var validationErrorMsg by remember { mutableStateOf<String?>(null) }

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

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onSetScreenshotPath(uri.toString())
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFB76E00), RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                Text(
                    text = "🛡️ 本機模擬求助模式 (不傳送至真實聯絡人手機)",
                    color = Color.White,
                    fontSize = (16 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "家人幫幫我 (建立求助)",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "1. 選擇求助對象",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )

                    if (familyMembers.isEmpty()) {
                        Text(
                            text = "尚未新增家人資料，請先點擊下方按鈕新增聯絡人。",
                            color = Color(0xFFFF6B6B),
                            fontSize = (18 * scale).sp
                        )
                        SeniorButton(
                            text = "新增家人",
                            icon = Icons.Default.SupervisorAccount,
                            onClick = onNavigateToManageMembers,
                            backgroundColor = customColors.primaryButton,
                            minHeight = 60.dp,
                            baseFontSize = 18.sp
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            familyMembers.forEach { member ->
                                val isSelected = selectedMemberId == member.id
                                SeniorButton(
                                    text = if (isSelected) "✔️ ${member.relationship}：${member.name}" else "${member.relationship}：${member.name}",
                                    onClick = { onSelectMember(member.id) },
                                    backgroundColor = if (isSelected) customColors.highlightText else customColors.primaryButton,
                                    contentColor = if (isSelected) customColors.appBackground else customColors.textPrimary,
                                    minHeight = 68.dp,
                                    baseFontSize = 20.sp
                                )
                            }
                        }
                    }
                }
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "2. 錄製語音說明 (選填)",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!isRecording) {
                            SeniorButton(
                                text = "開始錄音",
                                icon = Icons.Default.Mic,
                                onClick = {
                                    if (hasMicPermission) {
                                        onStartRecording()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                backgroundColor = customColors.primaryButton,
                                minHeight = 64.dp,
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
                                minHeight = 64.dp,
                                baseFontSize = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (audioFilePath != null) {
                            SeniorButton(
                                text = if (isPlayingAudio) "播放中..." else "試聽錄音",
                                icon = Icons.Default.PlayArrow,
                                onClick = onPlayAudio,
                                backgroundColor = customColors.cardBackground,
                                contentColor = customColors.highlightText,
                                minHeight = 64.dp,
                                baseFontSize = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "3. 附加畫面截圖 (選填)",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    SeniorButton(
                        text = if (screenshotPath != null) "已選擇截圖 (點擊更換)" else "選擇手機截圖",
                        icon = Icons.Default.Image,
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        backgroundColor = customColors.cardBackground,
                        contentColor = customColors.highlightText,
                        minHeight = 64.dp,
                        baseFontSize = 18.sp
                    )
                }
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "4. 文字描述問題",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = descriptionText,
                        onValueChange = onUpdateDescription,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp),
                        placeholder = {
                            Text(
                                text = "例如：手機畫面怪怪的，不知道怎麼按...",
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

            if (!validationErrorMsg.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF9E2A2B), RoundedCornerShape(10.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = "⚠️ $validationErrorMsg",
                        color = Color.White,
                        fontSize = (18 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            SeniorButton(
                text = "確認並建立模擬求助",
                icon = Icons.Default.Check,
                onClick = {
                    if (selectedMemberId == 0L || familyMembers.isEmpty()) {
                        validationErrorMsg = "請先選擇一位求助家人！"
                        return@SeniorButton
                    }
                    if (descriptionText.isBlank() && audioFilePath == null && screenshotPath == null) {
                        validationErrorMsg = "請至少提供文字描述、錄音或截圖其中一項內容！"
                        return@SeniorButton
                    }
                    validationErrorMsg = null
                    showConfirmDialog = true
                },
                backgroundColor = customColors.highlightText,
                contentColor = customColors.appBackground,
                minHeight = 78.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )
        }
    }

    if (showConfirmDialog) {
        val targetMember = familyMembers.find { it.id == selectedMemberId }
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = customColors.cardBackground,
            title = {
                Text(
                    text = "確認建立本機模擬求助？",
                    color = customColors.highlightText,
                    fontSize = (22 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "求助對象：${targetMember?.relationship} (${targetMember?.name})",
                        color = customColors.textPrimary,
                        fontSize = (18 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "文字描述：${descriptionText.ifBlank { "（無文字說明）" }}",
                        color = customColors.textPrimary,
                        fontSize = (18 * scale).sp
                    )
                    Text(
                        text = "附帶項目：${if (audioFilePath != null) "【已錄音】" else ""} ${if (screenshotPath != null) "【已附截圖】" else ""}",
                        color = customColors.textSecondary,
                        fontSize = (16 * scale).sp
                    )
                }
            },
            confirmButton = {
                SeniorButton(
                    text = "確定送出",
                    onClick = {
                        showConfirmDialog = false
                        onSubmitRequest()
                    },
                    backgroundColor = customColors.highlightText,
                    contentColor = customColors.appBackground,
                    minHeight = 56.dp,
                    baseFontSize = 18.sp
                )
            },
            dismissButton = {
                SeniorButton(
                    text = "返回修改",
                    onClick = { showConfirmDialog = false },
                    backgroundColor = customColors.cardBackground,
                    contentColor = customColors.textPrimary,
                    minHeight = 56.dp,
                    baseFontSize = 18.sp
                )
            }
        )
    }
}