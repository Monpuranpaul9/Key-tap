package com.example.keytap

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var badgeService: TextView
    private lateinit var badgeShizuku: TextView
    private lateinit var badgeOverlay: TextView

    private val bgMain = Color.parseColor("#0D1015")
    private val bgCard = Color.parseColor("#161B22")
    private val bgInner = Color.parseColor("#1F242D")
    private val strokeBanner = Color.parseColor("#F5A623")
    private val accentAmber = Color.parseColor("#F5A623")
    private val accentGreen = Color.parseColor("#27AE60")
    private val accentRed = Color.parseColor("#FF5252")
    private val textPrimary = Color.parseColor("#FFFFFF")
    private val textSecondary = Color.parseColor("#8B949E")

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun roundBox(fillColor: Int, strokeColor: Int = Color.TRANSPARENT, radiusDp: Int = 12): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fillColor)
            cornerRadius = dp(radiusDp).toFloat()
            if (strokeColor != Color.TRANSPARENT) {
                setStroke(dp(1), strokeColor)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("keytap_prefs", Context.MODE_PRIVATE)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgMain)
            setPadding(dp(16), dp(20), dp(16), dp(24))
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(16))
        }
        val titleText = TextView(this).apply {
            text = "KeyTap Pro"
            setTextColor(textPrimary)
            textSize = 22f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        header.addView(titleText)
        root.addView(header)

        val statusCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBox(bgCard, strokeBanner, 14)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }

        badgeService = TextView(this).apply {
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(4), 0, dp(4))
        }
        badgeShizuku = TextView(this).apply {
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(4), 0, dp(4))
        }
        badgeOverlay = TextView(this).apply {
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(4), 0, dp(4))
        }

        statusCard.addView(badgeService)
        statusCard.addView(badgeShizuku)
        statusCard.addView(badgeOverlay)

        val statusCardParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, 0, 0, dp(16))
        }
        root.addView(statusCard, statusCardParams)

        val toolsTitle = TextView(this).apply {
            text = "Tools & Settings"
            setTextColor(textPrimary)
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(8), 0, dp(12))
        }
        root.addView(toolsTitle)

        fun addMiniToolCard(title: String, subtitle: String, action: () -> Unit) {
            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundBox(bgCard, Color.TRANSPARENT, 12)
                setPadding(dp(14), dp(12), dp(14), dp(12))
                setOnClickListener { action() }
            }
            val tvTitle = TextView(this).apply {
                text = title
                setTextColor(textPrimary)
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
            }
            val tvSub = TextView(this).apply {
                text = subtitle
                setTextColor(textSecondary)
                textSize = 12f
                setPadding(0, dp(4), 0, 0)
            }
            card.addView(tvTitle)
            card.addView(tvSub)

            val lp = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                setMargins(0, 0, 0, dp(10))
            }
            root.addView(card, lp)
        }

        addMiniToolCard("Activation Methods", "Wireless Debugging & Shizuku setup") {
            showActivationDialog()
        }

        addMiniToolCard("Keymap & Overlay Controls", "Open accessibility & floating button settings") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        addMiniToolCard("Overlay Permission", "Grant draw over other apps permission") {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:$packageName")
            )
            startActivity(intent)
        }

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBox(bgCard, Color.TRANSPARENT, 12)
            setPadding(dp(12), dp(8), dp(12), dp(8))
        }

        fun addToggle(label: String, key: String, def: Boolean) {
            val sw = Switch(this).apply {
                text = label
                setTextColor(textPrimary)
                textSize = 14f
                isChecked = prefs.getBoolean(key, def)
                setPadding(dp(8), dp(12), dp(8), dp(12))
                setOnCheckedChangeListener { _, isChecked ->
                    prefs.edit().putBoolean(key, isChecked).apply()
                    toastMsg("$label: ${if (isChecked) "ON" else "OFF"}")
                }
            }
            box.addView(sw)
        }

        addToggle("Show Floating Icon", "show_floating", true)
        addToggle("Virtual Mouse Pointer", "virtual_mouse", true)
        addToggle("Auto Hide Key Overlay", "auto_hide", false)

        val boxParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        ).apply {
            setMargins(0, dp(6), 0, dp(16))
        }
        root.addView(box, boxParams)

        val infoBox = TextView(this).apply {
            text = "• ALT + LEFT: Cursor Locking\n• F12: Play / Pause\n• Ctrl + M: Toggle Virtual Mouse"
            setTextColor(textSecondary)
            textSize = 13f
            background = roundBox(bgInner, Color.TRANSPARENT, 10)
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setLineSpacing(dp(4).toFloat(), 1f)
        }
        root.addView(infoBox)

        val scrollView = ScrollView(this).apply {
            setBackgroundColor(bgMain)
            addView(root)
        }

        setContentView(scrollView)
        refreshStatus()
    }

    private fun showActivationDialog() {
        AlertDialog.Builder(this)
            .setTitle("Activation Status")
            .setMessage("1. Enable Accessibility Service for KeyTap.\n2. Start Shizuku via Wireless Debugging.\n3. Grant Display Over Other Apps permission.")
            .setPositiveButton("OK", null)
            .show()
    }

    private fun toastMsg(s: String) {
        Toast.makeText(this, s, Toast.LENGTH_SHORT).show()
    }

    private fun refreshStatus() {
        val serviceActive = isAccessibilityEnabled()
        val shizukuOk = isShizukuAvailable()
        val overlayOk = Settings.canDrawOverlays(this)

        badgeService.text = if (serviceActive) "● Accessibility Service: ACTIVE" else "● Accessibility Service: INACTIVE"
        badgeService.setTextColor(if (serviceActive) accentGreen else accentRed)

        badgeShizuku.text = if (shizukuOk) "● Shizuku Bridge: CONNECTED" else "● Shizuku Bridge: NOT CONNECTED"
        badgeShizuku.setTextColor(if (shizukuOk) accentGreen else accentAmber)

        badgeOverlay.text = if (overlayOk) "● Overlay Permission: GRANTED" else "● Overlay Permission: DENIED"
        badgeOverlay.setTextColor(if (overlayOk) accentGreen else accentRed)
    }

    private fun isAccessibilityEnabled(): Boolean {
        val expectedComponentName = "$packageName/"
        val enabledServicesSetting = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabledServicesSetting.contains(expectedComponentName)
    }

    private fun isShizukuAvailable(): Boolean {
        return try {
            packageManager.getPackageInfo("moe.shizuku.privileged.api", 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }
}
