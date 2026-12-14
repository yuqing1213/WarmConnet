package com.example.warmconnet.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.warmconnet.data.db.FamilyMemberEntity
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.ui.components.GlobalBottomBar
import com.example.warmconnet.ui.components.SeniorButton
import com.example.warmconnet.ui.components.SeniorCard
import com.example.warmconnet.ui.theme.LocalCustomColors
import com.example.warmconnet.ui.theme.LocalFontSizeScale

@Composable
fun FamilyMemberManageScreen(
    userProfile: UserProfile,
    familyMembers: List<FamilyMemberEntity>,
    onAddMember: (String, String, String) -> Unit,
    onDeleteMember: (Long) -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current
    val scale = LocalFontSizeScale.current

    var nameInput by remember { mutableStateOf("") }
    var relationshipInput by remember { mutableStateOf("女兒") }
    var phoneInput by remember { mutableStateOf("") }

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
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "管理家人聯絡成員",
                color = customColors.highlightText,
                fontSize = (28 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            SeniorCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "➕ 新增家屬成員",
                        color = customColors.highlightText,
                        fontSize = (20 * scale).sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = relationshipInput,
                        onValueChange = { relationshipInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("稱謂 (例如：女兒、兒子)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = customColors.textPrimary,
                            unfocusedTextColor = customColors.textPrimary,
                            focusedBorderColor = customColors.highlightText,
                            unfocusedBorderColor = customColors.textSecondary
                        ),
                        textStyle = TextStyle(fontSize = (18 * scale).sp)
                    )

                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("姓名") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = customColors.textPrimary,
                            unfocusedTextColor = customColors.textPrimary,
                            focusedBorderColor = customColors.highlightText,
                            unfocusedBorderColor = customColors.textSecondary
                        ),
                        textStyle = TextStyle(fontSize = (18 * scale).sp)
                    )

                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("聯絡電話") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = customColors.textPrimary,
                            unfocusedTextColor = customColors.textPrimary,
                            focusedBorderColor = customColors.highlightText,
                            unfocusedBorderColor = customColors.textSecondary
                        ),
                        textStyle = TextStyle(fontSize = (18 * scale).sp)
                    )

                    SeniorButton(
                        text = "儲存新增成員",
                        icon = Icons.Default.Add,
                        onClick = {
                            if (nameInput.isNotBlank() && phoneInput.isNotBlank()) {
                                onAddMember(nameInput, relationshipInput, phoneInput)
                                nameInput = ""
                                phoneInput = ""
                            }
                        },
                        backgroundColor = customColors.primaryButton,
                        minHeight = 56.dp,
                        baseFontSize = 18.sp
                    )
                }
            }

            Text(
                text = "現有成員清單",
                color = customColors.highlightText,
                fontSize = (22 * scale).sp,
                fontWeight = FontWeight.Bold
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(familyMembers, key = { it.id }) { member ->
                    SeniorCard(contentPadding = 16.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${member.relationship}：${member.name}",
                                    color = customColors.highlightText,
                                    fontSize = (20 * scale).sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "電話：${member.phoneNumber}",
                                    color = customColors.textPrimary,
                                    fontSize = (18 * scale).sp
                                )
                            }

                            IconButton(
                                onClick = { onDeleteMember(member.id) },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "刪除成員",
                                    tint = Color(0xFFFF6B6B)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}