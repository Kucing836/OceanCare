package com.example.anugrahghani_3tic.Home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.anugrahghani_3tic.Ensiklopedia.EnsiklopediaFragment
import com.example.anugrahghani_3tic.R
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView


class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ImageView>(R.id.menuEnsiklopedia).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, EnsiklopediaFragment())
                .addToBackStack(null)
                .commit()
        }
        view.findViewById<ImageView>(R.id.menuEdukasi).setOnClickListener {
            // buka Edukasi
        }
        view.findViewById<ImageView>(R.id.menuKuis).setOnClickListener {
            // buka Kuis
        }
        val rvFavorit = view.findViewById<RecyclerView>(R.id.rvFavorit)

        val daftarBiota = listOf(
            BiotaFavorite("Ikan Badut", R.drawable.badut),
            BiotaFavorite("Ubur-ubur", R.drawable.kat_ubur),
            BiotaFavorite("Penyu", R.drawable.kat_reptil)
        )

        rvFavorit.layoutManager = LinearLayoutManager(
            requireContext(),
            LinearLayoutManager.HORIZONTAL,
            false
        )

        rvFavorit.adapter = BiotaFavoriteAdapter(daftarBiota)


        // Nama pengguna dari data register
        val pref = requireContext().getSharedPreferences("oceancare_user", Context.MODE_PRIVATE)
        val nama = pref.getString("nama", "User")
        view.findViewById<TextView>(R.id.tvGreeting).text = "Halo, $nama!"
    }
}