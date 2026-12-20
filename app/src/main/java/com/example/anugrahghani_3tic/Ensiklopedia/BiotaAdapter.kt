package com.example.anugrahghani_3tic.Ensiklopedia

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.Util.muatFoto
import com.example.anugrahghani_3tic.databinding.ItemBiotaBinding

/** Adapter RecyclerView untuk daftar biota laut. */
class BiotaAdapter(
    private var data: List<BiotaLaut>,
    private val onClick: (BiotaLaut) -> Unit
) : RecyclerView.Adapter<BiotaAdapter.VH>() {

    class VH(val binding: ItemBiotaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemBiotaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        val b = holder.binding

        b.imgBiota.muatFoto(item.fotoNama, item.gambarRes(holder.itemView.context))
        b.tvNamaBiota.text = item.nama
        b.tvLatinBiota.text = item.latin
        b.tvStatusBiota.text = item.status

        // Warna label status mengikuti tingkat keterancaman
        val (latar, teks) = when (item.status) {
            "Critically Endangered", "Endangered" -> "#FFD9D4" to "#C62828"
            "Vulnerable", "Rentan Pemutihan" -> "#FFE8CC" to "#E65100"
            "Least Concern" -> "#D8F3DC" to "#2E7D32"
            else -> "#E3EAF0" to "#546E7A"
        }
        b.tvStatusBiota.backgroundTintList = ColorStateList.valueOf(Color.parseColor(latar))
        b.tvStatusBiota.setTextColor(Color.parseColor(teks))

        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = data.size

    /** Mengganti isi daftar (dipakai oleh pencarian langsung di Home). */
    fun ganti(dataBaru: List<BiotaLaut>) {
        data = dataBaru
        notifyDataSetChanged()
    }
}