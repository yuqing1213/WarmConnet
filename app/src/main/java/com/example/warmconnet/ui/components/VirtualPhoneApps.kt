package com.example.warmconnet.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.VideocamOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.repository.ActionType
import kotlin.math.roundToInt

/**
 * 提示發光黃圈 Modifier 擴充
 */
@Composable
fun Modifier.pulseHintHighlight(isTarget: Boolean): Modifier {
    if (!isTarget) return this
    val infiniteTransition = rememberInfiniteTransition(label = "pulseHint")
    val pulseBorderWidth by infiniteTransition.animateFloat(
        initialValue = 2f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(600),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseBorder"
    )
    return this
        .border(pulseBorderWidth.dp, Color(0xFFFFD180), RoundedCornerShape(14.dp))
        .background(Color(0xFFFFD180).copy(alpha = 0.15f), RoundedCornerShape(14.dp))
}

// -------------------------------------------------------------------------
// 1. 虛擬手機桌面 (Virtual Phone Home Screen Desktop)
// -------------------------------------------------------------------------
@Composable
fun VirtualHomeScreen(
    courseId: Long,
    stepIndex: Int,
    isHintActive: Boolean,
    onOpenApp: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Widget Section (Clock / Date / Weather)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E293B), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Column {
                Text("09:41", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                Text("3月20日 星期四 ｜ 晴天 24°C", color = Color(0xFF94A3B8), fontSize = 13.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("📱 應用程式", color = Color(0xFFE2E8F0), fontSize = 14.sp, fontWeight = FontWeight.Bold)

        // App Grid (2 rows x 4 cols)
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                AppGridItem(
                    title = "LINE",
                    icon = Icons.Default.Chat,
                    bgColor = Color(0xFF06C755),
                    isHintTarget = isHintActive && stepIndex == 0 && (courseId in 1L..4L),
                    onClick = { onOpenApp("LINE") }
                )
                AppGridItem(
                    title = "醫院掛號",
                    icon = Icons.Default.LocalHospital,
                    bgColor = Color(0xFFEF4444),
                    isHintTarget = isHintActive && stepIndex == 0 && courseId == 5L,
                    onClick = { onOpenApp("HOSPITAL") }
                )
                AppGridItem(
                    title = "快捷叫車",
                    icon = Icons.Default.DirectionsCar,
                    bgColor = Color(0xFFF59E0B),
                    isHintTarget = isHintActive && stepIndex == 0 && courseId == 6L,
                    onClick = { onOpenApp("TAXI") }
                )
                AppGridItem(
                    title = "防詐簡訊",
                    icon = Icons.Default.Security,
                    bgColor = Color(0xFF3B82F6),
                    isHintTarget = isHintActive && stepIndex == 0 && courseId == 7L,
                    onClick = { onOpenApp("SMS") }
                )
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                AppGridItem(
                    title = "相機掃描",
                    icon = Icons.Default.QrCodeScanner,
                    bgColor = Color(0xFF8B5CF6),
                    isHintTarget = isHintActive && stepIndex == 0 && courseId == 8L,
                    onClick = { onOpenApp("CAMERA") }
                )
                AppGridItem(
                    title = "手機設定",
                    icon = Icons.Default.Settings,
                    bgColor = Color(0xFF64748B),
                    isHintTarget = isHintActive && stepIndex == 0 && courseId == 9L,
                    onClick = { onOpenApp("SETTINGS") }
                )
                AppGridItem(
                    title = "通訊錄",
                    icon = Icons.Default.PersonAdd,
                    bgColor = Color(0xFF10B981),
                    isHintTarget = isHintActive && stepIndex == 0 && courseId == 10L,
                    onClick = { onOpenApp("CONTACTS") }
                )
                AppGridItem(
                    title = "地圖導航",
                    icon = Icons.Default.Map,
                    bgColor = Color(0xFFEC4899),
                    isHintTarget = isHintActive && stepIndex == 0 && courseId == 11L,
                    onClick = { onOpenApp("MAP") }
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Bottom Dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E293B).copy(alpha = 0.8f), RoundedCornerShape(20.dp))
                .padding(vertical = 10.dp, horizontal = 16.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                DockIcon(icon = Icons.Default.Phone, bgColor = Color(0xFF22C55E))
                DockIcon(icon = Icons.Default.Chat, bgColor = Color(0xFF06C755), onClick = { onOpenApp("LINE") })
                DockIcon(icon = Icons.Default.Security, bgColor = Color(0xFF3B82F6), onClick = { onOpenApp("SMS") })
                DockIcon(icon = Icons.Default.Settings, bgColor = Color(0xFF64748B), onClick = { onOpenApp("SETTINGS") })
            }
        }
    }
}

@Composable
private fun AppGridItem(
    title: String,
    icon: ImageVector,
    bgColor: Color,
    isHintTarget: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .pulseHintHighlight(isHintTarget)
            .clickable { onClick() }
            .padding(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = Color.White, modifier = Modifier.size(28.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun DockIcon(icon: ImageVector, bgColor: Color, onClick: () -> Unit = {}) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
    }
}

// -------------------------------------------------------------------------
// 2. 虛擬 LINE App (Course 1, 2, 3, 4)
// -------------------------------------------------------------------------
@Composable
fun VirtualLineApp(
    courseId: Long,
    stepIndex: Int,
    simulatedChatText: String,
    isHintActive: Boolean,
    onSelectContact: (String) -> Unit,
    onUpdateChatInput: (String) -> Unit,
    onSendMessage: () -> Unit,
    onPerformAction: (ActionType, String) -> Unit
) {
    var lineSubScreen by remember { mutableStateOf(if (stepIndex == 0) "CHAT_LIST" else "CHAT_ROOM") }
    var selectedContactName by remember { mutableStateOf(if (courseId == 2L) "女兒 (小美)" else "兒子 (志明)") }
    var isPhotoPickerOpen by remember { mutableStateOf(false) }
    var isVoiceRecorderOpen by remember { mutableStateOf(false) }
    var isVideoCallOpen by remember { mutableStateOf(false) }
    var isRecording by remember { mutableStateOf(false) }
    var isRecordedDone by remember { mutableStateOf(false) }
    var isVoicePlaying by remember { mutableStateOf(false) }

    var sentMessages by remember { mutableStateOf<List<Map<String, String>>>(emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111827))
    ) {
        // App Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1F2937))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("LINE", color = Color(0xFF06C755), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                if (lineSubScreen == "CHAT_ROOM") {
                    Text(" ｜ $selectedContactName", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }
            if (lineSubScreen == "CHAT_ROOM") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .pulseHintHighlight(isHintActive && courseId == 4L && stepIndex == 1)
                            .clickable {
                                isVideoCallOpen = true
                                onPerformAction(ActionType.CLICK_VIDEO_CALL, "video")
                            }
                            .padding(4.dp)
                    ) {
                        Icon(Icons.Default.Videocam, contentDescription = "視訊", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
            }
        }

        if (isVideoCallOpen) {
            // Course 4: Video Call Screen
            VirtualLineVideoCallOverlay(
                friendName = selectedContactName,
                isHintActive = isHintActive && stepIndex == 2,
                onHangUp = {
                    isVideoCallOpen = false
                    onPerformAction(ActionType.CLICK_CONFIRM_BTN, "hang_up")
                }
            )
        } else if (lineSubScreen == "CHAT_LIST") {
            // Chat List Screen
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("💬 聊天對象", color = Color(0xFF9CA3AF), fontSize = 14.sp)

                // Contact 1: 兒子
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive && stepIndex == 0 && (courseId == 1L || courseId == 3L || courseId == 4L))
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1F2937))
                        .clickable {
                            selectedContactName = "兒子 (志明)"
                            lineSubScreen = "CHAT_ROOM"
                            onSelectContact("兒子")
                        }
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF3B82F6)),
                            contentAlignment = Alignment.Center
                        ) { Text("👦", fontSize = 22.sp) }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("兒子 (志明)", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text("爸爸/媽媽，最近身體好嗎？", color = Color(0xFF9CA3AF), fontSize = 13.sp)
                        }
                    }
                }

                // Contact 2: 女兒
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive && stepIndex == 0 && courseId == 2L)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1F2937))
                        .clickable {
                            selectedContactName = "女兒 (小美)"
                            lineSubScreen = "CHAT_ROOM"
                            onSelectContact("女兒")
                        }
                        .padding(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(44.dp).clip(CircleShape).background(Color(0xFFEC4899)),
                            contentAlignment = Alignment.Center
                        ) { Text("👧", fontSize = 22.sp) }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("女兒 (小美)", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                            Text("週末記得回家吃飯喔！", color = Color(0xFF9CA3AF), fontSize = 13.sp)
                        }
                    }
                }
            }
        } else {
            // Chat Room Screen
            Column(modifier = Modifier.fillMaxSize()) {
                // Messages Scroll Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color(0xFF0F172A))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Friend initial message
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF1E293B))
                            .padding(10.dp)
                    ) {
                        Text("$selectedContactName：關心您，今天好嗎？", color = Color.White, fontSize = 15.sp)
                    }

                    // Render dynamic sent items
                    sentMessages.forEach { item ->
                        Box(
                            modifier = Modifier
                                .align(Alignment.End)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF059669))
                                .padding(10.dp)
                        ) {
                            when (item["type"]) {
                                "TEXT" -> Text(item["content"] ?: "", color = Color.White, fontSize = 15.sp)
                                "PHOTO" -> Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Image, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(item["content"] ?: "[照片]", color = Color.White, fontSize = 15.sp)
                                }
                                "VOICE" -> Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("語音訊息 00:03 ▶", color = Color.White, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }

                // Interactive Bottom Input Controls
                if (isPhotoPickerOpen) {
                    // Course 2: Photo Picker
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1F2937))
                            .padding(12.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("🖼️ 選擇相片", color = Color.White, fontSize = 14.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .pulseHintHighlight(isHintActive && courseId == 2L && stepIndex == 2)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF374151))
                                        .clickable { onPerformAction(ActionType.SELECT_PHOTO, "photo") },
                                    contentAlignment = Alignment.Center
                                ) { Text("🌸 風景", color = Color.White, fontSize = 12.sp) }
                            }
                            Button(
                                onClick = {
                                    sentMessages = sentMessages + mapOf("type" to "PHOTO", "content" to "🌸 風景照.jpg")
                                    isPhotoPickerOpen = false
                                    onPerformAction(ActionType.CLICK_SEND_BTN, "send")
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .pulseHintHighlight(isHintActive && courseId == 2L && stepIndex == 3),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06C755))
                            ) { Text("傳送照片 (1)") }
                        }
                    }
                } else if (isVoiceRecorderOpen) {
                    // Course 3: Voice Recorder
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1F2937))
                            .padding(12.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (isRecording) {
                                Text("🎙️ 正在錄音中... 00:03", color = Color(0xFFEF4444), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Button(
                                    onClick = {
                                        isRecording = false
                                        isRecordedDone = true
                                        onPerformAction(ActionType.GENERAL_CLICK, "stop_mic")
                                    },
                                    modifier = Modifier.pulseHintHighlight(isHintActive && courseId == 3L && stepIndex == 2),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444))
                                ) {
                                    Icon(Icons.Default.Stop, contentDescription = null)
                                    Text(" 停止錄音")
                                }
                            } else if (isRecordedDone) {
                                Text("🎵 語音已錄製完成 (00:03)", color = Color(0xFF10B981), fontSize = 15.sp)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { isVoicePlaying = !isVoicePlaying },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF374151))
                                    ) { Text(if (isVoicePlaying) "⏸️ 暫停" else "▶️ 播放試聽") }

                                    Button(
                                        onClick = {
                                            sentMessages = sentMessages + mapOf("type" to "VOICE", "content" to "語音訊息 00:03")
                                            isVoiceRecorderOpen = false
                                            onPerformAction(ActionType.CLICK_SEND_BTN, "send_voice")
                                        },
                                        modifier = Modifier.pulseHintHighlight(isHintActive && courseId == 3L && stepIndex == 3),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF06C755))
                                    ) { Text("📤 傳送語音") }
                                }
                            }
                        }
                    }
                } else {
                    // Standard Chat Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF1F2937))
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Plus Button
                        Box(
                            modifier = Modifier
                                .pulseHintHighlight(isHintActive && courseId == 2L && stepIndex == 1)
                                .clickable {
                                    isPhotoPickerOpen = true
                                    onPerformAction(ActionType.CLICK_CHAT_INPUT, "input")
                                }
                                .padding(4.dp)
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "加號", tint = Color.White)
                        }

                        // Mic Button
                        Box(
                            modifier = Modifier
                                .pulseHintHighlight(isHintActive && courseId == 3L && stepIndex == 1)
                                .clickable {
                                    isVoiceRecorderOpen = true
                                    isRecording = true
                                    onPerformAction(ActionType.GENERAL_CLICK, "mic")
                                }
                                .padding(4.dp)
                        ) {
                            Icon(Icons.Default.Mic, contentDescription = "麥克風", tint = Color.White)
                        }

                        // Text Field
                        OutlinedTextField(
                            value = simulatedChatText,
                            onValueChange = { onUpdateChatInput(it) },
                            placeholder = { Text("輸入訊息...", color = Color.Gray, fontSize = 13.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .pulseHintHighlight(isHintActive && courseId == 1L && stepIndex == 1),
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color(0xFF374151),
                                unfocusedContainerColor = Color(0xFF374151),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            )
                        )

                        // Send Button
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .pulseHintHighlight(isHintActive && courseId == 1L && stepIndex == 2)
                                .clip(CircleShape)
                                .background(Color(0xFF06C755))
                                .clickable {
                                    if (simulatedChatText.isNotBlank()) {
                                        sentMessages = sentMessages + mapOf("type" to "TEXT", "content" to simulatedChatText)
                                    }
                                    onSendMessage()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "傳送", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VirtualLineVideoCallOverlay(
    friendName: String,
    isHintActive: Boolean,
    onHangUp: () -> Unit
) {
    var isMuted by remember { mutableStateOf(false) }
    var isCamOff by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF061512))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxSize()
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("📞 視訊通話中", color = Color(0xFF10B981), fontSize = 14.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(friendName, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text("通話時間：00:15", color = Color(0xFF9CA3AF), fontSize = 14.sp)
            }

            Box(
                modifier = Modifier
                    .size(140.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1F2937)),
                contentAlignment = Alignment.Center
            ) {
                Text("👦", fontSize = 70.sp)
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (isMuted) Color.Red else Color(0xFF374151))
                        .clickable { isMuted = !isMuted },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (isMuted) Icons.Default.MicOff else Icons.Default.Mic, contentDescription = null, tint = Color.White)
                }

                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .pulseHintHighlight(isHintActive)
                        .clip(CircleShape)
                        .background(Color(0xFFEF4444))
                        .clickable { onHangUp() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CallEnd, contentDescription = "掛斷", tint = Color.White, modifier = Modifier.size(30.dp))
                }

                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (isCamOff) Color.Red else Color(0xFF374151))
                        .clickable { isCamOff = !isCamOff },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(if (isCamOff) Icons.Default.VideocamOff else Icons.Default.Videocam, contentDescription = null, tint = Color.White)
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 3. 虛擬醫院掛號 App (Course 5)
// -------------------------------------------------------------------------
@Composable
fun VirtualHospitalApp(
    stepIndex: Int,
    isHintActive: Boolean,
    onPerformAction: (ActionType, String) -> Unit
) {
    var selectedHospital by remember { mutableStateOf("") }
    var selectedDept by remember { mutableStateOf("") }
    var selectedDoctor by remember { mutableStateOf("") }
    var patientName by remember { mutableStateOf("") }
    var patientPhone by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFDC2626), RoundedCornerShape(12.dp))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("🏥 仁愛醫療線上門診掛號系統", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        when (stepIndex) {
            0 -> {
                Text("步驟 1/4：請選擇醫院與科別", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = {
                        selectedHospital = "仁愛綜合醫院"
                        onPerformAction(ActionType.SELECT_HOSPITAL, "仁愛綜合醫院")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
                ) { Text("🏥 仁愛綜合醫院 (請點擊選擇)", color = Color.White) }
            }
            1 -> {
                Text("步驟 2/4：請選擇科別「家庭醫學科」", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = {
                        selectedDept = "家庭醫學科"
                        onPerformAction(ActionType.SELECT_DEPT, "家庭醫學科")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) { Text("🩺 家庭醫學科", color = Color.White) }
            }
            2 -> {
                Text("步驟 3/4：請選擇醫師「王醫師 (上午診)」", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = {
                        selectedDoctor = "王醫師"
                        onPerformAction(ActionType.SELECT_DOCTOR, "王醫師")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                ) { Text("👨‍⚕️ 王醫師 (2025/03/20 上午診)", color = Color.White) }
            }
            3 -> {
                Text("步驟 4/4：請填寫病患姓名並送出預約", color = Color(0xFF94A3B8), fontSize = 13.sp)
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { patientName = it },
                    label = { Text("病患姓名") },
                    placeholder = { Text("例如：陳大明") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )
                Button(
                    onClick = { onPerformAction(ActionType.CLICK_SEND_BTN, "confirm_hospital") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) { Text("✅ 確認送出門診預約", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("🎉 預約掛號成功！號碼：#15號", color = Color(0xFF4ADE80), fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("院區：仁愛綜合醫院", color = Color.White, fontSize = 14.sp)
                        Text("科別：家庭醫學科 ｜ 主治醫師：王醫師", color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 4. 虛擬快捷叫車 App (Course 6)
// -------------------------------------------------------------------------
@Composable
fun VirtualTaxiApp(
    stepIndex: Int,
    isHintActive: Boolean,
    onPerformAction: (ActionType, String) -> Unit
) {
    var destInput by remember { mutableStateOf("") }
    var selectedVehicle by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFD97706), RoundedCornerShape(12.dp))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("🚕 快捷叫車 App", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        // Map Canvas simulation
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E293B)),
            contentAlignment = Alignment.Center
        ) {
            Text("📍 當前位置：溫馨路 100 號", color = Color(0xFF38BDF8), fontSize = 14.sp, fontWeight = FontWeight.Bold)
        }

        when (stepIndex) {
            0 -> {
                Text("步驟 1/4：請點擊地點輸入框，選擇「台大醫院」", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = {
                        destInput = "台大醫院"
                        onPerformAction(ActionType.ENTER_TAXI_LOC, "loc")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                ) { Text("🔍 目的地：台大醫院 (點擊選擇)", color = Color.White) }
            }
            1 -> {
                Text("步驟 2/4：請選擇目的地「台大醫院」", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.SELECT_DEPT, "dest") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) { Text("📍 確認目的地：台大醫院", color = Color.White) }
            }
            2 -> {
                Text("步驟 3/4：請選擇車型「舒適乘車 (預估 $250)」", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = {
                        selectedVehicle = "舒適乘車"
                        onPerformAction(ActionType.SELECT_VEHICLE_TYPE, "car")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669))
                ) { Text("🚗 舒適乘車 (約3分鐘抵達，預估 $250)", color = Color.White) }
            }
            3 -> {
                Text("步驟 4/4：請點擊「確認呼叫車輛」按鈕", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.CLICK_SEND_BTN, "confirm_taxi") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706))
                ) { Text("✅ 確認呼叫司機", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("🚕 司機已接單！李師傅 (58-ABC)", color = Color(0xFF4ADE80), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("車型：白色 Toyota ｜ 預計 3 分鐘內抵達", color = Color.White, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 5. 虛擬防詐簡訊 App (Course 7)
// -------------------------------------------------------------------------
@Composable
fun VirtualSmsApp(
    stepIndex: Int,
    isHintActive: Boolean,
    onPerformAction: (ActionType, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2563EB), RoundedCornerShape(12.dp))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) { Text("📩 簡訊 Inbox", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) }

        when (stepIndex) {
            0 -> {
                Text("步驟 1/4：請點擊開啟這封可疑的中獎簡訊", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .clickable { onPerformAction(ActionType.GENERAL_CLICK, "open_sms") }
                        .padding(12.dp)
                ) {
                    Column {
                        Text("【國泰銀行通知】(未知號碼)", color = Color(0xFFEF4444), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text("您的帳戶遭異常登入，請立即點擊 http://scam-bank.top 重新驗證。", color = Color(0xFFCBD5E1), fontSize = 13.sp)
                    }
                }
            }
            1 -> {
                Text("步驟 2/4：請點擊簡訊內的標記按鈕，將其判定為詐騙訊息", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.IDENTIFY_SCAM_SMS, "SCAM") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) { Text("⚠️ 標記為可疑詐騙簡訊", color = Color.White) }
            }
            2 -> {
                Text("步驟 3/4：請點擊「封鎖號碼並回報詐騙」", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.CLICK_CONFIRM_BTN, "block_scam") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C))
                ) { Text("🚫 封鎖號碼並回報 165", color = Color.White) }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("🛡️ 防詐安全解析驗證完成！", color = Color(0xFF4ADE80), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("提醒：銀行或政府單位絕不會發送短網址要求填寫個人密碼或信用卡資料。", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 6. 虛擬相機 QR Code 掃描 App (Course 8)
// -------------------------------------------------------------------------
@Composable
fun VirtualCameraApp(
    stepIndex: Int,
    isHintActive: Boolean,
    onPerformAction: (ActionType, String) -> Unit
) {
    var qrOffsetX by remember { mutableFloatStateOf(0f) }
    var qrOffsetY by remember { mutableFloatStateOf(0f) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF020617))
            .padding(14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("📷 相機與 QR 條碼掃描器", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

        when (stepIndex) {
            0 -> {
                Text("步驟 1/4：請點擊按鈕開啟相機對焦鏡頭", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.SCAN_QR, "scan") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED))
                ) { Text("📷 開啟相機鏡頭", color = Color.White) }
            }
            1 -> {
                Text("步驟 2/4：拖曳或對準條碼至鏡頭綠色對焦框內", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Box(
                    modifier = Modifier
                        .size(160.dp)
                        .border(3.dp, Color(0xFF22C55E), RoundedCornerShape(16.dp))
                        .background(Color(0xFF0F172A)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(qrOffsetX.roundToInt(), qrOffsetY.roundToInt()) }
                            .size(70.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.White)
                            .pointerInput(Unit) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    qrOffsetX += dragAmount.x
                                    qrOffsetY += dragAmount.y
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) { Text("🔳 QR", color = Color.Black, fontWeight = FontWeight.Bold) }
                }
                Button(
                    onClick = { onPerformAction(ActionType.CLICK_SCAN_BTN, "scan_action") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) { Text("⚡ 完成條碼對焦與掃描", color = Color.White) }
            }
            2 -> {
                Text("步驟 3/4：彈出網址通知，請點擊「開啟模擬網頁」", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.CLICK_CONFIRM_BTN, "open_browser") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
                ) { Text("🌐 開啟網頁：https://gov.tw/real-name", color = Color.White) }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("🔒 模擬瀏覽器安全防護檢查", color = Color(0xFF4ADE80), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("網址經標章比對：這是政府官方實名認證網站，完全安全可信任。", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 7. 虛擬手機設定 App (Course 9)
// -------------------------------------------------------------------------
@Composable
fun VirtualSettingsApp(
    stepIndex: Int,
    isHintActive: Boolean,
    onPerformAction: (ActionType, String) -> Unit
) {
    var isContactsPermissionAllowed by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF475569), RoundedCornerShape(12.dp))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) { Text("⚙️ 手機設定 ｜ 權限管理", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) }

        when (stepIndex) {
            0 -> {
                Text("步驟 1/4：請點擊進入「應用程式與權限」", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.GENERAL_CLICK, "open_settings") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E293B))
                ) { Text("📱 應用程式與權限 (點擊進入)", color = Color.White) }
            }
            1 -> {
                Text("步驟 2/4：請選擇「大字手電筒 App」進行權限檢查", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.GENERAL_CLICK, "select_flashlight") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                ) { Text("🔦 大字手電筒 App", color = Color.White) }
            }
            2 -> {
                Text("步驟 3/4：觀察不合理的「讀取聯絡人」權限，點擊開關關閉", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF1E293B))
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("讀取聯絡人與通訊錄", color = Color.White, fontSize = 15.sp)
                        Switch(
                            checked = isContactsPermissionAllowed,
                            onCheckedChange = { checked ->
                                isContactsPermissionAllowed = checked
                                if (!checked) {
                                    onPerformAction(ActionType.JUDGE_PERMISSION, "DENY")
                                }
                            },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.Red, uncheckedThumbColor = Color.Green)
                        )
                    }
                }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("💡 隱私安全性設定已成功防護！", color = Color(0xFF4ADE80), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("分析：手電筒工具無須讀取個資通訊錄，成功關閉權限避免資料外泄。", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 8. 虛擬通訊錄 App (Course 10)
// -------------------------------------------------------------------------
@Composable
fun VirtualContactsApp(
    stepIndex: Int,
    isHintActive: Boolean,
    onPerformAction: (ActionType, String) -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var contactsList by remember { mutableStateOf(listOf("兒子 (0911-111-222)", "女兒 (0922-333-444)")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF059669), RoundedCornerShape(12.dp))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) { Text("📇 通訊錄 App", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) }

        when (stepIndex) {
            0 -> {
                Text("步驟 1/4：請點擊右下角「＋」新增聯絡人按鈕", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.GENERAL_CLICK, "add_contact") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White)
                    Text(" 點擊新增聯絡人 (＋)", color = Color.White)
                }
            }
            1 -> {
                Text("步驟 2/4：請輸入姓名「王大明」與電話「0912345678」", color = Color(0xFF94A3B8), fontSize = 13.sp)
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("聯絡人姓名") },
                    placeholder = { Text("例：王大明") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White)
                )
                Button(
                    onClick = {
                        nameInput = "王大明"
                        phoneInput = "0912-345-678"
                        onPerformAction(ActionType.TYPE_MESSAGE, "王大明")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) { Text("⌨️ 代入範例聯絡人「王大明」", color = Color.White) }
            }
            2 -> {
                Text("步驟 3/4：請點擊「儲存聯絡人」按鈕", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = {
                        contactsList = contactsList + "王大明 (0912-345-678)"
                        onPerformAction(ActionType.CLICK_CONFIRM_BTN, "save_contact")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) { Text("💾 儲存聯絡人", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("✅ 聯絡人「王大明」已成功儲存至通訊錄！", color = Color(0xFF4ADE80), fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        contactsList.forEach { c -> Text("👤 $c", color = Color.White, fontSize = 14.sp) }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------------------
// 9. 虛擬地圖導航 App (Course 11)
// -------------------------------------------------------------------------
@Composable
fun VirtualMapApp(
    stepIndex: Int,
    isHintActive: Boolean,
    onPerformAction: (ActionType, String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F172A))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFDB2777), RoundedCornerShape(12.dp))
                .padding(12.dp),
            contentAlignment = Alignment.Center
        ) { Text("🗺️ 地圖導航 App", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) }

        // Map Canvas
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF1E293B)),
            contentAlignment = Alignment.Center
        ) { Text("🗺️ 模擬衛星地圖畫面", color = Color(0xFFF472B6), fontSize = 14.sp, fontWeight = FontWeight.Bold) }

        when (stepIndex) {
            0 -> {
                Text("步驟 1/4：請點擊搜尋列輸入目的地「台大醫院」", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.GENERAL_CLICK, "search_dest") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155))
                ) { Text("🔍 搜尋目的地：台大醫院", color = Color.White) }
            }
            1 -> {
                Text("步驟 2/4：請選擇「步行 15 分鐘」導航模式", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.GENERAL_CLICK, "transport") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                ) { Text("🚶 步行模式 (約 15 分鐘 / 1.2 公里)", color = Color.White) }
            }
            2 -> {
                Text("步驟 3/4：請點擊「開始導航」按鈕啟動指引", color = Color(0xFF94A3B8), fontSize = 13.sp)
                Button(
                    onClick = { onPerformAction(ActionType.CLICK_CONFIRM_BTN, "start_nav") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .pulseHintHighlight(isHintActive),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
                ) { Text("🧭 開始導航 (啟動語音播報)", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold) }
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E293B), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("⬆️ 導航中：前方 100 公尺右轉中山路", color = Color(0xFF4ADE80), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Text("離目的地「台大醫院」尚有 400 公尺，預計 5 分鐘抵達。", color = Color.White, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}
