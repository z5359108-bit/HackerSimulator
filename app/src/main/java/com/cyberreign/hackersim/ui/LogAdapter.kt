package com.cyberreign.hackersim.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.cyberreign.hackersim.R

class LogAdapter(private val items: List<String>) :
    RecyclerView.Adapter<LogAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val text: TextView = v.findViewById(R.id.item_log_text)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_log, parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val line = items[position]
        holder.text.text = line
        val color = when {
            line.startsWith("!!") || line.contains("HATA") || line.contains("BAŞARISIZ") -> R.color.neon_red
            line.startsWith("***") || line.contains("DİKKAT") || line.contains("UYARI") -> R.color.neon_amber
            line.startsWith(">>") || line.contains("BAŞARILI") -> R.color.neon_cyan
            else -> R.color.neon_green
        }
        holder.text.setTextColor(ContextCompat.getColor(holder.text.context, color))
    }
}
