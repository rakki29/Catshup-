package com.catchup.app

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var tvTopTitle: TextView
    private lateinit var tvBadge: TextView
    private lateinit var bottomNav: BottomNavigationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvTopTitle = findViewById(R.id.tvTopTitle)
        tvBadge = findViewById(R.id.tvActiveChannelBadge)
        bottomNav = findViewById(R.id.bottomNav)

        updateChannelBadge(SessionStore.getActiveChannel(this))

        bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> {
                    tvTopTitle.text = "CatchUp Studio"
                    openFragment(HomeFragment { ch ->
                        updateChannelBadge(ch)
                        bottomNav.selectedItemId = R.id.nav_episodes
                    })
                    true
                }
                R.id.nav_episodes -> {
                    tvTopTitle.text = "البرامج والحلقات"
                    openFragment(EpisodesFragment())
                    true
                }
                R.id.nav_settings -> {
                    tvTopTitle.text = "الإعدادات"
                    openFragment(SettingsFragment())
                    true
                }
                else -> false
            }
        }

        if (savedInstanceState == null) {
            bottomNav.selectedItemId = R.id.nav_home
        }
    }

    private fun updateChannelBadge(channel: String) {
        if (channel == "2M") {
            tvBadge.text = "2M"
            tvBadge.setBackgroundResource(R.drawable.bg_badge_green)
        } else {
            tvBadge.text = "AJ 360"
            tvBadge.setBackgroundResource(R.drawable.bg_badge_blue)
        }
    }

    private fun openFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }
}
