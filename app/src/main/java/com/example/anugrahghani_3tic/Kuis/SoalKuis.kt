package com.example.anugrahghani_3tic.Kuis

import kotlin.random.Random

/** Satu soal pilihan ganda. [benar] adalah nomor pilihan yang benar (0 sampai 3). */
data class SoalKuis(
    val pertanyaan: String,
    val pilihan: List<String>,
    val benar: Int
)

/**
 * Bank soal kuis OceanCare.
 * Level 1-8 memakai soal MUDAH, level 9-16 SEDANG, level 17-24 SULIT,
 * sehingga tingkat kesulitan naik bertahap. Tiap level berisi 10 soal.
 */
object BankSoal {

    const val SOAL_PER_LEVEL = 10

    fun untukLevel(level: Int): List<SoalKuis> {
        val kumpulan = when {
            level <= 8 -> mudah
            level <= 16 -> sedang
            else -> sulit
        }
        // Urutan soal diacak, tetapi selalu sama untuk level yang sama
        return kumpulan.shuffled(Random(level)).take(SOAL_PER_LEVEL)
    }

    private val mudah = listOf(
        SoalKuis("Hewan terbesar yang pernah hidup di bumi adalah...",
            listOf("Hiu Paus", "Paus Biru", "Gajah Afrika", "Gurita Raksasa"), 1),
        SoalKuis("Di mana penyu betina bertelur?",
            listOf("Di dasar laut", "Di pantai berpasir", "Di dalam karang", "Di akar bakau"), 1),
        SoalKuis("Ikan badut berlindung di antara...",
            listOf("Anemon laut", "Rumput laut", "Spons", "Pasir"), 0),
        SoalKuis("Sampah plastik berbahaya bagi hewan laut karena dapat...",
            listOf("Menghangatkan air", "Tertelan atau menjerat tubuh hewan", "Membuat air manis", "Menambah makanan"), 1),
        SoalKuis("Tubuh ubur-ubur umumnya...",
            listOf("Bercangkang keras", "Bening dan lunak", "Bersisik", "Berbulu"), 1),
        SoalKuis("Lumba-lumba termasuk kelompok hewan...",
            listOf("Ikan", "Reptil", "Mamalia", "Moluska"), 2),
        SoalKuis("Makanan utama dugong adalah...",
            listOf("Ikan kecil", "Udang", "Lamun", "Plankton"), 2),
        SoalKuis("Terumbu karang penting karena menjadi...",
            listOf("Tempat tinggal banyak biota laut", "Sumber garam", "Penghasil minyak", "Pembuat ombak"), 0),
        SoalKuis("Penyu hijau dewasa terutama memakan...",
            listOf("Ikan besar", "Lamun dan alga", "Kepiting", "Burung laut"), 1),
        SoalKuis("Hewan laut yang bernapas dengan paru-paru adalah...",
            listOf("Ikan badut", "Ubur-ubur", "Paus", "Kepiting"), 2),
        SoalKuis("Cara sederhana menjaga laut adalah...",
            listOf("Membuang sampah ke laut", "Tidak membuang sampah ke laut", "Menangkap semua ikan", "Mengambil karang"), 1),
        SoalKuis("Kepiting termasuk kelompok hewan...",
            listOf("Moluska", "Mamalia", "Reptil", "Arthropoda"), 3)
    )

    private val sedang = listOf(
        SoalKuis("Pemutihan karang (coral bleaching) terutama dipicu oleh...",
            listOf("Naiknya suhu laut", "Turunnya garam", "Banyaknya ikan", "Ombak kecil"), 0),
        SoalKuis("Hiu paus memakan terutama...",
            listOf("Penyu", "Plankton", "Paus kecil", "Burung"), 1),
        SoalKuis("Dugong sering dikira sebagai asal legenda...",
            listOf("Naga laut", "Putri duyung", "Kraken", "Hantu laut"), 1),
        SoalKuis("Status konservasi penyu sisik menurut IUCN adalah...",
            listOf("Least Concern", "Vulnerable", "Critically Endangered", "Not Evaluated"), 2),
        SoalKuis("Alga yang hidup bersimbiosis di dalam jaringan karang disebut...",
            listOf("Zooxanthellae", "Plankton", "Lamun", "Spons"), 0),
        SoalKuis("Belangkas sering disebut sebagai...",
            listOf("Raja laut", "Fosil hidup", "Naga kecil", "Ikan batu"), 1),
        SoalKuis("Pari manta termasuk kelompok ikan...",
            listOf("Bertulang sejati", "Bertulang rawan", "Tidak bertulang", "Berparu-paru"), 1),
        SoalKuis("Kepiting kenari terkenal karena mampu...",
            listOf("Terbang", "Memecahkan kelapa", "Menyelam 1000 m", "Berenang cepat"), 1),
        SoalKuis("Lebar sayap pari manta dapat mencapai sekitar...",
            listOf("1 meter", "3 meter", "7 meter", "15 meter"), 2),
        SoalKuis("Udang mantis terkenal karena...",
            listOf("Warnanya pucat", "Pukulan yang sangat cepat", "Suka sendirian", "Hidup di air tawar"), 1),
        SoalKuis("Ubur-ubur yang termasuk hewan laut paling berbisa adalah...",
            listOf("Ubur-ubur bulan", "Ubur-ubur kotak", "Ubur-ubur singa", "Ubur-ubur pasir"), 1),
        SoalKuis("Penangkapan ikan berlebihan menyebabkan...",
            listOf("Stok ikan menurun", "Ikan makin banyak", "Laut makin dalam", "Air makin jernih"), 0)
    )

    private val sulit = listOf(
        SoalKuis("Nama ilmiah penyu hijau adalah...",
            listOf("Eretmochelys imbricata", "Chelonia mydas", "Dermochelys coriacea", "Caretta caretta"), 1),
        SoalKuis("Nama ilmiah ikan badut yang umum adalah...",
            listOf("Amphiprion ocellaris", "Rhincodon typus", "Mobula birostris", "Tursiops truncatus"), 0),
        SoalKuis("Kerangka karang keras tersusun dari...",
            listOf("Kalsium karbonat", "Kitin", "Keratin", "Silika"), 0),
        SoalKuis("Penyu sisik membantu menjaga terumbu karang dengan memakan...",
            listOf("Lamun", "Spons", "Ubur-ubur", "Alga hijau"), 1),
        SoalKuis("Makanan utama paus biru adalah...",
            listOf("Cumi raksasa", "Krill", "Ikan tuna", "Lamun"), 1),
        SoalKuis("Tentakel ubur-ubur singa dapat memanjang hingga lebih dari...",
            listOf("3 meter", "10 meter", "30 meter", "100 meter"), 2),
        SoalKuis("Nama ilmiah belangkas (Asia Tenggara) yang disebut dalam OceanCare adalah...",
            listOf("Tachypleus gigas", "Birgus latro", "Aurelia aurita", "Dugong dugon"), 0),
        SoalKuis("Hubungan saling menguntungkan antara ikan badut dan anemon disebut...",
            listOf("Parasitisme", "Simbiosis mutualisme", "Kompetisi", "Predasi"), 1),
        SoalKuis("Pengasaman laut terjadi karena laut menyerap lebih banyak...",
            listOf("Oksigen", "Nitrogen", "Karbon dioksida", "Helium"), 2),
        SoalKuis("Padang lamun penting karena menjadi...",
            listOf("Tempat bertelur burung", "Habitat dan tempat asuhan banyak biota laut", "Sumber minyak", "Penahan badai es"), 1),
        SoalKuis("Hewan yang memiliki rangka luar dan kaki beruas termasuk...",
            listOf("Cnidaria", "Arthropoda", "Mamalia", "Reptil"), 1),
        SoalKuis("Nama ilmiah ular laut belang adalah...",
            listOf("Laticauda colubrina", "Chelonia mydas", "Sarcophyton sp.", "Odontodactylus scyllarus"), 0)
    )
}