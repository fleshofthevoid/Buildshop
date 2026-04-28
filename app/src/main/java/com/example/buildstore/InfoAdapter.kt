package com.example.buildstore

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class InfoAdapter(
    private val items: List<InfoItem>,
    private val onClick: (InfoItem) -> Unit
) : RecyclerView.Adapter<InfoAdapter.InfoViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InfoViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_info, parent, false)
        return InfoViewHolder(view)
    }

    override fun onBindViewHolder(holder: InfoViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class InfoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titleView: TextView = itemView.findViewById(R.id.tvInfoTitle)
        private val subtitleView: TextView = itemView.findViewById(R.id.tvInfoSubtitle)

        fun bind(item: InfoItem) {
            titleView.text = item.title
            subtitleView.text = item.subtitle
            itemView.setOnClickListener { onClick(item) }
        }
    }
}
