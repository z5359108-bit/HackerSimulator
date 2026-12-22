package com.cyberreign.hackersim.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.cyberreign.hackersim.R
import com.cyberreign.hackersim.data.GameRepository
import com.cyberreign.hackersim.util.Fmt

class ShopAdapter(
    private val items: List<ShopRow>,
    private val onBuy: (ShopRow) -> Unit
) : RecyclerView.Adapter<ShopAdapter.VH>() {

    class VH(v: View) : RecyclerView.ViewHolder(v) {
        val name: TextView = v.findViewById(R.id.shop_name)
        val meta: TextView = v.findViewById(R.id.shop_meta)
        val price: TextView = v.findViewById(R.id.shop_price)
        val btn: Button = v.findViewById(R.id.btn_buy)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH =
        VH(LayoutInflater.from(parent.context).inflate(R.layout.item_shop, parent, false))

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val row = items[position]
        holder.name.text = row.name
        holder.meta.text = row.meta
        holder.price.text = Fmt.credits(row.price)
        holder.btn.isEnabled = !row.owned && GameRepository.state.credits >= row.price
        holder.btn.text = if (row.owned) "SENDEN" else "SATIN AL"
        holder.btn.setOnClickListener { onBuy(row) }
    }
}
