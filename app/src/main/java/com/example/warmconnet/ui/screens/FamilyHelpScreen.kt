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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.SupervisorAccount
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
import com.example.warmconnet.data.db.FamilyMemberEntity
import com.example.warmconnet.data.db.HelpRequestEntity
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
fun FamilyHelpScreen(
    userProfile: UserProfile,
    helpRequests: List<HelpRequestEntity>,
    familyMembers: List<FamilyMemberEntity>,
    onNavigateToCreate: () -> Unit,
    onNavigateToManageMembers: () -> Unit,
    onDeleteRequest: (Long) -> Unit,
    onClearAllRequests: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current
    val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

    var showClearAllConfirmDialog by remember { mutableStateOf(false) }
    var deleteTargetId by remember { mutableStateOf<Long?>(null) }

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
                    text = "家人幫幫我 (本機模擬)",
                    color = customColors.highlightText,
                    fontSize = (28 * scale).sp,
                    fontWeight = FontWeight.Bold
                )

                if (helpRequests.isNotEmpty()) {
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
                        modifier = Modifier.width(130.dp)
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                SeniorButton(
                    text = "發起新求助",
                    icon = Icons.Default.Add,
                    onClick = onNavigateToCreate,
                    backgroundColor = customColors.highlightText,
                    contentColor = customColors.appBackground,
                    minHeight = 72.dp,
                    baseFontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )

                SeniorButton(
                    text = "管理家人",
                    icon = Icons.Default.SupervisorAccount,
                    onClick = onNavigateToManageMembers,
                    backgroundColor = customColors.primaryButton,
                    contentColor = customColors.textPrimary,
                    minHeight = 72.dp,
                    baseFontSize = 20.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            Text(
                text = "求助紀錄與狀態",
                color = customColors.highlightText,
                fontSize = (22 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            if (helpRequests.isEmpty()) {
                SeniorCard {
                    Text(
                        text = "目前尚無發起求助紀錄。若手機操作遇到困難，請點擊上方「發起新求助」向家人求助。",
                        color = customColors.textSecondary,
                        fontSize = (20 * scale).sp
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(helpRequests, key = { it.id }) { req ->
                        val member = familyMembers.find { it.id == req.memberId }
                        val memberName = member?.name ?: "未指定"
                        val relationship = member?.relationship ?: "親屬"

                        val (statusBg, statusText) = when (req.status) {
                            "待處理" -> Color(0xFFB76E00) to "待處理"
                            "已查看" -> Color(0xFF1976D2) to "已查看"
                            "已回覆" -> Color(0xFF388E3C) to "已回覆"
                            else -> Color(0xFF5C6B67) to "已過期"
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
                                            text = statusText,
                                            color = Color.White,
                                            fontSize = (16 * scale).sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .background(
                                                    statusBg,
                                                    RoundedCornerShape(6.dp)
                                                )
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "對象：$relationship ($memberName)",
                                            color = customColors.highlightText,
                                            fontSize = (18 * scale).sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = req.description,
                                        color = customColors.textPrimary,
                                        fontSize = (18 * scale).sp
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "發起時間：${dateFormat.format(Date(req.createdAt))}",
                                        color = customColors.textSecondary,
                                        fontSize = (14 * scale).sp
                                    )
                                }

                                IconButton(
                                    onClick = { deleteTargetId = req.id },
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "刪除求助紀錄",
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
                    text = "確定要清除全部求助紀錄嗎？",
                    color = customColors.highlightText,
                    fontSize = (22 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "清除後紀錄將無法恢復，請確認是否清除。",
                    color = customColors.textPrimary,
                    fontSize = (18 * scale).sp
                )
            },
            confirmButton = {
                SeniorButton(
                    text = "確定清除",
                    onClick = {
                        showClearAllConfirmDialog = false
                        onClearAllRequests()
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

    deleteTargetId?.let { targetId ->
        AlertDialog(
            onDismissRequest = { deleteTargetId = null },
            containerColor = customColors.cardBackground,
            title = {
                Text(
                    text = "確定要刪除這筆求助紀錄嗎？",
                    color = customColors.highlightText,
                    fontSize = (22 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "刪除後將無法恢復。",
                    color = customColors.textPrimary,
                    fontSize = (18 * scale).sp
                )
            },
            confirmButton = {
                SeniorButton(
                    text = "確定刪除",
                    onClick = {
                        onDeleteRequest(targetId)
                        deleteTargetId = null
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
                    onClick = { deleteTargetId = null },
                    backgroundColor = customColors.cardBackground,
                    contentColor = customColors.textPrimary,
                    minHeight = 56.dp,
                    baseFontSize = 18.sp
                )
            }
        )
    }
}