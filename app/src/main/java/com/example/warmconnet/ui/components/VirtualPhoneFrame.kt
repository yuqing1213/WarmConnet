package com.example.warmconnet.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.NetworkCell
import androidx.compose.material.icons.filled.Wifi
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

/**
 * 虛擬手機容器主元件 (VirtualPhoneFrame)
 *
 * 提供極真實的手機外飾與內部操作體驗：
 * 1. 頂部狀態列 (Simulated Time "09:41", Wi-Fi / 5G 圖示, 電量圖示 95%).
 * 2. 中央手機螢幕區域 (支援內部 App 渲染、滾動與 imePadding 鍵盤體驗).
 * 3. 底部系統導航列 (◄ 返回鍵, ⚪ 首頁鍵, ▢ 近期任務鍵) 僅控管虛擬手機內部導航.
 */
@Composable
fun VirtualPhoneFrame(
    modifier: Modifier = Modifier,
    statusTime: String = "09:41",
    onVirtualBack: () -> Unit = {},
    onVirtualHome: () -> Unit = {},
    onVirtualRecents: () -> Unit = {},
    content: @Composable () -> Unit
) {
    // Phone outer bezel & casing
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Color(0xFF1E222A))
            .border(3.dp, Color(0xFF4A5568), RoundedCornerShape(28.dp))
            .padding(6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF0F172A))
        ) {
            // 1. Top Phone Status Bar
            TopPhoneStatusBar(statusTime = statusTime)

            // 2. Phone Screen Content Area (Scrollable with IME padding support)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
            ) {
                content()
            }

            // 3. Bottom System Navigation Bar
            BottomPhoneSystemBar(
                onVirtualBack = onVirtualBack,
                onVirtualHome = onVirtualHome,
                onVirtualRecents = onVirtualRecents
            )
        }
    }
}

@Composable
private fun TopPhoneStatusBar(statusTime: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp)
            .background(Color(0xFF0B1120))
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Time display
        Text(
            text = statusTime,
            color = Color.White,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )

        // Center Punch-hole Camera Notch
        Box(
            modifier = Modifier
                .size(width = 44.dp, height = 10.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Black)
        )

        // Status icons (5G, Wi-Fi, Battery)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.NetworkCell,
                contentDescription = "5G",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Icon(
                imageVector = Icons.Default.Wifi,
                contentDescription = "Wi-Fi",
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(width = 20.dp, height = 10.dp)
                        .border(1.dp, Color.White, RoundedCornerShape(2.dp))
                        .padding(1.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(0.9f)
                            .background(Color(0xFF4ADE80), RoundedCornerShape(1.dp))
                    )
                }
                Text(
                    text = " 95%",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun BottomPhoneSystemBar(
    onVirtualBack: () -> Unit,
    onVirtualHome: () -> Unit,
    onVirtualRecents: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(36.dp)
            .background(Color(0xFF070B14))
            .padding(horizontal = 30.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back Button (◄)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .clickable { onVirtualBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "虛擬返回鍵",
                tint = Color(0xFFCBD5E1),
                modifier = Modifier.size(18.dp)
            )
        }

        // Home Button (⚪)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .clickable { onVirtualHome() },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .border(2.dp, Color(0xFFCBD5E1), CircleShape)
            )
        }

        // Recents Button (▢)
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .clickable { onVirtualRecents() },
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .border(2.dp, Color(0xFFCBD5E1), RoundedCornerShape(3.dp))
            )
        }
    }
}
