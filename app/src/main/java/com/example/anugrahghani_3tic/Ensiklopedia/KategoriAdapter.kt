package com.example.anugrahghani_3tic.Ensiklopedia

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.R

class KategoriAdapter(
    private val data: List<KategoriBiota>,
    private val onClick: (KategoriBiota) -> Unit
) : RecyclerView.Adapter<KategoriAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val img: ImageView = itemView.findViewById(R.id.imgKategori)
        val nama: TextView = itemView.findViewById(R.id.tvNamaKategori)
        val jumlah: TextView = itemView.findViewById(R.id.tvJumlahJenis)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_kategori_biota, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        holder.img.setImageResource(item.gambar)
        holder.nama.text = item.nama
        holder.jumlah.text = "${item.jumlah} Jenis"
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = data.size
}