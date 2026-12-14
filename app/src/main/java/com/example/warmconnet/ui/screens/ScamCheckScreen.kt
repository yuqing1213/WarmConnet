package com.example.warmconnet.ui.screens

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
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.ChineseQuickInputBar
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun ScamCheckScreen(
    userProfile: UserProfile,
    inputText: String,
    onInputChanged: (String) -> Unit,
    onPasteClick: () -> Unit,
    onStartCheck: () -> Unit,
    onPracticeClick: () -> Unit,
    onHistoryClick: () -> Unit,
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
                text = "防詐安心查",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "這個訊息安全嗎？",
                        color = customColors.textPrimary,
                        fontSize = (24 * scale).sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "請在下方貼上或輸入您收到的簡訊、LINE 訊息或網址：",
                        color = customColors.textSecondary,
                        fontSize = (18 * scale).sp
                    )
                }
            }

            OutlinedTextField(
                value = inputText,
                onValueChange = onInputChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                placeholder = {
                    Text(
                        text = "請在此處輸入或貼上可疑簡訊/網址...",
                        color = customColors.textSecondary.copy(alpha = 0.6f),
                        fontSize = (20 * scale).sp
                    )
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = customColors.textPrimary,
                    unfocusedTextColor = customColors.textPrimary,
                    focusedBorderColor = customColors.highlightText,
                    unfocusedBorderColor = customColors.textSecondary
                ),
                textStyle = TextStyle(fontSize = (20 * scale).sp)
            )

            Text(
                text = "常用中文範本快速填入：",
                color = customColors.textSecondary,
                fontSize = (16 * scale).sp
            )
            ChineseQuickInputBar(
                phrases = listOf(
                    "水費未繳通知",
                    "包裹派送中請點擊",
                    "帳戶異常凍結",
                    "健保退費通知",
                    "中獎領取獎金",
                    "http://water-pay.example.com"
                ),
                onPhraseClick = { phrase ->
                    onInputChanged(inputText + phrase)
                }
            )

            SeniorButton(
                text = "一鍵貼上剪貼簿內容",
                icon = Icons.Default.ContentPaste,
                onClick = onPasteClick,
                backgroundColor = customColors.cardBackground,
                contentColor = customColors.highlightText,
                minHeight = 64.dp,
                baseFontSize = 20.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )

            SeniorButton(
                text = "開始檢查",
                icon = Icons.Default.Search,
                onClick = onStartCheck,
                backgroundColor = customColors.highlightText,
                contentColor = customColors.appBackground,
                minHeight = 78.dp,
                baseFontSize = 26.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )

            Spacer(modifier = Modifier.height(4.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SeniorButton(
                    text = "詐騙案例練習",
                    icon = Icons.Default.School,
                    onClick = onPracticeClick,
                    backgroundColor = customColors.primaryButton,
                    contentColor = customColors.textPrimary,
                    minHeight = 72.dp,
                    baseFontSize = 20.sp,
                    antiDebounceMs = userProfile.antiDebounceMs,
                    vibrationEnabled = userProfile.vibrationEnabled,
                    modifier = Modifier.weight(1f)
                )

                SeniorButton(
                    text = "歷史檢查紀錄",
                    icon = Icons.Default.History,
                    onClick = onHistoryClick,
                    backgroundColor = customColors.primaryButton,
                    contentColor = customColors.textPrimary,
                    minHeight = 72.dp,
                    baseFontSize = 20.sp,
                    antiDebounceMs = userProfile.antiDebounceMs,
                    vibrationEnabled = userProfile.vibrationEnabled,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}