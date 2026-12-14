package com.example.warmconnet.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.DemoModeManager
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

@Composable
fun SettingsScreen(
    userProfile: UserProfile,
    onSaveProfile: (UserProfile) -> Unit,
    onNavigateToFamilyDashboard: () -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current
    val focusManager = LocalFocusManager.current

    var userName by remember(userProfile.userName) { mutableStateOf(userProfile.userName) }
    var language by remember(userProfile.language) { mutableStateOf(userProfile.language) }
    var fontSizeScale by remember(userProfile.fontSizeScale) { mutableFloatStateOf(userProfile.fontSizeScale) }
    var isDarkTheme by remember(userProfile.isDarkTheme) { mutableStateOf(userProfile.isDarkTheme) }
    var voiceSpeed by remember(userProfile.voiceSpeed) { mutableStateOf(userProfile.voiceSpeed) }
    var vibrationEnabled by remember(userProfile.vibrationEnabled) { mutableStateOf(userProfile.vibrationEnabled) }
    var antiDebounceMs by remember(userProfile.antiDebounceMs) { mutableFloatStateOf(userProfile.antiDebounceMs.toFloat()) }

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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = "個人化設定",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            // Demo Presentation Mode Card
            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "期末展示成果模式",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "一鍵載入豐富的期末展示示範資料（包含詐騙簡訊、掛號叫車練習紀錄與家人求助回覆），方便展示操作。",
                        color = customColors.textSecondary,
                        fontSize = (16 * scale).sp
                    )
                    SeniorButton(
                        text = "載入期末展示示範資料",
                        onClick = {
                            CoroutineScope(Dispatchers.IO).launch {
                                DemoModeManager.seedDemoData(context)
                            }
                            Toast.makeText(context, "已成功載入展示示範資料！", Toast.LENGTH_SHORT).show()
                        },
                        backgroundColor = customColors.primaryButton,
                        minHeight = 60.dp,
                        baseFontSize = 18.sp
                    )
                    SeniorButton(
                        text = "重置示範資料",
                        onClick = {
                            CoroutineScope(Dispatchers.IO).launch {
                                DemoModeManager.resetDemoData(context)
                            }
                            Toast.makeText(context, "已重置並重新載入示範資料！", Toast.LENGTH_SHORT).show()
                        },
                        backgroundColor = Color(0xFF8B0000),
                        contentColor = Color.White,
                        minHeight = 60.dp,
                        baseFontSize = 18.sp
                    )
                }
            }

            // Family Side Mode Entry
            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "家庭照護與家屬管理",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    SeniorButton(
                        text = "進入家人端管理模式",
                        icon = Icons.Default.SupervisorAccount,
                        onClick = onNavigateToFamilyDashboard,
                        backgroundColor = customColors.primaryButton,
                        minHeight = 68.dp,
                        baseFontSize = 20.sp,
                        antiDebounceMs = userProfile.antiDebounceMs,
                        vibrationEnabled = userProfile.vibrationEnabled
                    )
                }
            }

            // 1. 使用者稱呼
            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "1. 使用者稱呼",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = userName,
                        onValueChange = {
                            userName = it
                            onSaveProfile(
                                userProfile.copy(
                                    userName = userName,
                                    language = language,
                                    fontSizeScale = fontSizeScale,
                                    isDarkTheme = isDarkTheme,
                                    voiceSpeed = voiceSpeed,
                                    vibrationEnabled = vibrationEnabled,
                                    antiDebounceMs = antiDebounceMs.roundToLong()
                                )
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = customColors.textPrimary,
                            unfocusedTextColor = customColors.textPrimary,
                            focusedBorderColor = customColors.highlightText,
                            unfocusedBorderColor = customColors.textSecondary
                        ),
                        textStyle = TextStyle(fontSize = (20 * scale).sp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() })
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("阿公", "阿嬤", "爸爸", "媽媽", "伯伯").forEach { preset ->
                            SeniorButton(
                                text = preset,
                                onClick = {
                                    userName = preset
                                    onSaveProfile(
                                        userProfile.copy(
                                            userName = preset,
                                            language = language,
                                            fontSizeScale = fontSizeScale,
                                            isDarkTheme = isDarkTheme,
                                            voiceSpeed = voiceSpeed,
                                            vibrationEnabled = vibrationEnabled,
                                            antiDebounceMs = antiDebounceMs.roundToLong()
                                        )
                                    )
                                },
                                backgroundColor = if (userName == preset) customColors.highlightText else customColors.primaryButton,
                                contentColor = if (userName == preset) customColors.appBackground else customColors.textPrimary,
                                minHeight = 52.dp,
                                baseFontSize = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2. 國語／台語選擇
            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "2. 語音與語言選擇",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf("國語", "台語").forEach { lang ->
                            val isSelected = language == lang
                            SeniorButton(
                                text = lang,
                                onClick = {
                                    language = lang
                                    onSaveProfile(
                                        userProfile.copy(
                                            userName = userName,
                                            language = lang,
                                            fontSizeScale = fontSizeScale,
                                            isDarkTheme = isDarkTheme,
                                            voiceSpeed = voiceSpeed,
                                            vibrationEnabled = vibrationEnabled,
                                            antiDebounceMs = antiDebounceMs.roundToLong()
                                        )
                                    )
                                },
                                backgroundColor = if (isSelected) customColors.highlightText else customColors.primaryButton,
                                contentColor = if (isSelected) customColors.appBackground else customColors.textPrimary,
                                minHeight = 64.dp,
                                baseFontSize = 20.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. 字體大小
            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "3. 字體大小",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val options = listOf(
                            "標準 (20sp)" to 1.0f,
                            "中型 (24sp)" to 1.2f,
                            "大型 (28sp)" to 1.4f
                        )
                        options.forEach { (label, scaleVal) ->
                            val isSelected = fontSizeScale == scaleVal
                            SeniorButton(
                                text = label,
                                onClick = {
                                    fontSizeScale = scaleVal
                                    onSaveProfile(
                                        userProfile.copy(
                                            userName = userName,
                                            language = language,
                                            fontSizeScale = scaleVal,
                                            isDarkTheme = isDarkTheme,
                                            voiceSpeed = voiceSpeed,
                                            vibrationEnabled = vibrationEnabled,
                                            antiDebounceMs = antiDebounceMs.roundToLong()
                                        )
                                    )
                                },
                                backgroundColor = if (isSelected) customColors.highlightText else customColors.primaryButton,
                                contentColor = if (isSelected) customColors.appBackground else customColors.textPrimary,
                                minHeight = 64.dp,
                                baseFontSize = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 4. 深色／淺色主題
            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "4. 色彩主題",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        val themes = listOf(
                            "深色低眩光" to true,
                            "淺色高對比" to false
                        )
                        themes.forEach { (label, darkVal) ->
                            val isSelected = isDarkTheme == darkVal
                            SeniorButton(
                                text = label,
                                onClick = {
                                    isDarkTheme = darkVal
                                    onSaveProfile(
                                        userProfile.copy(
                                            userName = userName,
                                            language = language,
                                            fontSizeScale = fontSizeScale,
                                            isDarkTheme = darkVal,
                                            voiceSpeed = voiceSpeed,
                                            vibrationEnabled = vibrationEnabled,
                                            antiDebounceMs = antiDebounceMs.roundToLong()
                                        )
                                    )
                                },
                                backgroundColor = if (isSelected) customColors.highlightText else customColors.primaryButton,
                                contentColor = if (isSelected) customColors.appBackground else customColors.textPrimary,
                                minHeight = 64.dp,
                                baseFontSize = 20.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 5. 語音速度
            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "5. 語音播放速度",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("慢速", "標準", "快速").forEach { speed ->
                            val isSelected = voiceSpeed == speed
                            SeniorButton(
                                text = speed,
                                onClick = {
                                    voiceSpeed = speed
                                    onSaveProfile(
                                        userProfile.copy(
                                            userName = userName,
                                            language = language,
                                            fontSizeScale = fontSizeScale,
                                            isDarkTheme = isDarkTheme,
                                            voiceSpeed = speed,
                                            vibrationEnabled = vibrationEnabled,
                                            antiDebounceMs = antiDebounceMs.roundToLong()
                                        )
                                    )
                                },
                                backgroundColor = if (isSelected) customColors.highlightText else customColors.primaryButton,
                                contentColor = if (isSelected) customColors.appBackground else customColors.textPrimary,
                                minHeight = 60.dp,
                                baseFontSize = 18.sp,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 6. 振動開關
            SeniorCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "6. 觸控振動回饋",
                            color = customColors.highlightText,
                            fontSize = (22 * scale).sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (vibrationEnabled) "已開啟按鍵振動" else "已關閉按鍵振動",
                            color = customColors.textSecondary,
                            fontSize = (18 * scale).sp
                        )
                    }
                    Switch(
                        checked = vibrationEnabled,
                        onCheckedChange = {
                            vibrationEnabled = it
                            onSaveProfile(
                                userProfile.copy(
                                    userName = userName,
                                    language = language,
                                    fontSizeScale = fontSizeScale,
                                    isDarkTheme = isDarkTheme,
                                    voiceSpeed = voiceSpeed,
                                    vibrationEnabled = it,
                                    antiDebounceMs = antiDebounceMs.roundToLong()
                                )
                            )
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = customColors.appBackground,
                            checkedTrackColor = customColors.highlightText
                        )
                    )
                }
            }

            // 7. 防連點時間 (0 - 500 ms)
            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "7. 按鈕防連點保護時間",
                        color = customColors.highlightText,
                        fontSize = (22 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "目前設定：${antiDebounceMs.roundToLong()} 毫秒",
                        color = customColors.textPrimary,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Slider(
                        value = antiDebounceMs,
                        onValueChange = {
                            antiDebounceMs = it
                        },
                        onValueChangeFinished = {
                            onSaveProfile(
                                userProfile.copy(
                                    userName = userName,
                                    language = language,
                                    fontSizeScale = fontSizeScale,
                                    isDarkTheme = isDarkTheme,
                                    voiceSpeed = voiceSpeed,
                                    vibrationEnabled = vibrationEnabled,
                                    antiDebounceMs = antiDebounceMs.roundToLong()
                                )
                            )
                        },
                        valueRange = 0f..500f,
                        steps = 9,
                        colors = SliderDefaults.colors(
                            thumbColor = customColors.highlightText,
                            activeTrackColor = customColors.highlightText,
                            inactiveTrackColor = customColors.primaryButton
                        )
                    )
                }
            }
        }
    }
}