package com.catchup.app

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var layoutExtracting: LinearLayout
    private lateinit var tvPlayerStatus: TextView
    private var hiddenWebView: WebView? = null
    private val handler = Handler(Looper.getMainLooper())
    private var streamStarted = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        playerView = findViewById(R.id.playerView)
        layoutExtracting = findViewById(R.id.layoutExtracting)
        tvPlayerStatus = findViewById(R.id.tvPlayerStatus)

        val targetUrl = intent.getStringExtra("PAGE_URL") ?: ""
        if (targetUrl.isBlank()) {
            finish()
            return
        }

        if (targetUrl.contains(".m3u8") || targetUrl.contains(".mp4")) {
            playStream(targetUrl)
        } else {
            extractStream(targetUrl)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun extractStream(pageUrl: String) {
        tvPlayerStatus.text = "جاري التقاط البث..."
        try {
            val wv = WebView(this)
            hiddenWebView = wv
            wv.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                mediaPlaybackRequiresUserGesture = false
                userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            }
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true)
            wv.webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val u = request?.url?.toString() ?: ""
                    if (!streamStarted && (u.contains(".m3u8") || u.contains(".mp4")) &&
                        !u.contains("ads") && !u.contains("doubleclick") && !u.contains("imasdk")
                    ) {
                        streamStarted = true
                        handler.post {
                            if (!isFinishing && !isDestroyed) {
                                playStream(u)
                            }
                        }
                    }
                    return super.shouldInterceptRequest(view, request)
                }
            }
            wv.loadUrl(pageUrl)
        } catch (_: Exception) {
            tvPlayerStatus.text = "تعذر تشغيل البث تلقائياً"
        }
    }

    private fun playStream(streamUrl: String) {
        try {
            layoutExtracting.visibility = View.GONE
            hiddenWebView?.stopLoading()
            hiddenWebView?.destroy()
            hiddenWebView = null

            player?.release()
            player = ExoPlayer.Builder(this).build().also { exo ->
                playerView.player = exo
                exo.setMediaItem(MediaItem.fromUri(Uri.parse(streamUrl)))
                exo.prepare()
                exo.playWhenReady = true
            }
        } catch (_: Exception) {
            tvPlayerStatus.text = "خطأ أثناء تشغيل الفيديو"
        }
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        try {
            hiddenWebView?.stopLoading()
            hiddenWebView?.destroy()
        } catch (_: Exception) {
        }
        hiddenWebView = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
