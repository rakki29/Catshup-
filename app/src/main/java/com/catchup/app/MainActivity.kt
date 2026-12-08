package com.catchup.app

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.webkit.CookieManager
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray

class MainActivity : AppCompatActivity() {

    private lateinit var rootContainer: FrameLayout
    private val handler = Handler(Looper.getMainLooper())
    private var currentChannel = "2M"
    private var onLandingScreen = true
    private var liveWebViewRef: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        rootContainer = findViewById(R.id.rootContainer)
        currentChannel = PrefsStore.getChannel(this)
        showLandingHub()
    }

    private fun showLandingHub() {
        onLandingScreen = true
        destroyLiveWebView()
        val view = LayoutInflater.from(this).inflate(R.layout.view_landing_hub, rootContainer, false)
        rootContainer.removeAllViews()
        rootContainer.addView(view)

        val card2M: LinearLayout = view.findViewById(R.id.cardHero2M)
        val cardAJ360: LinearLayout = view.findViewById(R.id.cardHeroAJ360)
        val btnEnter: Button = view.findViewById(R.id.btnEnterStudio)
        val btnSettings: Button = view.findViewById(R.id.btnLandingSettings)
        val tvAJStatus: TextView = view.findViewById(R.id.tvLandingAJStatus)
        val tvHint: TextView = view.findViewById(R.id.tvLandingHint)

        tvAJStatus.text = if (PrefsStore.hasAJ360Session()) {
            "جلسة الجزيرة 360 مفعّلة • برامج وحوارات ووثائقيات en mode replay."
        } else {
            "برامج وحوارات ووثائقيات en mode replay • يمكنك ربط الحساب من الإعدادات."
        }

        fun updateSelectionVisual() {
            if (currentChannel == "2M") {
                tvHint.text = "المحددة حالياً: دوزيم 2M (en mode replay) — اضغط الدخول أو انقر على البطاقة"
            } else {
                tvHint.text = "المحددة حالياً: الجزيرة 360 (en mode replay) — اضغط الدخول أو انقر على البطاقة"
            }
        }
        updateSelectionVisual()

        card2M.setOnClickListener {
            currentChannel = "2M"
            PrefsStore.setChannel(this, "2M")
            showStudioWorkspace("2M")
        }
        card2M.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                currentChannel = "2M"
                PrefsStore.setChannel(this, "2M")
                updateSelectionVisual()
            }
        }

        cardAJ360.setOnClickListener {
            currentChannel = "AJ360"
            PrefsStore.setChannel(this, "AJ360")
            showStudioWorkspace("AJ360")
        }
        cardAJ360.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) {
                currentChannel = "AJ360"
                PrefsStore.setChannel(this, "AJ360")
                updateSelectionVisual()
            }
        }

        btnEnter.setOnClickListener {
            showStudioWorkspace(currentChannel)
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        card2M.requestFocus()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun showStudioWorkspace(channel: String) {
        onLandingScreen = false
        currentChannel = channel
        PrefsStore.setChannel(this, channel)
        destroyLiveWebView()

        val view = LayoutInflater.from(this).inflate(R.layout.view_studio_workspace, rootContainer, false)
        rootContainer.removeAllViews()
        rootContainer.addView(view)

        val btnBack: Button = view.findViewById(R.id.btnBackLanding)
        val btnSwitch: Button = view.findViewById(R.id.btnSwitchChannel)
        val btnSettings: Button = view.findViewById(R.id.btnColumnSettings)
        val tvColTitle: TextView = view.findViewById(R.id.tvColumnTitle)
        val tvPlatformTag: TextView = view.findViewById(R.id.tvActivePlatformTag)
        val tvStageTitle: TextView = view.findViewById(R.id.tvStageTitle)
        val btnRandom: Button = view.findViewById(R.id.btnRollRandom)
        val btnWeb: Button = view.findViewById(R.id.btnWebCapture)
        val progressCenter: ProgressBar = view.findViewById(R.id.progressCenter)
        val recyclerPrograms: RecyclerView = view.findViewById(R.id.recyclerProgramsColumn)
        val recyclerCenter: RecyclerView = view.findViewById(R.id.recyclerCenterFeed)
        val webCenter: WebView = view.findViewById(R.id.webCenterLive)
        liveWebViewRef = webCenter

        recyclerPrograms.layoutManager = LinearLayoutManager(this)
        recyclerCenter.layoutManager = LinearLayoutManager(this)

        if (channel == "2M") {
            tvColTitle.text = "برامج دوزيم 2M الكاملة"
            tvPlatformTag.text = "2M • REPLAY محدث"
            tvPlatformTag.setBackgroundResource(R.drawable.bg_pill_emerald)
        } else {
            tvColTitle.text = "برامج الجزيرة 360 الكاملة"
            tvPlatformTag.text = "AL JAZEERA 360 • REPLAY محدث"
            tvPlatformTag.setBackgroundResource(R.drawable.bg_pill_cyan)
        }

        setupWebViewSafe(webCenter)

        fun openEpisodeTarget(title: String, pageUrl: String) {
            if (PrefsStore.isAutoLive(this)) {
                startActivity(Intent(this, PlayerActivity::class.java).apply {
                    putExtra("PAGE_URL", pageUrl)
                    putExtra("TITLE", title)
                })
            } else {
                recyclerCenter.visibility = View.GONE
                webCenter.visibility = View.VISIBLE
                tvStageTitle.text = "البث والاستعراض المباشر: $title"
                webCenter.loadUrl(pageUrl)
            }
        }

        fun renderRandomSelection() {
            webCenter.visibility = View.GONE
            recyclerCenter.visibility = View.VISIBLE
            tvStageTitle.text = "مختارات RANDOM لجميع البرامج"
            val curated = CatalogData.buildRandomCuratedPool(channel)
            recyclerCenter.adapter = CuratedEpisodeAdapter(curated) { ep ->
                openEpisodeTarget(ep.title, ep.pageUrl)
            }
        }

        val programs = CatalogData.programsFor(channel)
        recyclerPrograms.adapter = ProgramColumnAdapter(programs) { prog ->
            webCenter.visibility = View.GONE
            recyclerCenter.visibility = View.VISIBLE
            progressCenter.visibility = View.VISIBLE
            tvStageTitle.text = "${prog.name} — أحدث الحلقات"

            val dates = CatalogData.recentDates(5)
            val initialList = dates.mapIndexed { i, d ->
                CuratedEpisode(
                    title = "${prog.name} — حلقة ${i + 1} ($d)",
                    programName = prog.name,
                    dateLabel = d,
                    pageUrl = prog.pageUrl,
                    channel = channel
                )
            }
            recyclerCenter.adapter = CuratedEpisodeAdapter(initialList) { ep ->
                openEpisodeTarget(ep.title, ep.pageUrl)
            }
            progressCenter.visibility = View.GONE
        }

        btnRandom.setOnClickListener {
            renderRandomSelection()
        }

        btnWeb.setOnClickListener {
            val url = if (channel == "2M") "https://2m.ma/ar/replay" else "https://www.aljazeera360.com/"
            if (webCenter.visibility == View.VISIBLE) {
                renderRandomSelection()
            } else {
                recyclerCenter.visibility = View.GONE
                webCenter.visibility = View.VISIBLE
                webCenter.requestFocus()
                tvStageTitle.text = "تصفح مباشر والتقاط — $channel"
                webCenter.loadUrl(url)
            }
        }

        btnSwitch.setOnClickListener {
            val next = if (channel == "2M") "AJ360" else "2M"
            showStudioWorkspace(next)
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        btnBack.setOnClickListener {
            showLandingHub()
        }

        renderRandomSelection()
        recyclerPrograms.requestFocus()
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupWebViewSafe(wv: WebView) {
        try {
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
                    if ((u.contains(".m3u8") || u.contains(".mp4")) &&
                        !u.contains("ads") && !u.contains("doubleclick") && !u.contains("imasdk")
                    ) {
                        handler.post {
                            if (!isFinishing && !isDestroyed) {
                                startActivity(Intent(this@MainActivity, PlayerActivity::class.java).apply {
                                    putExtra("PAGE_URL", u)
                                    putExtra("TITLE", view?.title ?: "بث مباشر")
                                })
                            }
                        }
                    }
                    return super.shouldInterceptRequest(view, request)
                }
            }
        } catch (_: Exception) {
        }
    }

    private fun destroyLiveWebView() {
        try {
            liveWebViewRef?.stopLoading()
            liveWebViewRef?.destroy()
        } catch (_: Exception) {
        }
        liveWebViewRef = null
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (!onLandingScreen) {
            showLandingHub()
        } else {
            @Suppress("DEPRECATION")
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        destroyLiveWebView()
        super.onDestroy()
    }
}
