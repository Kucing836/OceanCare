package com.example.anugrahghani_3tic.Ensiklopedia

import android.content.Context
import com.example.anugrahghani_3tic.Api.ApiClient
import com.example.anugrahghani_3tic.Api.keBiotaLaut
import com.example.anugrahghani_3tic.R

/** Data satu biota laut untuk ditampilkan di RecyclerView dan halaman Detail. */
data class BiotaLaut(
    val nama: String,
    val latin: String,
    val kategori: String,   // harus sama dengan nama kategori di halaman Ensiklopedia
    val status: String,
    val habitat: String,
    val makanan: String,
    val ciri: String,
    val fakta: String,
    val fotoNama: String    // nama file foto di res/drawable, tanpa ekstensi
) {
    val konservasi: String
        get() = "Status konservasi: $status."
}

/**
 * Mengambil foto biota dari res/drawable berdasarkan nama file-nya.
 * Jika file fotonya belum ditambahkan, dipakai foto sementara (penyu)
 * sehingga aplikasi tidak error.
 */
fun BiotaLaut.gambarRes(context: Context): Int {
    val id = context.resources.getIdentifier(fotoNama, "drawable", context.packageName)
    return if (id != 0) id else R.drawable.img_biota_unggulan
}

/** Sumber data biota. Tambah atau ubah data di sini. */
object BiotaData {

    // Data cadangan di dalam aplikasi, dipakai saat server tidak terjangkau (offline).
    private val dataLokal: List<BiotaLaut> = listOf(
        // ===== IKAN =====
        BiotaLaut(
            "Ikan Badut", "Amphiprion ocellaris", "Ikan", "Least Concern",
            "Terumbu karang dangkal, hidup berlindung di anemon laut.",
            "Plankton, alga, dan sisa makanan anemon.",
            "Tubuh oranye dengan tiga garis putih bertepi hitam.",
            "Ikan badut hidup bersimbiosis dengan anemon laut dan kebal terhadap sengatannya.",
            "ikan_badut"
        ),
        BiotaLaut(
            "Hiu Paus", "Rhincodon typus", "Ikan", "Endangered",
            "Perairan hangat tropis, sering muncul di dekat permukaan.",
            "Plankton dan ikan kecil yang disaring dari air.",
            "Tubuh abu kebiruan dengan bintik putih, ukuran bisa lebih dari 12 meter.",
            "Hiu paus adalah ikan terbesar di dunia, tetapi memakan plankton.",
            "hiu_paus"
        ),
        BiotaLaut(
            "Pari Manta", "Mobula birostris", "Ikan", "Vulnerable",
            "Perairan tropis dan subtropis, dekat terumbu karang dan pulau.",
            "Plankton dan udang kecil.",
            "Tubuh pipih melebar seperti sayap dengan dua sirip kepala.",
            "Lebar sayap pari manta bisa mencapai sekitar 7 meter.",
            "pari_manta"
        ),

        // ===== UBUR-UBUR =====
        BiotaLaut(
            "Ubur-ubur Bulan", "Aurelia aurita", "Ubur - ubur", "Not Evaluated",
            "Perairan pantai dan teluk di banyak samudra.",
            "Plankton kecil dan larva yang terbawa arus.",
            "Tubuh bening berbentuk piring dengan empat lingkaran di tengahnya.",
            "Sengatannya sangat lemah sehingga hampir tidak terasa bagi manusia.",
            "ubur_bulan"
        ),
        BiotaLaut(
            "Ubur-ubur Kotak", "Chironex fleckeri", "Ubur - ubur", "Not Evaluated",
            "Perairan pantai tropis, terutama kawasan Indo-Pasifik.",
            "Ikan kecil dan udang.",
            "Tubuh berbentuk kotak dengan tentakel panjang di setiap sudutnya.",
            "Ubur-ubur kotak termasuk hewan laut paling berbisa di dunia.",
            "ubur_kotak"
        ),
        BiotaLaut(
            "Ubur-ubur Singa", "Cyanea capillata", "Ubur - ubur", "Not Evaluated",
            "Perairan dingin dan sedang di belahan bumi utara.",
            "Plankton, ikan kecil, dan ubur-ubur lain.",
            "Tentakel panjang menyerupai surai, berwarna merah keemasan.",
            "Tentakelnya bisa memanjang hingga lebih dari 30 meter.",
            "ubur_singa"
        ),

        // ===== MAMALIA LAUT =====
        BiotaLaut(
            "Paus Biru", "Balaenoptera musculus", "Mamalia Laut", "Endangered",
            "Samudra terbuka di hampir seluruh dunia.",
            "Krill, udang-udangan kecil.",
            "Tubuh biru keabuan, memanjang, dengan sirip punggung kecil.",
            "Paus biru adalah hewan terbesar yang pernah hidup di bumi.",
            "paus_biru"
        ),
        BiotaLaut(
            "Lumba-lumba Hidung Botol", "Tursiops truncatus", "Mamalia Laut", "Least Concern",
            "Perairan pantai dan lepas pantai tropis hingga sedang.",
            "Ikan dan cumi-cumi.",
            "Moncong pendek seperti botol, tubuh abu-abu.",
            "Lumba-lumba berkomunikasi dengan siulan dan klik yang khas.",
            "lumba_lumba"
        ),
        BiotaLaut(
            "Dugong", "Dugong dugon", "Mamalia Laut", "Vulnerable",
            "Perairan dangkal dengan padang lamun di kawasan Indo-Pasifik.",
            "Lamun.",
            "Tubuh besar kecokelatan dengan ekor bercabang seperti lumba-lumba.",
            "Dugong sering disangka sebagai asal-usul legenda putri duyung.",
            "dugong"
        ),

        // ===== TERUMBU KARANG =====
        BiotaLaut(
            "Karang Otak", "Platygyra daedalea", "Terumbu Karang", "Rentan Pemutihan",
            "Terumbu karang dangkal perairan hangat Indo-Pasifik.",
            "Alga simbiotik (zooxanthellae) dan plankton.",
            "Permukaan berlekuk-lekuk seperti otak manusia.",
            "Karang otak tumbuh sangat lambat dan bisa hidup puluhan tahun.",
            "karang_otak"
        ),
        BiotaLaut(
            "Karang Meja", "Acropora hyacinthus", "Terumbu Karang", "Rentan Pemutihan",
            "Bagian terumbu yang terkena ombak dan cahaya matahari.",
            "Alga simbiotik dan plankton.",
            "Bentuk datar melebar seperti meja dengan cabang pendek.",
            "Karang meja menjadi tempat bersembunyi bagi banyak ikan kecil.",
            "karang_meja"
        ),
        BiotaLaut(
            "Karang Lunak", "Sarcophyton sp.", "Terumbu Karang", "Rentan Pemutihan",
            "Terumbu karang tropis dengan arus sedang.",
            "Plankton dan alga simbiotik.",
            "Tidak memiliki kerangka keras dan tubuhnya tampak seperti jamur.",
            "Karang lunak menghasilkan senyawa yang diteliti untuk bahan obat.",
            "karang_lunak"
        ),

        // ===== ARTHROPODA =====
        BiotaLaut(
            "Kepiting Kenari", "Birgus latro", "Arthropoda", "Vulnerable",
            "Pantai dan hutan pesisir di pulau tropis.",
            "Buah kelapa, buah-buahan, dan sisa tumbuhan.",
            "Kepiting darat terbesar di dunia dengan capit sangat kuat.",
            "Kepiting kenari mampu memecahkan kelapa dengan capitnya.",
            "kepiting_kenari"
        ),
        BiotaLaut(
            "Udang Mantis", "Odontodactylus scyllarus", "Arthropoda", "Least Concern",
            "Liang di dasar laut berpasir dan terumbu karang tropis.",
            "Kepiting, siput, dan udang kecil.",
            "Warna mencolok dengan mata majemuk yang dapat bergerak sendiri-sendiri.",
            "Pukulan udang mantis termasuk yang tercepat di dunia hewan.",
            "udang_mantis"
        ),
        BiotaLaut(
            "Belangkas", "Tachypleus gigas", "Arthropoda", "Endangered",
            "Perairan dangkal berlumpur dan berpasir di Asia Tenggara.",
            "Cacing, kerang kecil, dan hewan dasar laut.",
            "Tubuh bercangkang keras berbentuk tapal kuda dengan ekor runcing.",
            "Belangkas sudah ada sejak ratusan juta tahun lalu dan sering disebut fosil hidup.",
            "belangkas"
        ),

        // ===== REPTIL LAUT =====
        BiotaLaut(
            "Penyu Hijau", "Chelonia mydas", "Reptil Laut", "Endangered",
            "Perairan tropis dan subtropis, padang lamun, dan pantai berpasir.",
            "Lamun dan alga.",
            "Cangkang halus berbentuk oval, kepala kecil.",
            "Penyu hijau bermigrasi ribuan kilometer lalu kembali ke pantai tempatnya menetas.",
            "penyu_hijau"
        ),
        BiotaLaut(
            "Penyu Sisik", "Eretmochelys imbricata", "Reptil Laut", "Critically Endangered",
            "Terumbu karang tropis dan perairan dangkal berbatu.",
            "Spons laut dan invertebrata kecil.",
            "Cangkang bersisik tumpang tindih dan paruh runcing seperti burung.",
            "Penyu sisik menjaga terumbu karang dengan memakan spons yang tumbuh berlebihan.",
            "penyu_sisik"
        ),
        BiotaLaut(
            "Ular Laut Belang", "Laticauda colubrina", "Reptil Laut", "Least Concern",
            "Terumbu karang dan pantai berbatu di Indo-Pasifik.",
            "Belut dan ikan kecil.",
            "Tubuh belang hitam dan kebiruan, ekor pipih seperti dayung.",
            "Ular laut ini berbisa kuat, tetapi jarang menyerang manusia.",
            "ular_laut"
        )
    )

    /** Data yang sedang dipakai aplikasi. Awalnya data lokal, lalu diganti data dari Supabase. */
    var semua: List<BiotaLaut> = dataLokal
        private set

    /**
     * Mengambil seluruh biota dari Supabase lewat REST API (GET /rest/v1/biota).
     * Mengembalikan true jika berhasil. Jika gagal (offline), data lokal tetap dipakai.
     */
    suspend fun muatDariApi(): Boolean {
        return try {
            val hasil = ApiClient.api.getBiota().map { it.keBiotaLaut() }
            if (hasil.isNotEmpty()) {
                semua = hasil
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    /** Daftar biota untuk satu kategori. */
    fun perKategori(kategori: String): List<BiotaLaut> =
        semua.filter { it.kategori == kategori }

    /** Pencarian: cocok dengan nama, nama latin, kategori, atau status (huruf besar/kecil tidak berpengaruh). */
    fun cari(kata: String): List<BiotaLaut> {
        val kunci = kata.trim()
        if (kunci.isEmpty()) return emptyList()
        return semua.filter {
            it.nama.contains(kunci, ignoreCase = true) ||
                    it.latin.contains(kunci, ignoreCase = true) ||
                    it.kategori.contains(kunci, ignoreCase = true) ||
                    it.status.contains(kunci, ignoreCase = true)
        }
    }

    /** Jumlah biota di satu kategori (untuk tulisan "N Jenis"). */
    fun jumlah(kategori: String): Int = perKategori(kategori).size
}