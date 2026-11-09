package com.example.anugrahghani_3tic.Home

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.anugrahghani_3tic.R

class DetailActivity : AppCompatActivity() {

    private lateinit var btnFavorit: Button
    private lateinit var btnHati: ImageView
    private lateinit var namaBiota: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detail)

        // Data dikirim dari halaman sebelumnya lewat Intent.
        // Kalau tidak ada, dipakai data bawaan Penyu Hijau.
        namaBiota = intent.getStringExtra("nama") ?: "Penyu Hijau"
        val latin = intent.getStringExtra("latin") ?: "Chelonia Mydas"
        val status = intent.getStringExtra("status") ?: "Endangered"
        val gambar = intent.getIntExtra("gambar", R.drawable.img_biota_unggulan)

        val habitat = intent.getStringExtra("habitat")
            ?: "Perairan tropis dan subtropis, terutama padang lamun dan terumbu karang. " +
            "Betina naik ke pantai berpasir untuk bertelur."
        val makanan = intent.getStringExtra("makanan")
            ?: "Penyu dewasa memakan lamun dan alga (herbivora). " +
            "Penyu muda juga memakan ubur-ubur dan invertebrata kecil."
        val ciri = intent.getStringExtra("ciri")
            ?: "Cangkang halus berbentuk oval berwarna cokelat zaitun, kepala kecil, " +
            "dan panjang tubuh dapat mencapai sekitar 1,2 meter."
        val fakta = intent.getStringExtra("fakta")
            ?: "Penyu hijau bermigrasi hingga ribuan kilometer dan sering kembali " +
            "bertelur di pantai tempat ia menetas."
        val konservasi = intent.getStringExtra("konservasi")
            ?: "Berstatus Endangered (terancam punah) menurut IUCN dan dilindungi " +
            "oleh hukum Indonesia."

        // Isi tampilan
        findViewById<ImageView>(R.id.imgBiota).setImageResource(gambar)
        findViewById<TextView>(R.id.tvNama).text = namaBiota
        findViewById<TextView>(R.id.tvLatin).text = latin
        findViewById<TextView>(R.id.tvStatusBadge).text = status

        isiBaris(R.id.rowHabitat, R.drawable.ic_habitat, "Habitat", habitat)
        isiBaris(R.id.rowMakanan, R.drawable.ic_makanan, "Makanan", makanan)
        isiBaris(R.id.rowCiri, R.drawable.ic_info, "Ciri-ciri", ciri)
        isiBaris(R.id.rowFakta, R.drawable.ic_star_fill, "Fakta Menarik", fakta, "#FFB300")
        isiBaris(R.id.rowKonservasi, R.drawable.ic_shield, "Status Konservasi", konservasi)

        // Tombol kembali
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        // Favorit
        btnFavorit = findViewById(R.id.btnFavorit)
        btnHati = findViewById(R.id.btnHati)
        perbaruiTampilanFavorit()

        btnFavorit.setOnClickListener { toggleFavorit() }
        btnHati.setOnClickListener { toggleFavorit() }
    }

    /** Mengisi satu baris informasi (ikon + judul + isi). */
    private fun isiBaris(
        rowId: Int, ikon: Int, judul: String, isi: String, warnaIkon: String = "#0A84C6"
    ) {
        val row = findViewById<View>(rowId)
        row.findViewById<ImageView>(R.id.imgIkon).apply {
            setImageResource(ikon)
            setColorFilter(Color.parseColor(warnaIkon))
        }
        row.findViewById<TextView>(R.id.tvJudul).text = judul
        row.findViewById<TextView>(R.id.tvIsi).text = isi
    }

    // ---------- Favorit (disimpan di SharedPreferences) ----------

    private fun favoritPref() = getSharedPreferences("favorit_pref", MODE_PRIVATE)

    private fun sudahFavorit(): Boolean =
        favoritPref().getStringSet("daftar", emptySet())?.contains(namaBiota) == true

    private fun toggleFavorit() {
        val daftar = favoritPref().getStringSet("daftar", emptySet())!!.toMutableSet()
        if (daftar.contains(namaBiota)) {
            daftar.remove(namaBiota)
            Toast.makeText(this, "Dihapus dari favorit", Toast.LENGTH_SHORT).show()
        } else {
            daftar.add(namaBiota)
            Toast.makeText(this, "Ditambahkan ke favorit", Toast.LENGTH_SHORT).show()
        }
        favoritPref().edit().putStringSet("daftar", daftar).apply()
        perbaruiTampilanFavorit()
    }

    private fun perbaruiTampilanFavorit() {
        if (sudahFavorit()) {
            btnFavorit.text = "Hapus dari Favorit"
            btnHati.setImageResource(R.drawable.ic_heart_fill)
        } else {
            btnFavorit.text = "Tambahkan ke Favorit"
            btnHati.setImageResource(R.drawable.ic_heart_outline)
        }
    }
}