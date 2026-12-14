package com.example.warmconnet.data.repository

import com.example.warmconnet.data.db.AppDatabase
import com.example.warmconnet.data.db.LearningRecordEntity
import com.example.warmconnet.data.db.PracticeSessionEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

enum class LearningMode {
    LEARN_WITH_ME,   // 互動學習
    TRY_YOURSELF,    // 自己試試看
    QUIZ             // 成果測驗
}

enum class ActionType {
    SELECT_CONTACT,
    TYPE_MESSAGE,
    CLICK_SEND,
    OPEN_ALBUM,
    SELECT_PHOTO,
    CLICK_VIDEO_CALL,
    SELECT_HOSPITAL,
    SELECT_DEPT,
    SELECT_DOCTOR,
    SELECT_TIME,
    ENTER_TAXI_LOC,
    SELECT_VEHICLE_TYPE,
    IDENTIFY_SCAM_SMS,
    SCAN_QR,
    JUDGE_PERMISSION,
    CLICK_CONFIRM_BTN,
    CLICK_SCAN_BTN,
    GENERAL_CLICK,
    CLICK_PHOTO_ICON,
    CLICK_CHAT_INPUT,
    CLICK_SEND_BTN,
    CLICK_START_CALL
}

typealias CourseActionType = ActionType
typealias CourseStepModel = TaskStep
typealias CourseModel = InteractiveCourse

data class TaskStep(
    val stepId: Int,
    val instruction: String,
    val expectedAction: ActionType,
    val expectedValue: String,
    val hintText: String,
    val errorFeedback: String,
    val voiceGuidance: String,
    val stepNumber: Int = stepId,
    val totalSteps: Int = 4,
    val title: String = instruction,
    val hint: String = hintText,
    val actionType: ActionType = expectedAction
)

data class InteractiveCourse(
    val id: Long,
    val title: String,
    val category: String,
    val goal: String,
    val description: String,
    val steps: List<TaskStep>
)


class LearningRepository(private val db: AppDatabase? = null) {

    val allPracticeSessions: Flow<List<PracticeSessionEntity>> = db?.practiceSessionDao()?.getAllSessions() ?: flowOf(emptyList())
    val allLearningRecords: Flow<List<LearningRecordEntity>> = db?.learningRecordDao()?.getAllRecords() ?: flowOf(emptyList())

    suspend fun savePracticeSession(session: PracticeSessionEntity): Long {
        return db?.practiceSessionDao()?.insertSession(session) ?: 0L
    }

    suspend fun saveLearningRecord(record: LearningRecordEntity): Long {
        return db?.learningRecordDao()?.insertRecord(record) ?: 0L
    }

    suspend fun deleteLearningRecord(id: Long) {
        db?.learningRecordDao()?.deleteRecordById(id)
    }

    suspend fun clearAllLearningRecords() {
        db?.learningRecordDao()?.clearAllRecords()
    }

    suspend fun deletePracticeSession(id: Long) {
        db?.practiceSessionDao()?.deleteSessionById(id)
    }

    suspend fun clearAllPracticeSessions() {
        db?.clearAllTables()
    }

    fun getInteractiveCourses(): List<InteractiveCourse> {
        return listOf(
            InteractiveCourse(
                id = 1L,
                title = "1. LINE 傳送訊息",
                category = "通訊社交",
                goal = "學習選擇好友、輸入指定訊息並成功傳送",
                description = "從好友清單選擇聯絡人，進入聊天室輸入文字並點擊傳送",
                steps = listOf(
                    TaskStep(1, "步驟1：請在虛擬手機首頁點擊開啟「LINE」或選擇好友「兒子 (志明)」", ActionType.SELECT_CONTACT, "兒子", "請點擊好友「兒子 (志明)」卡片", "請選擇正確的好友兒子。", "第一步，請點擊選擇好友兒子。", 1, 3, "選擇好友", "點擊兒子", ActionType.SELECT_CONTACT),
                    TaskStep(2, "步驟2：請在聊天室輸入框填寫文字「晚安，您好！」", ActionType.TYPE_MESSAGE, "晚安", "請點擊輸入框填入關心文字", "請輸入指定的關心文字訊息。", "第二步，請在文字輸入框填入關心文字。", 2, 3, "輸入訊息", "填入文字", ActionType.TYPE_MESSAGE),
                    TaskStep(3, "步驟3：請點擊右下角傳送按鈕「➤」完成發送", ActionType.CLICK_SEND_BTN, "send", "請點擊右下角傳送按鈕", "請點擊綠色傳送按鈕。", "第三步，請點擊傳送按鈕發送訊息。", 3, 3, "點擊傳送", "點擊傳送", ActionType.CLICK_SEND_BTN)
                )
            ),
            InteractiveCourse(
                id = 2L,
                title = "2. LINE 傳送照片",
                category = "多媒體分享",
                goal = "學習開啟相簿並選擇照片傳送給親友",
                description = "選擇聊天對象、開啟模擬相簿、選擇照片並發送",
                steps = listOf(
                    TaskStep(1, "步驟1：點擊聊天室聯絡人「女兒 (小美)」", ActionType.SELECT_CONTACT, "女兒", "點擊聯絡人列表中的女兒", "請選擇聯絡人女兒。", "第一步，選擇聯絡人女兒。", 1, 4, "選擇好友", "點擊女兒", ActionType.SELECT_CONTACT),
                    TaskStep(2, "步驟2：點擊聊天室左側加號「＋」圖示開啟多媒體選單", ActionType.CLICK_CHAT_INPUT, "input", "點擊左側加號按鈕", "請點擊加號圖示。", "第二步，點擊加號圖示。", 2, 4, "點擊選單", "點擊加號", ActionType.CLICK_CHAT_INPUT),
                    TaskStep(3, "步驟3：在模擬相簿中選擇照片「🌸 風景」", ActionType.SELECT_PHOTO, "photo", "點擊相片圖示並選擇風景照片", "請點擊風景照片。", "第三步，點擊相片圖示選擇照片。", 3, 4, "選擇照片", "點擊相片", ActionType.SELECT_PHOTO),
                    TaskStep(4, "步驟4：點擊「傳送照片 (1)」完成照片發送", ActionType.CLICK_SEND_BTN, "send", "點擊傳送按鈕發送照片", "請點擊傳送按鈕。", "第四步，點擊傳送按鈕完成照片分享。", 4, 4, "點擊傳送", "傳送照片", ActionType.CLICK_SEND_BTN)
                )
            ),
            InteractiveCourse(
                id = 3L,
                title = "3. LINE 傳送語音訊息",
                category = "多媒體分享",
                goal = "學習使用錄音功能傳送語音訊息",
                description = "選擇聯絡人、按住錄音、預覽並確認傳送語音訊息",
                steps = listOf(
                    TaskStep(1, "步驟1：選擇聊天對象「兒子 (志明)」", ActionType.SELECT_CONTACT, "兒子", "點擊兒子聯絡人", "請選擇兒子。", "第一步，選擇兒子聯絡人。", 1, 4, "選擇好友", "點擊兒子", ActionType.SELECT_CONTACT),
                    TaskStep(2, "步驟2：點擊聊天室右下角「麥克風 🎙️」圖示開始錄音", ActionType.GENERAL_CLICK, "mic", "點擊麥克風圖示", "請點擊麥克風圖示。", "第二步，點擊麥克風圖示錄音。", 2, 4, "開始錄音", "點擊麥克風", ActionType.GENERAL_CLICK),
                    TaskStep(3, "步驟3：點擊「紅色停止 ⏹️」結束錄音並預覽語音", ActionType.GENERAL_CLICK, "stop_mic", "點擊停止錄音按鈕", "請停止錄音。", "第三步，停止錄音並預覽。", 3, 4, "預覽語音", "停止錄音", ActionType.GENERAL_CLICK),
                    TaskStep(4, "步驟4：點擊「傳送語音 📤」按鈕發送語音訊息", ActionType.CLICK_SEND_BTN, "send_voice", "點擊傳送語音按鈕", "請點擊傳送語音。", "第四步，點擊傳送發送語音訊息。", 4, 4, "傳送語音", "點擊傳送", ActionType.CLICK_SEND_BTN)
                )
            ),
            InteractiveCourse(
                id = 4L,
                title = "4. LINE 視訊電話",
                category = "通訊社交",
                goal = "學習發起與接聽視訊通話並掛斷",
                description = "選擇親友並點擊視訊攝影機圖示進行模擬通話",
                steps = listOf(
                    TaskStep(1, "步驟1：選擇通話聯絡人「兒子 (志明)」", ActionType.SELECT_CONTACT, "兒子", "點擊兒子聯絡人", "請選擇聯絡人。", "第一步，選擇通話聯絡人。", 1, 3, "選擇好友", "點擊聯絡人", ActionType.SELECT_CONTACT),
                    TaskStep(2, "步驟2：點擊右上角「攝影機 📹」視訊通話按鈕", ActionType.CLICK_VIDEO_CALL, "video", "點擊攝影機圖示", "請點擊攝影機圖示。", "第二步，點擊攝影機按鈕開始視訊。", 2, 3, "視訊通話", "點擊攝影機", ActionType.CLICK_VIDEO_CALL),
                    TaskStep(3, "步驟3：通話體驗完成後，點擊紅色「掛斷 📞」按鈕", ActionType.CLICK_CONFIRM_BTN, "hang_up", "點擊紅色掛斷按鈕", "請點擊掛斷。", "第三步，點擊掛斷結束通話。", 3, 3, "結束通話", "點擊掛斷", ActionType.CLICK_CONFIRM_BTN)
                )
            ),
            InteractiveCourse(
                id = 5L,
                title = "5. 防詐騙練習",
                category = "安全防護",
                goal = "學習判讀可疑詐騙簡訊並選擇正確處理方式",
                description = "閱讀虛構簡訊並判斷是否為詐騙，學習防詐處理",
                steps = listOf(
                    TaskStep(1, "步驟1：在簡訊收件匣中點擊開啟可疑中獎簡訊", ActionType.GENERAL_CLICK, "open_sms", "點擊簡訊閱讀內容", "請點擊閱讀簡訊。", "第一步，閱讀簡訊。", 1, 4, "閱讀簡訊", "閱讀簡訊", ActionType.GENERAL_CLICK),
                    TaskStep(2, "步驟2：點擊「標記為可疑詐騙簡訊」按鈕", ActionType.IDENTIFY_SCAM_SMS, "SCAM", "點擊標記詐騙按鈕", "請標記該簡訊為詐騙。", "第二步，標記為詐騙簡訊。", 2, 4, "識別詐騙", "標記詐騙", ActionType.IDENTIFY_SCAM_SMS),
                    TaskStep(3, "步驟3：點擊「封鎖號碼並回報 165」", ActionType.CLICK_CONFIRM_BTN, "block_scam", "點擊封鎖並回報", "請點擊封鎖號碼。", "第三步，封鎖號碼並回報。", 3, 4, "封鎖號碼", "點擊封鎖", ActionType.CLICK_CONFIRM_BTN),
                    TaskStep(4, "步驟4：閱讀防詐解析並完成安全檢測體驗", ActionType.CLICK_CONFIRM_BTN, "scam_complete", "閱讀解析並完成體驗", "請完成防護體驗。", "第四步，防詐保護完成。", 4, 4, "處理完成", "完成體驗", ActionType.CLICK_CONFIRM_BTN)
                )
            ),
            InteractiveCourse(
                id = 6L,
                title = "6. QR Code 掃描",
                category = "工具應用",
                goal = "學習開啟掃描器並對準條碼確認安全性",
                description = "開啟模擬掃描器、掃描條碼並檢查網址安全",
                steps = listOf(
                    TaskStep(1, "步驟1：點擊開啟相機與 QR 條碼掃描鏡頭", ActionType.SCAN_QR, "scan", "點擊開啟相機鏡頭", "請開啟相機掃描器。", "第一步，開啟相機鏡頭。", 1, 4, "開啟掃描", "點擊掃描", ActionType.SCAN_QR),
                    TaskStep(2, "步驟2：將條碼對準鏡頭對焦框，點擊「完成條碼掃描」", ActionType.CLICK_SCAN_BTN, "scan_action", "點擊完成條碼對焦", "請對準條碼進行掃描。", "第二步，掃描條碼。", 2, 4, "掃描條碼", "點擊對焦", ActionType.CLICK_SCAN_BTN),
                    TaskStep(3, "步驟3：彈出網址後，點擊「開啟模擬網頁」", ActionType.CLICK_CONFIRM_BTN, "open_browser", "點擊開啟網頁按鈕", "請點擊開啟網頁。", "第三步，開啟模擬網頁。", 3, 4, "開啟網頁", "點擊網頁", ActionType.CLICK_CONFIRM_BTN),
                    TaskStep(4, "步驟4：確認顯示官方標章與安全性無虞", ActionType.CLICK_CONFIRM_BTN, "safe", "確認網站安全標章", "請確認安全認證。", "第四步，確認網址安全。", 4, 4, "確認安全", "安全認證", ActionType.CLICK_CONFIRM_BTN)
                )
            ),
            InteractiveCourse(
                id = 7L,
                title = "7. 手機權限教學",
                category = "基礎操作",
                goal = "學習判讀不同 App 要求的系統權限是否合理",
                description = "判讀手電筒 App 要求讀取聯絡人權限是否合理並拒絕",
                steps = listOf(
                    TaskStep(1, "步驟1：點擊進入設定中的「應用程式與權限」", ActionType.GENERAL_CLICK, "open_settings", "點擊應用程式與權限", "請點擊進入應用程式權限。", "第一步，進入應用程式權限。", 1, 4, "進入權限", "點擊權限", ActionType.GENERAL_CLICK),
                    TaskStep(2, "步驟2：在列表中點擊選擇「大字手電筒 App」", ActionType.GENERAL_CLICK, "select_flashlight", "點擊大字手電筒選項", "請選擇大字手電筒 App。", "第二步，選擇手電筒 App。", 2, 4, "選擇 App", "點擊 App", ActionType.GENERAL_CLICK),
                    TaskStep(3, "步驟3：判讀「讀取聯絡人」不合理，點擊關閉/拒絕權限開關", ActionType.JUDGE_PERMISSION, "DENY", "點擊關閉聯絡人權限開關", "請點擊關閉不合理的聯絡人權限。", "第三步，關閉不合理權限。", 3, 4, "關閉權限", "點擊關閉", ActionType.JUDGE_PERMISSION),
                    TaskStep(4, "步驟4：閱讀隱私防護分析完成安全性設定", ActionType.CLICK_CONFIRM_BTN, "perm_done", "閱讀分析並完成設定", "請完成隱私防護設定。", "第四步，保護個人隱私。", 4, 4, "防護完成", "完成設定", ActionType.CLICK_CONFIRM_BTN)
                )
            ),
            InteractiveCourse(
                id = 8L,
                title = "8. 新增聯絡人",
                category = "基礎操作",
                goal = "學習在通訊錄新增親友姓名與電話",
                description = "進入通訊錄、新增聯絡人、填寫姓名與電話並儲存",
                steps = listOf(
                    TaskStep(1, "步驟1：點擊通訊錄「新增聯絡人 (＋)」按鈕", ActionType.GENERAL_CLICK, "add_contact", "點擊新增聯絡人按鈕", "請點擊新增聯絡人。", "第一步，點擊新增聯絡人。", 1, 4, "新增聯絡人", "點擊新增", ActionType.GENERAL_CLICK),
                    TaskStep(2, "步驟2：點擊「代入範例聯絡人王大明」填寫資料", ActionType.TYPE_MESSAGE, "王大明", "點擊填寫姓名與電話", "請輸入姓名與電話。", "第二步，填寫聯絡人姓名電話。", 2, 4, "輸入資料", "填寫資料", ActionType.TYPE_MESSAGE),
                    TaskStep(3, "步驟3：點擊「儲存聯絡人」按鈕完成儲存", ActionType.CLICK_CONFIRM_BTN, "save_contact", "點擊儲存聯絡人按鈕", "請點擊儲存。", "第三步，點擊儲存聯絡人。", 3, 4, "儲存聯絡人", "點擊儲存", ActionType.CLICK_CONFIRM_BTN),
                    TaskStep(4, "步驟4：在通訊錄列表中確認新聯絡人已建立成功", ActionType.CLICK_CONFIRM_BTN, "contact_done", "確認列表中已含有王大明", "請確認聯絡人建立完成。", "第四步，確認新聯絡人已建立。", 4, 4, "確認建立", "確認聯絡人", ActionType.CLICK_CONFIRM_BTN)
                )
            ),
            InteractiveCourse(
                id = 9L,
                title = "9. 地圖導航",
                category = "交通出行",
                goal = "學習使用地圖搜尋目的地與開始導航",
                description = "輸入目的地、選擇交通方式並啟動模擬導航指引",
                steps = listOf(
                    TaskStep(1, "步驟1：點擊搜尋列搜尋目的地「台大醫院」", ActionType.GENERAL_CLICK, "search_dest", "點擊搜尋目的地欄位", "請點擊搜尋目的地。", "第一步，搜尋目的地台大醫院。", 1, 4, "搜尋目的地", "點擊搜尋", ActionType.GENERAL_CLICK),
                    TaskStep(2, "步驟2：選擇「步行 15 分鐘」路線與導航模式", ActionType.GENERAL_CLICK, "transport", "選擇步行導航模式", "請選擇步行導航。", "第二步，選擇步行模式。", 2, 4, "選擇模式", "選擇步行", ActionType.GENERAL_CLICK),
                    TaskStep(3, "步驟3：點擊「開始導航」按鈕啟動語音指引", ActionType.CLICK_CONFIRM_BTN, "start_nav", "點擊開始導航按鈕", "請點擊開始導航。", "第三步，點擊開始導航。", 3, 4, "開始導航", "點擊導航", ActionType.CLICK_CONFIRM_BTN),
                    TaskStep(4, "步驟4：查看模擬導航指引提示與轉彎訊息", ActionType.CLICK_CONFIRM_BTN, "finish_nav", "查看轉彎與路口提示", "請查看模擬導航指引。", "第四步，體驗導航語音指引。", 4, 4, "體驗指引", "完成體驗", ActionType.CLICK_CONFIRM_BTN)
                )
            )
        )
    }
}
