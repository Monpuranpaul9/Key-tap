package com.example.keytap

import android.app.Activity
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var tvStatusWarning: TextView
    private lateinit var tvShizukuStatus: TextView
    private lateinit var gameGrid: LinearLayout
    private lateinit var rootContainer: FrameLayout

    private lateinit var badgeService: TextView
    private lateinit var badgeShizuku: TextView
    private lateinit var badgeOverlay: TextView

    // Panda Mouse Pro Inspired Dark & Gold/Amber Theme
    private val bgMain = Color.parseColor("#0D1015")
    private val bgCard = Color.parseColor("#161B22")
    private val bgInner = Color.parseColor("#1F242D")
    private val strokeBanner = Color.parseColor("#F5A623")
    private val accentAmber = Color.parseColor("#F5A623")
    private val accentGreen = Color.parseColor("#27AE60")
    private val accentRed = Color.parseColor("#FF5252")
    private val accentBlue = Color.parseColor("#2F80ED")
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

        // Top Header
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

        // Status Card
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

        // Tools & Settings Section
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

        // Toggles Box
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

        // Shortcut Info Box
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
{
        parent.addView(View(this).apply {
            setBackgroundColor(Color.parseColor("#232A36"))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(1))
        })
    }

    private fun refreshGamesList() {
        gamesGrid.removeAllViews()

        // "+ Add Game" Tile
        val addTile = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = roundBox(bgCard, strokeBanner, 14)
            setPadding(dp(12), dp(14), dp(12), dp(14))
            layoutParams = LinearLayout.LayoutParams(dp(92), dp(110)).apply {
                rightMargin = dp(12)
            }
            setOnClickListener { showAppPickerDialog() }
        }
        val plusCircle = TextView(this).apply {
            text = "+"
            setTextColor(Color.BLACK)
            textSize = 24f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundBox(accentAmber, Color.TRANSPARENT, 22)
            layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))
        }
        val addLabel = TextView(this).apply {
            text = "Add Game"
            setTextColor(accentAmber)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, 0)
        }
        addTile.addView(plusCircle)
        addTile.addView(addLabel)
        gamesGrid.addView(addTile)

        // Saved Games Tiles
        val prefs = getSharedPreferences("keytap", Context.MODE_PRIVATE)
        val savedSet = prefs.getStringSet("saved_games", emptySet()) ?: emptySet()
        val pm = packageManager

        for (pkg in savedSet) {
            try {
                val appInfo = pm.getApplicationInfo(pkg, 0)
                val appName = pm.getApplicationLabel(appInfo).toString()
                val appIcon = pm.getApplicationIcon(appInfo)

                val gameTile = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    background = roundBox(bgCard, Color.parseColor("#252D3D"), 14)
                    setPadding(dp(10), dp(12), dp(10), dp(12))
                    layoutParams = LinearLayout.LayoutParams(dp(92), dp(110)).apply {
                        rightMargin = dp(12)
                    }
                    setOnClickListener {
                        launchGameWithOverlay(pkg, appName)
                    }
                    setOnLongClickListener {
                        removeSavedGame(pkg, appName)
                        true
                    }
                }

                val iv = ImageView(this).apply {
                    setImageDrawable(appIcon)
                    layoutParams = LinearLayout.LayoutParams(dp(46), dp(46))
                }
                val tv = TextView(this).apply {
                    text = appName
                    setTextColor(textPrimary)
                    textSize = 12f
                    maxLines = 1
                    gravity = Gravity.CENTER
                    setPadding(0, dp(8), 0, 0)
                }
                gameTile.addView(iv)
                gameTile.addView(tv)
                gamesGrid.addView(gameTile)
            } catch (e: Exception) {
                // Skip if app was uninstalled
            }
        }
    }

    private fun launchGameWithOverlay(pkg: String, appName: String) {
        val prefs = getSharedPreferences("keytap", Context.MODE_PRIVATE)
        prefs.edit()
            .putString("active_target_pkg", pkg)
            .putBoolean("dock_enabled", true)
            .apply()

        val launchIntent = packageManager.getLaunchIntentForPackage(pkg)
        if (launchIntent != null) {
            Toast.makeText(this, "Launching $appName with KeyTap...", Toast.LENGTH_SHORT).show()
            startActivity(launchIntent)
        } else {
            Toast.makeText(this, "Cannot launch $appName", Toast.LENGTH_SHORT).show()
        }
    }

    private fun removeSavedGame(pkg: String, appName: String) {
        AlertDialog.Builder(this)
            .setTitle("Remove Game")
            .setMessage("Remove $appName from My Games?")
            .setPositiveButton("Remove") { _, _ ->
                val prefs = getSharedPreferences("keytap", Context.MODE_PRIVATE)
                val set = HashSet(prefs.getStringSet("saved_games", emptySet()) ?: emptySet())
                set.remove(pkg)
                prefs.edit().putStringSet("saved_games", set).apply()
                refreshGamesList()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showAppPickerDialog() {
        val pm = packageManager
        val apps = pm.getInstalledApplications(PackageManager.GET_META_DATA)
            .filter { pm.getLaunchIntentForPackage(it.packageName) != null && it.packageName != packageName }
            .sortedBy { pm.getApplicationLabel(it).toString().lowercase() }

        val names = apps.map { pm.getApplicationLabel(it).toString() }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle("Select Game / App to Add")
            .setItems(names) { _, which ->
                val selectedPkg = apps[which].packageName
                val prefs = getSharedPreferences("keytap", Context.MODE_PRIVATE)
                val set = HashSet(prefs.getStringSet("saved_games", emptySet()) ?: emptySet())
                set.add(selectedPkg)
                prefs.edit().putStringSet("saved_games", set).apply()
                refreshGamesList()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showActivationDialog() {
        val options = arrayOf(
            "1. Wireless Debugging (Android 11+)",
            "2. Shizuku Activation (Recommended)",
            "3. Computer / ADB Setup"
        )
        AlertDialog.Builder(this)
            .setTitle("Choose Activation Method")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        try {
                            startActivity(Intent(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS))
                        } catch (e: Exception) {
                            Toast.makeText(this, "Open Developer Options in Settings", Toast.LENGTH_SHORT).show()
                        }
                    }
                    1 -> {
                        try {
                            if (ShizukuBridge.available()) {
                                ShizukuBridge.requestPermission()
                            } else {
                                Toast.makeText(this, "Shizuku app is not running!", Toast.LENGTH_SHORT).show()
                            }
                        } catch (e: Exception) {
                            Toast.makeText(this, "Shizuku error: ${e.message}", Toast.LENGTH_SHORT).show()
                        }
                        refreshStatus()
                    }
                    2 -> {
                        Toast.makeText(this, "Connect via USB & run ADB command for KeyTap", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showControlsDialog() {
        val prefs = getSharedPreferences("keytap", Context.MODE_PRIVATE)
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(16), dp(20), dp(16))
        }

        fun addToggle(label: String, key: String, def: Boolean) {
            val sw = Switch(this).apply {
                text = label
                isChecked = prefs.getBoolean(key, def)
                setPadding(0, dp(8), 0, dp(8))
                setOnCheckedChangeListener { _, checked ->
                    prefs.edit().putBoolean(key, checked).apply()
                }
            }
            box.addView(sw)
        }

        addToggle("Enable Floating Dock", "dock_enabled", true)
        addToggle("Show Pins in Play Mode", "show_pins_play", false)
        addToggle("Haptic Feedback", "haptic_enabled", true)
        addToggle("Turbo Mode (Fast Touch)", "turbo", false)

        AlertDialog.Builder(this)
            .setTitle("Keymap & Overlay Controls")
            .setView(box)
            .setPositiveButton("Done", null)
            .show()
    }

    private fun refreshStatus() {
        val serviceActive = KeyTapService.instance != null
        val shizukuOk = try { ShizukuBridge.available() && ShizukuBridge.granted() } catch (e: Exception) { false }
        val overlayOk = Settings.canDrawOverlays(this)

        if (serviceActive && overlayOk) {
            tvStatusWarning.text = "● Ready to Play — KeyTap Engine Active"
            tvStatusWarning.setTextColor(accentGreen)
        } else {
            tvStatusWarning.text = "⚠ Activation Required — Tap to Configure"
            tvStatusWarning.setTextColor(accentAmber)
        }

        val shizukuText = if (shizukuOk) "Shizuku: Connected" else "Shizuku: Disconnected"
        val overlayText = if (overlayOk) "Overlay: Granted" else "Overlay: Required"
        val serviceText = if (serviceActive) "Engine: Active" else "Engine: Stopped"
        tvShizukuStatus.text = "$shizukuText  •  $overlayText  •  $serviceText"
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
        refreshGamesList()
    }
}
\n" +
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

