# 暖心小助 (WarmConnect)

## 專案介紹
「暖心小助 (WarmConnect)」是一款專為高齡者與銀髮族群設計的高齡友善智慧生活助手 Android App。透過極簡大字體、高對比色彩、雙語語音互動、觸覺振動提示及本機離線運作，協助長輩自主學習手機操作、辨識詐騙訊息、使用生活小幫手與連結家庭照護。

## 開發目的
協助高齡者解決智慧型手機操作門檻高、容易遭受詐騙簡訊危害、以及日常生活中就醫掛號、交通叫車和室內尋路的不便，提升長輩的數位自主性與生活安全感。

## 使用技術
- **語言**：Kotlin
- **UI 框架**：Jetpack Compose & Material 3
- **架構模式**：MVVM (Model-View-ViewModel) + Repository Pattern
- **導覽架構**：Navigation Compose
- **本機資料庫**：Room Database (支援 Migration v1 ~ v7)
- **語音服務**：Android `SpeechRecognizer` (語音辨識) & `TextToSpeech` (語音合成)
- **硬體互動**：`Vibrator` (觸覺振動回饋與方向指引) & `MediaRecorder` / `MediaPlayer` (語音留言)

## 功能介紹
1. **語音操作助手**：支援國語及台語語音辨識與自然語言指令分類，免手動點擊即可直達功能。
2. **防詐安心查系統**：離線分析 11 種詐騙特徵與短網址，支援從 LINE 或簡訊分享文字（`ACTION_SEND`），並提供歷史警示紀錄。
3. **生活小幫手**：
   - **模擬看病掛號**：選擇醫院、科別、確認與預約號碼。
   - **模擬叫車**：選擇起點、目的地、車資與模擬車輛資訊。
   - **手機自主學習中心**：8 大長者必學課程（含 LINE 傳訊、傳照片、視訊、防詐等互動式模擬操作教學）。
   - **醫院方向引導**：8 大院內目的地分步動線引導、平面圖示意與振動方向提示。
4. **家人幫幫我與家屬端**：支援長輩錄製語音、選擇截圖求助；家屬端可進行截圖標註指導 (`AnnotationCanvas`)、文字與真人語音回覆。
5. **個人化設定**：支援稱呼、國台語、字體大小、深淺色主題、語音速度、振動開關、防連點時間調整及期末展示示範資料一鍵載入。

## 系統架構
專案採嚴格的模組化套件管理：
- `data/`：資料庫 Entity、DAO、Repository、規則解析器與語音管理器。
- `ui/theme/`：自定義主題顏色與字體縮放配置。
- `ui/components/`：長者友善共用按鈕 (`SeniorButton`)、卡片 (`SeniorCard`)、進度條與畫布。
- `ui/screens/`：首頁、防詐、掛號、叫車、學習、求助、引導與設定頁面。
- `ui/viewmodel/`：各功能對應之 ViewModel。

## 資料庫設計 (Room)
共包含 11 張基礎與擴充資料表：
- `user_profile`：長輩個人化設定與偏好。
- `task_flow` / `flow_step`：任務流程與教學步驟定義。
- `interaction_event`：操作日誌。
- `scam_check_log`：防詐檢查紀錄 (去敏感化，僅存網域與 Hash)。
- `consent_log`：使用者隱私授權紀錄。
- `practice_session`：自主學習與醫院導航練習紀錄。
- `family_member`：家屬聯絡人清單。
- `help_request`：長輩求助請求與回覆狀態。
- `voice_clip`：語音片段檔。
- `family_voice_prompt`：家人真人語音鼓勵提示。

## 安裝與執行方式
1. 使用 Android Studio 開啟專案根目錄 `WarmConnet`。
2. 連接 Android 實體手機 (建議 Android 8.0 / API 26 以上) 或啟動 Android Emulator。
3. 點擊 Android Studio 上方的 **Run 'app'** (`Shift + F10`) 即可編譯並安裝執行。

## 權限說明
- `RECORD_AUDIO`：用於真實語音辨識、求助語音錄製及家人語音回覆（皆須經使用者明確同意）。
- `VIBRATE`：用於按鍵觸覺回饋與醫院導航方向振動指引。
- 無要求任何網路、相機硬體、聯絡人或定位 GPS 敏感權限。

## 已知限制
1. **純離線模擬**：本專案所有掛號、叫車、家人求助傳送及室內導航均為 App 內本機示範與模擬，不連接真實外部伺服器。
2. **語音辨識環境**：語音辨識服務依賴 Android 裝置內建之 Google Speech Recognition 引擎。
