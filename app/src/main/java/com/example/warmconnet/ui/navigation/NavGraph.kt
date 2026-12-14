package com.example.warmconnet.ui.navigation

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.warmconnet.learning.PhoneLearningScreen
import com.example.warmconnet.learning.PhoneLesson
import com.example.warmconnet.ui.screens.CreateHelpRequestScreen
import com.example.warmconnet.ui.screens.DemoDialog
import com.example.warmconnet.ui.screens.DirectionGuideScreen
import com.example.warmconnet.ui.screens.FamilyDashboardScreen
import com.example.warmconnet.ui.screens.FamilyHelpScreen
import com.example.warmconnet.ui.screens.FamilyMemberManageScreen
import com.example.warmconnet.ui.screens.FamilyRequestDetailScreen
import com.example.warmconnet.ui.screens.FamilyVoiceManageScreen
import com.example.warmconnet.ui.screens.HomeScreen
import com.example.warmconnet.ui.screens.LearningDetailScreen
import com.example.warmconnet.ui.screens.LearningScreen
import com.example.warmconnet.ui.screens.LifeHelperScreen
import com.example.warmconnet.ui.screens.PracticeHistoryScreen
import com.example.warmconnet.ui.screens.PracticeResultScreen
import com.example.warmconnet.ui.screens.ScamCheckScreen
import com.example.warmconnet.ui.screens.ScamHistoryScreen
import com.example.warmconnet.ui.screens.ScamPracticeScreen
import com.example.warmconnet.ui.screens.ScamResultScreen
import com.example.warmconnet.ui.screens.SettingsScreen
import com.example.warmconnet.ui.screens.SplashScreen
import com.example.warmconnet.ui.screens.VoiceDialogScreen
import com.example.warmconnet.ui.viewmodel.DirectionGuideViewModel
import com.example.warmconnet.ui.viewmodel.FamilyHelpViewModel
import com.example.warmconnet.ui.viewmodel.HospitalViewModel
import com.example.warmconnet.ui.viewmodel.LearningViewModel
import com.example.warmconnet.ui.viewmodel.MainViewModel
import com.example.warmconnet.ui.viewmodel.ScamViewModel
import com.example.warmconnet.ui.viewmodel.TaxiViewModel

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Home : Screen("home")
    object ScamCheck : Screen("scam_check")
    object ScamResult : Screen("scam_result")
    object ScamPractice : Screen("scam_practice")
    object ScamHistory : Screen("scam_history")
    object LifeHelper : Screen("life_helper")
    object Hospital : Screen("hospital")
    object Taxi : Screen("taxi")
    object Learning : Screen("learning")
    object LearningDetail : Screen("learning_detail")
    object PracticeResult : Screen("practice_result")
    object PracticeHistory : Screen("practice_history")
    object FamilyHelp : Screen("family_help")
    object FamilyHelpCreate : Screen("family_help_create")
    object FamilyDashboard : Screen("family_dashboard")
    object FamilyRequestDetail : Screen("family_request_detail")
    object FamilyMemberManage : Screen("family_member_manage")
    object FamilyVoiceManage : Screen("family_voice_manage")
    object DirectionGuide : Screen("direction_guide")
    object Settings : Screen("settings")
}

@Composable
fun NavGraph(
    mainViewModel: MainViewModel,
    scamViewModel: ScamViewModel,
    hospitalViewModel: HospitalViewModel,
    taxiViewModel: TaxiViewModel,
    learningViewModel: LearningViewModel,
    familyHelpViewModel: FamilyHelpViewModel,
    directionGuideViewModel: DirectionGuideViewModel,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val userProfile by mainViewModel.userProfile.collectAsState()
    val showVoiceDialog by mainViewModel.showVoiceDialog.collectAsState()
    val demoDialogTitle by mainViewModel.demoDialogTitle.collectAsState()

    val voiceState by mainViewModel.voiceState.collectAsState()
    val recognizedText by mainViewModel.recognizedText.collectAsState()
    val commandResult by mainViewModel.commandResult.collectAsState()
    val voiceErrorMessage by mainViewModel.voiceErrorMessage.collectAsState()

    val scamInputText by scamViewModel.inputText.collectAsState()
    val scamResult by scamViewModel.analysisResult.collectAsState()
    val scamLogs by scamViewModel.scamLogs.collectAsState()
    val ttsNotice by scamViewModel.ttsNotice.collectAsState()
    val showChildDemoDialog by scamViewModel.showChildDemoDialog.collectAsState()

    val courses = learningViewModel.courses
    val selectedCourse by learningViewModel.selectedCourse.collectAsState()
    val currentStepIndex by learningViewModel.currentStepIndex.collectAsState()
    val isCourseCompleted by learningViewModel.isCourseCompleted.collectAsState()
    val simulatedChatText by learningViewModel.simulatedChatText.collectAsState()
    val hintPrompt by learningViewModel.hintPrompt.collectAsState()
    val errorPrompt by learningViewModel.errorPrompt.collectAsState()
    val isHintActive by learningViewModel.isHintActive.collectAsState()
    val practiceSessions by learningViewModel.practiceSessions.collectAsState()

    val familyMembers by familyHelpViewModel.familyMembers.collectAsState()
    val helpRequests by familyHelpViewModel.helpRequests.collectAsState()
    val familyVoicePrompts by familyHelpViewModel.familyVoicePrompts.collectAsState()
    val selectedMemberId by familyHelpViewModel.selectedMemberId.collectAsState()
    val descriptionText by familyHelpViewModel.descriptionText.collectAsState()
    val audioFilePath by familyHelpViewModel.audioFilePath.collectAsState()
    val screenshotPath by familyHelpViewModel.screenshotPath.collectAsState()
    val isRecording by familyHelpViewModel.isRecording.collectAsState()
    val isPlayingAudio by familyHelpViewModel.isPlayingAudio.collectAsState()
    val simulationResultNotice by familyHelpViewModel.simulationResultNotice.collectAsState()
    val replyText by familyHelpViewModel.replyText.collectAsState()
    val replyAudioPath by familyHelpViewModel.replyAudioPath.collectAsState()

    val isSelectingLocations by directionGuideViewModel.isSelectingLocations.collectAsState()
    val startLocation by directionGuideViewModel.startLocation.collectAsState()
    val destination by directionGuideViewModel.destination.collectAsState()
    val guideSteps by directionGuideViewModel.steps.collectAsState()
    val guideStepIndex by directionGuideViewModel.currentStepIndex.collectAsState()
    val showLostDialog by directionGuideViewModel.showLostDialog.collectAsState()

    var activeRequestId by remember { mutableLongStateOf(0L) }

    LaunchedEffect(ttsNotice) {
        ttsNotice?.let { notice ->
            Toast.makeText(context, notice, Toast.LENGTH_SHORT).show()
            scamViewModel.clearTtsNotice()
        }
    }

    LaunchedEffect(simulationResultNotice) {
        simulationResultNotice?.let { notice ->
            Toast.makeText(context, notice, Toast.LENGTH_LONG).show()
            familyHelpViewModel.clearNotice()
            navController.popBackStack()
        }
    }

    LaunchedEffect(isCourseCompleted) {
        if (isCourseCompleted) {
            navController.navigate(Screen.PracticeResult.route) {
                popUpTo(Screen.Learning.route)
            }
        }
    }

    val onReturnHome = {
        scamViewModel.stopSpeech()
        hospitalViewModel.stopVoice()
        taxiViewModel.stopVoice()
        learningViewModel.stopVoice()
        familyHelpViewModel.voiceManager.stop()
        directionGuideViewModel.stopVoice()
        mainViewModel.closeAllDialogs()
        navController.navigate(Screen.Home.route) {
            popUpTo(Screen.Home.route) { inclusive = true }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.fillMaxSize()
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(
                    onTimeout = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Splash.route) { inclusive = true }
                        }
                    }
                )
            }

            composable(Screen.Home.route) {
                HomeScreen(
                    userProfile = userProfile,
                    onVoiceClick = { mainViewModel.openVoiceDialog() },
                    onFraudClick = { navController.navigate(Screen.ScamCheck.route) },
                    onLifeHelperClick = { navController.navigate(Screen.LifeHelper.route) },
                    onSettingsClick = { navController.navigate(Screen.Settings.route) }
                )
            }

            composable(Screen.ScamCheck.route) {
                ScamCheckScreen(
                    userProfile = userProfile,
                    inputText = scamInputText,
                    onInputChanged = { scamViewModel.updateInputText(it) },
                    onPasteClick = { scamViewModel.pasteFromClipboard(context) },
                    onStartCheck = {
                        scamViewModel.runAnalysis("貼上訊息", userProfile.voiceSpeed)
                        if (scamViewModel.inputText.value.isNotBlank()) {
                            navController.navigate(Screen.ScamResult.route)
                        }
                    },
                    onPracticeClick = { navController.navigate(Screen.ScamPractice.route) },
                    onHistoryClick = { navController.navigate(Screen.ScamHistory.route) },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.ScamResult.route) {
                scamResult?.let { res ->
                    ScamResultScreen(
                        userProfile = userProfile,
                        result = res,
                        onReplayVoice = { scamViewModel.speakResult(res, userProfile.voiceSpeed) },
                        onRecheck = {
                            scamViewModel.stopSpeech()
                            navController.popBackStack()
                        },
                        onSendToFamilyHelp = {
                            val shareText = scamViewModel.getFormattedShareText(res)
                            familyHelpViewModel.updateDescription(shareText)
                            familyHelpViewModel.resetNewRequestForm()
                            navController.navigate(Screen.FamilyHelpCreate.route)
                        },
                        onShareViaOtherApps = {
                            val shareText = scamViewModel.getFormattedShareText(res)
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            val shareIntent = Intent.createChooser(sendIntent, "分享防詐檢測結果至...")
                            try {
                                context.startActivity(shareIntent)
                            } catch (_: Exception) {
                            }
                        },
                        onReturnHome = onReturnHome
                    )
                } ?: LaunchedEffect(Unit) {
                    navController.popBackStack()
                }
            }

            composable(Screen.ScamPractice.route) {
                ScamPracticeScreen(
                    userProfile = userProfile,
                    onSelectCaseToAnalyze = { caseText ->
                        scamViewModel.updateInputText(caseText)
                        scamViewModel.runAnalysis("案例練習", userProfile.voiceSpeed)
                        navController.navigate(Screen.ScamResult.route)
                    },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.ScamHistory.route) {
                ScamHistoryScreen(
                    userProfile = userProfile,
                    scamLogs = scamLogs,
                    onDeleteLog = { scamViewModel.deleteLog(it) },
                    onClearAllLogs = { scamViewModel.clearAllLogs() },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.LifeHelper.route) {
                LifeHelperScreen(
                    userProfile = userProfile,
                    onNavigateToHospital = {
                        hospitalViewModel.reset()
                        navController.navigate(Screen.Hospital.route)
                    },
                    onNavigateToTaxi = {
                        taxiViewModel.reset()
                        navController.navigate(Screen.Taxi.route)
                    },
                    onNavigateToLearning = {
                        navController.navigate(Screen.Learning.route)
                    },
                    onNavigateToPracticeHistory = {
                        navController.navigate(Screen.PracticeHistory.route)
                    },
                    onNavigateToFamilyHelp = {
                        navController.navigate(Screen.FamilyHelp.route)
                    },
                    onNavigateToDirectionGuide = {
                        directionGuideViewModel.resetGuide()
                        navController.navigate(Screen.DirectionGuide.route)
                    },
                    onDemoClick = { title -> mainViewModel.openDemoDialog(title) },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.Hospital.route) {
                PhoneLearningScreen(
                    lesson = PhoneLesson.HOSPITAL,
                    onExit = { navController.popBackStack() },
                    onReturnHome = onReturnHome,
                    onSpeak = { learningViewModel.speak(it, userProfile.language, userProfile.voiceSpeed) },
                    onError = { _ -> },
                    onCompleted = { errors, hints ->
                        learningViewModel.recordLessonCompleted(PhoneLesson.HOSPITAL, errors, hints)
                    },
                    exitButtonText = "返回"
                )
            }

            composable(Screen.Taxi.route) {
                PhoneLearningScreen(
                    lesson = PhoneLesson.TAXI,
                    onExit = { navController.popBackStack() },
                    onReturnHome = onReturnHome,
                    onSpeak = { learningViewModel.speak(it, userProfile.language, userProfile.voiceSpeed) },
                    onError = { _ -> },
                    onCompleted = { errors, hints ->
                        learningViewModel.recordLessonCompleted(PhoneLesson.TAXI, errors, hints)
                    },
                    exitButtonText = "返回"
                )
            }

            composable(Screen.Learning.route) {
                LearningScreen(
                    userProfile = userProfile,
                    courses = courses,
                    onSelectCourse = { courseId ->
                        learningViewModel.startCourse(courseId)
                        navController.navigate(Screen.LearningDetail.route)
                    },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.LearningDetail.route) {
                selectedCourse?.let { course ->
                    LearningDetailScreen(
                        userProfile = userProfile,
                        course = course,
                        currentStepIndex = currentStepIndex,
                        simulatedChatText = simulatedChatText,
                        hintPrompt = hintPrompt,
                        errorPrompt = errorPrompt,
                        isHintActive = isHintActive,
                        onSelectContact = { learningViewModel.selectContact(it) },
                        onUpdateChatInput = { learningViewModel.updateChatInput(it) },
                        onSendMessage = { learningViewModel.sendMessage() },
                        onPerformAction = { action, value -> learningViewModel.performAction(action, value) },
                        onRequestHint = { learningViewModel.requestHint() },
                        onResetCourse = { learningViewModel.startCourse(course.id) },
                        onReturnToCourseList = {
                            navController.navigate(Screen.Learning.route) {
                                popUpTo(Screen.Learning.route) { inclusive = true }
                            }
                        },
                        onSpeak = { learningViewModel.speak(it, userProfile.language, userProfile.voiceSpeed) },
                        onReturnHome = onReturnHome
                    )
                } ?: LaunchedEffect(Unit) {
                    navController.navigate(Screen.Learning.route)
                }
            }

            composable(Screen.PracticeResult.route) {
                selectedCourse?.let { course ->
                    PracticeResultScreen(
                        userProfile = userProfile,
                        course = course,
                        onRePractice = {
                            learningViewModel.startCourse(course.id)
                            navController.navigate(Screen.LearningDetail.route) {
                                popUpTo(Screen.Learning.route)
                            }
                        },
                        onLearnOther = {
                            navController.navigate(Screen.Learning.route) {
                                popUpTo(Screen.Learning.route) { inclusive = true }
                            }
                        },
                        onReturnHome = onReturnHome
                    )
                } ?: LaunchedEffect(Unit) {
                    navController.navigate(Screen.Learning.route)
                }
            }

            composable(Screen.PracticeHistory.route) {
                PracticeHistoryScreen(
                    userProfile = userProfile,
                    sessions = practiceSessions,
                    courses = courses,
                    onDeleteSession = { learningViewModel.deleteSession(it) },
                    onClearAllSessions = { learningViewModel.clearAllSessions() },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.FamilyHelp.route) {
                FamilyHelpScreen(
                    userProfile = userProfile,
                    helpRequests = helpRequests,
                    familyMembers = familyMembers,
                    onNavigateToCreate = {
                        familyHelpViewModel.resetNewRequestForm()
                        navController.navigate(Screen.FamilyHelpCreate.route)
                    },
                    onNavigateToManageMembers = {
                        navController.navigate(Screen.FamilyMemberManage.route)
                    },
                    onDeleteRequest = { familyHelpViewModel.deleteRequest(it) },
                    onClearAllRequests = { familyHelpViewModel.clearAllRequests() },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.FamilyHelpCreate.route) {
                CreateHelpRequestScreen(
                    userProfile = userProfile,
                    familyMembers = familyMembers,
                    selectedMemberId = selectedMemberId,
                    descriptionText = descriptionText,
                    audioFilePath = audioFilePath,
                    screenshotPath = screenshotPath,
                    isRecording = isRecording,
                    isPlayingAudio = isPlayingAudio,
                    onSelectMember = { familyHelpViewModel.selectMember(it) },
                    onUpdateDescription = { familyHelpViewModel.updateDescription(it) },
                    onStartRecording = { familyHelpViewModel.startRecording(context, false) },
                    onStopRecording = { familyHelpViewModel.stopRecording() },
                    onPlayAudio = { familyHelpViewModel.playAudioPreview(null) },
                    onStopAudio = { familyHelpViewModel.stopAudioPreview() },
                    onSetScreenshotPath = { familyHelpViewModel.setScreenshotPath(it) },
                    onSubmitRequest = { familyHelpViewModel.submitHelpRequest() },
                    onNavigateToManageMembers = {
                        navController.navigate(Screen.FamilyMemberManage.route)
                    },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.FamilyDashboard.route) {
                FamilyDashboardScreen(
                    userProfile = userProfile,
                    helpRequests = helpRequests,
                    familyMembers = familyMembers,
                    onRequestClick = { reqId ->
                        activeRequestId = reqId
                        familyHelpViewModel.resetReplyForm()
                        navController.navigate(Screen.FamilyRequestDetail.route)
                    },
                    onManageMembersClick = {
                        navController.navigate(Screen.FamilyMemberManage.route)
                    },
                    onManageVoiceClick = {
                        navController.navigate(Screen.FamilyVoiceManage.route)
                    },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.FamilyRequestDetail.route) {
                val currentReq = helpRequests.find { it.id == activeRequestId } ?: helpRequests.firstOrNull()
                if (currentReq != null) {
                    FamilyRequestDetailScreen(
                        userProfile = userProfile,
                        request = currentReq,
                        replyText = replyText,
                        replyAudioPath = replyAudioPath,
                        isRecording = isRecording,
                        isPlayingAudio = isPlayingAudio,
                        onUpdateReplyText = { familyHelpViewModel.updateReplyText(it) },
                        onStartRecordingReply = { familyHelpViewModel.startRecording(context, true) },
                        onStopRecordingReply = { familyHelpViewModel.stopRecording() },
                        onPlayAudio = { path -> familyHelpViewModel.playAudioPreview(path) },
                        onStopAudio = { familyHelpViewModel.stopAudioPreview() },
                        onSubmitReply = { familyHelpViewModel.submitFamilyReply(currentReq.id) },
                        onReturnHome = onReturnHome
                    )
                } else {
                    LaunchedEffect(Unit) {
                        navController.popBackStack()
                    }
                }
            }

            composable(Screen.FamilyMemberManage.route) {
                FamilyMemberManageScreen(
                    userProfile = userProfile,
                    familyMembers = familyMembers,
                    onAddMember = { name, rel, phone -> familyHelpViewModel.addFamilyMember(name, rel, phone) },
                    onDeleteMember = { familyHelpViewModel.deleteFamilyMember(it) },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.FamilyVoiceManage.route) {
                FamilyVoiceManageScreen(
                    userProfile = userProfile,
                    voicePrompts = familyVoicePrompts,
                    audioFilePath = replyAudioPath,
                    isRecording = isRecording,
                    isPlayingAudio = isPlayingAudio,
                    onStartRecording = { familyHelpViewModel.startRecording(context, true) },
                    onStopRecording = { familyHelpViewModel.stopRecording() },
                    onPlayAudio = { path -> familyHelpViewModel.playAudioPreview(path) },
                    onSavePrompt = { phrase, path -> familyHelpViewModel.saveVoicePrompt(phrase, path) },
                    onDeletePrompt = { id -> familyHelpViewModel.deleteVoicePrompt(id) },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.DirectionGuide.route) {
                val isSelectingLocations by directionGuideViewModel.isSelectingLocations.collectAsState()
                val isVoicePaused by directionGuideViewModel.isVoicePaused.collectAsState()

                DirectionGuideScreen(
                    userProfile = userProfile,
                    isSelectingLocations = isSelectingLocations,
                    startLocation = startLocation,
                    destination = destination,
                    steps = guideSteps,
                    currentStepIndex = guideStepIndex,
                    showLostDialog = showLostDialog,
                    isVoicePaused = isVoicePaused,
                    onSelectStartLocation = { loc -> directionGuideViewModel.selectStartLocation(loc) },
                    onSelectDestination = { dest -> directionGuideViewModel.selectDestination(dest) },
                    onStartNavigation = { directionGuideViewModel.startNavigation(context, userProfile.vibrationEnabled) },
                    onNextStep = { directionGuideViewModel.nextStep(context, userProfile.vibrationEnabled) },
                    onPreviousStep = { directionGuideViewModel.previousStep(context, userProfile.vibrationEnabled) },
                    onResetGuide = { directionGuideViewModel.resetGuide() },
                    onOpenLostDialog = { directionGuideViewModel.openLostDialog() },
                    onCloseLostDialog = { directionGuideViewModel.closeLostDialog() },
                    onRecalculateFromLostLocation = { newStart -> directionGuideViewModel.recalculateFromLostLocation(newStart, context, userProfile.vibrationEnabled) },
                    onToggleVoicePause = { directionGuideViewModel.toggleVoicePause() },
                    onSpeak = { directionGuideViewModel.speak(it, userProfile.language, userProfile.voiceSpeed) },
                    onReturnHome = onReturnHome
                )
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    userProfile = userProfile,
                    onSaveProfile = { updated -> mainViewModel.updateUserProfile(updated) },
                    onNavigateToFamilyDashboard = { navController.navigate(Screen.FamilyDashboard.route) },
                    onReturnHome = onReturnHome
                )
            }
        }

        if (showVoiceDialog) {
            VoiceDialogScreen(
                userProfile = userProfile,
                voiceState = voiceState,
                recognizedText = recognizedText,
                commandResult = commandResult,
                errorMessage = voiceErrorMessage,
                onStartListening = {
                    mainViewModel.startListening(context, userProfile.language, userProfile.voiceSpeed)
                },
                onStopListening = {
                    mainViewModel.stopListening()
                },
                onProcessRecognizedText = { text ->
                    mainViewModel.processRecognizedText(text, userProfile.language, userProfile.voiceSpeed)
                },
                onConfirmCommand = {
                    mainViewModel.confirmVoiceCommand { route ->
                        when (route) {
                            "hospital" -> {
                                hospitalViewModel.reset()
                                navController.navigate(Screen.Hospital.route)
                            }
                            "taxi" -> {
                                taxiViewModel.reset()
                                navController.navigate(Screen.Taxi.route)
                            }
                            "learning" -> {
                                navController.navigate(Screen.Learning.route)
                            }
                            "practice_history" -> {
                                navController.navigate(Screen.PracticeHistory.route)
                            }
                            "family_help" -> {
                                navController.navigate(Screen.FamilyHelp.route)
                            }
                            "direction_guide" -> {
                                directionGuideViewModel.resetGuide()
                                navController.navigate(Screen.DirectionGuide.route)
                            }
                            else -> navController.navigate(route)
                        }
                    }
                },
                onCancel = {
                    mainViewModel.closeVoiceDialog()
                }
            )
        }

        demoDialogTitle?.let { title ->
            DemoDialog(
                featureTitle = title,
                userProfile = userProfile,
                onDismiss = { mainViewModel.closeDemoDialog() }
            )
        }

        if (showChildDemoDialog) {
            DemoDialog(
                featureTitle = "傳給孩子看 (示範功能)",
                userProfile = userProfile,
                onDismiss = { scamViewModel.closeChildDemoDialog() }
            )
        }
    }
}