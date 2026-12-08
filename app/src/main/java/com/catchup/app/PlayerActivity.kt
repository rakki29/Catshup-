package com.catchup.app

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var layoutExtracting: LinearLayout
    private lateinit var tvPlayerStatus: TextView
    private lateinit var btnOpenWebNow: Button
    private lateinit var btnClosePlayer: Button
    private var probeWebView: WebView? = null
    private val handler = Handler(Looper.getMainLooper())
    private var streamStarted = false
    private var fallbackTriggered = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        playerView = findViewById(R.id.playerView)
        layoutExtracting = findViewById(R.id.layoutExtracting)
        tvPlayerStatus = findViewById(R.id.tvPlayerStatus)
        btnOpenWebNow = findViewById(R.id.btnOpenWebNow)
        btnClosePlayer = findViewById(R.id.btnClosePlayer)

        val targetUrl = intent.getStringExtra("PAGE_URL") ?: ""
        if (targetUrl.isBlank()) {
            finish()
            return
        }

        btnClosePlayer.setOnClickListener {
            finish()
        }

        btnOpenWebNow.setOnClickListener {
            if (probeWebView == null) {
                prepareProbeWebView(targetUrl)
            }
            switchToInteractivePlayerView()
        }

        if (isDirectMediaUrl(targetUrl)) {
            playStream(targetUrl)
        } else {
            extractStream(targetUrl)
        }
    }

    private fun isDirectMediaUrl(url: String): Boolean {
        val lower = url.lowercase()
        return lower.contains(".m3u8") || lower.contains(".mp4") || lower.contains(".mpd")
    }

    private fun isCandidateMediaUrl(url: String): Boolean {
        val lower = url.lowercase()
        if (lower.contains("doubleclick") || lower.contains("googlesyndication") ||
            lower.contains("imasdk") || lower.contains("/ads") || lower.contains("adserver") ||
            lower.endsWith(".css") || lower.endsWith(".js") || lower.endsWith(".png") || lower.endsWith(".jpg")
        ) {
            return false
        }
        return lower.contains(".m3u8") || lower.contains(".mp4") ||
            lower.contains("manifest") || lower.contains("playlist.m3u8") || lower.contains("master.m3u8")
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun prepareProbeWebView(pageUrl: String): WebView {
        probeWebView?.let { existing ->
            return existing
        }
        val container = findViewById<FrameLayout>(android.R.id.content)
        val wv = WebView(this).apply {
            layoutParams = FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            alpha = 0.01f
        }
        container.addView(wv, 0)
        probeWebView = wv

        wv.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            mediaPlaybackRequiresUserGesture = false
            userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
        }
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(wv, true)
        wv.webChromeClient = WebChromeClient()

        wv.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val u = request?.url?.toString() ?: ""
                if (!streamStarted && isCandidateMediaUrl(u)) {
                    streamStarted = true
                    handler.post {
                        if (!isFinishing && !isDestroyed) {
                            tvPlayerStatus.text = "تم التقاط الرابط: تشغيل المشغل..."
                            playStream(u)
                        }
                    }
                }
                return super.shouldInterceptRequest(view, request)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                CookieManager.getInstance().flush()
                handler.postDelayed({
                    if (streamStarted || fallbackTriggered || isFinishing || isDestroyed) return@postDelayed
                    val js = """(function(){var vids=Array.from(document.querySelectorAll('video, source'));for(var i=0;i<vids.length;i++){var s=vids[i].src||vids[i].getAttribute('src')||'';if(s.startsWith('http'))return s;}var html=document.documentElement.innerHTML||'';var m=html.match(/https?:\/\/[^"'\s<>]+?\.(m3u8|mp4)[^"'\s<>]*/i);return m?m[0]:'';})()"""
                    view?.evaluateJavascript(js) { raw ->
                        val found = raw?.trim()?.removeSurrounding("\"") ?: ""
                        if (!streamStarted && found.startsWith("http") && isCandidateMediaUrl(found)) {
                            streamStarted = true
                            playStream(found)
                        }
                    }
                }, 1800)
            }
        }
        wv.loadUrl(pageUrl)
        return wv
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun extractStream(pageUrl: String) {
        tvPlayerStatus.text = "جاري فحص الصفحة لالتقاط رابط البث..."
        try {
            prepareProbeWebView(pageUrl)
            btnOpenWebNow.requestFocus()

            // Hard timeout (5.5s) so it NEVER stays stuck searching indefinitely
            handler.postDelayed({
                if (!streamStarted && !fallbackTriggered && !isFinishing && !isDestroyed) {
                    switchToInteractivePlayerView()
                }
            }, 5500)
        } catch (_: Exception) {
            switchToInteractivePlayerView()
        }
    }

    private fun switchToInteractivePlayerView() {
        if (streamStarted || fallbackTriggered || isFinishing || isDestroyed) return
        fallbackTriggered = true
        handler.removeCallbacksAndMessages(null)
        layoutExtracting.visibility = View.GONE
        playerView.visibility = View.GONE
        probeWebView?.apply {
            alpha = 1.0f
            visibility = View.VISIBLE
            bringToFront()
            invalidate()
            requestFocus()
        }
    }

    private fun playStream(streamUrl: String) {
        try {
            handler.removeCallbacksAndMessages(null)
            layoutExtracting.visibility = View.GONE
            playerView.visibility = View.VISIBLE
            playerView.bringToFront()

            val wv = probeWebView
            probeWebView = null
            wv?.let {
                (it.parent as? ViewGroup)?.removeView(it)
                it.stopLoading()
                it.destroy()
            }

            player?.release()
            player = ExoPlayer.Builder(this).build().also { exo ->
                playerView.player = exo
                exo.addListener(object : Player.Listener {
                    override fun onPlayerError(error: PlaybackException) {
                        if (!isFinishing && !isDestroyed) {
                            player?.release()
                            player = null
                            streamStarted = false
                            fallbackTriggered = false
                            switchToInteractivePlayerView()
                        }
                    }
                })
                exo.setMediaItem(MediaItem.fromUri(Uri.parse(streamUrl)))
                exo.prepare()
                exo.playWhenReady = true
            }
        } catch (_: Exception) {
            streamStarted = false
            fallbackTriggered = false
            switchToInteractivePlayerView()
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
            probeWebView?.let {
                (it.parent as? ViewGroup)?.removeView(it)
                it.stopLoading()
                it.destroy()
            }
        } catch (_: Exception) {
        }
        probeWebView = null
        player?.release()
        player = null
        super.onDestroy()
    }
}
