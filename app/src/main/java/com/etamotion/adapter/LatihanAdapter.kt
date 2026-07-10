package com.etamotion.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import com.etamotion.R
import com.etamotion.databinding.ItemLatihanBinding
import com.etamotion.model.Latihan

class LatihanAdapter(
    private val list: MutableList<Latihan>,
    private val onProgressChanged: () -> Unit
) : RecyclerView.Adapter<LatihanAdapter.VH>() {

    inner class VH(val b: ItemLatihanBinding) : RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemLatihanBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = list[position]
        with(holder.b) {

            // Number or checkmark
            if (item.isSelesai) {
                tvNomor.text = "✓"
                tvNomor.setBackgroundResource(R.drawable.bg_exercise_done)
            } else {
                tvNomor.text = (position + 1).toString()
                tvNomor.setBackgroundResource(R.drawable.bg_exercise_num)
            }

            tvNamaLatihan.text = item.nama
            tvNamaLatihan.setTextColor(
                if (item.isSelesai) Color.parseColor("#4ADE80") else Color.WHITE
            )
            tvSetRep.text    = item.setRepText
            tvIstirahat.text = item.istirahatText

            // Done icon
            ivDone.visibility = if (item.isSelesai) View.VISIBLE else View.GONE

            // Card background
            cardExercise.setCardBackgroundColor(
                if (item.isSelesai) Color.parseColor("#0D2818") else Color.parseColor("#1A1A1A")
            )

            // Build set pills dynamically
            llSets.removeAllViews()
            for (s in 0 until item.targetSet) {
                val pill = LayoutInflater.from(llSets.context)
                    .inflate(R.layout.item_set_pill, llSets, false) as TextView
                pill.text = if (s < item.completedSets) "Set ${s + 1} ✓" else "Set ${s + 1}"
                pill.setBackgroundResource(
                    if (s < item.completedSets) R.drawable.bg_set_done else R.drawable.bg_set_pill
                )
                pill.setTextColor(
                    if (s < item.completedSets) Color.parseColor("#4ADE80") else Color.parseColor("#888888")
                )
                llSets.addView(pill)
            }

            // Tap to advance set
            root.setOnClickListener {
                if (item.completedSets < item.targetSet) {
                    item.completedSets++
                } else {
                    item.completedSets = 0 // reset
                }
                notifyItemChanged(position)
                onProgressChanged()
            }
        }
    }

    override fun getItemCount() = list.size

    fun updateData(newList: MutableList<Latihan>) {
        list.clear()
        list.addAll(newList)
        notifyDataSetChanged()
        onProgressChanged()
    }

    fun getCurrentData(): List<Latihan> = list.toList()
}
