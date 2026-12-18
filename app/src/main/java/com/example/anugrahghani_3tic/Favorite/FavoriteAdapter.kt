package com.example.anugrahghani_3tic.Favorite

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.R
import com.example.anugrahghani_3tic.databinding.ItemFavoritBinding

/** Data satu biota pada halaman Favorit. */
data class BiotaFavorit(
    val nama: String,
    val latin: String,
    val status: String,
    val gambar: Int
)

/**
 * Daftar biota yang tersedia di aplikasi (data lama sebelum Room dipakai).
 * Tidak lagi dipakai oleh halaman Favorit, boleh dihapus.
 */
object KatalogBiota {
    val daftar: List<BiotaFavorit> = listOf(
        BiotaFavorit("Penyu Hijau", "Chelonia Mydas", "Endangered", R.drawable.img_biota_unggulan)
    )
}

/** Membaca dan mengubah daftar nama favorit lama di SharedPreferences (tidak dipakai lagi). */
object FavoritPref {
    private const val PREF = "favorit_pref"
    private const val KEY = "daftar"

    fun ambil(context: Context): Set<String> =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
            .getStringSet(KEY, emptySet()) ?: emptySet()

    fun hapus(context: Context, nama: String) {
        val pref = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val baru = ambil(context).toMutableSet().apply { remove(nama) }
        pref.edit().putStringSet(KEY, baru).apply()
    }
}

class FavoriteAdapter(
    private var data: List<BiotaFavorit>,
    private val onClick: (BiotaFavorit) -> Unit,
    private val onHapus: (BiotaFavorit) -> Unit
) : RecyclerView.Adapter<FavoriteAdapter.VH>() {

    class VH(val binding: ItemFavoritBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemFavoritBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        holder.binding.imgFavorit.setImageResource(item.gambar)
        holder.binding.tvNamaFavorit.text = item.nama
        holder.binding.tvLatinFavorit.text = item.latin
        holder.itemView.setOnClickListener { onClick(item) }
        holder.binding.btnHapusFavorit.setOnClickListener { onHapus(item) }
    }

    override fun getItemCount(): Int = data.size

    fun ganti(dataBaru: List<BiotaFavorit>) {
        data = dataBaru
        notifyDataSetChanged()
    }
}