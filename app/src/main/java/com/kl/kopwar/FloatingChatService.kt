package com.kl.kopwar

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var apiKeyInput: EditText
    private lateinit var overlayStatus: TextView
    private lateinit var accessStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 100)
            }
        }

        val scroll = ScrollView(this).apply {
            setBackgroundColor(Color.parseColor("#0F172A"))
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(40), dp(20), dp(30))
        }

        val title = TextView(this).apply {
            text = "KL(ကိုယ်ပွား)"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 26f)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "စခရင်ပေါ်က စာသားတွေကို ဖတ်ပြီး Gemini Online AI နဲ့ မြန်မာလို ဖြေပေးမယ့် လက်ထောက်"
            setTextColor(Color.parseColor("#94A3B8"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(24))
        }
        root.addView(title)
        root.addView(subtitle)

        // API Key section
        val keyLabel = TextView(this).apply {
            text = "၁။ Gemini API Key ထည့်ပါ"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, 0, 0, dp(8))
        }
        root.addView(keyLabel)

        val prefs = getSharedPreferences("kl_prefs", MODE_PRIVATE)
        apiKeyInput = EditText(this).apply {
            hint = "AIza... နဲ့စတဲ့ API Key ထည့်ပါ"
            setHintTextColor(Color.parseColor("#64748B"))
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            setText(prefs.getString("api_key", ""))
            background = roundedBox("#1E293B")
            setPadding(dp(14), dp(12), dp(14), dp(12))
        }
        root.addView(apiKeyInput)

        val saveKeyBtn = makeButton("API Key သိမ်းမယ်", "#3B5BFF") {
            val key = apiKeyInput.text.toString().trim()
            if (key.isEmpty()) {
                Toast.makeText(this, "API Key အရင်ထည့်ပါ။", Toast.LENGTH_SHORT).show()
            } else {
                prefs.edit().putString("api_key", key).apply()
                Toast.makeText(this, "API Key သိမ်းပြီးပါပြီ။", Toast.LENGTH_SHORT).show()
            }
        }
        root.addView(saveKeyBtn, topMargin(10))

        // Overlay permission
        overlayStatus = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, dp(24), 0, dp(8))
        }
        root.addView(overlayStatus)

        val overlayBtn = makeButton("၂။ Floating Icon ခွင့်ပြုချက် ဖွင့်မယ်", "#334155") {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }
        root.addView(overlayBtn)

        // Accessibility permission
        accessStatus = TextView(this).apply {
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, dp(20), 0, dp(8))
        }
        root.addView(accessStatus)

        val accessBtn = makeButton("၃။ စခရင်ဖတ်စနစ် (Accessibility) ဖွင့်မယ်", "#334155") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }
        root.addView(accessBtn)

        // Start & Stop buttons
        val startBtn = makeButton("KL(ကိုယ်ပွား) စတင်ဖွင့်မယ်", "#10B981") {
            val key = apiKeyInput.text.toString().trim()
            if (key.isNotEmpty()) {
                prefs.edit().putString("api_key", key).apply()
            }
            if (prefs.getString("api_key", "").isNullOrBlank()) {
                Toast.makeText(this, "API Key အရင်ထည့်ပြီး သိမ်းပါ။", Toast.LENGTH_SHORT).show()
                return@makeButton
            }
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Floating Icon ခွင့်ပြုချက် အရင်ဖွင့်ပါ။", Toast.LENGTH_SHORT).show()
                return@makeButton
            }
            val serviceIntent = Intent(this, FloatingChatService::class.java)
            startForegroundService(serviceIntent)
            Toast.makeText(this, "KL ခလုတ် စခရင်ဘေးမှာ ပေါ်လာပါပြီ။", Toast.LENGTH_SHORT).show()
        }
        root.addView(startBtn, topMargin(28))

        val stopBtn = makeButton("KL(ကိုယ်ပွား) ပိတ်မယ်", "#EF4444") {
            stopService(Intent(this, FloatingChatService::class.java))
            Toast.makeText(this, "KL(ကိုယ်ပွား) ပိတ်လိုက်ပါပြီ။", Toast.LENGTH_SHORT).show()
        }
        root.addView(stopBtn, topMargin(10))

        val note = TextView(this).apply {
            text = "မှတ်ချက်- API Key ကို ဖုန်းထဲတွင်သာ သိမ်းဆည်းထားပါသည်။ Zapya ဖြင့် သူများကို ပေးသုံးပါက သုံးသူတိုင်း ကိုယ်ပိုင် API Key ထည့်သုံးနိုင်ပါသည်။"
            setTextColor(Color.parseColor("#64748B"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
            setPadding(0, dp(24), 0, 0)
        }
        root.addView(note)

        scroll.addView(root)
        setContentView(scroll)
    }

    override fun onResume() {
        super.onResume()
        val hasOverlay = Settings.canDrawOverlays(this)
        overlayStatus.text = if (hasOverlay) {
            "Floating Icon ခွင့်ပြုချက်: ဖွင့်ပြီး ✅"
        } else {
            "Floating Icon ခွင့်ပြုချက်: မဖွင့်ရသေး ❌"
        }
        overlayStatus.setTextColor(if (hasOverlay) Color.parseColor("#34D399") else Color.parseColor("#FBBF24"))

        val hasAccess = isAccessibilityEnabled()
        accessStatus.text = if (hasAccess) {
            "စခရင်ဖတ်စနစ် (Accessibility): ဖွင့်ပြီး ✅"
        } else {
            "စခရင်ဖတ်စနစ် (Accessibility): မဖွင့်ရသေး ❌"
        }
        accessStatus.setTextColor(if (hasAccess) Color.parseColor("#34D399") else Color.parseColor("#FBBF24"))
    }

    private fun isAccessibilityEnabled(): Boolean {
        if (ScreenReaderService.instance != null) return true
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.contains("$packageName/")
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    private fun roundedBox(hex: String): GradientDrawable {
        return GradientDrawable().apply {
            cornerRadius = dp(12).toFloat()
            setColor(Color.parseColor(hex))
        }
    }

    private fun makeButton(label: String, hex: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            isAllCaps = false
            background = roundedBox(hex)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setOnClickListener { onClick() }
        }
    }

    private fun topMargin(dpVal: Int): LinearLayout.LayoutParams {
        return LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = dp(dpVal)
        }
    }
}
