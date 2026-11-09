package com.example.anugrahghani_3tic.Favorite

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.Home.DetailActivity
import com.example.anugrahghani_3tic.R

class FavoriteFragment : Fragment() {

    private lateinit var rvFavorit: RecyclerView
    private lateinit var tvKosong: TextView
    private lateinit var adapter: FavoriteAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_favorite, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvFavorit = view.findViewById(R.id.rvFavorit)
        tvKosong = view.findViewById(R.id.tvKosong)

        adapter = FavoriteAdapter(
            data = emptyList(),
            onClick = { biota -> bukaDetail(biota) },
            onHapus = { biota ->
                FavoritPref.hapus(requireContext(), biota.nama)
                muatFavorit()
            }
        )
        rvFavorit.adapter = adapter
    }

    // Dimuat setiap kali halaman tampil, supaya selalu sesuai dengan data terbaru
    override fun onResume() {
        super.onResume()
        muatFavorit()
    }

    private fun muatFavorit() {
        val tersimpan = FavoritPref.ambil(requireContext())
        val daftar = KatalogBiota.daftar.filter { it.nama in tersimpan }

        adapter.ganti(daftar)

        val kosong = daftar.isEmpty()
        tvKosong.visibility = if (kosong) View.VISIBLE else View.GONE
        rvFavorit.visibility = if (kosong) View.GONE else View.VISIBLE
    }

    private fun bukaDetail(biota: BiotaFavorit) {
        val intent = Intent(requireContext(), DetailActivity::class.java).apply {
            putExtra("nama", biota.nama)
            putExtra("latin", biota.latin)
            putExtra("status", biota.status)
            putExtra("gambar", biota.gambar)
        }
        startActivity(intent)
    }
}