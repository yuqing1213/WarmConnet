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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.db.ScamCheckLogEntity
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ScamHistoryScreen(
    userProfile: UserProfile,
    scamLogs: List<ScamCheckLogEntity>,
    onDeleteLog: (Long) -> Unit,
    onClearAllLogs: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current
    val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

    var showClearAllConfirmDialog by remember { mutableStateOf(false) }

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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "歷史檢查紀錄",
                    color = customColors.highlightText,
                    fontSize = (28 * scale).sp,
                    fontWeight = FontWeight.Bold
                )

                if (scamLogs.isNotEmpty()) {
                    SeniorButton(
                        text = "清除全部",
                        icon = Icons.Default.DeleteSweep,
                        onClick = { showClearAllConfirmDialog = true },
                        backgroundColor = Color(0xFF8B0000),
                        contentColor = Color.White,
                        minHeight = 48.dp,
                        baseFontSize = 16.sp,
                        antiDebounceMs = userProfile.antiDebounceMs,
                        vibrationEnabled = userProfile.vibrationEnabled,
                        modifier = Modifier.width(140.dp)
                    )
                }
            }

            if (scamLogs.isEmpty()) {
                SeniorCard {
                    Text(
                        text = "目前無歷史防詐檢查紀錄。",
                        color = customColors.textSecondary,
                        fontSize = (20 * scale).sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(scamLogs, key = { it.id }) { log ->
                        val (riskBadgeColor, riskTitleText) = when (log.riskLevel) {
                            "HIGH_RISK" -> Color(0xFF9E2A2B) to "高風險"
                            "SUSPICIOUS" -> Color(0xFFB76E00) to "有疑慮"
                            else -> Color(0xFF5C6B67) to "無法判斷"
                        }

                        SeniorCard(contentPadding = 16.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = riskTitleText,
                                            color = Color.White,
                                            fontSize = (16 * scale).sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .background(
                                                    riskBadgeColor,
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "來源: ${log.source}",
                                            color = customColors.highlightText,
                                            fontSize = (18 * scale).sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = "網域: ${log.domain}",
                                        color = customColors.textPrimary,
                                        fontSize = (18 * scale).sp
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "檢查時間: ${dateFormat.format(Date(log.createdAt))}",
                                        color = customColors.textSecondary,
                                        fontSize = (14 * scale).sp
                                    )
                                }

                                IconButton(
                                    onClick = { onDeleteLog(log.id) },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "刪除此紀錄",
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

    if (showClearAllConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showClearAllConfirmDialog = false },
            containerColor = customColors.cardBackground,
            title = {
                Text(
                    text = "確定要清除全部紀錄嗎？",
                    color = customColors.highlightText,
                    fontSize = (22 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "清除後紀錄將無法恢復，請確認是否清除所有紀錄。",
                    color = customColors.textPrimary,
                    fontSize = (18 * scale).sp
                )
            },
            confirmButton = {
                SeniorButton(
                    text = "確定清除",
                    onClick = {
                        showClearAllConfirmDialog = false
                        onClearAllLogs()
                    },
                    backgroundColor = Color(0xFF8B0000),
                    contentColor = Color.White,
                    minHeight = 56.dp,
                    baseFontSize = 18.sp
                )
            },
            dismissButton = {
                SeniorButton(
                    text = "取消",
                    onClick = { showClearAllConfirmDialog = false },
                    backgroundColor = customColors.cardBackground,
                    contentColor = customColors.textPrimary,
                    minHeight = 56.dp,
                    baseFontSize = 18.sp
                )
            }
        )
    }
}