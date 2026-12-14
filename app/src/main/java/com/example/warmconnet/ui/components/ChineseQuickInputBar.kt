package com.example.warmconnet.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.ui.theme.LocalCustomColors

@Composable
fun ChineseQuickInputBar(
    phrases: List<String>,
    onPhraseClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scrollState = rememberScrollState()

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        phrases.forEach { phrase ->
            SeniorButton(
                text = phrase,
                onClick = { onPhraseClick(phrase) },
                backgroundColor = customColors.primaryButton,
                contentColor = customColors.textPrimary,
                minHeight = 48.dp,
                baseFontSize = 16.sp
            )
        }
    }
}