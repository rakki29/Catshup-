package com.catchup.app

import android.content.Context

object PrefsStore {
    private const val PREFS = "catchup_tv_prefs"
    private const val KEY_CHANNEL = "selected_channel"
    private const val KEY_AUTO_LIVE = "auto_open_live_stream"
    private const val KEY_AJ_LOGIN = "aj360_external_login_confirmed"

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

    fun setExternalLoginConfirmed(context: Context, confirmed: Boolean) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_AJ_LOGIN, confirmed).apply()
    }

    fun hasAJ360Session(context: Context? = null): Boolean {
        if (context == null) return false
        return context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_AJ_LOGIN, false)
    }
}
