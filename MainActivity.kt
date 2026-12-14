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
import android.widget.*

class MainActivity : Activity() {

    private lateinit var tvStatusWarning: TextView
    private lateinit var tvShizukuStatus: TextView
    private lateinit var gamesGrid: LinearLayout
    private lateinit var rootContainer: FrameLayout

    // Panda Mouse Pro Inspired Dark & Gold/Amber Theme
    private val bgMain = Color.parseColor("#0D1015")
    private val bgCard = Color.parseColor("#161B24")
    private val bgBanner = Color.parseColor("#2A2112")
    private val strokeBanner = Color.parseColor("#FFA000")
    private val accentAmber = Color.parseColor("#FFB300")
    private val accentGreen = Color.parseColor("#00E676")
    private val accentBlue = Color.parseColor("#2979FF")
    private val accentRed = Color.parseColor("#FF5252")
    private val textPrimary = Color.parseColor("#F4F5F7")
    private val textSecondary = Color.parseColor("#9BA1A6")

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
        window.statusBarColor = bgMain
        window.navigationBarColor = bgMain

        rootContainer = FrameLayout(this).apply {
            setBackgroundColor(bgMain)
        }

        val mainScroll = ScrollView(this).apply {
            setBackgroundColor(bgMain)
        }

        val contentLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(20), dp(16), dp(24))
        }

        // 1. Top App Header with Logo & Version
        val headerRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(16))
        }

        val logoBadge = TextView(this).apply {
            text = "KT"
            setTextColor(Color.BLACK)
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundBox(accentAmber, Color.TRANSPARENT, 10)
            layoutParams = LinearLayout.LayoutParams(dp(38), dp(38)).apply {
                rightMargin = dp(12)
            }
        }

        val titleCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        titleCol.addView(TextView(this).apply {
            text = "KeyTap Pro 2.0"
            setTextColor(textPrimary)
            textSize = 19f
            typeface = Typeface.DEFAULT_BOLD
        })
        titleCol.addView(TextView(this).apply {
            text = "Gaming Keymapper & Overlay"
            setTextColor(textSecondary)
            textSize = 12f
        })

        headerRow.addView(logoBadge)
        headerRow.addView(titleCol)
        contentLayout.addView(headerRow)

        // 2. Activation Status Banner (Tap to open Activation Options)
        val bannerCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBox(bgBanner, strokeBanner, 12)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
            setOnClickListener { showActivationDialog() }
        }

        tvStatusWarning = TextView(this).apply {
            text = "⚠ Activation Required — Tap to Configure"
            setTextColor(accentAmber)
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
        }
        tvShizukuStatus = TextView(this).apply {
            text = "Shizuku: Checking... | Overlay: Checking..."
            setTextColor(textSecondary)
            textSize = 12f
            setPadding(0, dp(4), 0, 0)
        }
        bannerCard.addView(tvStatusWarning)
        bannerCard.addView(tvShizukuStatus)
        contentLayout.addView(bannerCard)

        // 3. My Games Section (Add Game + Installed Game Tiles)
        contentLayout.addView(TextView(this).apply {
            text = "My Games"
            setTextColor(textPrimary)
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(2), 0, 0, dp(10))
        })

        val gamesScroll = HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(20) }
        }

        gamesGrid = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        gamesScroll.addView(gamesGrid)
        contentLayout.addView(gamesScroll)

        // 4. Tools & Settings Section
        contentLayout.addView(TextView(this).apply {
            text = "Tools & Settings"
            setTextColor(textPrimary)
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(dp(2), 0, 0, dp(10))
        })

        val toolsCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundBox(bgCard, Color.parseColor("#232A36"), 14)
            setPadding(dp(14), dp(8), dp(14), dp(8))
        }

        addToolRow(toolsCard, "Activation Methods", "Wireless Debugging, Shizuku, or PC Setup") {
            showActivationDialog()
        }
        addDivider(toolsCard)
        addToolRow(toolsCard, "Keymap & Overlay Controls", "Pointer speed, pin size, turbo mode & switches") {
            showControlsDialog()
        }
        addDivider(toolsCard)
        addToolRow(toolsCard, "Overlay Permission", "Allow floating pins over games") {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
        addDivider(toolsCard)
        addToolRow(toolsCard, "Accessibility Service", "Enable KeyTap engine in Android Settings") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        contentLayout.addView(toolsCard)
        mainScroll.addView(contentLayout)
        rootContainer.addView(mainScroll)

        // 5. Splash Screen Overlay (Shows Logo for 1.2s on Launch)
        val splashOverlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(bgMain)
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        }
        val splashIcon = TextView(this).apply {
            text = "KT"
            setTextColor(Color.BLACK)
            textSize = 32f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundBox(accentAmber, Color.TRANSPARENT, 20)
            layoutParams = LinearLayout.LayoutParams(dp(80), dp(80))
        }
        val splashText = TextView(this).apply {
            text = "KEYTAP PRO"
            setTextColor(textPrimary)
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.12f
            setPadding(0, dp(16), 0, 0)
        }
        splashOverlay.addView(splashIcon)
        splashOverlay.addView(splashText)
        rootContainer.addView(splashOverlay)

        setContentView(rootContainer)

        Handler(Looper.getMainLooper()).postDelayed({
            splashOverlay.visibility = View.GONE
        }, 1200)

        refreshGamesList()
    }

    private fun addToolRow(parent: LinearLayout, title: String, subtitle: String, onClick: () -> Unit) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(12), 0, dp(12))
            setOnClickListener { onClick() }
        }
        val textCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        textCol.addView(TextView(this).apply {
            text = title
            setTextColor(textPrimary)
            textSize = 15f
            typeface = Typeface.DEFAULT_BOLD
        })
        textCol.addView(TextView(this).apply {
            text = subtitle
            setTextColor(textSecondary)
            textSize = 12f
            setPadding(0, dp(2), 0, 0)
        })
        val arrow = TextView(this).apply {
            text = "›"
            setTextColor(textSecondary)
            textSize = 22f
            setPadding(dp(8), 0, 0, 0)
        }
        row.addView(textCol)
        row.addView(arrow)
        parent.addView(row)
    }

    private fun addDivider(parent: LinearLayout) {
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
}
