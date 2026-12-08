package com.catchup.app

import android.content.Context
import android.webkit.CookieManager

object SessionStore {
    private const val PREFS = "catchup_prefs"
    private const val KEY_CHANNEL = "active_channel"
    private const val KEY_RECENT = "recent_episodes"

    fun setActiveChannel(context: Context, channel: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_CHANNEL, channel).apply()
    }

    fun getActiveChannel(context: Context): String {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_CHANNEL, "2M") ?: "2M"
    }

    fun hasAJ360Cookies(): Boolean {
        val c1 = CookieManager.getInstance().getCookie("https://www.aljazeera360.com") ?: ""
        val c2 = CookieManager.getInstance().getCookie("https://aljazeera360.com") ?: ""
        return c1.isNotBlank() || c2.isNotBlank()
    }

    fun saveRecent(context: Context, title: String, url: String, channel: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val existing = prefs.getString(KEY_RECENT, "") ?: ""
        val entry = "$channel||$title||$url"
        val parts = existing.split("##")
            .filter { it.isNotBlank() && !it.endsWith("||$url") }
            .toMutableList()
        parts.add(0, entry)
        val trimmed = parts.take(8).joinToString("##")
        prefs.edit().putString(KEY_RECENT, trimmed).apply()
    }

    fun getRecent(context: Context): List<EpisodeItem> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_RECENT, "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("##").mapIndexedNotNull { idx, item ->
            val p = item.split("||")
            if (p.size >= 3) EpisodeItem(p[1], p[2], p[0], idx + 1) else null
        }
    }
}
