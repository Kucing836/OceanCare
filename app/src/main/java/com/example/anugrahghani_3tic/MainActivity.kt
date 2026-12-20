package com.example.anugrahghani_3tic

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.anugrahghani_3tic.Home.HomeFragment // sesuaikan jika HomeFragment ada di package lain
import com.example.anugrahghani_3tic.Favorite.FavoriteFragment
import com.example.anugrahghani_3tic.Profile.ProfileFragment
import com.example.anugrahghani_3tic.Tambah.TambahFragment
import com.example.anugrahghani_3tic.Web.WebViewFragment
import com.example.anugrahghani_3tic.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Tampilkan Home saat pertama kali dibuka (tidak diulang saat layar diputar)
        if (savedInstanceState == null) {
            tampilkanFragment(HomeFragment())
        }

        setupNavigasiBawah()
    }

    /** Ganti fragment yang tampil di wadah. */
    fun tampilkanFragment(fragment: Fragment, simpanKeBackStack: Boolean = false) {
        val transaksi = supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
        if (simpanKeBackStack) transaksi.addToBackStack(null)
        transaksi.commit()
    }

    private fun setupNavigasiBawah() {
        binding.navHome.setOnClickListener {
            // kembali ke Home dan bersihkan tumpukan halaman
            supportFragmentManager.popBackStack(null, androidx.fragment.app.FragmentManager.POP_BACK_STACK_INCLUSIVE)
            tampilkanFragment(HomeFragment())
        }

        binding.navFavorit.setOnClickListener {
            tampilkanFragment(FavoriteFragment())
        }

        binding.navTambah.setOnClickListener {
            tampilkanFragment(TambahFragment())
        }

        binding.navProfil.setOnClickListener {
            tampilkanFragment(ProfileFragment())
        }

        binding.navPengaturan.setOnClickListener {
            // Ikon paling kanan: halaman WebView (info pelestarian laut)
            tampilkanFragment(WebViewFragment())
        }
    }
}