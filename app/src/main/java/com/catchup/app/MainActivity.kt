package com.catchup.app

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.webkit.CookieManager
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.*
import org.jsoup.Jsoup

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerPrograms: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvStatus: TextView
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        recyclerPrograms = findViewById(R.id.recyclerPrograms)
        progressBar = findViewById(R.id.progressBar)
        tvStatus = findViewById(R.id.tvStatus)

        val btnSettings: Button = findViewById(R.id.btnSettings)
        val btn2M: Button = findViewById(R.id.btnChannel2M)
        val btnAJ360: Button = findViewById(R.id.btnChannelAJ360)

        recyclerPrograms.layoutManager = LinearLayoutManager(this)

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btn2M.setOnClickListener {
            loadPrograms("2M", "https://2m.ma/ar/replay")
        }

        btnAJ360.setOnClickListener {
            loadPrograms("الجزيرة 360", "https://www.aljazeera360.com/")
        }

        // تحميل قناة 2M افتراضياً عند الفتح
        loadPrograms("2M", "https://2m.ma/ar/replay")
    }

    private fun loadPrograms(channel: String, url: String) {
        progressBar.visibility = View.VISIBLE
        tvStatus.text = "جاري جلب أحدث برامج $channel..."
        recyclerPrograms.adapter = null

        scope.launch {
            val list = withContext(Dispatchers.IO) {
                fetchProgramsFromWeb(channel, url)
            }
            progressBar.visibility = View.GONE
            if (list.isEmpty()) {
                tvStatus.text = "لم يتم العثور على حلقات مباشرة. تأكد من تسجيل الدخول في الإعدادات للجزيرة 360."
            } else {
                tvStatus.text = "برامج $channel (${list.size} برنامج - من الأحدث للأقدم)"
                recyclerPrograms.adapter = ProgramAdapter(list) { selected ->
                    val intent = Intent(this@MainActivity, PlayerActivity::class.java).apply {
                        putExtra("PAGE_URL", selected.pageUrl)
                        putExtra("TITLE", selected.title)
                    }
                    startActivity(intent)
                }
            }
        }
    }

    private fun fetchProgramsFromWeb(channel: String, url: String): List<ProgramItem> {
        val results = mutableListOf<ProgramItem>()
        val seenUrls = mutableSetOf<String>()
        try {
            val cookies = CookieManager.getInstance().getCookie(url) ?: ""
            val doc = Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36")
                .header("Cookie", cookies)
                .timeout(15000)
                .get()

            val links = doc.select("a[href]")
            var index = 0
            for (link in links) {
                val href = link.absUrl("href")
                var title = link.text().trim()
                if (title.isEmpty()) {
                    title = link.attr("title").trim()
                }

                val isRelevant = if (channel == "2M") {
                    href.contains("2m.ma") && (href.contains("/replay/") || href.contains("/news/") || href.contains("/episode/"))
                } else {
                    href.contains("aljazeera360.com") && (href.contains("/program/") || href.contains("/episode/") || href.contains("/watch/") || href.contains("/video/"))
                }

                if (isRelevant && title.length > 4 && !seenUrls.contains(href)) {
                    seenUrls.add(href)
                    results.add(ProgramItem(title, href, channel, index++))
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return results
    }

    override fun onDestroy() {
        super.onDestroy()
        scope.cancel()
    }
}
