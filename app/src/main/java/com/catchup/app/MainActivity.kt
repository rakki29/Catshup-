package com.catchup.app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var rootContainer: FrameLayout
    private var currentChannel = "2M"
    private var onLandingScreen = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        rootContainer = findViewById(R.id.rootContainer)
        currentChannel = PrefsStore.getChannel(this)
        showLandingHub()
    }

    private fun showLandingHub() {
        onLandingScreen = true
        val view = LayoutInflater.from(this).inflate(R.layout.view_landing_hub, rootContainer, false)
        rootContainer.removeAllViews()
        rootContainer.addView(view)

        val card2M: LinearLayout = view.findViewById(R.id.cardHero2M)
        val cardAJ360: LinearLayout = view.findViewById(R.id.cardHeroAJ360)
        val btnEnter: Button = view.findViewById(R.id.btnEnterStudio)
        val btnSettings: Button = view.findViewById(R.id.btnLandingSettings)
        val tvAJStatus: TextView = view.findViewById(R.id.tvLandingAJStatus)
        val tvHint: TextView = view.findViewById(R.id.tvLandingHint)

        tvAJStatus.text = if (PrefsStore.hasAJ360Session(this)) {
            "حساب الجزيرة 360 متصل • الجلسة محفوظة."
        } else {
            "برامج وحوارات ووثائقيات en mode replay • تسجيل الدخول عبر الجزيرة 360."
        }

        fun updateSelectionVisual() {
            tvHint.text = if (currentChannel == "2M") {
                "المحددة حالياً: دوزيم 2M (en mode replay) — اضغط الدخول أو انقر على البطاقة"
            } else {
                "المحددة حالياً: الجزيرة 360 (en mode replay) — اضغط الدخول أو انقر على البطاقة"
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

    private fun showStudioWorkspace(channel: String) {
        onLandingScreen = false
        currentChannel = channel
        PrefsStore.setChannel(this, channel)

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

        btnWeb.text = "دخول الجزيرة 360"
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

        fun openVideoPlayer(ep: CuratedEpisode) {
            startActivity(Intent(this, PlayerActivity::class.java).apply {
                putExtra("TITLE", ep.title)
                putExtra("STREAM_URL", ep.pageUrl)
                putExtra("DATE_LABEL", ep.dateLabel)
                putExtra("CHANNEL", ep.channel)
            })
        }

        fun renderRandomSelection() {
            recyclerCenter.visibility = View.VISIBLE
            tvStageTitle.text = "مختارات RANDOM لجميع البرامج"
            val curated = CatalogData.buildRandomCuratedPool(channel)
            recyclerCenter.adapter = CuratedEpisodeAdapter(curated) { ep ->
                openVideoPlayer(ep)
            }
        }

        val programs = CatalogData.programsFor(channel)
        recyclerPrograms.adapter = ProgramColumnAdapter(programs) { prog ->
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
                openVideoPlayer(ep)
            }
            progressCenter.visibility = View.GONE
        }

        btnRandom.setOnClickListener { renderRandomSelection() }

        btnWeb.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        btnSwitch.setOnClickListener {
            val next = if (channel == "2M") "AJ360" else "2M"
            showStudioWorkspace(next)
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        btnBack.setOnClickListener { showLandingHub() }

        renderRandomSelection()
        recyclerPrograms.requestFocus()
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
}
