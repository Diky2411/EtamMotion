package com.etamotion.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.etamotion.databinding.ItemMakananBinding
import com.etamotion.model.Makanan

class MakananAdapter(
    private val list: MutableList<Makanan>,
    private val onLogClick: (Makanan) -> Unit
) : RecyclerView.Adapter<MakananAdapter.VH>() {

    inner class VH(val b: ItemMakananBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemMakananBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]
        with(holder.b) {
            tvEmoji.text        = item.emoji
            tvNamaMakanan.text  = item.nama
            tvDeskripsi.text    = item.deskripsi
            tvProtein.text      = "Prot ${item.protein}g"
            tvKarbo.text        = "Karb ${item.karbo}g"
            tvLemak.text        = "Lemak ${item.lemak}g"
            tvKaloriFood.text   = "🔥 ${item.kalori} kalori"
            
            // Log button interaction
            btnLogMeal.setOnClickListener { onLogClick(item) }
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: MutableList<Makanan>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}
