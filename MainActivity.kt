package com.example.keytap

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private lateinit var status: TextView

    private fun seek(l: LinearLayout, label: String, key: String, lo: Int, hi: Int, def: Int) {
        val prefs = getSharedPreferences("keytap", MODE_PRIVATE)
        val tv = TextView(this).apply { textSize = 15f; setPadding(0, 24, 0, 0) }
        fun show(v: Int) { tv.text = "$label: $v" }
        val cur = prefs.getInt(key, def)
        show(cur)
        val sb = SeekBar(this).apply {
            this.max = hi - lo; progress = cur - lo
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar?, p: Int, fromUser: Boolean) {
                    show(p + lo); prefs.edit().putInt(key, p + lo).apply()
                }
                override fun onStartTrackingTouch(s: SeekBar?) {}
                override fun onStopTrackingTouch(s: SeekBar?) {}
            })
        }
        l.addView(tv); l.addView(sb)
    }

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val prefs = getSharedPreferences("keytap", MODE_PRIVATE)
        val l = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(48, 120, 48, 48) }
        l.addView(TextView(this).apply { text = "KeyTap 2.0"; textSize = 28f })
        status = TextView(this).apply { textSize = 18f; setPadding(0, 24, 0, 24) }
        l.addView(status)
        l.addView(Button(this).apply {
            text = "Shizuku: permission माँगें और जोड़ें"
            setOnClickListener {
                if (!ShizukuBridge.available()) toastMsg("Shizuku ऐप चालू नहीं है")
                else if (!ShizukuBridge.granted()) { ShizukuBridge.requestPermission(); toastMsg("Allow दबाकर इसी बटन को दोबारा दबाएँ") }
                else { ShizukuBridge.bind(applicationContext) { refreshStatus() }; toastMsg("जोड़ रहा हूँ...") }
            }
        })
        l.addView(Button(this).apply {
            text = "'Display over other apps' अनुमति (AIM के लिए)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            }
        })
        l.addView(Button(this).apply {
            text = "1) App info खोलें (⋮ → Allow restricted settings)"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
            }
        })
        l.addView(Button(this).apply {
            text = "2) Accessibility खोलें → KeyTap चालू करें"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        l.addView(CheckBox(this).apply {
            text = "Turbo: कुंजी दबाए रखने पर बार-बार टैप"
            isChecked = prefs.getBoolean("turbo", false)
            setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean("turbo", v).apply() }
        })
        l.addView(CheckBox(this).apply {
            text = "PLAY में भी पिन दिखाएँ"
            isChecked = prefs.getBoolean("show_play", true)
            setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean("show_play", v).apply() }
        })
        l.addView(CheckBox(this).apply {
            text = "कुंजी दबने पर हल्का कंपन"
            isChecked = prefs.getBoolean("vibrate", false)
            setOnCheckedChangeListener { _, v -> prefs.edit().putBoolean("vibrate", v).apply() }
        })
        seek(l, "Turbo गति (ms, कम = तेज़)", "turbo_ms", 20, 300, 80)
        seek(l, "पिन का साइज़", "pin_r", 30, 100, 55)
        seek(l, "लोगो का साइज़", "logo_size", 70, 220, 120)
        seek(l, "PLAY में लोगो की पारदर्शिता (%)", "logo_alpha", 15, 100, 60)
        l.addView(TextView(this).apply {
            textSize = 15f; setPadding(0, 32, 0, 0)
            text = "कैसे चलाएँ:\n\n" +
                "• सर्विस चालू करने पर स्क्रीन पर KeyTap का गोल लोगो आता है। उसे खींचकर कहीं भी रख सकते हैं।\n\n" +
                "• लोगो पर टैप: सब कुंजियाँ बंद होकर EDIT खुलता है (नारंगी घेरा) और नीचे ⌖ व >_ आ जाते हैं।\n" +
                "• दोबारा टैप: सब बंद होकर नॉर्मल फ़ोन मोड, और आपकी सारी कुंजियाँ काम करती हैं (हरा घेरा, लोगो हल्का)।\n" +
                "• लोगो को लंबा दबाएँ: OFF (भूरा), दोबारा लंबा दबाएँ: PLAY।\n\n" +
                "⌖ : कोऑर्डिनेट पिकर। लाल निशान खींचें, नीचे X, Y दिखेगा। उस पर टैप करें तो कंसोल में 'tap X Y' लिखा आएगा।\n" +
                ">_ : कमांड कंसोल। 'help' लिखकर सारी कमांड देखें।\n\n" +
                "EDIT में: खाली जगह टैप → कीबोर्ड/वॉल्यूम की कुंजी दबाएँ → पिन बन गया। पिन टैप = कुंजी बदलें, लंबा दबाएँ = हटाएँ।\n\n" +
                "कंसोल के उदाहरण:\n" +
                "tap 540 1200\n" +
                "swipe up\n" +
                "multi 300 1500 800 1500   (दो उँगलियाँ एक साथ)\n" +
                "repeat 5 tap 540 1200\n" +
                "bind E tap @   (@ = पिकर की जगह)\n" +
                "bind VOLUME_UP tap @\n" +
                "bind F press @   (F दबाए रखो = छुअन टिकी रहे)\n" +
                "bind Q tap 100 200; wait 300; tap 400 500\n" +
                "bind ESCAPE back\n" +
                "auto 540 1200 100   (अपने-आप क्लिक)\n" +
                "keys on   (हर दबी कुंजी का नाम स्क्रीन पर दिखता है, जाँच के लिए)\n" +
                "lock   (प्रोफ़ाइल को इसी ऐप पर रोक दो)\n\n" +
                "SHIZUKU मोड (असली मल्टी-टच, माउस कैमरा):\n" +
                "• Shizuku ऐप चालू करके ऊपर वाला Shizuku बटन दबाएँ। जुड़ने पर सारी क्रियाएँ एक साथ चलती हैं।\n" +
                "• 'joystick @ 180' : पिकर की जगह WASD जॉयस्टिक (r=180px)।\n" +
                "• PLAY में 🖱 बटन या ALT_LEFT दबाने पर AIM: माउस छिपता है और कैमरा घूमता है। Esc = वापस CURSOR।\n" +
                "• 'bind MOUSE_LEFT press @' : माउस क्लिक = फ़ायर (टिकी हुई छुअन)।\n" +
                "• 'look sens 1.5 1.5' : माउस की संवेदनशीलता।\n\n" +
                "• F12 दबाकर PLAY और OFF बदल सकते हैं।\n" +
                "• हर ऐप/गेम की बाइंडिंग अलग-अलग अपने-आप सेव होती है।\n" +
                "• एक समय में एक ही क्रिया चलती है (Android की सीमा)।"
        })
        setContentView(ScrollView(this).apply {
            addView(l, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        })
    }

    private fun toastMsg(s: String) = Toast.makeText(this, s, Toast.LENGTH_SHORT).show()

    private fun refreshStatus() {
        status.text = (if (KeyTapService.instance != null) "✅ सर्विस चालू है" else "❌ सर्विस बंद है") +
            "\nShizuku चालू: ${ShizukuBridge.available()}  |  जुड़ा: ${ShizukuBridge.bound}" +
            "\nOverlay अनुमति: ${Settings.canDrawOverlays(this)}"
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }
}
