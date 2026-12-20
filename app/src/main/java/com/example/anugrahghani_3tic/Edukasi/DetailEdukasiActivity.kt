package com.example.anugrahghani_3tic.Edukasi

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.anugrahghani_3tic.R
import com.example.anugrahghani_3tic.Util.muatFoto
import com.example.anugrahghani_3tic.databinding.ActivityDetailEdukasiBinding

/** Halaman isi lengkap satu artikel edukasi. */
class DetailEdukasiActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailEdukasiBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailEdukasiBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val judul = intent.getStringExtra("judul") ?: "-"
        val kategori = intent.getStringExtra("kategori") ?: ""
        val ringkas = intent.getStringExtra("ringkas") ?: ""
        val isi = intent.getStringExtra("isi") ?: ""
        val gambar = intent.getIntExtra("gambar", R.drawable.img_biota_unggulan)

        binding.imgArtikel.muatFoto(intent.getStringExtra("gambarUrl"), gambar)
        binding.tvJudulArtikel.text = judul
        binding.tvKategoriArtikel.text = kategori
        binding.tvRingkasArtikel.text = ringkas
        // Jika isi lengkap belum ada, tampilkan ringkasannya
        binding.tvIsiArtikel.text = isi.ifBlank { ringkas }

        binding.btnBack.setOnClickListener { finish() }
    }
}