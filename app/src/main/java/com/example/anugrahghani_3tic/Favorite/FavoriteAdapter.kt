package com.example.anugrahghani_3tic.Favorite

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.R

/** Data satu biota pada halaman Favorit. */
data class BiotaFavorit(
    val nama: String,
    val latin: String,
    val status: String,
    val gambar: Int
)

/**
 * Daftar biota yang tersedia di aplikasi.
 * Tambahkan biota lain di sini. Nama harus sama dengan nama yang dikirim ke DetailActivity.
 */
object KatalogBiota {
    val daftar: List<BiotaFavorit> = listOf(
        BiotaFavorit("Penyu Hijau", "Chelonia Mydas", "Endangered", R.drawable.img_biota_unggulan)
        // BiotaFavorit("Ikan Badut", "Amphiprion ocellaris", "Least Concern", R.drawable.ikan_badut),
        // BiotaFavorit("Ubur-ubur", "Aurelia aurita", "Least Concern", R.drawable.ubur_ubur),
    )
}

/** Membaca dan mengubah daftar nama favorit yang disimpan oleh DetailActivity. */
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

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val img: ImageView = itemView.findViewById(R.id.imgFavorit)
        val nama: TextView = itemView.findViewById(R.id.tvNamaFavorit)
        val latin: TextView = itemView.findViewById(R.id.tvLatinFavorit)
        val hapus: ImageView = itemView.findViewById(R.id.btnHapusFavorit)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_favorit, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        holder.img.setImageResource(item.gambar)
        holder.nama.text = item.nama
        holder.latin.text = item.latin
        holder.itemView.setOnClickListener { onClick(item) }
        holder.hapus.setOnClickListener { onHapus(item) }
    }

    override fun getItemCount(): Int = data.size

    fun ganti(dataBaru: List<BiotaFavorit>) {
        data = dataBaru
        notifyDataSetChanged()
    }
}