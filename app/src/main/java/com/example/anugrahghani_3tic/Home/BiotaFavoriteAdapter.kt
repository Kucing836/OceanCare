package com.example.anugrahghani_3tic.Home

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.R

data class BiotaFavorite(
    val nama: String,
    val gambar: Int
)

class BiotaFavoriteAdapter(
    private var daftarBiota: List<BiotaFavorite>,
    private val onClick: (BiotaFavorite) -> Unit = {}
) : RecyclerView.Adapter<BiotaFavoriteAdapter.BiotaViewHolder>() {

    class BiotaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgBiota: ImageView = itemView.findViewById(R.id.imgBiota)
        val tvNamaBiota: TextView = itemView.findViewById(R.id.tvNamaBiota)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BiotaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_biota_favorit, parent, false)

        return BiotaViewHolder(view)
    }

    override fun onBindViewHolder(holder: BiotaViewHolder, position: Int) {
        val biota = daftarBiota[position]

        holder.imgBiota.setImageResource(biota.gambar)
        holder.tvNamaBiota.text = biota.nama
        holder.itemView.setOnClickListener { onClick(biota) }
    }

    override fun getItemCount(): Int = daftarBiota.size

    fun ganti(dataBaru: List<BiotaFavorite>) {
        daftarBiota = dataBaru
        notifyDataSetChanged()
    }
}