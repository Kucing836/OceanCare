package com.example.anugrahghani_3tic.Edukasi

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.anugrahghani_3tic.R

/** Halaman isi lengkap satu artikel edukasi. */
class DetailEdukasiActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail_edukasi)

        val judul = intent.getStringExtra("judul") ?: "-"
        val kategori = intent.getStringExtra("kategori") ?: ""
        val ringkas = intent.getStringExtra("ringkas") ?: ""
        val isi = intent.getStringExtra("isi") ?: ""
        val gambar = intent.getIntExtra("gambar", R.drawable.img_biota_unggulan)

        findViewById<ImageView>(R.id.imgArtikel).setImageResource(gambar)
        findViewById<TextView>(R.id.tvJudulArtikel).text = judul
        findViewById<TextView>(R.id.tvKategoriArtikel).text = kategori
        findViewById<TextView>(R.id.tvRingkasArtikel).text = ringkas
        // Jika isi lengkap belum ada, tampilkan ringkasannya
        findViewById<TextView>(R.id.tvIsiArtikel).text = isi.ifBlank { ringkas }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
    }
}