package com.example.anugrahghani_3tic.Ensiklopedia

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.databinding.ItemKategoriBiotaBinding

class KategoriAdapter(
    private val data: List<KategoriBiota>,
    private val onClick: (KategoriBiota) -> Unit
) : RecyclerView.Adapter<KategoriAdapter.VH>() {

    class VH(val binding: ItemKategoriBiotaBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemKategoriBiotaBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        holder.binding.imgKategori.setImageResource(item.gambar)
        holder.binding.tvNamaKategori.text = item.nama
        holder.binding.tvJumlahJenis.text = "${item.jumlah} Jenis"
        holder.itemView.setOnClickListener { onClick(item) }
    }

    override fun getItemCount(): Int = data.size
}