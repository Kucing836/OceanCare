package com.example.anugrahghani_3tic.Ensiklopedia

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.anugrahghani_3tic.R
import com.example.anugrahghani_3tic.databinding.FragmentEnsiklopediaBinding
import kotlinx.coroutines.launch

class EnsiklopediaFragment : Fragment() {

    private var _binding: FragmentEnsiklopediaBinding? = null
    private val binding get() = _binding!!

    private var semuaKategori: List<KategoriBiota> = emptyList()

    // Sampul tiap kategori otomatis memakai foto biota pertama di kategori itu.
    private fun buatDaftarKategori(): List<KategoriBiota> =
        listOf("Ikan", "Ubur - ubur", "Mamalia Laut", "Terumbu Karang", "Arthropoda", "Reptil Laut")
            .map { nama -> KategoriBiota(nama, BiotaData.jumlah(nama), sampul(nama)) }

    private fun sampul(kategori: String): Int =
        BiotaData.perKategori(kategori).firstOrNull()?.gambarRes(requireContext())
            ?: R.drawable.img_biota_unggulan

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEnsiklopediaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { parentFragmentManager.popBackStack() }

        // Tampilkan dulu data yang ada, lalu perbarui dengan data dari Supabase (REST API)
        semuaKategori = buatDaftarKategori()
        tampilkan(semuaKategori)

        viewLifecycleOwner.lifecycleScope.launch {
            val berhasil = BiotaData.muatDariApi()
            semuaKategori = buatDaftarKategori()
            tampilkan(semuaKategori)
            if (berhasil) {
                // Bukti: data berasal dari server Supabase
                Log.d("Supabase", "GET /rest/v1/biota berhasil: ${BiotaData.semua.size} baris")
                Toast.makeText(
                    requireContext(),
                    "Data dimuat dari Supabase: ${BiotaData.semua.size} biota",
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                Log.d("Supabase", "GET /rest/v1/biota gagal, memakai data lokal")
                Toast.makeText(
                    requireContext(),
                    "Server tidak terjangkau, menampilkan data lokal",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Chip kategori menyaring daftar kartu
        binding.chipGroupKategori.setOnCheckedStateChangeListener { _, checkedIds ->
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
        binding.rvKategori.adapter = KategoriAdapter(daftar) { kategori ->
            // Klik kartu kategori -> daftar biota di kategori itu
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, BiotaListFragment.newInstance(kategori.nama))
                .addToBackStack(null)
                .commit()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}