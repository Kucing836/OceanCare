package com.example.anugrahghani_3tic.Ensiklopedia

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.R


// EnsiklopediaFragment.kt
class EnsiklopediaFragment : Fragment() {

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View =
        i.inflate(R.layout.fragment_ensiklopedia, c, false)

    override fun onViewCreated(view: View, s: Bundle?) {
        super.onViewCreated(view, s)

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        val semua = listOf(
            KategoriBiota("Ikan", 12, R.drawable.kat_ikan),
            KategoriBiota("Ubur - ubur", 12, R.drawable.kat_ubur),
            KategoriBiota("Mamalia Laut", 12, R.drawable.kat_mamalia),
            KategoriBiota("Terumbu Karang", 12, R.drawable.kat_terumbu),
            KategoriBiota("Arthropoda", 12, R.drawable.kat_arthropoda),
            KategoriBiota("Reptil Laut", 12, R.drawable.kat_reptil)
        )

        val rv = view.findViewById<RecyclerView>(R.id.rvKategori)
        rv.adapter = KategoriAdapter(semua) { kategori ->
            // buka daftar biota dari kategori ini
        }
    }
}