package com.catchup.app

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.webkit.*
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

class PlayerActivity : AppCompatActivity() {

    private var player: ExoPlayer? = null
    private lateinit var playerView: PlayerView
    private lateinit var tvExtracting: TextView
    private var hiddenWebView: WebView? = null
    private var isStreamStarted = false

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_player)

        playerView = findViewById(R.id.playerView)
        tvExtracting = findViewById(R.id.tvExtracting)

        val pageUrl = intent.getStringExtra("PAGE_URL") ?: ""
        if (pageUrl.isEmpty()) {
            finish()
            return
        }

        // إذا كان الرابط مباشراً بالفعل
        if (pageUrl.contains(".m3u8") || pageUrl.contains(".mp4")) {
            startExoPlayer(pageUrl)
        } else {
            extractStreamFromPage(pageUrl)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun extractStreamFromPage(pageUrl: String) {
        hiddenWebView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.mediaPlaybackRequiresUserGesture = false
            settings.userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"

            val cookieManager = CookieManager.getInstance()
            cookieManager.setAcceptCookie(true)
            cookieManager.setAcceptThirdPartyCookies(this, true)

            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(
                    view: WebView?,
                    request: WebResourceRequest?
                ): WebResourceResponse? {
                    val url = request?.url.toString()
                    if (!isStreamStarted && (url.contains(".m3u8") || url.contains(".mp4")) &&
                        !url.contains("ads") && !url.contains("doubleclick") && !url.contains("imasdk")
                    ) {
                        isStreamStarted = true
                        runOnUiThread {
                            startExoPlayer(url)
                        }
                    }
                    return super.shouldInterceptRequest(view, request)
                }
            }
            loadUrl(pageUrl)
        }
    }

    private fun startExoPlayer(streamUrl: String) {
        tvExtracting.visibility = View.GONE
        hiddenWebView?.stopLoading()
        hiddenWebView?.destroy()
        hiddenWebView = null

        player = ExoPlayer.Builder(this).build().also { exo ->
            playerView.player = exo
            val mediaItem = MediaItem.fromUri(Uri.parse(streamUrl))
            exo.setMediaItem(mediaItem)
            exo.prepare()
            exo.playWhenReady = true
        }
    }

    override fun onStop() {
        super.onStop()
        player?.release()
        player = null
    }

    override fun onDestroy() {
        super.onDestroy()
        hiddenWebView?.destroy()
        player?.release()
    }
}
