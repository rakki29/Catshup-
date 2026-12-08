package com.catchup.app

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.*
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.json.JSONArray

class EpisodesFragment : Fragment() {

    private lateinit var recycler: RecyclerView
    private lateinit var progress: ProgressBar
    private lateinit var tvHeader: TextView
    private lateinit var liveWebView: WebView
    private var currentChannel = "2M"
    private var scraperWebView: WebView? = null
    private val handler = Handler(Looper.getMainLooper())

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v = inflater.inflate(R.layout.fragment_episodes, container, false)
        recycler = v.findViewById(R.id.recyclerEpisodes)
        progress = v.findViewById(R.id.progressEpisodes)
        tvHeader = v.findViewById(R.id.tvEpisodesHeader)
        liveWebView = v.findViewById(R.id.liveExtractorWebView)

        val btn2M: Button = v.findViewById(R.id.btnSwitch2M)
        val btnAJ: Button = v.findViewById(R.id.btnSwitchAJ)
        val btnInteractive: Button = v.findViewById(R.id.btnOpenInteractive)

        recycler.layoutManager = LinearLayoutManager(requireContext())
        currentChannel = SessionStore.getActiveChannel(requireContext())

        setupLiveExtractorWebView()

        btn2M.setOnClickListener {
            currentChannel = "2M"
            SessionStore.setActiveChannel(requireContext(), "2M")
            loadChannelEpisodes("2M")
        }

        btnAJ.setOnClickListener {
            currentChannel = "AJ360"
            SessionStore.setActiveChannel(requireContext(), "AJ360")
            loadChannelEpisodes("AJ360")
        }

        btnInteractive.setOnClickListener {
            toggleInteractiveMode()
        }

        loadChannelEpisodes(currentChannel)
        return v
    }

    private fun toggleInteractiveMode() {
        if (liveWebView.visibility == View.VISIBLE) {
            liveWebView.visibility = View.GONE
            recycler.visibility = View.VISIBLE
            tvHeader.text = "قائمة البرامج (الأحدث إلى الأقدم)"
        } else {
            recycler.visibility = View.GONE
            liveWebView.visibility = View.VISIBLE
            val url = if (currentChannel == "2M") "https://2m.ma/ar/replay" else "https://www.aljazeera360.com/"
            tvHeader.text = "تصفح مباشر والتقاط الحلقات — $currentChannel"
            liveWebView.loadUrl(url)
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun setupLiveExtractorWebView() {
        liveWebView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            mediaPlaybackRequiresUserGesture = false
            userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
        }
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(liveWebView, true)

        liveWebView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? {
                val streamUrl = request?.url?.toString() ?: ""
                if ((streamUrl.contains(".m3u8") || streamUrl.contains(".mp4")) &&
                    !streamUrl.contains("ads") && !streamUrl.contains("doubleclick") && !streamUrl.contains("imasdk")
                ) {
                    handler.post {
                        if (isAdded) {
                            val title = view?.title ?: "حلقة مباشرة"
                            SessionStore.saveRecent(requireContext(), title, streamUrl, currentChannel)
                            startActivity(Intent(requireContext(), PlayerActivity::class.java).apply {
                                putExtra("PAGE_URL", streamUrl)
                                putExtra("TITLE", title)
                                putExtra("CHANNEL", currentChannel)
                            })
                        }
                    }
                }
                return super.shouldInterceptRequest(view, request)
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    private fun loadChannelEpisodes(channel: String) {
        if (!isAdded) return
        liveWebView.visibility = View.GONE
        recycler.visibility = View.VISIBLE
        progress.visibility = View.VISIBLE
        tvHeader.text = "جاري تحميل أحدث حلقات $channel..."
        recycler.adapter = null

        val targetUrl = if (channel == "2M") "https://2m.ma/ar/replay" else "https://www.aljazeera360.com/"

        scraperWebView?.destroy()
        scraperWebView = WebView(requireContext()).apply {
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                userAgentString = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            }
            CookieManager.getInstance().setAcceptCookie(true)
            CookieManager.getInstance().setAcceptThirdPartyCookies(this, true)

            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    CookieManager.getInstance().flush()
                    handler.postDelayed({
                        if (!isAdded || view == null) return@postDelayed
                        val js = """
                            (function() {
                                var links = Array.from(document.querySelectorAll('a[href]'));
                                var out = [];
                                var seen = {};
                                for (var i = 0; i < links.length; i++) {
                                    var h = links[i].href || '';
                                    var t = (links[i].innerText || links[i].getAttribute('title') || links[i].getAttribute('aria-label') || '').trim().replace(/\s+/g, ' ');
                                    if (t.length > 4 && h.startsWith('http') && !seen[h]) {
                                        seen[h] = true;
                                        out.push({title: t, url: h});
                                    }
                                }
                                return JSON.stringify(out.slice(0, 60));
                            })();
                        """.trimIndent()
                        view.evaluateJavascript(js) { rawJson ->
                            if (!isAdded) return@evaluateJavascript
                            progress.visibility = View.GONE
                            val parsed = parseCandidates(channel, rawJson ?: "[]")
                            if (parsed.isEmpty()) {
                                tvHeader.text = "لم تظهر قائمة تلقائية — اضغط (تصفح مباشر / التقاط)"
                            } else {
                                tvHeader.text = "أحدث ${parsed.size} حلقة — $channel (من الأحدث للأقدم)"
                                recycler.adapter = EpisodeAdapter(parsed) { ep ->
                                    SessionStore.saveRecent(requireContext(), ep.title, ep.url, ep.channel)
                                    startActivity(Intent(requireContext(), PlayerActivity::class.java).apply {
                                        putExtra("PAGE_URL", ep.url)
                                        putExtra("TITLE", ep.title)
                                        putExtra("CHANNEL", ep.channel)
                                    })
                                }
                            }
                        }
                    }, 2500)
                }
            }
            loadUrl(targetUrl)
        }
    }

    private fun parseCandidates(channel: String, rawJson: String): List<EpisodeItem> {
        val list = mutableListOf<EpisodeItem>()
        try {
            val cleaned = rawJson.trim().removeSurrounding("\"")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\")
            val arr = JSONArray(cleaned)
            var rank = 1
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val title = obj.optString("title").trim()
                val href = obj.optString("url").trim()
                val valid = if (channel == "2M") {
                    href.contains("2m.ma") && !href.endsWith("/replay") && !href.endsWith("/ar")
                } else {
                    href.contains("aljazeera360.com") && href.length > "https://www.aljazeera360.com/".length
                }
                if (valid && title.length > 4) {
                    list.add(EpisodeItem(title, href, channel, rank++))
                }
            }
        } catch (_: Exception) {
        }
        return list
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacksAndMessages(null)
        scraperWebView?.destroy()
        scraperWebView = null
    }
}
