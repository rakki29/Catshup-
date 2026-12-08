package com.catchup.app

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class HomeFragment(private val onSelectChannel: (String) -> Unit) : Fragment() {

    private lateinit var tvAccountStatus: TextView
    private lateinit var recyclerRecent: RecyclerView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val v = inflater.inflate(R.layout.fragment_home, container, false)
        val card2M: LinearLayout = v.findViewById(R.id.card2M)
        val cardAJ360: LinearLayout = v.findViewById(R.id.cardAJ360)
        tvAccountStatus = v.findViewById(R.id.tvAccountStatus)
        recyclerRecent = v.findViewById(R.id.recyclerRecent)

        recyclerRecent.layoutManager = LinearLayoutManager(requireContext())

        card2M.setOnClickListener {
            SessionStore.setActiveChannel(requireContext(), "2M")
            onSelectChannel("2M")
        }

        cardAJ360.setOnClickListener {
            SessionStore.setActiveChannel(requireContext(), "AJ360")
            onSelectChannel("AJ360")
        }

        refreshStatus()
        return v
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun refreshStatus() {
        if (!isAdded) return
        tvAccountStatus.text = if (SessionStore.hasAJ360Cookies()) {
            "حالة الحساب: جلسة الجزيرة 360 نشطة ومحفوظة"
        } else {
            "حالة الحساب: غير مسجل الدخول بعد (يمكنك الدخول من الإعدادات)"
        }
        val recent = SessionStore.getRecent(requireContext())
        recyclerRecent.adapter = EpisodeAdapter(recent) { ep ->
            startActivity(Intent(requireContext(), PlayerActivity::class.java).apply {
                putExtra("PAGE_URL", ep.url)
                putExtra("TITLE", ep.title)
                putExtra("CHANNEL", ep.channel)
            })
        }
    }
}
