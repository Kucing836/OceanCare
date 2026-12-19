package com.example.anugrahghani_3tic.Favorite

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.R
import com.example.anugrahghani_3tic.databinding.ItemFavoritBinding

/** Data ringkas satu biota untuk kartu favorit. */
data class BiotaFavorit(val nama: String, val latin: String, val status: String, val gambar: Int)

/**
 * Daftar biota yang gambarnya sudah tersedia.
 * Tambahkan biota lain di sini (nama harus sama dengan nama yang dikirim ke DetailActivity).
 */
object KatalogBiota {
    val gambarPerNama: Map<String, Int> = mapOf(
        "Penyu Hijau" to R.drawable.img_biota_unggulan
        // "Ikan Badut" to R.drawable.ikan_badut,
        // "Ubur-ubur" to R.drawable.ubur_ubur,
    )
}

class FavoriteAdapter(
    private var data: List<BiotaFavorit>,
    private val onClick: (BiotaFavorit) -> Unit,
    private val onHapus: (BiotaFavorit) -> Unit = {}
) : RecyclerView.Adapter<FavoriteAdapter.VH>() {

    class VH(val binding: ItemFavoritBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemFavoritBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        holder.binding.imgBiota.setImageResource(item.gambar)
        holder.binding.tvNama.text = item.nama
        holder.binding.tvLatin.text = item.latin
        holder.binding.tvStatus.text = item.status
        holder.itemView.setOnClickListener { onClick(item) }
        holder.binding.btnHapus.setOnClickListener { onHapus(item) }
    }

    override fun getItemCount(): Int = data.size

    fun ganti(dataBaru: List<BiotaFavorit>) {
        data = dataBaru
        notifyDataSetChanged()
    }
}