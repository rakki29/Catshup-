package com.catchup.app

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CuratedEpisodeAdapter(
    private val items: List<CuratedEpisode>,
    private val onClick: (CuratedEpisode) -> Unit
) : RecyclerView.Adapter<CuratedEpisodeAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val dateBadge: TextView = v.findViewById(R.id.tvEpDateBadge)
        val programTag: TextView = v.findViewById(R.id.tvEpProgramTag)
        val title: TextView = v.findViewById(R.id.tvEpTitle)
        val action: TextView = v.findViewById(R.id.tvEpAction)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_episode_rich, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        holder.dateBadge.text = item.dateLabel
        holder.programTag.text = item.programName
        holder.title.text = item.title
        holder.action.text = "محدث • اضغط لفتح البث أو الاستعراض المباشر (${item.channel})"
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = items.size
}

