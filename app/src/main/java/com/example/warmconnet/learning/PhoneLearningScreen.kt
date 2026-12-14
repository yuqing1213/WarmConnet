package com.example.warmconnet.learning

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import android.text.InputType
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import java.io.File
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

/* ═════════════ 課程資料:tasks 的數量就是總步驟數 ═════════════ */

enum class PhoneLesson(val title: String, val app: String, val tasks: List<String>) {
    LINE_TEXT("LINE 傳送訊息", "LINE", listOf(
        "在桌面打開 LINE", "點開「女兒」的聊天室(或用搜尋)", "輸入「我到家了」並傳送")),
    LINE_PHOTO("LINE 傳送照片", "LINE", listOf(
        "在桌面打開 LINE", "點開「女兒」的聊天室(或用搜尋)", "按下方的照片圖示", "選花園的照片", "輸入「花開了」再傳送")),
    LINE_VOICE("LINE 語音訊息", "LINE", listOf(
        "在桌面打開 LINE", "點開「兒子」的聊天室(或用搜尋)", "按右下角的麥克風", "按紅色按鈕開始錄音",
        "說完後按停止", "按試聽", "按傳送")),
    LINE_VIDEO("LINE 視訊通話", "LINE", listOf(
        "在桌面打開 LINE", "點開「女兒」的聊天室(或用搜尋)", "按上方的電話圖示", "選「視訊通話」", "按紅色按鈕掛斷")),
    HOSPITAL("手機掛號", "醫院", listOf(
        "在桌面打開「醫院」", "按「門診掛號」", "輸入科別「心臟內科」", "輸入醫師姓氏「王」",
        "輸入看診日期「12/18」", "輸入姓名「王小明」", "確認掛號")),
    TAXI("手機叫車", "叫車", listOf(
        "在桌面打開「叫車」", "輸入上車地點「溫馨路100號」", "輸入目的地「台大醫院」",
        "選「一般車」", "按確認叫車", "練習取消訂單")),
    FRAUD("防詐騙", "簡訊", listOf(
        "在桌面打開「簡訊」", "找出可疑的簡訊", "點出簡訊裡可疑的網址", "撥打 165 查證", "封鎖這個號碼")),
    QR("QR Code 掃描", "相機", listOf(
        "在桌面打開「相機」", "用手指把 QR Code 拖進框框", "看清楚網址,按「確認打開」")),
    PERMISSION("手機權限", "設定", listOf(
        "在桌面打開「設定」", "搜尋「手電筒」", "進入「權限」", "手電筒需要相機閃光燈,請允許相機", "手電筒不需要聯絡人,請拒絕")),
    CONTACT("新增聯絡人", "電話", listOf(
        "在桌面打開「電話」", "按「新增聯絡人」", "輸入姓名「女兒」", "輸入電話「0912345678」", "按「儲存」")),
    MAP("地圖導航", "地圖", listOf(
        "在桌面打開「地圖」", "輸入目的地「台大醫院」", "選擇「公車」", "按「開始導航」"))
}

class Lab(
    val hint: Boolean, val next: () -> Unit, val wrong: (String) -> Unit, val back: () -> Unit
)

/* ═════════════ 對外只要呼叫這一個畫面 ═════════════ */

@Composable
fun PhoneLearningScreen(
    lesson: PhoneLesson,
    onExit: () -> Unit,
    onReturnHome: () -> Unit = {},
    onSpeak: (String) -> Unit = {},
    onError: (String) -> Unit = {},
    onCompleted: (errors: Int, hints: Int) -> Unit = { _, _ -> },
    exitButtonText: String = "課程清單",
    modifier: Modifier = Modifier
) {
    var step by rememberSaveable(lesson) { mutableStateOf(0) }
    var errors by rememberSaveable(lesson) { mutableStateOf(0) }
    var hints by rememberSaveable(lesson) { mutableStateOf(0) }
    var hint by rememberSaveable(lesson) { mutableStateOf(false) }
    var reported by rememberSaveable(lesson) { mutableStateOf(false) }
    var message by remember(lesson) { mutableStateOf("") }

    val total = lesson.tasks.size
    val done = step >= total
    val task = if (done) "完成了,做得很好!" else lesson.tasks[step]

    LaunchedEffect(lesson, step) {
        onSpeak(task)
        if (done && !reported) {
            reported = true
            onCompleted(errors, hints)
        }
    }

    fun back() { message = ""; hint = false; if (step > 0) step-- }

    val lab = remember(hint, step) {
        Lab(
            hint = hint,
            next = { message = ""; hint = false; step++ },
            wrong = { message = it; errors++; onError(it) },
            back = { back() }
        )
    }
    fun home() { message = ""; hint = false; step = 0 }
    fun restart() { home(); errors = 0; hints = 0; reported = false }

    if (done) {
        Dialog(onDismissRequest = {}) {
            Column(
                Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(24.dp)).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("🎉 練習完成！", fontSize = 28.sp, color = Color.Black)
                Text("錯誤 $errors 次　提示 $hints 次", fontSize = 18.sp, color = Color.DarkGray)
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = onExit,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE65100), contentColor = Color.White),
                    modifier = Modifier.fillMaxWidth().height(72.dp)
                ) { Text("結束練習", fontSize = 26.sp) }
                TextButton(onClick = { restart() }) { Text("再練習一次", fontSize = 18.sp, color = Color.Black) }
            }
        }
    }

    // 系統返回鍵:先回模擬手機的上一頁,在桌面時才離開課程
    BackHandler { if (step > 0 && !done) back() else onExit() }

    Column(modifier.fillMaxSize().imePadding().padding(8.dp)) {
        Text(
            "${lesson.title}　${minOf(step + 1, total)} / $total",
            fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "📌 $task", fontSize = 20.sp, fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(vertical = 4.dp)
        )

        Column(
            Modifier.weight(1f).fillMaxWidth()
                .clip(RoundedCornerShape(28.dp)).background(Color.Black).padding(6.dp)
                .clip(RoundedCornerShape(22.dp)).background(Color.White)
        ) {
            Row(
                Modifier.fillMaxWidth().background(Color(0xFF202124)).padding(horizontal = 16.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val time = remember { SimpleDateFormat("HH:mm", Locale.TAIWAN).format(Date()) }
                PText(time, 12.sp, Color.White)
                PText("模擬練習  📶 🔋", 12.sp, Color.White)
            }
            Box(Modifier.weight(1f).fillMaxWidth()) {
                key(lesson, step) {
                    when {
                        done -> Done(errors, hints) { restart() }
                        step == 0 -> Desktop(lesson.app, lab)
                        else -> when (lesson) {
                            PhoneLesson.LINE_TEXT -> LineText(step, lab)
                            PhoneLesson.LINE_PHOTO -> LinePhoto(step, lab)
                            PhoneLesson.LINE_VOICE -> LineVoice(step, lab)
                            PhoneLesson.LINE_VIDEO -> LineVideo(step, lab)
                            PhoneLesson.HOSPITAL -> Hospital(step, lab)
                            PhoneLesson.TAXI -> Taxi(step, lab)
                            PhoneLesson.FRAUD -> Fraud(step, lab)
                            PhoneLesson.QR -> Qr(step, lab)
                            PhoneLesson.PERMISSION -> Permission(step, lab)
                            PhoneLesson.CONTACT -> ContactLesson(step, lab)
                            PhoneLesson.MAP -> MapLesson(step, lab)
                        }
                    }
                }
                if (message.isNotEmpty()) PText(
                    message, 16.sp,
                    modifier = Modifier.align(Alignment.TopCenter).padding(8.dp)
                        .background(Color(0xFFFFF3C4), RoundedCornerShape(12.dp))
                        .clickable { message = "" }.padding(10.dp)
                )
            }
            Row(Modifier.fillMaxWidth().background(Color(0xFFEDEDED))) {
                NavKey("◀ 返回") { if (!done) back() }
                NavKey("● 首頁") { if (!done) home() }
            }
        }

        if (done) {
            Button(
                onClick = onExit,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp).heightIn(min = 56.dp)
            ) { Text("結束練習", fontSize = 22.sp) }
        } else {
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BigControl("再聽一次") { onSpeak(task) }
                BigControl("給我提示") { if (!hint) { hint = true; hints++ } }
                BigControl("重新練習") { restart() }
            }
            Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BigControl(exitButtonText) { onExit() }
                BigControl("回客廳") { onReturnHome() }
            }
        }
    }
}

/* ═════════════ 打字輸入(原生 EditText,支援注音組字) ═════════════ */

private fun norm(s: String) = Normalizer.normalize(s, Normalizer.Form.NFKC)
    .replace("臺", "台").filterNot { it.isWhitespace() }.trimEnd('。', '!', '.').lowercase()

/** 按下按鈕(或鍵盤的送出鍵)才判定,打字途中不干擾 */
@Composable
private fun TypeBox(
    placeholder: String,
    button: String,
    highlight: Boolean,
    number: Boolean = false,
    leading: @Composable RowScope.() -> Unit = {},
    trailing: @Composable RowScope.() -> Unit = {},
    onSubmit: (String) -> Unit
) {
    var field by remember { mutableStateOf<EditText?>(null) }
    val latest by rememberUpdatedState(onSubmit)

    fun hideKeyboard() {
        field?.let {
            val imm = it.context.getSystemService(Context.INPUT_METHOD_SERVICE)
                as InputMethodManager
            imm.hideSoftInputFromWindow(it.windowToken, 0)
            it.clearFocus()
        }
    }
    val submit: (String) -> Unit = { hideKeyboard(); latest(it) }
    DisposableEffect(Unit) { onDispose { hideKeyboard() } }

    Row(
        Modifier.fillMaxWidth().background(Color.White).hint(highlight).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        leading()
        key(placeholder) {
            AndroidView(
                modifier = Modifier.weight(1f),
                factory = { context ->
                    EditText(context).apply {
                        setHint(placeholder)
                        textSize = 18f
                        setTextColor(android.graphics.Color.BLACK)
                        setHintTextColor(android.graphics.Color.GRAY)
                        setSingleLine(true)
                        inputType = if (number) InputType.TYPE_CLASS_PHONE else InputType.TYPE_CLASS_TEXT
                        imeOptions = EditorInfo.IME_ACTION_DONE
                        setOnEditorActionListener { v, action, _ ->
                            if (action == EditorInfo.IME_ACTION_DONE) {
                                submit(v.text.toString()); true
                            } else false
                        }
                        field = this
                    }
                }
            )
        }
        Button(
            onClick = { submit(field?.text?.toString().orEmpty()) },
            contentPadding = PaddingValues(horizontal = 12.dp)
        ) { Text(button) }
        trailing()
    }
}

/** 一整頁「請自己輸入」的畫面 */
@Composable
private fun InputPage(
    bar: String, color: Color, info: String, placeholder: String, button: String,
    expected: String, lab: Lab, number: Boolean = false
) {
    Column(Modifier.fillMaxSize()) {
        TitleBar(bar, color)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(8.dp)) {
            PText(info, 17.sp, modifier = Modifier.padding(bottom = 8.dp))
            TypeBox(placeholder, button, lab.hint, number) {
                if (norm(it) == norm(expected)) lab.next()
                else lab.wrong("再試一次,請輸入「$expected」")
            }
        }
    }
}

/* ═════════════ 共用小元件 ═════════════ */

private fun Modifier.hint(on: Boolean): Modifier =
    if (on) border(4.dp, Color(0xFFFF8F00), RoundedCornerShape(12.dp)) else this

@Composable
private fun PText(
    text: String, size: TextUnit = 18.sp, color: Color = Color(0xFF1B1B1B),
    modifier: Modifier = Modifier,
    bold: Boolean = false
) = Text(
    text, modifier = modifier, color = color, fontSize = size,
    fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
    textAlign = TextAlign.Center
)

@Composable
private fun RowScope.NavKey(label: String, onClick: () -> Unit) {
    Box(Modifier.weight(1f).heightIn(min = 40.dp).clickable(onClick = onClick), Alignment.Center) {
        PText(label, 15.sp)
    }
}

@Composable
private fun TitleBar(title: String, color: Color) {
    Box(Modifier.fillMaxWidth().background(color).padding(10.dp), Alignment.Center) {
        PText(title, 18.sp, Color.White, bold = true)
    }
}

@Composable
private fun Item(text: String, highlight: Boolean = false, onClick: () -> Unit) {
    PText(
        text, 18.sp,
        modifier = Modifier.fillMaxWidth().padding(6.dp)
            .background(Color(0xFFF1F3F4), RoundedCornerShape(12.dp))
            .hint(highlight).clickable(onClick = onClick).padding(14.dp)
    )
}

@Composable
private fun Page(bar: String, color: Color, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxSize()) {
        TitleBar(bar, color)
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content
        )
    }
}

@Composable
private fun Desktop(target: String, lab: Lab) {
    val apps = listOf(
        "📞" to "電話", "💬" to "LINE", "📷" to "相機", "🖼️" to "相簿", "⚙️" to "設定",
        "🗺️" to "地圖", "🌐" to "瀏覽器", "✉️" to "簡訊", "🏥" to "醫院", "🚕" to "叫車"
    )
    Column(
        Modifier.fillMaxSize().background(Color(0xFF3B5B75))
            .verticalScroll(rememberScrollState()).padding(4.dp)
    ) {
        apps.chunked(4).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                row.forEach { (icon, name) ->
                    Column(
                        Modifier.weight(1f).hint(lab.hint && name == target)
                            .clickable { if (name == target) lab.next() else lab.wrong("這是「$name」,請找「$target」") }
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        PText(icon, 30.sp)
                        PText(name, 14.sp, Color.White)
                    }
                }
                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun Done(errors: Int, hints: Int, onRestart: () -> Unit) {
    Page("練習完成", Color(0xFF2E7D32)) {
        PText("🎉", 56.sp)
        PText(if (errors == 0 && hints == 0) "全部自己完成,太棒了!" else "完成了,多練幾次會更順手", 20.sp)
        PText("錯誤 $errors 次　提示 $hints 次", 17.sp)
        Item("再練習一次", onClick = onRestart)
    }
}

/* ═════════════ LINE 四課 ═════════════ */

@Composable
private fun LineIcon(
    kind: String, highlight: Boolean = false, tint: Color = Color(0xFF1B1B1B), onClick: () -> Unit
) {
    Box(Modifier.size(38.dp).hint(highlight).clickable(onClick = onClick), Alignment.Center) {
        Canvas(Modifier.size(24.dp)) {
            val w = size.width
            val line = Stroke(width = w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            fun at(x: Float, y: Float) = Offset(w * x, w * y)
            fun seg(x1: Float, y1: Float, x2: Float, y2: Float) =
                drawLine(tint, at(x1, y1), at(x2, y2), line.width, StrokeCap.Round)
            fun box(x: Float, y: Float, bw: Float, bh: Float, r: Float = 0.08f) =
                drawRoundRect(tint, at(x, y), Size(w * bw, w * bh), CornerRadius(w * r), style = line)
            fun ring(x: Float, y: Float, r: Float) = drawCircle(tint, w * r, at(x, y), style = line)

            when (kind) {
                "call" -> drawPath(Path().apply {
                    moveTo(w * 0.27f, w * 0.12f)
                    lineTo(w * 0.42f, w * 0.34f)
                    lineTo(w * 0.33f, w * 0.43f)
                    quadraticTo(w * 0.42f, w * 0.60f, w * 0.58f, w * 0.68f)
                    lineTo(w * 0.67f, w * 0.59f)
                    lineTo(w * 0.88f, w * 0.73f)
                    quadraticTo(w * 0.80f, w * 0.92f, w * 0.64f, w * 0.88f)
                    quadraticTo(w * 0.20f, w * 0.74f, w * 0.12f, w * 0.34f)
                    quadraticTo(w * 0.12f, w * 0.18f, w * 0.27f, w * 0.12f)
                    close()
                }, tint, style = line)
                "video" -> {
                    box(0.08f, 0.26f, 0.56f, 0.48f)
                    seg(0.66f, 0.44f, 0.92f, 0.30f)
                    seg(0.92f, 0.30f, 0.92f, 0.70f)
                    seg(0.92f, 0.70f, 0.66f, 0.56f)
                }
                "mic" -> {
                    box(0.37f, 0.08f, 0.26f, 0.50f, 0.13f)
                    drawArc(tint, 0f, 180f, false, at(0.24f, 0.22f), Size(w * 0.52f, w * 0.52f), style = line)
                    seg(0.50f, 0.76f, 0.50f, 0.92f)
                }
                "camera" -> {
                    box(0.08f, 0.24f, 0.84f, 0.60f)
                    ring(0.50f, 0.54f, 0.16f)
                }
                "photo" -> {
                    box(0.10f, 0.16f, 0.80f, 0.68f)
                    seg(0.14f, 0.72f, 0.40f, 0.46f)
                    seg(0.40f, 0.46f, 0.60f, 0.66f)
                    seg(0.60f, 0.66f, 0.72f, 0.56f)
                    seg(0.72f, 0.56f, 0.88f, 0.72f)
                }
                "search" -> {
                    ring(0.42f, 0.42f, 0.28f)
                    seg(0.63f, 0.63f, 0.88f, 0.88f)
                }
                "menu" -> {
                    seg(0.12f, 0.26f, 0.88f, 0.26f)
                    seg(0.12f, 0.50f, 0.88f, 0.50f)
                    seg(0.12f, 0.74f, 0.88f, 0.74f)
                }
                "plus" -> {
                    seg(0.50f, 0.14f, 0.50f, 0.86f)
                    seg(0.14f, 0.50f, 0.86f, 0.50f)
                }
            }
        }
    }
}

private data class Room(
    val icon: String, val name: String, val last: String, val time: String, val unread: Int = 0
)

/** 聊天列表:可直接點聊天室,也可以用搜尋 */
@Composable
private fun ChatList(target: String, lab: Lab) {
    var query by rememberSaveable(target) { mutableStateOf("") }
    val rooms = listOf(
        Room("👧", "女兒", "到家跟我說一聲", "下午6:30", 1),
        Room("👴", "老王", "明天公園見", "下午6:08"),
        Room("👨‍👩‍👧", "幸福一家人 (4)", "週末回去吃飯", "下午2:28"),
        Room("👦", "兒子", "媽,最近好嗎?", "上午10:59", 2),
        Room("🏘️", "里長辦公室", "本週健康講座通知", "昨天")
    )
    val shown = rooms.filter { norm(it.name).contains(norm(query)) }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            PText(
                "聊天", 16.sp, Color.White,
                Modifier.background(Color(0xFF1B1B1B), RoundedCornerShape(20.dp)).padding(horizontal = 14.dp, vertical = 4.dp)
            )
            PText("好友", 16.sp, modifier = Modifier.padding(horizontal = 10.dp).clickable { lab.wrong("這次從「聊天」找就可以了") })
            Spacer(Modifier.weight(1f))
            LineIcon("plus") { lab.wrong("不用新增,聊天室已經在下面了") }
        }
        TypeBox("搜尋", "搜尋", false) { query = it.trim() }

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            if (shown.isEmpty()) Item("找不到,按這裡顯示全部聊天") { query = "" }
            shown.forEach { room ->
                Row(
                    Modifier.fillMaxWidth()
                        .hint(lab.hint && room.name == target)
                        .clickable {
                            if (room.name == target) lab.next()
                            else lab.wrong("這是${room.name},請找「$target」")
                        }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(46.dp).clip(CircleShape).background(Color(0xFFECEFF1)), Alignment.Center) {
                        PText(room.icon, 22.sp)
                    }
                    Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                        Text(room.name, color = Color(0xFF1B1B1B), fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text(room.last, color = Color.Gray, fontSize = 13.sp, maxLines = 1)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        PText(room.time, 11.sp, Color.Gray)
                        if (room.unread > 0) PText(
                            "${room.unread}", 12.sp, Color.White,
                            Modifier.background(Color(0xFF06C755), CircleShape).padding(horizontal = 7.dp)
                        )
                    }
                }
            }
        }

        Row(Modifier.fillMaxWidth().background(Color(0xFFF7F7F7)).padding(vertical = 4.dp)) {
            listOf("主頁", "聊天", "逛逛", "TODAY", "錢包").forEach { tab ->
                PText(
                    tab, 12.sp, if (tab == "聊天") Color(0xFF1B1B1B) else Color.Gray,
                    Modifier.weight(1f).clickable { if (tab != "聊天") lab.wrong("請留在「聊天」") }.padding(4.dp)
                )
            }
        }
    }
}

/**
 * 聊天室。focus 指定提示要框哪個元件:input / photo / mic / call
 * panel 顯示在最下方(錄音面板、通話選單)
 */
@Composable
private fun Chat(
    who: String,
    incoming: String,
    lab: Lab,
    focus: String = "",
    onPhoto: () -> Unit = { lab.wrong("這一課不需要傳照片") },
    onMic: () -> Unit = { lab.wrong("這一課不需要錄音") },
    onCall: () -> Unit = { lab.wrong("這一課不需要打電話") },
    onSend: (String) -> Unit = { lab.wrong("這一步不用打字") },
    panel: @Composable ColumnScope.() -> Unit = {}
) {
    Column(Modifier.fillMaxSize().background(Color(0xFF8CABD9))) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            PText("‹", 30.sp, modifier = Modifier.clickable { lab.back() }.padding(horizontal = 10.dp))
            Text(
                who, color = Color(0xFF1B1B1B), fontSize = 18.sp, fontWeight = FontWeight.Bold,
                maxLines = 1, modifier = Modifier.weight(1f)
            )
            LineIcon("search") { lab.wrong("這一課不需要搜尋訊息") }
            LineIcon("call", lab.hint && focus == "call") { onCall() }
            LineIcon("menu") { lab.wrong("這一課不需要打開選單") }
        }
        Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(10.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                PText(if (who == "兒子") "👦" else "👧", 26.sp)
                Spacer(Modifier.width(6.dp))
                PText(incoming, 17.sp, modifier = Modifier.background(Color.White, RoundedCornerShape(18.dp)).padding(12.dp))
            }
        }
        TypeBox(
            placeholder = "Aa",
            button = "➤",
            highlight = lab.hint && focus == "input",
            leading = {
                LineIcon("plus") { lab.wrong("這一課不需要按「＋」") }
                LineIcon("camera") { lab.wrong("相機是拍新照片用的") }
                LineIcon("photo", lab.hint && focus == "photo") { onPhoto() }
            },
            trailing = { LineIcon("mic", lab.hint && focus == "mic") { onMic() } },
            onSubmit = onSend
        )
        panel()
    }
}

@Composable
private fun LineText(step: Int, lab: Lab) {
    if (step == 1) ChatList("女兒", lab)
    else Chat("女兒", "媽,到家了嗎?", lab, focus = "input", onSend = {
        if (norm(it) == norm("我到家了")) lab.next() else lab.wrong("請輸入「我到家了」再按傳送")
    })
}

@Composable
private fun LinePhoto(step: Int, lab: Lab) {
    when (step) {
        1 -> ChatList("女兒", lab)
        2 -> Chat("女兒", "可以傳花園的照片給我嗎?", lab, focus = "photo", onPhoto = lab.next)
        3 -> Page("相簿", LineColor) {
            listOf("👨‍👩‍👧 全家福", "🐱 貓咪", "🌷 花園", "🍲 晚餐", "🌊 海邊", "🎂 蛋糕").forEach {
                Item(it, lab.hint && it.endsWith("花園")) {
                    if (it.endsWith("花園")) lab.next() else lab.wrong("請找花園的照片")
                }
            }
        }
        else -> Column(Modifier.fillMaxSize()) {
            TitleBar("照片預覽", Color.Black)
            Box(Modifier.weight(1f).fillMaxWidth().background(Color.Black), Alignment.Center) { PText("🌷", 72.sp) }
            TypeBox("加上一句話", "傳送 ➤", lab.hint) {
                if (norm(it) == norm("花開了")) lab.next() else lab.wrong("請輸入「花開了」")
            }
        }
    }
}

@Composable
private fun RecordPanel(label: String, button: String, color: Color, highlight: Boolean, onClick: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().background(Color.White).padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        PText(label, 15.sp, Color.Gray)
        Box(
            Modifier.padding(top = 4.dp).hint(highlight).clickable(onClick = onClick).padding(4.dp)
                .size(72.dp).clip(CircleShape).background(color),
            Alignment.Center
        ) { PText(button, 18.sp, Color.White) }
    }
}

@Suppress("DEPRECATION")
@Composable
private fun LineVoice(step: Int, lab: Lab) {
    val context = LocalContext.current
    val file = remember { File(context.cacheDir, "practice_voice.m4a") }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }
    var hasAudio by rememberSaveable { mutableStateOf(false) }

    /** 停止失敗(例如模擬器沒收到聲音)也不能卡住流程 */
    fun stopRecording() {
        val r = recorder ?: return
        recorder = null
        hasAudio = runCatching { r.stop() }.isSuccess
        runCatching { r.release() }
    }

    fun startRecording() {
        hasAudio = false
        recorder = runCatching {
            val r = if (Build.VERSION.SDK_INT >= 31) MediaRecorder(context) else MediaRecorder()
            try {
                r.setAudioSource(MediaRecorder.AudioSource.MIC)
                r.setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                r.setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                r.setOutputFile(file.absolutePath)
                r.prepare()
                r.start()
                r
            } catch (e: Exception) {
                r.release()
                throw e
            }
        }.getOrNull()
        lab.next() // 不能錄音時,改用模擬錄音繼續練習
    }

    val ask = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) startRecording() else lab.next()
    }

    LaunchedEffect(step) { if (step != 4) stopRecording() }
    DisposableEffect(Unit) {
        onDispose {
            stopRecording()
            player?.release()
        }
    }

    if (step == 1) ChatList("兒子", lab)
    else Chat("兒子", "媽,錄一段話給我聽吧!", lab, focus = if (step == 2) "mic" else "",
        onMic = { if (step == 2) lab.next() }
    ) {
        when (step) {
            3 -> RecordPanel("按一下開始錄音", "錄音", Color(0xFFE53935), lab.hint) {
                val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                    PackageManager.PERMISSION_GRANTED
                if (granted) startRecording() else ask.launch(Manifest.permission.RECORD_AUDIO)
            }
            4 -> RecordPanel("錄音中…", "■ 停止", Color(0xFFE53935), lab.hint) {
                stopRecording()
                lab.next()
            }
            5 -> RecordPanel(
                if (hasAudio) "錄好了,先聽聽看" else "沒收到聲音,改用模擬錄音",
                "▶ 試聽", Color(0xFF546E7A), lab.hint
            ) {
                if (hasAudio) {
                    player?.release()
                    player = runCatching {
                        MediaPlayer().apply { setDataSource(file.absolutePath); prepare(); start() }
                    }.getOrNull()
                }
                lab.next()
            }
            else -> RecordPanel("確定要傳出去嗎?", "傳送", Color(0xFF06C755), lab.hint) { lab.next() }
        }
    }
}

@Composable
private fun LineVideo(step: Int, lab: Lab) {
    when (step) {
        1 -> ChatList("女兒", lab)
        2, 3 -> Chat(
            "女兒", "有空視訊嗎?", lab,
            focus = if (step == 2) "call" else "",
            onCall = { if (step == 2) lab.next() }
        ) {
            if (step == 3) Row(
                Modifier.fillMaxWidth().background(Color.White).padding(10.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LineIcon("call") { lab.wrong("這是語音通話,看不到畫面") }
                    PText("語音通話", 15.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    LineIcon("video", lab.hint) { lab.next() }
                    PText("視訊通話", 15.sp)
                }
            }
        }
        else -> Column(
            Modifier.fillMaxSize().background(Color(0xFF37474F)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            PText("視訊通話中(模擬)", 18.sp, Color.White)
            PText("👧", 72.sp)
            PText(
                "掛斷", 20.sp, Color.White,
                Modifier.background(Color(0xFFD32F2F), RoundedCornerShape(30.dp))
                    .hint(lab.hint).clickable { lab.next() }.padding(18.dp)
            )
        }
    }
}

private val LineColor = Color(0xFF273246)

/* ═════════════ 掛號 ═════════════ */

@Composable
private fun Hospital(step: Int, lab: Lab) {
    val c = Color(0xFFC62828)
    when (step) {
        1 -> Page("示範醫院", c) {
            Item("看診進度") { lab.wrong("我們要掛號,請按「門診掛號」") }
            Item("門診掛號", lab.hint) { lab.next() }
            Item("預約查詢") { lab.wrong("我們要掛號,請按「門診掛號」") }
        }
        2 -> InputPage("選擇科別", c, "有:家庭醫學科、心臟內科、眼科", "輸入科別", "查詢", "心臟內科", lab)
        3 -> InputPage("搜尋醫師", c, "心臟內科:王醫師、李醫師", "輸入醫師姓氏", "查詢", "王", lab)
        4 -> InputPage("看診日期", c, "王醫師上午門診:12/18、12/21", "例如 1/5", "下一頁", "12/18", lab)
        5 -> InputPage("病人資料", c, "練習用假資料,請勿輸入真實個資", "輸入姓名", "送出", "王小明", lab)
        else -> Page("確認掛號", c) {
            PText("心臟內科　王醫師\n12/18 上午\n王小明", 20.sp)
            Item("確認掛號", lab.hint) { lab.next() }
        }
    }
}

/* ═════════════ 叫車 ═════════════ */

@Composable
private fun Taxi(step: Int, lab: Lab) {
    val c = Color(0xFFE65100)
    val map = "🗺️　📍\n— — 模擬地圖 — —"
    when (step) {
        1 -> InputPage("叫車", c, "$map\n從哪裡上車?", "輸入上車地點", "確定", "溫馨路100號", lab)
        2 -> InputPage("叫車", c, "$map\n上車:溫馨路100號\n要去哪裡?", "輸入目的地", "搜尋", "台大醫院", lab)
        3 -> Page("選擇車型", c) {
            PText("溫馨路100號 → 台大醫院", 17.sp)
            Item("🚗 一般車　約 180 元", lab.hint) { lab.next() }
            Item("🚙 大型車　約 320 元") { lab.wrong("這次練習請選「一般車」") }
        }
        4 -> Page("確認叫車", c) {
            PText("一般車　約 180 元\n溫馨路100號 → 台大醫院", 18.sp)
            Item("確認叫車", lab.hint) { lab.next() }
        }
        else -> Page("司機前往中", c) {
            PText("$map\n🚕 約 5 分鐘到達(模擬)", 18.sp)
            Item("取消訂單", lab.hint) { lab.next() }
        }
    }
}

/* ═════════════ 防詐騙 ═════════════ */

@Composable
private fun Fraud(step: Int, lab: Lab) {
    val c = Color(0xFF00695C)
    when (step) {
        1 -> Page("簡訊", c) {
            val real = "0900-000-000:包裹地址錯誤,今日不處理將退回"
            listOf("女兒:晚上回家吃飯", real, "診所:提醒您明天 10 點回診").forEach {
                Item(it, lab.hint && it == real) {
                    if (it == real) lab.next() else lab.wrong("這則沒有催促或奇怪連結,再找找看")
                }
            }
        }
        2 -> Page("0900-000-000", c) {
            Item("您的包裹地址錯誤。") { lab.wrong("這句有問題,但請點出網址") }
            Item("今日不處理將退回!") { lab.wrong("催促是警訊,但請點出網址") }
            Item("http://post-tw.example.top/pay", lab.hint) { lab.next() }
        }
        3 -> InputPage("電話撥號", c, "不要點連結!打反詐騙專線查證(模擬,不會撥出)",
            "輸入電話號碼", "撥打", "165", lab, number = true)
        else -> Page("0900-000-000", c) {
            Item("回覆訊息") { lab.wrong("不要回覆可疑號碼") }
            Item("封鎖並刪除", lab.hint) { lab.next() }
        }
    }
}

/* ═════════════ QR Code ═════════════ */

@Composable
private fun FakeQr(modifier: Modifier) {
    // 練習用圖案,不是可解碼的真 QR Code
    Canvas(modifier.background(Color.White).padding(6.dp)) {
        val n = 11
        val cell = size.width / n
        for (x in 0 until n) for (y in 0 until n) {
            val corner = (x < 3 && y < 3) || (x > 7 && y < 3) || (x < 3 && y > 7)
            if (corner || (x * 7 + y * 5 + x * y) % 3 == 0) {
                drawRect(Color.Black, Offset(x * cell, y * cell), Size(cell, cell))
            }
        }
    }
}

@Composable
private fun Qr(step: Int, lab: Lab) {
    val c = Color(0xFF1565C0)
    val now by rememberUpdatedState(lab)
    when (step) {
        1 -> {
            val d = LocalDensity.current
            val start = with(d) { Offset(-80.dp.toPx(), 90.dp.toPx()) }
            val near = with(d) { 30.dp.toPx() }
            var pos by remember { mutableStateOf(start) }
            Box(Modifier.fillMaxSize().background(Color(0xFF303030)), Alignment.Center) {
                Box(Modifier.size(130.dp).border(4.dp, if (lab.hint) Color(0xFFFF8F00) else Color.White))
                FakeQr(
                    Modifier.offset { IntOffset(pos.x.roundToInt(), pos.y.roundToInt()) }
                        .size(90.dp)
                        .pointerInput(Unit) {
                            detectDragGestures(onDragEnd = {
                                if (abs(pos.x) < near && abs(pos.y) < near) now.next()
                                else now.wrong("再靠近框框中間一點")
                            }) { change, drag -> change.consume(); pos += drag }
                        }
                )
                PText("⚡ 閃光燈", 14.sp, Color.White, Modifier.align(Alignment.TopStart).padding(8.dp))
            }
        }
        else -> Page("掃描結果", c) {
            PText("偵測到網址(模擬)", 17.sp)
            PText("https://health.example.tw/event", 18.sp, modifier = Modifier.padding(vertical = 10.dp))
            Item("確認打開", lab.hint) { lab.next() }
            Item("取消") { lab.wrong("這是海報上的正確網址,可以打開") }
        }
    }
}

/* ═════════════ 權限 ═════════════ */

@Composable
private fun Permission(step: Int, lab: Lab) {
    val c = Color(0xFF455A64)
    when (step) {
        1 -> InputPage("設定", c, "搜尋要調整的 App", "搜尋設定", "搜尋", "手電筒", lab)
        2 -> Page("應用程式資訊:手電筒", c) {
            Item("通知") { lab.wrong("請進入「權限」") }
            Item("權限", lab.hint) { lab.next() }
            Item("儲存空間") { lab.wrong("請進入「權限」") }
        }
        3 -> Page("手電筒的權限:相機", c) {
            PText("要允許使用相機(閃光燈)嗎?", 18.sp)
            Item("允許", lab.hint) { lab.next() }
            Item("不允許") { lab.wrong("沒有相機權限,閃光燈可能無法開啟") }
        }
        else -> Page("手電筒的權限:聯絡人", c) {
            PText("要允許讀取聯絡人嗎?", 18.sp)
            Item("允許") { lab.wrong("手電筒不需要知道您的聯絡人") }
            Item("不允許", lab.hint) { lab.next() }
        }
    }
}

/* ═════════════ 新增聯絡人 ═════════════ */

@Composable
private fun ContactLesson(step: Int, lab: Lab) {
    val c = Color(0xFF388E3C)
    when (step) {
        1 -> Page("電話通訊錄", c) {
            Item("＋ 新增聯絡人", lab.hint) { lab.next() }
            Item("👴 老王") { lab.wrong("請按「新增聯絡人」") }
        }
        2 -> InputPage("聯絡人姓名", c, "請輸入要新增的聯絡人姓名", "輸入姓名", "下一頁", "女兒", lab)
        else -> InputPage("聯絡人電話", c, "請輸入聯絡人電話號碼", "輸入電話", "儲存", "0912345678", lab, number = true)
    }
}

/* ═════════════ 地圖導航 ═════════════ */

@Composable
private fun MapLesson(step: Int, lab: Lab) {
    val c = Color(0xFF1976D2)
    when (step) {
        1 -> InputPage("地圖搜尋", c, "請輸入想前往的目的地", "搜尋地點", "搜尋", "台大醫院", lab)
        2 -> Page("選擇交通方式", c) {
            PText("目的地：台大醫院", 18.sp)
            Item("🚌 公車　約 20 分鐘", lab.hint) { lab.next() }
            Item("🚗 開車　約 15 分鐘") { lab.wrong("這次練習請選「公車」") }
        }
        else -> Page("路線指引", c) {
            PText("📍 往台大醫院\n搭乘 236 公車，約 5 站後到達", 18.sp)
            Item("▶ 開始導航", lab.hint) { lab.next() }
        }
    }
}

fun voiceLesson(text: String): PhoneLesson? = when {
    listOf("叫車", "計程車", "坐車", "搭車").any { it in text } -> PhoneLesson.TAXI
    listOf("掛號", "看病", "看醫生", "門診").any { it in text } -> PhoneLesson.HOSPITAL
    else -> null
}

@Composable
private fun RowScope.BigControl(text: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.weight(1f).heightIn(min = 52.dp),
        contentPadding = PaddingValues(4.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFFD180),
            contentColor = Color.Black
        )
    ) { Text(text, fontSize = 18.sp, fontWeight = FontWeight.Bold) }
}
