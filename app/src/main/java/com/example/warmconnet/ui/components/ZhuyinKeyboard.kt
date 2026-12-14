package com.example.warmconnet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun ZhuyinKeyboard(
    onCharClick: (String) -> Unit,
    onBackspace: () -> Unit,
    onClear: () -> Unit,
    onDone: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    val row1 = listOf("ㄅ", "ㄆ", "ㄇ", "ㄈ", "ㄉ", "ㄊ", "ㄋ", "ㄌ")
    val row2 = listOf("ㄍ", "ㄎ", "ㄏ", "ㄐ", "ㄑ", "ㄒ", "ㄓ", "ㄔ")
    val row3 = listOf("ㄕ", "ㄖ", "ㄗ", "ㄘ", "ㄙ", "ㄧ", "ㄨ", "ㄩ")
    val row4 = listOf("ㄚ", "ㄛ", "ㄜ", "ㄝ", "ㄞ", "ㄟ", "ㄠ", "ㄡ")
    val row5 = listOf("ㄢ", "ㄣ", "ㄤ", "ㄥ", "ㄦ", "ˊ", "ˇ", "ˋ")
    val row6 = listOf("˙", "空白", "清除", "完成")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(customColors.cardBackground, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "🔤 長者友善注音大鍵盤",
            color = customColors.highlightText,
            fontSize = (18 * scale).sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        val rows = listOf(row1, row2, row3, row4, row5, row6)
        rows.forEach { rowKeys ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowKeys.forEach { key ->
                    val isAction = key in listOf("空白", "清除", "完成")
                    val btnBg = if (isAction) customColors.highlightText else customColors.primaryButton
                    val btnFg = if (isAction) customColors.appBackground else Color.White

                    SeniorButton(
                        text = key,
                        onClick = {
                            when (key) {
                                "空白" -> onCharClick(" ")
                                "清除" -> onBackspace()
                                "完成" -> onDone()
                                else -> onCharClick(key)
                            }
                        },
                        backgroundColor = btnBg,
                        contentColor = btnFg,
                        minHeight = 50.dp,
                        baseFontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}