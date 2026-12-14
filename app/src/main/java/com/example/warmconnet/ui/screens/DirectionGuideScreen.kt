package com.example.warmconnet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.data.repository.DirectionType
import com.example.warmconnet.data.repository.RouteRepository
import com.example.warmconnet.data.repository.RouteStep
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.IndoorMapCanvas
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun DirectionGuideScreen(
    userProfile: UserProfile,
    isSelectingLocations: Boolean,
    startLocation: String,
    destination: String,
    steps: List<RouteStep>,
    currentStepIndex: Int,
    showLostDialog: Boolean,
    isVoicePaused: Boolean,
    onSelectStartLocation: (String) -> Unit,
    onSelectDestination: (String) -> Unit,
    onStartNavigation: () -> Unit,
    onNextStep: () -> Unit,
    onPreviousStep: () -> Unit,
    onResetGuide: () -> Unit,
    onOpenLostDialog: () -> Unit,
    onCloseLostDialog: () -> Unit,
    onRecalculateFromLostLocation: (String) -> Unit,
    onToggleVoicePause: () -> Unit,
    onSpeak: (String) -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    var showFullScreenMap by remember { mutableStateOf(false) }
    var showStaffHelpAlert by remember { mutableStateOf(false) }

    val currentStep = steps.getOrNull(currentStepIndex)

    LaunchedEffect(currentStepIndex, isSelectingLocations) {
        if (!isSelectingLocations && currentStep != null && !isVoicePaused) {
            onSpeak(currentStep.instruction)
        } else if (isSelectingLocations) {
            onSpeak("請選擇您的出發地與想前往的目的地。")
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
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFB76E00), RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = "🧭 模擬導航模式 (非真實室內定位，手動更新步驟)",
                    color = Color.White,
                    fontSize = (16 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "醫院方向引導",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            if (isSelectingLocations) {
                SeniorCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "1. 請選擇您的出發地 (目前位置)：",
                            color = customColors.highlightText,
                            fontSize = (20 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (startLocation.isNotBlank()) "已選擇起點：$startLocation" else "點擊下方按鈕選擇起點",
                            color = if (startLocation.isNotBlank()) Color(0xFF81C784) else customColors.textSecondary,
                            fontSize = (18 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RouteRepository.availableLocations.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { loc ->
                                val isSelected = startLocation == loc
                                SeniorButton(
                                    text = if (isSelected) "🚩 $loc" else loc,
                                    onClick = { onSelectStartLocation(loc) },
                                    backgroundColor = if (isSelected) Color(0xFF2E5A4C) else customColors.primaryButton,
                                    contentColor = if (isSelected) customColors.highlightText else customColors.textPrimary,
                                    minHeight = 54.dp,
                                    baseFontSize = 16.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                SeniorCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "2. 請選擇您的目的地：",
                            color = customColors.highlightText,
                            fontSize = (20 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (destination.isNotBlank()) "已選擇目的地：$destination" else "點擊下方按鈕選擇目的地",
                            color = if (destination.isNotBlank()) Color(0xFFFFD180) else customColors.textSecondary,
                            fontSize = (18 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    RouteRepository.availableDestinations.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { dest ->
                                val isSelected = destination == dest
                                SeniorButton(
                                    text = if (isSelected) "🎯 $dest" else dest,
                                    onClick = { onSelectDestination(dest) },
                                    backgroundColor = if (isSelected) customColors.highlightText else customColors.primaryButton,
                                    contentColor = if (isSelected) customColors.appBackground else customColors.textPrimary,
                                    minHeight = 54.dp,
                                    baseFontSize = 16.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                val canStart = startLocation.isNotBlank() && destination.isNotBlank() && startLocation != destination

                SeniorButton(
                    text = if (startLocation == destination && startLocation.isNotBlank()) "出發地與目的地不能相同" else "開始導航",
                    icon = Icons.Default.Navigation,
                    onClick = onStartNavigation,
                    backgroundColor = if (canStart) customColors.highlightText else Color.Gray,
                    contentColor = if (canStart) customColors.appBackground else Color.White,
                    minHeight = 76.dp,
                    baseFontSize = 24.sp
                )
            } else if (currentStep != null) {
                SeniorCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "起點：$startLocation",
                                color = customColors.textSecondary,
                                fontSize = (18 * scale).sp
                            )
                            Text(
                                text = "目的地：$destination",
                                color = customColors.highlightText,
                                fontSize = (18 * scale).sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = if (currentStep.directionType == DirectionType.ARRIVED) "✅ 已完成模擬導航" else "目前進度：第 ${currentStep.stepNumber} 步，共 ${currentStep.totalSteps} 步",
                            color = if (currentStep.directionType == DirectionType.ARRIVED) Color(0xFF81C784) else customColors.textPrimary,
                            fontSize = (18 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                SeniorCard(borderColor = customColors.highlightText, contentPadding = 24.dp) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val arrowIcon = when (currentStep.directionType) {
                            DirectionType.LEFT -> Icons.AutoMirrored.Filled.ArrowBack
                            DirectionType.RIGHT -> Icons.AutoMirrored.Filled.ArrowForward
                            DirectionType.ARRIVED -> Icons.Default.CheckCircle
                            else -> Icons.Default.ArrowUpward
                        }

                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .background(customColors.highlightText, RoundedCornerShape(42.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = arrowIcon,
                                contentDescription = "方向箭頭",
                                tint = customColors.appBackground,
                                modifier = Modifier.size(54.dp)
                            )
                        }

                        Text(
                            text = currentStep.instruction,
                            color = customColors.textPrimary,
                            fontSize = (24 * scale).sp,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            lineHeight = (32 * scale).sp
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "藍點為「您在這裡」，黃框為目的地",
                            color = customColors.textSecondary,
                            fontSize = (16 * scale).sp
                        )
                        SeniorButton(
                            text = "全螢幕地圖",
                            icon = Icons.Default.Fullscreen,
                            onClick = { showFullScreenMap = true },
                            backgroundColor = customColors.primaryButton,
                            minHeight = 44.dp,
                            baseFontSize = 14.sp
                        )
                    }
                    IndoorMapCanvas(
                        currentStep = currentStep,
                        destination = destination,
                        onMapClick = { showFullScreenMap = true }
                    )
                }

                if (currentStep.directionType != DirectionType.ARRIVED) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        SeniorButton(
                            text = "上一步",
                            icon = Icons.AutoMirrored.Filled.ArrowBack,
                            onClick = onPreviousStep,
                            backgroundColor = if (currentStepIndex > 0) customColors.cardBackground else Color.Gray,
                            contentColor = customColors.textPrimary,
                            minHeight = 72.dp,
                            baseFontSize = 20.sp,
                            modifier = Modifier.weight(1f)
                        )

                        SeniorButton(
                            text = "下一步",
                            icon = Icons.AutoMirrored.Filled.ArrowForward,
                            onClick = onNextStep,
                            backgroundColor = customColors.primaryButton,
                            contentColor = customColors.textPrimary,
                            minHeight = 72.dp,
                            baseFontSize = 20.sp,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    SeniorButton(
                        text = "再聽一次",
                        icon = Icons.AutoMirrored.Filled.VolumeUp,
                        onClick = { onSpeak(currentStep.instruction) },
                        backgroundColor = customColors.cardBackground,
                        contentColor = customColors.highlightText,
                        minHeight = 72.dp,
                        baseFontSize = 20.sp
                    )

                    SeniorButton(
                        text = if (isVoicePaused) "繼續語音" else "暫停語音",
                        icon = if (isVoicePaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                        onClick = onToggleVoicePause,
                        backgroundColor = customColors.cardBackground,
                        contentColor = customColors.textPrimary,
                        minHeight = 72.dp,
                        baseFontSize = 20.sp
                    )

                    SeniorButton(
                        text = "我迷路了 (重新選擇位置)",
                        icon = Icons.AutoMirrored.Filled.Help,
                        onClick = onOpenLostDialog,
                        backgroundColor = Color(0xFF9E2A2B),
                        contentColor = Color.White,
                        minHeight = 72.dp,
                        baseFontSize = 20.sp
                    )

                    SeniorButton(
                        text = "重新選擇出發地與目的地",
                        icon = Icons.Default.Refresh,
                        onClick = onResetGuide,
                        backgroundColor = customColors.cardBackground,
                        contentColor = customColors.textSecondary,
                        minHeight = 72.dp,
                        baseFontSize = 20.sp
                    )
                } else {
                    SeniorButton(
                        text = "已完成模擬導航 - 重新選擇目的地",
                        icon = Icons.Default.Explore,
                        onClick = onResetGuide,
                        backgroundColor = customColors.highlightText,
                        contentColor = customColors.appBackground,
                        minHeight = 78.dp,
                        baseFontSize = 22.sp
                    )
                }
            }
        }
    }

    if (showLostDialog) {
        AlertDialog(
            onDismissRequest = onCloseLostDialog,
            containerColor = customColors.cardBackground,
            title = {
                Text(
                    text = "重新設定目前位置 (迷路協助)",
                    color = customColors.highlightText,
                    fontSize = (22 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "請選擇您目前所在的區域設施：",
                        color = customColors.textPrimary,
                        fontSize = (18 * scale).sp
                    )
                    RouteRepository.commonStartLocations.chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { loc ->
                                SeniorButton(
                                    text = loc,
                                    onClick = {
                                        onRecalculateFromLostLocation(loc)
                                        onCloseLostDialog()
                                    },
                                    backgroundColor = customColors.primaryButton,
                                    minHeight = 52.dp,
                                    baseFontSize = 14.sp,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    SeniorButton(
                        text = "❓ 我不知道自己在哪裡",
                        onClick = { showStaffHelpAlert = true },
                        backgroundColor = Color(0xFF8B0000),
                        contentColor = Color.White,
                        minHeight = 54.dp,
                        baseFontSize = 16.sp
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                SeniorButton(
                    text = "返回導航",
                    onClick = onCloseLostDialog,
                    backgroundColor = customColors.cardBackground,
                    contentColor = customColors.textSecondary,
                    minHeight = 48.dp,
                    baseFontSize = 16.sp
                )
            }
        )
    }

    if (showStaffHelpAlert) {
        AlertDialog(
            onDismissRequest = { showStaffHelpAlert = false },
            containerColor = customColors.cardBackground,
            title = {
                Text(
                    text = "現場協助提示",
                    color = customColors.highlightText,
                    fontSize = (22 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "請尋問現場醫院志工或醫護人員協助！您可以直接向服務台或路過的醫護人員詢問：「請問『$destination』怎麼走？」",
                    color = customColors.textPrimary,
                    fontSize = (18 * scale).sp,
                    lineHeight = (26 * scale).sp
                )
            },
            confirmButton = {
                SeniorButton(
                    text = "我知道了",
                    onClick = { showStaffHelpAlert = false },
                    backgroundColor = customColors.highlightText,
                    contentColor = customColors.appBackground,
                    minHeight = 52.dp,
                    baseFontSize = 16.sp
                )
            },
            dismissButton = {}
        )
    }

    if (showFullScreenMap) {
        AlertDialog(
            onDismissRequest = { showFullScreenMap = false },
            containerColor = customColors.cardBackground,
            title = {
                Text(
                    text = "醫院室內平面圖 (全螢幕放大)",
                    color = customColors.highlightText,
                    fontSize = (22 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    IndoorMapCanvas(
                        currentStep = currentStep ?: RouteStep(1, 1, "", DirectionType.STRAIGHT, ""),
                        destination = destination,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp)
                    )
                    Text(
                        text = "藍點為目前所在位置，黃框為目的地設施。",
                        color = customColors.textPrimary,
                        fontSize = (18 * scale).sp
                    )
                }
            },
            confirmButton = {
                SeniorButton(
                    text = "關閉全螢幕地圖",
                    onClick = { showFullScreenMap = false },
                    backgroundColor = customColors.primaryButton,
                    minHeight = 56.dp,
                    baseFontSize = 18.sp
                )
            },
            dismissButton = {}
        )
    }
}
