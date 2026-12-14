package com.example.warmconnet.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
import com.example.warmconnet.data.db.PracticeSessionEntity
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.data.repository.CourseModel
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PracticeHistoryScreen(
    userProfile: UserProfile,
    sessions: List<PracticeSessionEntity>,
    courses: List<CourseModel>,
    onDeleteSession: (Long) -> Unit,
    onClearAllSessions: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current
    val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

    var showClearAllConfirmDialog by remember { mutableStateOf(false) }

    val completedCount = sessions.filter { it.completed }.size
    val completedCourseIds = sessions.filter { it.completed }.map { it.flowId }.toSet()
    val uncompletedCourses = courses.filter { !completedCourseIds.contains(it.id) }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "學習與練習紀錄",
                    color = customColors.highlightText,
                    fontSize = (28 * scale).sp,
                    fontWeight = FontWeight.Bold
                )

                if (sessions.isNotEmpty()) {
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

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "📊 學習統計概況",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• 已完成課程數量：$completedCount / ${courses.size} 門",
                        color = customColors.textPrimary,
                        fontSize = (20 * scale).sp
                    )
                    Text(
                        text = "• 尚未完成的課程：${uncompletedCourses.size} 門",
                        color = customColors.textSecondary,
                        fontSize = (18 * scale).sp
                    )
                }
            }

            Text(
                text = "最近練習紀錄明細",
                color = customColors.highlightText,
                fontSize = (22 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            if (sessions.isEmpty()) {
                SeniorCard {
                    Text(
                        text = "目前尚無學習紀錄，快去自主學習中心或生活小幫手練習吧！",
                        color = customColors.textSecondary,
                        fontSize = (20 * scale).sp
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    sessions.forEach { session ->
                        val course = courses.find { it.id == session.flowId }
                        val courseTitle = course?.title ?: "自主練習項目 #${session.flowId}"

                        SeniorCard(contentPadding = 16.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = courseTitle,
                                        color = customColors.highlightText,
                                        fontSize = (20 * scale).sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "完成時間：${dateFormat.format(Date(session.completedAt))}",
                                        color = customColors.textPrimary,
                                        fontSize = (18 * scale).sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "操作步驟：共 ${course?.steps?.size ?: 3} 步",
                                        color = customColors.textSecondary,
                                        fontSize = (16 * scale).sp
                                    )
                                }

                                IconButton(
                                    onClick = { onDeleteSession(session.id) },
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
                    text = "確定要清除全部練習紀錄嗎？",
                    color = customColors.highlightText,
                    fontSize = (22 * scale).sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "清除後記錄將無法恢復，請確認是否清除所有學習紀錄。",
                    color = customColors.textPrimary,
                    fontSize = (18 * scale).sp
                )
            },
            confirmButton = {
                SeniorButton(
                    text = "確定清除",
                    onClick = {
                        showClearAllConfirmDialog = false
                        onClearAllSessions()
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