package com.example.anugrahghani_3tic

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.example.anugrahghani_3tic.Home.HomeFragment // sesuaikan jika HomeFragment ada di package lain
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
            // tampilkanFragment(FavoritFragment())  <- aktifkan setelah FavoritFragment dibuat
            Toast.makeText(this, "Favorit (segera dibuat)", Toast.LENGTH_SHORT).show()
        }

        binding.navTambah.setOnClickListener {
            Toast.makeText(this, "Tambah (segera dibuat)", Toast.LENGTH_SHORT).show()
        }

        binding.navProfil.setOnClickListener {
            // tampilkanFragment(ProfilFragment())  <- aktifkan setelah ProfilFragment dibuat
            Toast.makeText(this, "Profil (segera dibuat)", Toast.LENGTH_SHORT).show()
        }

        binding.navPengaturan.setOnClickListener {
            // Sementara: ikon pengaturan menampilkan dialog logout
            tampilkanDialogLogout()
        }
    }

    private fun tampilkanDialogLogout() {
        AlertDialog.Builder(this)
            .setTitle("Logout")
            .setMessage("Apakah Anda yakin ingin keluar?")
            .setPositiveButton("Ya") { dialog, _ ->
                // Catatan: JANGAN hapus data akun ("oceancare_user"), nanti tidak bisa login lagi.
                getSharedPreferences("user_pref", MODE_PRIVATE).edit().clear().apply()
                dialog.dismiss()
                startActivity(Intent(this, Login_Activity::class.java))
                finish()
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}