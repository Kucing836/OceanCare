package com.example.anugrahghani_3tic.Edukasi

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import androidx.lifecycle.lifecycleScope
import com.example.anugrahghani_3tic.Api.ApiClient
import com.example.anugrahghani_3tic.Api.keArtikel
import com.example.anugrahghani_3tic.R
import kotlinx.coroutines.launch
import com.google.android.material.chip.ChipGroup

class EdukasiFragment : Fragment() {

    // Gambar sementara memakai img_biota_unggulan.
    // Ganti dengan foto masing-masing artikel, mis. R.drawable.edu_sampah_plastik
    // Data cadangan di dalam aplikasi, dipakai saat server tidak terjangkau (offline).
    private val dataLokal = listOf(
        ArtikelEdukasi(
            "Dampak Sampah Plastik",
            "Sampah plastik yang terbuang ke laut dapat terjerat atau tertelan oleh penyu, ikan, dan burung laut.",
            "Lingkungan", R.drawable.img_biota_unggulan
        ),
        ArtikelEdukasi(
            "Kerusakan Terumbu Karang",
            "Pemutihan karang, jaring yang tersangkut, dan penangkapan ikan merusak rumah bagi banyak biota laut.",
            "Konservasi", R.drawable.img_biota_unggulan
        ),
        ArtikelEdukasi(
            "Kondisi Penyu di perairan Indonesia",
            "Beberapa jenis penyu bertelur di pantai Indonesia, tetapi populasinya terus terancam.",
            "Laut", R.drawable.img_biota_unggulan
        ),
        ArtikelEdukasi(
            "Penangkapan Ikan Berlebihan",
            "Menangkap ikan melebihi kemampuannya berkembang biak membuat stok ikan menurun dan ekosistem tidak seimbang.",
            "Laut", R.drawable.img_biota_unggulan
        ),
        ArtikelEdukasi(
            "Pemanasan Global",
            "Naiknya suhu bumi mencairkan es kutub, menaikkan permukaan laut, dan mengubah kehidupan laut.",
            "Aksi Iklim", R.drawable.img_biota_unggulan
        ),
        ArtikelEdukasi(
            "Spesies Terbaru Ikan",
            "Para peneliti masih menemukan spesies ikan baru, tanda bahwa banyak kehidupan laut belum kita kenal.",
            "Laut", R.drawable.img_biota_unggulan
        )
    )

    // Data yang sedang ditampilkan. Awalnya data lokal, lalu diganti data dari Supabase.
    private var semuaArtikel: List<ArtikelEdukasi> = dataLokal

    private lateinit var adapter: EdukasiAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_edukasi, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val rv = view.findViewById<RecyclerView>(R.id.rvEdukasi)
        adapter = EdukasiAdapter(semuaArtikel) { artikel ->
            // TODO: buka halaman isi artikel
            Toast.makeText(requireContext(), artikel.judul, Toast.LENGTH_SHORT).show()
        }
        rv.adapter = adapter

        // Ambil artikel dari Supabase lewat REST API (GET /rest/v1/edukasi)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = ApiClient.api.getEdukasi().map { it.keArtikel(requireContext()) }
                if (hasil.isNotEmpty()) {
                    semuaArtikel = hasil
                    adapter.ganti(hasil)
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Server tidak terjangkau, menampilkan data lokal",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Filter kategori
        val chipGroup = view.findViewById<ChipGroup>(R.id.chipGroupEdukasi)
        chipGroup.setOnCheckedStateChangeListener { _, checkedIds ->
            val kategori = when (checkedIds.firstOrNull()) {
                R.id.chipLaut -> "Laut"
                R.id.chipKonservasi -> "Konservasi"
                R.id.chipLingkungan -> "Lingkungan"
                R.id.chipAksi -> "Aksi Iklim"
                else -> null // "Semua"
            }
            adapter.ganti(
                if (kategori == null) semuaArtikel
                else semuaArtikel.filter { it.kategori == kategori }
            )
        }
    }
}