package com.example.anugrahghani_3tic.Home

import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.anugrahghani_3tic.Database.AppDatabase
import com.example.anugrahghani_3tic.Database.FavoritEntity
import com.example.anugrahghani_3tic.Ensiklopedia.BiotaData
import com.example.anugrahghani_3tic.R
import com.example.anugrahghani_3tic.Util.muatFoto
import com.example.anugrahghani_3tic.databinding.ActivityDetailBinding
import com.example.anugrahghani_3tic.databinding.ItemInfoDetailBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var namaBiota: String
    private lateinit var dataFavorit: FavoritEntity

    private val dao by lazy { AppDatabase.getInstance(this).favoritDao() }
    private var sedangFavorit = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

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

        // Data yang akan disimpan ke tabel favorit
        val biotaLengkap = BiotaData.semua.find { it.nama == namaBiota }
        dataFavorit = FavoritEntity(
            nama = namaBiota,
            latin = latin,
            kategori = biotaLengkap?.kategori ?: "-",
            status = status,
            fotoNama = biotaLengkap?.fotoNama ?: ""
        )

        // Isi tampilan
        binding.imgBiota.muatFoto(biotaLengkap?.fotoNama, gambar)
        binding.tvNama.text = namaBiota
        binding.tvLatin.text = latin
        binding.tvStatusBadge.text = status

        isiBaris(binding.rowHabitat, R.drawable.ic_habitat, "Habitat", habitat)
        isiBaris(binding.rowMakanan, R.drawable.ic_makanan, "Makanan", makanan)
        isiBaris(binding.rowCiri, R.drawable.ic_info, "Ciri-ciri", ciri)
        isiBaris(binding.rowFakta, R.drawable.ic_star_fill, "Fakta Menarik", fakta, "#FFB300")
        isiBaris(binding.rowKonservasi, R.drawable.ic_shield, "Status Konservasi", konservasi)

        // Tombol kembali
        binding.btnBack.setOnClickListener { finish() }

        // Favorit
        // READ: cek di database apakah biota ini sudah difavoritkan
        lifecycleScope.launch {
            sedangFavorit = withContext(Dispatchers.IO) { dao.cari(namaBiota) != null }
            perbaruiTampilanFavorit()
        }

        binding.btnFavorit.setOnClickListener { toggleFavorit() }
        binding.btnHati.setOnClickListener { toggleFavorit() }
    }

    /** Mengisi satu baris informasi (ikon + judul + isi). */
    private fun isiBaris(
        baris: ItemInfoDetailBinding, ikon: Int, judul: String, isi: String,
        warnaIkon: String = "#0A84C6"
    ) {
        baris.imgIkon.setImageResource(ikon)
        baris.imgIkon.setColorFilter(Color.parseColor(warnaIkon))
        baris.tvJudul.text = judul
        baris.tvIsi.text = isi
    }

    // ---------- Favorit (disimpan di database Room) ----------

    private fun toggleFavorit() {
        lifecycleScope.launch {
            withContext(Dispatchers.IO) {
                if (sedangFavorit) {
                    dao.hapus(namaBiota)        // DELETE
                } else {
                    dao.tambah(dataFavorit)     // CREATE
                }
            }
            sedangFavorit = !sedangFavorit
            Toast.makeText(
                this@DetailActivity,
                if (sedangFavorit) "Ditambahkan ke favorit" else "Dihapus dari favorit",
                Toast.LENGTH_SHORT
            ).show()
            perbaruiTampilanFavorit()
        }
    }

    private fun perbaruiTampilanFavorit() {
        if (sedangFavorit) {
            binding.btnFavorit.text = "Hapus dari Favorit"
            binding.btnHati.setImageResource(R.drawable.ic_heart_fill)
        } else {
            binding.btnFavorit.text = "Tambahkan ke Favorit"
            binding.btnHati.setImageResource(R.drawable.ic_heart_outline)
        }
    }
}