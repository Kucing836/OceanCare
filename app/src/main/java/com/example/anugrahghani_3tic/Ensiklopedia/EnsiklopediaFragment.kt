package com.example.anugrahghani_3tic.Ensiklopedia

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.R
import com.google.android.material.chip.ChipGroup

class EnsiklopediaFragment : Fragment() {

    private lateinit var rv: RecyclerView

    // Gambar kategori sementara memakai img_biota_unggulan.
    // Ganti dengan R.drawable.kat_ikan, kat_ubur, dan seterusnya jika gambarnya sudah ada.
    private val semuaKategori by lazy {
        val gambar = R.drawable.img_biota_unggulan
        listOf(
            KategoriBiota("Ikan", BiotaData.jumlah("Ikan"), gambar),
            KategoriBiota("Ubur - ubur", BiotaData.jumlah("Ubur - ubur"), gambar),
            KategoriBiota("Mamalia Laut", BiotaData.jumlah("Mamalia Laut"), gambar),
            KategoriBiota("Terumbu Karang", BiotaData.jumlah("Terumbu Karang"), gambar),
            KategoriBiota("Arthropoda", BiotaData.jumlah("Arthropoda"), gambar),
            KategoriBiota("Reptil Laut", BiotaData.jumlah("Reptil Laut"), gambar)
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_ensiklopedia, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        rv = view.findViewById(R.id.rvKategori)
        tampilkan(semuaKategori)

        // Chip kategori menyaring daftar kartu
        view.findViewById<ChipGroup>(R.id.chipGroupKategori)
            .setOnCheckedStateChangeListener { _, checkedIds ->
                val nama = when (checkedIds.firstOrNull()) {
                    R.id.chipIkan -> "Ikan"
                    R.id.chipUbur -> "Ubur - ubur"
                    R.id.chipMamalia -> "Mamalia Laut"
                    R.id.chipTerumbu -> "Terumbu Karang"
                    R.id.chipArthropoda -> "Arthropoda"
                    R.id.chipReptil -> "Reptil Laut"
                    else -> null // "Semua"
                }
                tampilkan(if (nama == null) semuaKategori else semuaKategori.filter { it.nama == nama })
            }
    }

    private fun tampilkan(daftar: List<KategoriBiota>) {
        rv.adapter = KategoriAdapter(daftar) { kategori ->
            // Klik kartu kategori -> daftar biota di kategori itu
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, BiotaListFragment.newInstance(kategori.nama))
                .addToBackStack(null)
                .commit()
        }
    }
}