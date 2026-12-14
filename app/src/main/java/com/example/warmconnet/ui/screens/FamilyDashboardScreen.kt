package com.example.warmconnet.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
fun FamilyDashboardScreen(
    userProfile: UserProfile,
    helpRequests: List<HelpRequestEntity>,
    familyMembers: List<FamilyMemberEntity>,
    onRequestClick: (Long) -> Unit,
    onManageMembersClick: () -> Unit,
    onManageVoiceClick: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current
    val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

    val pendingCount = helpRequests.count { it.status == "待處理" }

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
            Text(
                text = "家人端管理與回覆",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SeniorButton(
                    text = "管理成員",
                    icon = Icons.Default.Group,
                    onClick = onManageMembersClick,
                    backgroundColor = customColors.cardBackground,
                    contentColor = customColors.highlightText,
                    minHeight = 52.dp,
                    baseFontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )

                SeniorButton(
                    text = "語音管理",
                    icon = Icons.Default.Mic,
                    onClick = onManageVoiceClick,
                    backgroundColor = customColors.cardBackground,
                    contentColor = customColors.highlightText,
                    minHeight = 52.dp,
                    baseFontSize = 16.sp,
                    modifier = Modifier.weight(1f)
                )
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "👨‍👩‍👧 長輩求助訊息中心",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "目前尚有 $pendingCount 筆待處理的長輩求助請求",
                        color = customColors.textPrimary,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "所有求助紀錄列表",
                color = customColors.highlightText,
                fontSize = (22 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            if (helpRequests.isEmpty()) {
                SeniorCard {
                    Text(
                        text = "目前無長輩發起的求助紀錄。",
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
                        val (statusBg, statusText) = when (req.status) {
                            "待處理" -> Color(0xFFB76E00) to "待處理"
                            "已查看" -> Color(0xFF1976D2) to "已查看"
                            "已回覆" -> Color(0xFF388E3C) to "已回覆"
                            else -> Color(0xFF5C6B67) to "已過期"
                        }

                        SeniorCard(
                            contentPadding = 16.dp,
                            backgroundColor = if (req.status == "待處理") customColors.cardBackground else Color(0xFF1E3833)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(4.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = statusText,
                                            color = Color.White,
                                            fontSize = (16 * scale).sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier
                                                .background(statusBg, RoundedCornerShape(6.dp))
                                                .padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = "求助長輩：${userProfile.userName}",
                                            color = customColors.highlightText,
                                            fontSize = (18 * scale).sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Text(
                                    text = "求助內容：${req.description}",
                                    color = customColors.textPrimary,
                                    fontSize = (18 * scale).sp
                                )

                                Text(
                                    text = "發起時間：${dateFormat.format(Date(req.createdAt))}",
                                    color = customColors.textSecondary,
                                    fontSize = (14 * scale).sp
                                )

                                SeniorButton(
                                    text = "查看並回覆求助",
                                    icon = Icons.Default.SupportAgent,
                                    onClick = { onRequestClick(req.id) },
                                    backgroundColor = customColors.primaryButton,
                                    minHeight = 56.dp,
                                    baseFontSize = 18.sp,
                                    antiDebounceMs = userProfile.antiDebounceMs,
                                    vibrationEnabled = userProfile.vibrationEnabled
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}