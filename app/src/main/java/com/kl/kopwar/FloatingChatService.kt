
package com.kl.kopwar

​import android.app.Notification

import android.app.NotificationChannel

import android.app.NotificationManager

import android.app.Service

import android.content.Context

import android.content.Intent

import android.content.pm.ServiceInfo

import android.graphics.Color

import android.graphics.PixelFormat

import android.graphics.Typeface

import android.graphics.drawable.GradientDrawable

import android.os.Build

import android.os.Handler

import android.os.IBinder

import android.os.Looper

import android.text.InputType

import android.util.TypedValue

import android.view.Gravity

import android.view.MotionEvent

import android.view.View

import android.view.WindowManager

import android.widget.Button

import android.widget.CheckBox

import android.widget.EditText

import android.widget.LinearLayout

import android.widget.ScrollView

import android.widget.TextView

import org.json.JSONArray

import org.json.JSONObject

import java.io.BufferedReader

import java.io.InputStreamReader

import java.io.OutputStreamWriter

import java.net.HttpURLConnection

import java.net.URL

​class FloatingChatService : Service() {

​private lateinit var windowManager: WindowManager

private lateinit var bubbleView: TextView

private lateinit var bubbleParams: WindowManager.LayoutParams

private lateinit var panelView: LinearLayout

private lateinit var panelParams: WindowManager.LayoutParams

​private lateinit var answerText: TextView

private lateinit var questionInput: EditText

private lateinit var readScreenCheck: CheckBox

private lateinit var sendBtn: Button

​private var isPanelOpen = false

private val mainHandler = Handler(Looper.getMainLooper())

​override fun onBind(intent: Intent?): IBinder? = null

​override fun onCreate() {

super.onCreate()

startAsForeground()

windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager

setupBubble()

setupPanel()

}

​private fun startAsForeground() {

val channelId = "kl_kopwar_channel"

val channel = NotificationChannel(

channelId,

"KL(ကိုယ်ပွား)",

NotificationManager.IMPORTANCE_LOW

)

val nm = getSystemService(NotificationManager::class.java)

nm.createNotificationChannel(channel)

​val notification = Notification.Builder(this, channelId)

.setContentTitle("KL(ကိုယ်ပွား) အလုပ်လုပ်နေပါသည်")

.setContentText("စခရင်ဘေးက KL ခလုတ်ကို နှိပ်ပြီး မေးမြန်းနိုင်ပါသည်။")

.setSmallIcon(android.R.drawable.ic_dialog_info)

.build()

​if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {

startForeground(101, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)

} else {

startForeground(101, notification)

}

}

​private fun dp(value: Int): Int {

return TypedValue.applyDimension(

TypedValue.COMPLEX_UNIT_DIP,

value.toFloat(),

resources.displayMetrics

).toInt()

}

​private fun setupBubble() {

bubbleView = TextView(this).apply {

text = "KL"

setTextColor(Color.WHITE)

setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)

typeface = Typeface.DEFAULT_BOLD

gravity = Gravity.CENTER

background = GradientDrawable().apply {

shape = GradientDrawable.OVAL

setColor(Color.parseColor("#3B5BFF"))

setStroke(dp(2), Color.WHITE)

}

elevation = dp(6).toFloat()

}

​bubbleParams = WindowManager.LayoutParams(

dp(56),

dp(56),

WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,

WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,

PixelFormat.TRANSLUCENT

).apply {

gravity = Gravity.TOP or Gravity.START

x = dp(16)

y = dp(240)

}

​var initialX = 0

var initialY = 0

var touchX = 0f

var touchY = 0f

var moved = false

​bubbleView.setOnTouchListener { _, event ->

when (event.action) {

MotionEvent.ACTION_DOWN -> {

initialX = bubbleParams.x

initialY = bubbleParams.y

touchX = event.rawX

touchY = event.rawY

moved = false

true

}

MotionEvent.ACTION_MOVE -> {

val dx = (event.rawX - touchX).toInt()

val dy = (event.rawY - touchY).toInt()

if (Math.abs(dx) > 10 || Math.abs(dy) > 10) {

moved = true

}

bubbleParams.x = initialX + dx

bubbleParams.y = initialY + dy

windowManager.updateViewLayout(bubbleView, bubbleParams)

true

}

MotionEvent.ACTION_UP -> {

if (!moved) {

togglePanel()

}

true

}

else -> false

}

}

​windowManager.addView(bubbleView, bubbleParams)

}

​private fun setupPanel() {

panelView = LinearLayout(this).apply {

orientation = LinearLayout.VERTICAL

setPadding(dp(14), dp(12), dp(14), dp(12))

background = GradientDrawable().apply {

shape = GradientDrawable.RECTANGLE

cornerRadius = dp(18).toFloat()

setColor(Color.parseColor("#EE161B26"))

setStroke(dp(1), Color.parseColor("#4F6BFF"))

}

}

​// Header row

val header = LinearLayout(this).apply {

orientation = LinearLayout.HORIZONTAL

gravity = Gravity.CENTER_VERTICAL

}

val title = TextView(this).apply {

text = "KL(ကိုယ်ပွား) AI"

setTextColor(Color.WHITE)

setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)

typeface = Typeface.DEFAULT_BOLD

layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

}

val closeBtn = Button(this).apply {

text = "ပိတ်"

setTextColor(Color.WHITE)

setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)

setPadding(dp(10), dp(4), dp(10), dp(4))

background = GradientDrawable().apply {

cornerRadius = dp(8).toFloat()

setColor(Color.parseColor("#334155"))

}

setOnClickListener { hidePanel() }

}

header.addView(title)

header.addView(closeBtn)

panelView.addView(header)

​// Read screen toggle

readScreenCheck = CheckBox(this).apply {

text = "လက်ရှိစခရင်ပေါ်က စာတွေကို ဖတ်ပြီးဖြေမယ်"

setTextColor(Color.parseColor("#CBD5E1"))

setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)

isChecked = true

setPadding(0, dp(6), 0, dp(6))

}

panelView.addView(readScreenCheck)

​// Answer scroll view

val scroll = ScrollView(this).apply {

layoutParams = LinearLayout.LayoutParams(

LinearLayout.LayoutParams.MATCH_PARENT,

dp(190)

)

background = GradientDrawable().apply {

cornerRadius = dp(10).toFloat()

setColor(Color.parseColor("#0F172A"))

}

setPadding(dp(10), dp(8), dp(10), dp(8))

}

answerText = TextView(this).apply {

text = "မေးချင်တာကို အောက်မှာ ရိုက်ပြီး 'မေးမယ်' နှိပ်ပါ။"

setTextColor(Color.parseColor("#F1F5F9"))

setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)

}

scroll.addView(answerText)

panelView.addView(scroll)

​// Input row

val inputRow = LinearLayout(this).apply {

orientation = LinearLayout.HORIZONTAL

gravity = Gravity.CENTER_VERTICAL

setPadding(0, dp(8), 0, 0)

}

questionInput = EditText(this).apply {

hint = "ဥပမာ- အခု ဘာထွက်လဲ / ဘာသာပြန်ပေး"

setHintTextColor(Color.parseColor("#94A3B8"))

setTextColor(Color.WHITE)

setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)

inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE

maxLines = 3

background = GradientDrawable().apply {

cornerRadius = dp(10).toFloat()

setColor(Color.parseColor("#1E293B"))

}

setPadding(dp(10), dp(8), dp(10), dp(8))

layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {

marginEnd = dp(8)

}

}

sendBtn = Button(this).apply {

text = "မေးမယ်"

setTextColor(Color.WHITE)

setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)

background = GradientDrawable().apply {

cornerRadius = dp(10).toFloat()

setColor(Color.parseColor("#3B5BFF"))

}

setPadding(dp(12), dp(8), dp(12), dp(8))

setOnClickListener { askGemini() }

}

inputRow.addView(questionInput)

inputRow.addView(sendBtn)

panelView.addView(inputRow)

​panelParams = WindowManager.LayoutParams(

dp(320),

WindowManager.LayoutParams.WRAP_CONTENT,

WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,

WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,

PixelFormat.TRANSLUCENT

).apply {

gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL

y = dp(90)

}

}

​private fun togglePanel() {

if (isPanelOpen) hidePanel() else showPanel()

}

​private fun showPanel() {

if (!isPanelOpen) {

windowManager.addView(panelView, panelParams)

isPanelOpen = true

}

}

​private fun hidePanel() {

if (isPanelOpen) {

windowManager.removeView(panelView)

isPanelOpen = false

}

}

​private fun askGemini() {

val question = questionInput.text.toString().trim()

if (question.isEmpty()) {

answerText.text = "မေးခွန်းလေး အရင်ရိုက်ထည့်ပေးပါ။"

return

}

​val prefs = getSharedPreferences("kl_prefs", MODE_PRIVATE)

val apiKey = prefs.getString("api_key", "")?.trim() ?: ""

if (apiKey.isEmpty()) {

answerText.text = "Gemini API Key မထည့်ရသေးပါ။ KL(ကိုယ်ပွား) app ထဲပြန်ဝင်ပြီး API Key ထည့်သိမ်းပေးပါ။"

return

}

​val includeScreen = readScreenCheck.isChecked

val screenText = if (includeScreen) ScreenReaderService.getCurrentScreenText() else ""

​if (includeScreen && ScreenReaderService.instance == null) {

answerText.text = "စခရင်ဖတ်ဖို့ Accessibility Service မဖွင့်ရသေးပါ။ KL(ကိုယ်ပွား) app ထဲကနေ ဖွင့်ပေးပါ။"

return

}

​sendBtn.isEnabled = false

answerText.text = "စဉ်းစားနေပါသည်..."

​Thread {

val result = callGeminiApi(apiKey, question, screenText)

mainHandler.post {

answerText.text = result

questionInput.setText("")

sendBtn.isEnabled = true

}

}.start()

}

​private fun callGeminiApi(apiKey: String, question: String, screenText: String): String {

var conn: HttpURLConnection? = null

return try {

val endpoint =

"https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=$apiKey"

conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {

requestMethod = "POST"

connectTimeout = 15000

readTimeout = 30000

doOutput = true

setRequestProperty("Content-Type", "application/json; charset=UTF-8")

}

​val prompt = if (screenText.isNotEmpty()) {

"""

သင်သည် KL(ကိုယ်ပွား) ဖြစ်သည်။ မြန်မာဘာသာဖြင့် တိကျ၊ ရှင်းလင်းပြီး အတိုချုပ် ပြန်ဖြေပါ။

အောက်ပါ စခရင်ပေါ်မှ ဖတ်ယူထားသော စာသားများကို အခြေခံပြီး မေးခွန်းကို ဖြေပါ။

(ထီဂဏန်း၊ ငွေကြေးစသည့် အရေးကြီးအချက်များပါလျှင် ကိုယ်တိုင်တစ်ချက်ပြန်စစ်ရန် သတိပေးပါ။)

​--- စခရင်ပေါ်က စာသားများ ---

$screenText

--- ပြီးဆုံး ---

​မေးခွန်း: $question

""".trimIndent()

} else {

"သင်သည် KL(ကိုယ်ပွား) ဖြစ်သည်။ မြန်မာဘာသာဖြင့် ရှင်းလင်းတိကျစွာ ဖြေပါ။\n\nမေးခွန်း: $question"

}

​val partObj = JSONObject().put("text", prompt)

val contentObj = JSONObject().put("parts", JSONArray().put(partObj))

val bodyObj = JSONObject().put("contents", JSONArray().put(contentObj))

​OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->

writer.write(bodyObj.toString())

writer.flush()

}

​val code = conn.responseCode

val stream = if (code in 200..299) conn.inputStream else conn.errorStream

val responseText = BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use {

it.readText()

}

​if (code !in 200..299) {

return "API Error (code): API Key မှန်/မမှန် သို့မဟုတ် အင်တာနက်လိုင်း စစ်ကြည့်ပါ။\nresponseText"

}

​val json = JSONObject(responseText)

val candidates = json.optJSONArray("candidates")

if (candidates != null && candidates.length() > 0) {

val first = candidates.getJSONObject(0)

val parts = first.optJSONObject("content")?.optJSONArray("parts")

if (parts != null && parts.length() > 0) {

return parts.getJSONObject(0).optString("text", "အဖြေမရရှိပါ။")

}

}

"အဖြေထုတ်ယူလို့ မရပါ။ ပြန်စမ်းကြည့်ပါ။"

} catch (e: Exception) {

"ချိတ်ဆက်မှု အမှားအယွင်း: ${e.localizedMessage ?: e.toString()}"

} finally {

conn?.disconnect()

}

}

​override fun onDestroy() {

super.onDestroy()

try {

if (isPanelOpen) windowManager.removeView(panelView)

} catch (: Exception) { }

try {

windowManager.removeView(bubbleView)

} catch (: Exception) { }

}

}

