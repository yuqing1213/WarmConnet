package com.example.warmconnet.ui.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.warmconnet.data.db.UserProfile
import com.example.warmconnet.data.repository.ActionType
import com.example.warmconnet.data.repository.CourseModel
import com.example.warmconnet.learning.PhoneLearningScreen
import com.example.warmconnet.learning.PhoneLesson
import com.example.warmconnet.ui.theme.LocalCustomColors

/**
 * 虛擬手機互動模擬教學主畫面 (LearningDetailScreen)
 * 整合全功能 PhoneLearningScreen，提供極真實的手機桌面、App操作與內建注音輸入法。
 */
@Composable
fun LearningDetailScreen(
    userProfile: UserProfile,
    course: CourseModel,
    currentStepIndex: Int,
    simulatedChatText: String,
    hintPrompt: String?,
    errorPrompt: String?,
    isHintActive: Boolean = false,
    onSelectContact: (String) -> Unit,
    onUpdateChatInput: (String) -> Unit,
    onSendMessage: () -> Unit,
    onPerformAction: (ActionType, String) -> Unit,
    onRequestHint: () -> Unit,
    onResetCourse: () -> Unit,
    onReturnToCourseList: () -> Unit,
    onSpeak: (String) -> Unit,
    onReturnHome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val customColors = LocalCustomColors.current

    val lesson = when (course.id) {
        1L -> PhoneLesson.LINE_TEXT
        2L -> PhoneLesson.LINE_PHOTO
        3L -> PhoneLesson.LINE_VOICE
        4L -> PhoneLesson.LINE_VIDEO
        5L -> PhoneLesson.FRAUD
        6L -> PhoneLesson.QR
        7L -> PhoneLesson.PERMISSION
        8L -> PhoneLesson.CONTACT
        9L -> PhoneLesson.MAP
        else -> PhoneLesson.LINE_TEXT
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = customColors.appBackground
    ) { innerPadding ->
        PhoneLearningScreen(
            lesson = lesson,
            onExit = onReturnToCourseList,
            onReturnHome = onReturnHome,
            onSpeak = onSpeak,
            onError = { _ -> },
            onCompleted = { _, _ -> },
            modifier = Modifier.padding(innerPadding)
        )
    }
}
