package com.example.warmconnet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun SimulatedChatScreen(
    chatText: String,
    hasSelectedPhoto: Boolean,
    onInputClick: () -> Unit,
    onPhotoIconClick: () -> Unit,
    onVideoCallClick: () -> Unit,
    onSendClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1E3833))
            .border(2.dp, customColors.highlightText.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(customColors.primaryButton, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "女", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "女兒 (模擬聊天室)",
                        color = Color.White,
                        fontSize = (18 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(text = "線上", color = Color(0xFF81C784), fontSize = 12.sp)
                }
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(customColors.primaryButton)
                    .clickable { onVideoCallClick() }
                    .padding(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Videocam,
                    contentDescription = "視訊通話",
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF122421))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFF264653), RoundedCornerShape(10.dp))
                        .padding(8.dp)
                ) {
                    Text(text = "媽媽，您今天過得好嗎？", color = Color.White, fontSize = (16 * scale).sp)
                }

                if (chatText.isNotBlank()) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .background(customColors.primaryButton, RoundedCornerShape(10.dp))
                            .padding(8.dp)
                    ) {
                        Text(text = chatText, color = Color.White, fontSize = (16 * scale).sp)
                    }
                }

                if (hasSelectedPhoto) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.End)
                            .background(customColors.highlightText, RoundedCornerShape(10.dp))
                            .padding(8.dp)
                    ) {
                        Text(text = "📷 已夾帶風景相片", color = Color(0xFF172D2A), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(customColors.cardBackground)
                    .clickable { onPhotoIconClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = "相片圖示",
                    tint = customColors.highlightText,
                    modifier = Modifier.size(26.dp)
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(52.dp)
                    .clip(RoundedCornerShape(26.dp))
                    .background(Color(0xFF122421))
                    .border(1.dp, customColors.textSecondary.copy(alpha = 0.5f), RoundedCornerShape(26.dp))
                    .clickable { onInputClick() }
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = chatText.ifBlank { "點擊此處輸入訊息..." },
                    color = if (chatText.isNotBlank()) Color.White else Color.Gray,
                    fontSize = (16 * scale).sp
                )
            }

            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(customColors.highlightText)
                    .clickable { onSendClick() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "傳送",
                    tint = Color(0xFF172D2A),
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}