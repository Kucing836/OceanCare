package com.example.anugrahghani_3tic.Edukasi

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.R

/** Satu artikel edukasi. */
data class ArtikelEdukasi(
    val judul: String,
    val ringkas: String,
    val kategori: String,   // "Laut", "Konservasi", "Lingkungan", atau "Aksi Iklim"
    val gambar: Int,
    val isi: String = ""    // isi lengkap artikel (dipakai di halaman detail)
)

class EdukasiAdapter(
    private var data: List<ArtikelEdukasi>,
    private val onClick: (ArtikelEdukasi) -> Unit
) : RecyclerView.Adapter<EdukasiAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val img: ImageView = itemView.findViewById(R.id.imgEdukasi)
        val judul: TextView = itemView.findViewById(R.id.tvJudulEdukasi)
        val ringkas: TextView = itemView.findViewById(R.id.tvRingkasEdukasi)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_edukasi, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        holder.img.setImageResource(item.gambar)
        holder.judul.text = item.judul
        holder.ringkas.text = item.ringkas
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = data.size

    /** Dipakai saat filter kategori berganti. */
    fun ganti(dataBaru: List<ArtikelEdukasi>) {
        data = dataBaru
        notifyDataSetChanged()
    }
}