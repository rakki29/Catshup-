package com.catchup.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private val ajUrl = "https://www.aljazeera360.com/"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val tvTitle: TextView = findViewById(R.id.tvLoginTitle)
        val btnSave: Button = findViewById(R.id.btnSaveSession)
        val btnClear: Button = findViewById(R.id.btnClearCookies)

        tvTitle.text = "تسجيل الدخول عبر متصفح خارجي (Chrome) — الجزيرة 360"
        btnClear.text = "فتح Chrome"
        btnSave.text = "تأكيد الدخول"

        openExternalBrowser()

        btnClear.setOnClickListener {
            openExternalBrowser()
        }

        btnSave.setOnClickListener {
            PrefsStore.setExternalLoginConfirmed(this, true)
            Toast.makeText(this, "تم تأكيد حالة تسجيل الدخول في الجزيرة 360", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun openExternalBrowser() {
        try {
            val chromeIntent = Intent(Intent.ACTION_VIEW, Uri.parse(ajUrl)).apply {
                setPackage("com.android.chrome")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(chromeIntent)
            return
        } catch (_: Exception) {
        }

        try {
            val genericIntent = Intent(Intent.ACTION_VIEW, Uri.parse(ajUrl)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            startActivity(Intent.createChooser(genericIntent, "اختر المتصفح لتسجيل الدخول"))
        } catch (_: Exception) {
            Toast.makeText(this, "تعذر فتح المتصفح الخارجي على الجهاز", Toast.LENGTH_SHORT).show()
        }
    }
}
