package com.example.anugrahghani_3tic.Ensiklopedia

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.anugrahghani_3tic.Home.DetailActivity
import com.example.anugrahghani_3tic.databinding.FragmentDaftarBiotaBinding

/**
 * Halaman daftar biota. Dipakai untuk dua keperluan:
 *  1. daftar biota satu kategori (dibuka dari Ensiklopedia), lewat newInstance(kategori)
 *  2. hasil pencarian, lewat newPencarian(kata)
 */
class BiotaListFragment : Fragment() {

    companion object {
        private const val ARG_KATEGORI = "kategori"
        private const val ARG_KATA = "kata"

        fun newInstance(kategori: String): BiotaListFragment {
            val fragment = BiotaListFragment()
            fragment.arguments = Bundle().apply { putString(ARG_KATEGORI, kategori) }
            return fragment
        }

        fun newPencarian(kata: String): BiotaListFragment {
            val fragment = BiotaListFragment()
            fragment.arguments = Bundle().apply { putString(ARG_KATA, kata) }
            return fragment
        }
    }

    private var _binding: FragmentDaftarBiotaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDaftarBiotaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val kata = arguments?.getString(ARG_KATA)
        val kategori = arguments?.getString(ARG_KATEGORI) ?: ""

        // Mode pencarian atau mode kategori
        val daftar: List<BiotaLaut>
        if (kata != null) {
            daftar = BiotaData.cari(kata)
            binding.tvJudulKategori.text = "Hasil Pencarian"
            binding.tvJumlah.text = "${daftar.size} hasil untuk \"$kata\""
        } else {
            daftar = BiotaData.perKategori(kategori)
            binding.tvJudulKategori.text = kategori
            binding.tvJumlah.text = "${daftar.size} Jenis"
        }

        binding.btnBack.setOnClickListener { parentFragmentManager.popBackStack() }

        if (daftar.isEmpty()) {
            binding.rvBiota.visibility = View.GONE
            binding.tvKosong.visibility = View.VISIBLE
            binding.tvKosong.text =
                if (kata != null) "Biota \"$kata\" tidak ditemukan." else "Belum ada biota di kategori ini."
        } else {
            binding.rvBiota.adapter = BiotaAdapter(daftar) { biota -> bukaDetail(biota) }
        }
    }

    private fun bukaDetail(biota: BiotaLaut) {
        val intent = Intent(requireContext(), DetailActivity::class.java).apply {
            putExtra("nama", biota.nama)
            putExtra("latin", biota.latin)
            putExtra("status", biota.status)
            putExtra("gambar", biota.gambarRes(requireContext()))
            putExtra("habitat", biota.habitat)
            putExtra("makanan", biota.makanan)
            putExtra("ciri", biota.ciri)
            putExtra("fakta", biota.fakta)
            putExtra("konservasi", biota.konservasi)
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}