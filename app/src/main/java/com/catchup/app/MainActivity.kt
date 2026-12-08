package com.catchup.app

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.*
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private lateinit var streamBar: LinearLayout
    private var detectedStreamUrl: String? = null

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        streamBar = findViewById(R.id.streamBar)
        val btnPlayExternal: Button = findViewById(R.id.btnPlayExternal)
        val btnCopyUrl: Button = findViewById(R.id.btnCopyUrl)
        val btn2M: Button = findViewById(R.id.btn2M)
        val btnAJ360: Button = findViewById(R.id.btnAJ360)

        setupWebView()

        webView.loadUrl("https://2m.ma/ar/replay")

        btn2M.setOnClickListener {
            resetStreamBar()
            webView.loadUrl("https://2m.ma/ar/replay")
        }

        btnAJ360.setOnClickListener {
            resetStreamBar()
            webView.loadUrl("https://www.aljazeera360.com/")
        }

        btnPlayExternal.setOnClickListener {
            detectedStreamUrl?.let { url ->
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(Uri.parse(url), "video/*")
                }
                startActivity(Intent.createChooser(intent, "اختر مشغل الفيديو أو تطبيق البث"))
            }
        }

        btnCopyUrl.setOnClickListener {
            detectedStreamUrl?.let { url ->
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("Stream URL", url)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "تم نسخ رابط الفيديو!", Toast.LENGTH_SHORT).show()
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })
    }

    private fun resetStreamBar() {
        detectedStreamUrl = null
        streamBar.visibility = View.GONE
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebView() {
        val settings = webView.settings
        settings.javaScriptEnabled = true
        settings.domStorageEnabled = true
        settings.databaseEnabled = true
        settings.mediaPlaybackRequiresUserGesture = false
        settings.userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"

        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, true)

        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                CookieManager.getInstance().flush()
            }

            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val url = request?.url.toString()
                if ((url.contains(".m3u8") || url.contains(".mp4")) &&
                    !url.contains("ads") && !url.contains("doubleclick") && !url.contains("imasdk")
                ) {
                    runOnUiThread {
                        if (detectedStreamUrl != url) {
                            detectedStreamUrl = url
                            streamBar.visibility = View.VISIBLE
                            Toast.makeText(this@MainActivity, "تم التقاط رابط الحلقة!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }
                return super.shouldInterceptRequest(view, request)
            }
        }
    }
}
