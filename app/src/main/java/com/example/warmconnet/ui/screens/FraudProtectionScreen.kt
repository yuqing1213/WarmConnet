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
import androidx.compose.material.icons.filled.PhoneInTalk
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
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
fun FraudProtectionScreen(
    userProfile: UserProfile,
    onLogEvent: (String, String) -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    var checkResult by remember { mutableStateOf<String?>(null) }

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Text(
                text = "防詐安心查 (示範)",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            SeniorCard {
                Column {
                    Text(
                        text = "🛡️ 智慧詐騙預警檢測",
                        color = customColors.textPrimary,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "遇可疑簡訊或電話，小助幫您第一時間進行警示分析",
                        color = customColors.textSecondary,
                        fontSize = (18 * scale).sp
                    )
                }
            }

            SeniorButton(
                text = "示範檢測：銀行帳戶異常簡訊",
                icon = Icons.Default.Search,
                onClick = {
                    checkResult = "高風險"
                    onLogEvent("防詐檢測", "進行簡訊防詐示範檢測 (高風險)")
                },
                backgroundColor = customColors.primaryButton,
                minHeight = 76.dp,
                baseFontSize = 22.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )

            if (checkResult != null) {
                SeniorCard(
                    borderColor = Color(0xFFE53935),
                    contentPadding = 20.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "⚠️ 警示：這極可能是詐騙訊息！",
                            color = Color(0xFFFF6B6B),
                            fontSize = (24 * scale).sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "【分析結果】\n此簡訊包含不安全的外部網址連結，並要求輸入個人銀行資訊。請切勿點擊！",
                            color = customColors.textPrimary,
                            fontSize = (20 * scale).sp
                        )
                    }
                }
            }

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "💡 防詐三不原則",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "1. 不點擊未知網址簡訊\n2. 不給予陌生人密碼或驗證碼\n3. 不匯款給任何電話指示帳號",
                        color = customColors.textPrimary,
                        fontSize = (20 * scale).sp,
                        lineHeight = (28 * scale).sp
                    )
                }
            }

            SeniorButton(
                text = "撥打 165 反詐騙專線",
                icon = Icons.Default.PhoneInTalk,
                onClick = {
                    onLogEvent("反詐專線", "點擊 165 反詐騙專線")
                },
                backgroundColor = Color(0xFFC62828),
                contentColor = Color.White,
                minHeight = 76.dp,
                baseFontSize = 24.sp,
                antiDebounceMs = userProfile.antiDebounceMs,
                vibrationEnabled = userProfile.vibrationEnabled
            )
        }
    }
}