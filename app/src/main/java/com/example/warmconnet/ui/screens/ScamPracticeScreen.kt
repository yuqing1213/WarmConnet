package com.example.warmconnet.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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

data class PracticeCase(
    val id: Int,
    val title: String,
    val content: String,
    val isScam: Boolean
)

val practiceCasesList = listOf(
    PracticeCase(
        id = 1,
        title = "1. 假水電費催繳",
        content = "【自來水公司】您的水費已逾期未繳（欠款$850元），請於24小時內點擊連結 http://water-pay.example.com 補繳，否則明日起停水。",
        isScam = true
    ),
    PracticeCase(
        id = 2,
        title = "2. 假包裹配送通知",
        content = "【宅急便通知】您的包裹配送失敗（單號#88291），因地址不完整，請登入網址 http://express-ship.example.com 重新確認收件資訊。",
        isScam = true
    ),
    PracticeCase(
        id = 3,
        title = "3. 假中獎通知",
        content = "【恭喜您中獎】您已被抽中好禮特等獎（獎金10萬元）！請儘速於網站 http://prize-claim.example.com 登記並繳納稅金手續費$2000元即可領獎。",
        isScam = true
    ),
    PracticeCase(
        id = 4,
        title = "4. 假銀行驗證通知",
        content = "【國泰金融警示】您的網銀帳號檢測到異常登入！請即刻點擊 http://bank-verify.example.com 重新驗證您的銀行帳號與密碼，避免帳戶遭凍結。",
        isScam = true
    ),
    PracticeCase(
        id = 5,
        title = "5. 假投資獲利訊息",
        content = "【內線狂飆股】邀請您加入大師VIP翻倍群組，專業老師帶盤保證每週獲利30%！無風險穩賺不賠，加入LINE: @stock999VIP 領取標的。",
        isScam = true
    ),
    PracticeCase(
        id = 6,
        title = "6. 假冒家人借錢",
        content = "媽媽是我！我手機壞了掉進水裡換了新門號，這是我朋友的電話。我現在在醫院急診急需交手術押金2萬元，能先轉帳給我嗎？",
        isScam = true
    ),
    PracticeCase(
        id = 7,
        title = "7. 一般醫院看診提醒 (正常訊息)",
        content = "【總醫院提醒】親愛的長輩您好，提醒您明天上午 09:30 在第一診察室有家醫科門診，請記得帶健保卡預約報到。",
        isScam = false
    ),
    PracticeCase(
        id = 8,
        title = "8. 一般生活通知 (正常訊息)",
        content = "【生活叮嚀】氣象局發布明日北部地區低溫特報，請您出門多加保暖衣服並攜帶雨具，祝您身體健康！",
        isScam = false
    )
)

@Composable
fun ScamPracticeScreen(
    userProfile: UserProfile,
    onSelectCaseToAnalyze: (String) -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    var selectedCase by remember { mutableStateOf<PracticeCase?>(null) }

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
                text = "詐騙案例練習",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "🎓 實戰情境學習演練",
                        color = customColors.textPrimary,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "點擊下方案例閱讀內容，練習判斷訊息真偽，並由小助進行智慧分析解密：",
                        color = customColors.textSecondary,
                        fontSize = (18 * scale).sp
                    )
                }
            }

            practiceCasesList.forEach { caseItem ->
                val isSelected = selectedCase?.id == caseItem.id
                SeniorCard(
                    backgroundColor = if (isSelected) customColors.highlightText.copy(alpha = 0.15f) else customColors.cardBackground,
                    borderColor = if (isSelected) customColors.highlightText else customColors.primaryButton.copy(alpha = 0.4f),
                    contentPadding = 18.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = caseItem.title,
                            color = customColors.highlightText,
                            fontSize = (22 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = caseItem.content,
                            color = customColors.textPrimary,
                            fontSize = (19 * scale).sp,
                            lineHeight = (26 * scale).sp
                        )

                        SeniorButton(
                            text = "開始分析此案例",
                            icon = Icons.Default.PlayArrow,
                            onClick = {
                                selectedCase = caseItem
                                onSelectCaseToAnalyze(caseItem.content)
                            },
                            backgroundColor = customColors.primaryButton,
                            contentColor = customColors.textPrimary,
                            minHeight = 64.dp,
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