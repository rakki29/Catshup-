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
}          EOF

cat << 'EOF' > app/src/main/java/com/catchup/app/ProgramColumnAdapter.kt
package com.catchup.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class ProgramColumnAdapter(
    private val items: List<ProgramItem>,
    private val onSelect: (ProgramItem) -> Unit
) : RecyclerView.Adapter<ProgramColumnAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.tvProgName)
        val meta: TextView = v.findViewById(R.id.tvProgMeta)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_program_nav, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.name.text = item.name
        holder.meta.text = "${item.tag} • #${position + 1}"
        holder.itemView.setOnClickListener { onSelect(item) }
    }

    override fun getItemCount(): Int = items.size
}
