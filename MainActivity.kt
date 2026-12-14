package com.example.keytap

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private lateinit var badgeService: TextView
    private lateinit var badgeShizuku: TextView
    private lateinit var badgeOverlay: TextView
    private lateinit var btnShizuku: TextView
    private lateinit var btnOverlay: TextView
    private lateinit var btnAccess: TextView

    // Color Palette (Cyber Dark Theme)
    private val bgMain = Color.parseColor("#0B0E14")
    private val bgCard = Color.parseColor("#151A23")
    private val strokeCard = Color.parseColor("#252D3D")
    private val accentGreen = Color.parseColor("#00E676")
    private val accentBlue = Color.parseColor("#2979FF")
    private val accentOrange = Color.parseColor("#FF9100")
    private val accentRed = Color.parseColor("#FF5252")
    private val textPrimary = Color.parseColor("#F4F5F7")
    private val textSecondary = Color.parseColor("#9BA1A6")

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun roundBox(fillColor: Int, strokeColor: Int = Color.TRANSPARENT, radiusDp: Int = 14): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(fillColor)
            cornerRadius = dp(radiusDp).toFloat()
            if (strokeColor != Color.TRANSPARENT) {
                setStroke(dp(1), strokeColor)
            }
        }
    }

    private fun makeCard(parent: LinearLayout): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBox(bgCard, strokeCard, 16)
            setPadding(dp(16), dp(16), dp(16), dp(16))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
            parent.addView(this)
        }
    }

    private fun sectionTitle(parent: LinearLayout, title: String) {
        parent.addView(TextView(this).apply {
            text = title
            setTextColor(accentBlue)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.08f
            setPadding(dp(4), dp(6), 0, dp(8))
        })
    }

    private fun actionButton(parent: LinearLayout, title: String, subtitle: String, btnColor: Int, onClick: () -> Unit): TextView {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBox(btnColor, Color.TRANSPARENT, 12)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
            setOnClickListener { onClick() }
        }
        val tvTitle = TextView(this).apply {
            text = title
            setTextColor(textPrimary)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
        }
        val tvSub = TextView(this).apply {
            text = subtitle
            setTextColor(Color.parseColor("#E0E0E0"))
            textSize = 12f
            setPadding(0, dp(2), 0, 0)
        }
        box.addView(tvTitle)
        box.addView(tvSub)
        parent.addView(box)
        return tvTitle
    }

    private fun modernSwitch(parent: LinearLayout, label: String, key: String, defaultVal: Boolean = false) {
        val prefs = getSharedPreferences("keytap", MODE_PRIVATE)
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(8), 0, dp(8))
        }
        val tv = TextView(this).apply {
            text = label
            setTextColor(textPrimary)
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val sw = Switch(this).apply {
            isChecked = prefs.getBoolean(key, defaultVal)
            setOnCheckedChangeListener { _, isChecked ->
                prefs.edit().putBoolean(key, isChecked).apply()
                toastMsg("$label: ${if (isChecked) "ON" else "OFF"}")
            }
        }
        row.addView(tv)
        row.addView(sw)
        parent.addView(row)
    }

    private fun modernSlider(parent: LinearLayout, label: String, key: String, lo: Int, hi: Int, defVal: Int) {
        val prefs = getSharedPreferences("keytap", MODE_PRIVATE)
        val cur = prefs.getInt(key, defVal)
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setPadding(0, dp(8), 0, dp(4))
        }
        val tvLabel = TextView(this).apply {
            text = label
            setTextColor(textPrimary)
            textSize = 14f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val tvVal = TextView(this).apply {
            text = "$cur"
            setTextColor(accentGreen)
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
        }
        header.addView(tvLabel)
        header.addView(tvVal)
        parent.addView(header)

        val sb = SeekBar(this).apply {
            max = hi - lo
            progress = cur - lo
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, p: Int, fromUser: Boolean) {
                    val v = p + lo
                    tvVal.text = "$v"
                    prefs.edit().putInt(key, v).apply()
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                override fun onStopTrackingTouch(seekBar: SeekBar?) {}
            })
        }
        parent.addView(sb)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = bgMain
        window.navigationBarColor = bgMain

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bgMain)
            setPadding(dp(16), dp(24), dp(16), dp(24))
        }

        // Header Section
        val headerBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(20))
        }
        headerBox.addView(TextView(this).apply {
            text = "KEYTAP PRO"
            setTextColor(textPrimary)
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.1f
        })
        headerBox.addView(TextView(this).apply {
            text = "Advanced Gaming Keymapper & Overlay"
            setTextColor(textSecondary)
            textSize = 13f
            setPadding(0, dp(4), 0, 0)
        })
        root.addView(headerBox)

        // Status Card
        sectionTitle(root, "SYSTEM STATUS")
        val statusCard = makeCard(root)
        badgeService = TextView(this).apply { textSize = 14f; setPadding(0, dp(4), 0, dp(4)) }
        badgeShizuku = TextView(this).apply { textSize = 14f; setPadding(0, dp(4), 0, dp(4)) }
        badgeOverlay = TextView(this).apply { textSize = 14f; setPadding(0, dp(4), 0, dp(4)) }
        statusCard.addView(badgeService)
        statusCard.addView(badgeShizuku)
        statusCard.addView(badgeOverlay)

        // Permissions Card
        sectionTitle(root, "PERMISSIONS & SETUP")
        val permCard = makeCard(root)
        btnShizuku = actionButton(permCard, "1. Connect Shizuku", "Tap to request Shizuku permission", accentBlue) {
            try {
                if (ShizukuBridge.available()) {
                    ShizukuBridge.requestPermission()
                } else {
                    toastMsg("Shizuku app chalu nahi hai!")
                }
            } catch (e: Exception) {
                toastMsg("Shizuku error: ${e.message}")
            }
            refreshStatus()
        }

        btnOverlay = actionButton(permCard, "2. Overlay Permission", "Display floating pins over games", accentOrange) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }

        btnAccess = actionButton(permCard, "3. Accessibility Service", "Enable KeyTap Service in Settings", accentGreen) {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        // Gaming Controls Card
        sectionTitle(root, "GAMING & OVERLAY CONTROLS")
        val ctrlCard = makeCard(root)
        modernSwitch(ctrlCard, "Floating Dock", "dock_enabled", true)
        modernSwitch(ctrlCard, "Show Pins in Play Mode", "show_pins_play", false)
        modernSwitch(ctrlCard, "Haptic Feedback", "haptic_enabled", true)
        modernSwitch(ctrlCard, "Turbo Mode (Fast Touch)", "turbo", false)

        // Calibration Sliders Card
        sectionTitle(root, "CALIBRATION")
        val calibCard = makeCard(root)
        modernSlider(calibCard, "Pointer Speed", "pointer_speed", 1, 20, 10)
        modernSlider(calibCard, "Pin Button Size", "pin_size", 24, 72, 42)
        modernSlider(calibCard, "Floating Dock Opacity", "dock_alpha", 30, 100, 90)

        // Quick Guide Card
        sectionTitle(root, "QUICK GUIDE")
        val guideCard = makeCard(root)
        guideCard.addView(TextView(this).apply {
            text = "• EDIT Mode: Pins ko drag karke screen par set karein.\n" +
                   "• PLAY Mode: Keyboard/Mouse se game khelein.\n" +
                   "• ALT + LEFT: Cursor lock/unlock karne ke liye.\n" +
                   "• F12: Play aur Edit mode switch karne ke liye."
            setTextColor(textSecondary)
            textSize = 13f
            setLineSpacing(dp(4).toFloat(), 1f)
        })

        val scrollView = ScrollView(this).apply {
            setBackgroundColor(bgMain)
            addView(root)
        }
        setContentView(scrollView)
    }

    private fun toastMsg(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private fun refreshStatus() {
        val serviceActive = KeyTapService.instance != null
        val shizukuOk = try { ShizukuBridge.available() && ShizukuBridge.granted() } catch (e: Exception) { false }
        val overlayOk = Settings.canDrawOverlays(this)

        badgeService.text = if (serviceActive) "● Accessibility Service: ACTIVE" else "● Accessibility Service: STOPPED"
        badgeService.setTextColor(if (serviceActive) accentGreen else accentRed)

        badgeShizuku.text = if (shizukuOk) "● Shizuku Bridge: CONNECTED" else "● Shizuku Bridge: DISCONNECTED"
        badgeShizuku.setTextColor(if (shizukuOk) accentGreen else accentOrange)

        badgeOverlay.text = if (overlayOk) "● Overlay Permission: GRANTED" else "● Overlay Permission: REQUIRED"
        badgeOverlay.setTextColor(if (overlayOk) accentGreen else accentRed)
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }
}
