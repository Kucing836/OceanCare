package com.example.anugrahghani_3tic.Edukasi

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.Util.muatFoto
import com.example.anugrahghani_3tic.databinding.ItemEdukasiBinding

/** Satu artikel edukasi. */
data class ArtikelEdukasi(
    val judul: String,
    val ringkas: String,
    val kategori: String,   // "Laut", "Konservasi", "Lingkungan", atau "Aksi Iklim"
    val gambar: Int,
    val isi: String = "",   // isi lengkap artikel (dipakai di halaman detail)
    val gambarUrl: String? = null   // alamat foto di Supabase Storage (jika ada)
)

class EdukasiAdapter(
    private var data: List<ArtikelEdukasi>,
    private val onClick: (ArtikelEdukasi) -> Unit
) : RecyclerView.Adapter<EdukasiAdapter.VH>() {

    class VH(val binding: ItemEdukasiBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemEdukasiBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        holder.binding.imgEdukasi.muatFoto(item.gambarUrl, item.gambar)
        holder.binding.tvJudulEdukasi.text = item.judul
        holder.binding.tvRingkasEdukasi.text = item.ringkas
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = data.size

    /** Dipakai saat filter kategori berganti. */
    fun ganti(dataBaru: List<ArtikelEdukasi>) {
        data = dataBaru
        notifyDataSetChanged()
    }
}