package com.example.warmconnet.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.data.repository.InteractiveCourse
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun LearningScreen(
    userProfile: UserProfile,
    courses: List<InteractiveCourse>,
    onSelectCourse: (Long) -> Unit,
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
                text = "手機自主學習中心",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "📖 11大長者必學手機互動課程",
                        color = customColors.textPrimary,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "請選擇課程，直接開始互動練習：",
                        color = customColors.textSecondary,
                        fontSize = (18 * scale).sp
                    )
                }
            }

            courses.forEach { course ->
                val icon = when (course.id) {
                    1L -> Icons.Default.Chat
                    2L -> Icons.Default.Image
                    3L -> Icons.Default.Mic
                    4L -> Icons.Default.Videocam
                    5L -> Icons.Default.LocalHospital
                    6L -> Icons.Default.DirectionsCar
                    7L -> Icons.Default.Security
                    8L -> Icons.Default.QrCodeScanner
                    9L -> Icons.Default.Settings
                    10L -> Icons.Default.PersonAdd
                    11L -> Icons.Default.Map
                    else -> Icons.Default.CheckCircle
                }

                SeniorCard(contentPadding = 18.dp) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = course.title,
                            color = customColors.highlightText,
                            fontSize = (22 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "【學習目標】${course.goal}",
                            color = customColors.textPrimary,
                            fontSize = (18 * scale).sp,
                            lineHeight = (26 * scale).sp
                        )

                        SeniorButton(
                            text = "開始練習",
                            icon = icon,
                            onClick = { onSelectCourse(course.id) },
                            backgroundColor = customColors.primaryButton,
                            contentColor = customColors.textPrimary,
                            minHeight = 68.dp,
                            baseFontSize = 20.sp,
                            antiDebounceMs = userProfile.antiDebounceMs,
                            vibrationEnabled = userProfile.vibrationEnabled
                        )
                    }
                }
            }
        }
    }
}
