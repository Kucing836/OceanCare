package com.example.anugrahghani_3tic.Ensiklopedia

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.R

/** Adapter RecyclerView untuk daftar biota laut. */
class BiotaAdapter(
    private var data: List<BiotaLaut>,
    private val onClick: (BiotaLaut) -> Unit
) : RecyclerView.Adapter<BiotaAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val img: ImageView = itemView.findViewById(R.id.imgBiota)
        val nama: TextView = itemView.findViewById(R.id.tvNamaBiota)
        val latin: TextView = itemView.findViewById(R.id.tvLatinBiota)
        val status: TextView = itemView.findViewById(R.id.tvStatusBiota)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_biota, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        holder.img.setImageResource(item.gambarRes(holder.itemView.context))
        holder.nama.text = item.nama
        holder.latin.text = item.latin
        holder.status.text = item.status

        // Warna label status mengikuti tingkat keterancaman
        val (latar, teks) = when (item.status) {
            "Critically Endangered", "Endangered" -> "#FFD9D4" to "#C62828"
            "Vulnerable", "Rentan Pemutihan" -> "#FFE8CC" to "#E65100"
            "Least Concern" -> "#D8F3DC" to "#2E7D32"
            else -> "#E3EAF0" to "#546E7A"
        }
        holder.status.backgroundTintList = ColorStateList.valueOf(Color.parseColor(latar))
        holder.status.setTextColor(Color.parseColor(teks))

        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = data.size

    /** Mengganti isi daftar (dipakai oleh pencarian langsung di Home). */
    fun ganti(dataBaru: List<BiotaLaut>) {
        data = dataBaru
        notifyDataSetChanged()
    }
}