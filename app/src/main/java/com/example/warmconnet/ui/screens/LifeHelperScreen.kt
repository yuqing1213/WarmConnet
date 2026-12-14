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
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.FamilyRestroom
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun LifeHelperScreen(
    userProfile: UserProfile,
    onNavigateToHospital: () -> Unit,
    onNavigateToTaxi: () -> Unit,
    onNavigateToLearning: () -> Unit,
    onNavigateToPracticeHistory: () -> Unit,
    onNavigateToFamilyHelp: () -> Unit,
    onNavigateToDirectionGuide: () -> Unit,
    onDemoClick: (String) -> Unit,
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
                text = "生活小幫手",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            SeniorCard {
                Column {
                    Text(
                        text = "您專屬的生活助理",
                        color = customColors.textPrimary,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "點擊下方圖示按鈕即可開啟功能服務",
                        color = customColors.textSecondary,
                        fontSize = (18 * scale).sp
                    )
                }
            }

            // 1. 看病掛號
            SeniorButton(
                text = "看病掛號",
                icon = Icons.Default.LocalHospital,
                onClick = onNavigateToHospital,
                backgroundColor = customColors.primaryButton,
                minHeight = 76.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )

            // 2. 我要叫車
            SeniorButton(
                text = "我要叫車",
                icon = Icons.Default.DirectionsCar,
                onClick = onNavigateToTaxi,
                backgroundColor = customColors.primaryButton,
                minHeight = 76.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )

            // 3. 手機自主學習
            SeniorButton(
                text = "手機自主學習",
                icon = Icons.Default.PhoneAndroid,
                onClick = onNavigateToLearning,
                backgroundColor = customColors.primaryButton,
                minHeight = 76.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )

            // 4. 練習紀錄
            SeniorButton(
                text = "練習紀錄",
                icon = Icons.Default.History,
                onClick = onNavigateToPracticeHistory,
                backgroundColor = customColors.primaryButton,
                minHeight = 76.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )

            // 5. 家人幫幫我
            SeniorButton(
                text = "家人幫幫我",
                icon = Icons.Default.FamilyRestroom,
                onClick = onNavigateToFamilyHelp,
                backgroundColor = customColors.primaryButton,
                minHeight = 76.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )

            // 6. 醫院方向引導
            SeniorButton(
                text = "醫院方向引導",
                icon = Icons.Default.Map,
                onClick = onNavigateToDirectionGuide,
                backgroundColor = customColors.primaryButton,
                minHeight = 76.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )
        }
    }
}