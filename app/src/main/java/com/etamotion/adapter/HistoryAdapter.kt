package com.etamotion.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.etamotion.databinding.ItemHistoryBinding
import com.etamotion.model.HasilLari

class HistoryAdapter(
    private val list: MutableList<HasilLari>,
    private val onDelete: (HasilLari) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.VH>() {

    inner class VH(val b: ItemHistoryBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemHistoryBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]
        with(holder.b) {
            tvHistTanggal.text = "${item.tanggal}, ${item.waktu}"
            tvHistDetail.text  = "${item.durasiText}  ·  ${item.paceText}  ·  ${item.langkah} langkah"
            tvHistJarak.text   = String.format("%.2f km", item.jarakKm)
            tvHistKalori.text  = "${item.kalori} kal"
            ivDelete.setOnClickListener { onDelete(item) }
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: MutableList<HasilLari>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
    }
}
