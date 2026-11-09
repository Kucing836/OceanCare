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
import com.example.anugrahghani_3tic.Edukasi.EdukasiFragment
import com.example.anugrahghani_3tic.Ensiklopedia.EnsiklopediaFragment
import com.example.anugrahghani_3tic.Kuis.KuisFragment
import com.example.anugrahghani_3tic.R


class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Menu Ensiklopedia
        view.findViewById<ImageView>(R.id.menuEnsiklopedia).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, EnsiklopediaFragment())
                .addToBackStack(null)
                .commit()
        }

        // Menu Edukasi
        view.findViewById<ImageView>(R.id.menuEdukasi).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, EdukasiFragment())
                .addToBackStack(null)
                .commit()
        }

        // Menu Kuis
        view.findViewById<ImageView>(R.id.menuKuis).setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, KuisFragment())
                .addToBackStack(null)
                .commit()
        }

        // "Lihat Detail" pada kartu Biota Unggulan -> halaman Detail
        val bukaDetail = View.OnClickListener {
            val intent = Intent(requireContext(), DetailActivity::class.java).apply {
                putExtra("nama", "Penyu Hijau")
                putExtra("latin", "Chelonia Mydas")
                putExtra("status", "Endangered")
                putExtra("gambar", R.drawable.img_biota_unggulan)
            }
            startActivity(intent)
        }
        view.findViewById<TextView>(R.id.btnLihatDetail).setOnClickListener(bukaDetail)
        view.findViewById<View>(R.id.cardUnggulan).setOnClickListener(bukaDetail)

        // Nama pengguna dari data register
        val pref = requireContext().getSharedPreferences("oceancare_user", Context.MODE_PRIVATE)
        val nama = pref.getString("nama", "User")
        view.findViewById<TextView>(R.id.tvGreeting).text = "Halo, $nama!"
    }
}