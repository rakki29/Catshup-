package com.catchup.app

import android.content.Context
import android.webkit.CookieManager

object PrefsStore {
    private const val PREFS = "catchup_tv_prefs"
    private const val KEY_CHANNEL = "selected_channel"
    private const val KEY_AUTO_LIVE = "auto_open_live_stream"

    fun setChannel(context: Context, channel: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(KEY_CHANNEL, channel).apply()
    }

    fun getChannel(context: Context): String {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_CHANNEL, "2M") ?: "2M"
    }

    fun setAutoLive(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_AUTO_LIVE, enabled).apply()
    }

    fun isAutoLive(context: Context): Boolean {
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_AUTO_LIVE, true)
    }

    fun hasAJ360Session(): Boolean {
        return try {
            val cm = CookieManager.getInstance()
            val c1 = cm.getCookie("https://www.aljazeera360.com") ?: ""
            val c2 = cm.getCookie("https://aljazeera360.com") ?: ""
            c1.isNotBlank() || c2.isNotBlank()
        } catch (_: Exception) {
            false
        }
    }
}
