package com.example.anugrahghani_3tic.Ensiklopedia

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.Home.DetailActivity
import com.example.anugrahghani_3tic.R

/**
 * Halaman daftar biota. Dipakai untuk dua keperluan:
 *  1. daftar biota satu kategori (dibuka dari Ensiklopedia), lewat newInstance(kategori)
 *  2. hasil pencarian (dibuka dari kolom cari di Home), lewat newPencarian(kata)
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_daftar_biota, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val kata = arguments?.getString(ARG_KATA)
        val kategori = arguments?.getString(ARG_KATEGORI) ?: ""

        // Mode pencarian atau mode kategori
        val daftar: List<BiotaLaut>
        if (kata != null) {
            daftar = BiotaData.cari(kata)
            view.findViewById<TextView>(R.id.tvJudulKategori).text = "Hasil Pencarian"
            view.findViewById<TextView>(R.id.tvJumlah).text = "${daftar.size} hasil untuk \"$kata\""
        } else {
            daftar = BiotaData.perKategori(kategori)
            view.findViewById<TextView>(R.id.tvJudulKategori).text = kategori
            view.findViewById<TextView>(R.id.tvJumlah).text = "${daftar.size} Jenis"
        }

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val rv = view.findViewById<RecyclerView>(R.id.rvBiota)
        val tvKosong = view.findViewById<TextView>(R.id.tvKosong)

        if (daftar.isEmpty()) {
            rv.visibility = View.GONE
            tvKosong.visibility = View.VISIBLE
            tvKosong.text = if (kata != null) "Biota \"$kata\" tidak ditemukan." else "Belum ada biota di kategori ini."
        } else {
            rv.adapter = BiotaAdapter(daftar) { biota -> bukaDetail(biota) }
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
}