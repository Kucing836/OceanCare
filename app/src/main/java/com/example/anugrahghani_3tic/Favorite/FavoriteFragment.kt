package com.example.anugrahghani_3tic.Favorite

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.anugrahghani_3tic.Database.AppDatabase
import com.example.anugrahghani_3tic.Database.FavoritEntity
import com.example.anugrahghani_3tic.Home.DetailActivity
import com.example.anugrahghani_3tic.R
import com.example.anugrahghani_3tic.databinding.FragmentFavoriteBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.collections.emptyList

/** Halaman Favorit: data dibaca dari database Room. */
class FavoriteFragment : Fragment() {

    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: FavoriteAdapter

    private val dao by lazy { AppDatabase.getInstance(requireContext()).favoritDao() }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = FavoriteAdapter(
            data = emptyList(),
            onClick = { biota -> bukaDetail(biota) },
            onHapus = { biota ->
                // DELETE: hapus dari database, lalu muat ulang daftar
                viewLifecycleOwner.lifecycleScope.launch {
                    withContext(Dispatchers.IO) { dao.hapus(biota.nama) }
                    muatFavorit()
                }
            }
        )
        binding.rvFavorit.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        muatFavorit()
    }

    // READ: ambil semua favorit dari database (di thread latar belakang)
    private fun muatFavorit() {
        viewLifecycleOwner.lifecycleScope.launch {
            val hasil = withContext(Dispatchers.IO) { dao.semua() }
            val daftar = hasil.map { it.keBiotaFavorit() }

            adapter.ganti(daftar)

            val kosong = daftar.isEmpty()
            binding.tvKosong.visibility = if (kosong) View.VISIBLE else View.GONE
            binding.rvFavorit.visibility = if (kosong) View.GONE else View.VISIBLE
        }
    }

    /** Mengubah baris database menjadi data untuk kartu. Foto dicari dari nama file-nya. */
    private fun FavoritEntity.keBiotaFavorit(): BiotaFavorit {
        val id = resources.getIdentifier(fotoNama, "drawable", requireContext().packageName)
        val gambar = if (id != 0) id else R.drawable.img_biota_unggulan
        return BiotaFavorit(nama, latin, status, gambar)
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

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
