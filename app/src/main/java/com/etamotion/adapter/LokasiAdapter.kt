package com.etamotion.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.etamotion.R
import com.etamotion.databinding.ItemLokasiBinding
import com.etamotion.model.Lokasi

class LokasiAdapter(
    private val list: MutableList<Lokasi>,
    private val onFavClick: (Lokasi) -> Unit,
    private val onItemClick: (Lokasi) -> Unit
) : RecyclerView.Adapter<LokasiAdapter.VH>() {

    inner class VH(val b: ItemLokasiBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemLokasiBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]
        with(holder.b) {
            tvLokasiIcon.text  = item.icon
            tvNamaLokasi.text  = item.nama
            // Menampilkan tipe dan jarak (misal: "Track Lari • 1.2 km")
            tvTipeLokasi.text  = "${item.tipe} • ${item.jarak}"

            ivFav.setImageResource(
                if (item.isFavorit) R.drawable.ic_heart_filled else R.drawable.ic_heart
            )
            ivFav.setOnClickListener { onFavClick(item) }
            root.setOnClickListener { onItemClick(item) }
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: MutableList<Lokasi>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}
