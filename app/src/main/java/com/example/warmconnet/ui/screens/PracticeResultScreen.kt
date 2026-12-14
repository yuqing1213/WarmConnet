package com.example.warmconnet.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
fun PracticeResultScreen(
    userProfile: UserProfile,
    course: CourseModel,
    onRePractice: () -> Unit,
    onLearnOther: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current
    val dateFormat = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.getDefault())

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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "🎉 您做到了！",
                color = customColors.highlightText,
                fontSize = (32 * scale).sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )

            SeniorCard(borderColor = customColors.highlightText, contentPadding = 24.dp) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "您已成功完成本次練習！",
                        color = customColors.textPrimary,
                        fontSize = (24 * scale).sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "【課程名稱】${course.title}",
                        color = customColors.highlightText,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "【練習步驟】完成共 ${course.steps.size} 步",
                        color = customColors.textPrimary,
                        fontSize = (18 * scale).sp
                    )

                    Text(
                        text = "【完成時間】${dateFormat.format(Date())}",
                        color = customColors.textSecondary,
                        fontSize = (16 * scale).sp
                    )

                    Text(
                        text = "【學習狀態】良好完成 ✅",
                        color = Color(0xFF81C784),
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            SeniorButton(
                text = "再練習一次",
                icon = Icons.Default.Refresh,
                onClick = onRePractice,
                backgroundColor = customColors.primaryButton,
                minHeight = 74.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )

            SeniorButton(
                text = "學習其他功能",
                icon = Icons.Default.List,
                onClick = onLearnOther,
                backgroundColor = customColors.cardBackground,
                contentColor = customColors.highlightText,
                minHeight = 74.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )

            SeniorButton(
                text = "回客廳",
                icon = Icons.Default.Home,
                onClick = onReturnHome,
                backgroundColor = customColors.highlightText,
                contentColor = customColors.appBackground,
                minHeight = 74.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )
        }
    }
}