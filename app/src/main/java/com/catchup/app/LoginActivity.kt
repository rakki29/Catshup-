package com.catchup.app

import android.annotation.SuppressLint
import android.os.Bundle
import android.webkit.CookieManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class LoginActivity : AppCompatActivity() {

    private var webView: WebView? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        val wv: WebView = findViewById(R.id.webLogin)
        webView = wv
        val btnSave: Button = findViewById(R.id.btnSaveSession)
        val btnClear: Button = findViewById(R.id.btnClearCookies)

        try {
            wv.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            }
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true)
            wv.webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    CookieManager.getInstance().flush()
                }
            }
            wv.loadUrl("https://www.aljazeera360.com/")
        } catch (_: Exception) {
        }

        btnClear.setOnClickListener {
            CookieManager.getInstance().removeAllCookies {
                Toast.makeText(this, "تم مسح بيانات الجلسة", Toast.LENGTH_SHORT).show()
            }
        }

        btnSave.setOnClickListener {
            CookieManager.getInstance().flush()
            Toast.makeText(this, "تم حفظ الجلسة", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onDestroy() {
        try {
            webView?.stopLoading()
            webView?.destroy()
        } catch (_: Exception) {
        }
        webView = null
        super.onDestroy()
    }
}
