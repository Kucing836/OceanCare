package com.example.anugrahghani_3tic.Edukasi

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.anugrahghani_3tic.Api.ApiClient
import com.example.anugrahghani_3tic.Api.keArtikel
import com.example.anugrahghani_3tic.R
import com.example.anugrahghani_3tic.databinding.FragmentEdukasiBinding
import kotlinx.coroutines.launch

class EdukasiFragment : Fragment() {

    private var _binding: FragmentEdukasiBinding? = null
    private val binding get() = _binding!!

    // Data cadangan di dalam aplikasi, dipakai saat server tidak terjangkau (offline).
    // Gambar sementara memakai img_biota_unggulan; ganti dengan foto masing-masing artikel.
    private val dataLokal = listOf(
        ArtikelEdukasi(
            "Dampak Sampah Plastik",
            "Sampah plastik yang terbuang ke laut dapat terjerat atau tertelan oleh penyu, ikan, dan burung laut.",
            "Lingkungan", R.drawable.img_biota_unggulan,
            "Setiap tahun jutaan ton sampah plastik berakhir di laut. Plastik tidak benar-benar hilang, " +
                    "melainkan terpecah menjadi serpihan kecil yang disebut mikroplastik.\n\n" +
                    "Penyu sering mengira kantong plastik sebagai ubur-ubur lalu menelannya, sehingga perutnya " +
                    "tersumbat. Jaring dan tali plastik juga dapat menjerat ikan, penyu, dan mamalia laut.\n\n" +
                    "Yang bisa kita lakukan: kurangi plastik sekali pakai, bawa tas dan botol minum sendiri, " +
                    "serta buang sampah pada tempatnya agar tidak terbawa ke laut."
        ),
        ArtikelEdukasi(
            "Kerusakan Terumbu Karang",
            "Pemutihan karang, jaring yang tersangkut, dan penangkapan ikan merusak rumah bagi banyak biota laut.",
            "Konservasi", R.drawable.img_biota_unggulan,
            "Terumbu karang adalah rumah bagi banyak ikan dan biota laut lainnya. Karang yang sehat hidup " +
                    "bersama alga kecil yang memberinya warna dan makanan.\n\n" +
                    "Ketika suhu laut naik terlalu tinggi, karang melepaskan alga itu dan tampak memutih. " +
                    "Jika berlangsung lama, karang bisa mati. Jangkar kapal, penangkapan ikan dengan bahan " +
                    "peledak, dan injakan penyelam juga merusak terumbu.\n\n" +
                    "Menjaga terumbu berarti tidak menyentuh atau mengambil karang, memakai tabir surya ramah " +
                    "karang, dan mendukung kawasan konservasi laut."
        ),
        ArtikelEdukasi(
            "Kondisi Penyu di perairan Indonesia",
            "Beberapa jenis penyu bertelur di pantai Indonesia, tetapi populasinya terus terancam.",
            "Laut", R.drawable.img_biota_unggulan,
            "Perairan Indonesia menjadi tempat hidup dan bertelur bagi beberapa jenis penyu, seperti penyu " +
                    "hijau dan penyu sisik. Penyu betina naik ke pantai berpasir pada malam hari untuk bertelur.\n\n" +
                    "Populasinya terancam oleh pengambilan telur, perburuan, jaring ikan, sampah plastik, dan " +
                    "rusaknya pantai tempat bertelur. Karena itu penyu dilindungi oleh hukum di Indonesia.\n\n" +
                    "Kita bisa membantu dengan menjaga kebersihan pantai, tidak membeli produk dari penyu, dan " +
                    "melaporkan sarang atau penyu yang terdampar kepada petugas setempat."
        ),
        ArtikelEdukasi(
            "Penangkapan Ikan Berlebihan",
            "Menangkap ikan melebihi kemampuannya berkembang biak membuat stok ikan menurun dan ekosistem tidak seimbang.",
            "Laut", R.drawable.img_biota_unggulan,
            "Penangkapan ikan berlebihan terjadi ketika ikan diambil lebih cepat daripada kemampuannya " +
                    "berkembang biak. Akibatnya jumlah ikan menurun, dan nelayan harus melaut lebih jauh.\n\n" +
                    "Berkurangnya satu jenis ikan juga mengganggu rantai makanan. Predator kehilangan mangsa, " +
                    "sementara hewan lain bisa tumbuh terlalu banyak.\n\n" +
                    "Penangkapan yang berkelanjutan dapat dilakukan dengan menghormati ukuran dan musim tangkap, " +
                    "memakai alat tangkap ramah lingkungan, serta memilih makanan laut dari sumber yang bertanggung jawab."
        ),
        ArtikelEdukasi(
            "Pemanasan Global",
            "Naiknya suhu bumi mencairkan es kutub, menaikkan permukaan laut, dan mengubah kehidupan laut.",
            "Aksi Iklim", R.drawable.img_biota_unggulan,
            "Gas rumah kaca dari kendaraan, pabrik, dan pembakaran bahan bakar fosil memerangkap panas di " +
                    "bumi. Laut menyerap sebagian besar panas itu sehingga suhunya ikut naik.\n\n" +
                    "Laut yang lebih hangat membuat karang memutih, mengubah jalur migrasi ikan, dan membuat es " +
                    "kutub mencair sehingga permukaan laut naik. Laut juga menyerap lebih banyak karbon dioksida " +
                    "yang membuat airnya makin asam.\n\n" +
                    "Kita bisa ikut mengurangi dampaknya dengan hemat energi, memakai transportasi umum, " +
                    "menanam pohon, dan mengurangi sampah."
        ),
        ArtikelEdukasi(
            "Spesies Terbaru Ikan",
            "Para peneliti masih menemukan spesies ikan baru, tanda bahwa banyak kehidupan laut belum kita kenal.",
            "Laut", R.drawable.img_biota_unggulan,
            "Laut sangat luas, dan sebagian besar bagiannya belum pernah dijelajahi manusia. Karena itu para " +
                    "peneliti masih terus menemukan spesies ikan baru, terutama di laut dalam dan terumbu karang.\n\n" +
                    "Setiap penemuan membantu kita memahami bagaimana kehidupan laut saling terhubung. Sayangnya, " +
                    "sebagian spesies bisa hilang sebelum sempat dikenal karena habitatnya rusak.\n\n" +
                    "Itulah salah satu alasan mengapa menjaga laut penting, bahkan untuk makhluk yang belum kita temukan."
        )
    )

    // Data yang sedang ditampilkan. Awalnya data lokal, lalu diganti data dari Supabase.
    private var semuaArtikel: List<ArtikelEdukasi> = dataLokal

    private lateinit var adapter: EdukasiAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEdukasiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener { parentFragmentManager.popBackStack() }

        adapter = EdukasiAdapter(semuaArtikel) { artikel -> bukaArtikel(artikel) }
        binding.rvEdukasi.adapter = adapter

        // Ambil artikel dari Supabase lewat REST API (GET /rest/v1/edukasi)
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val hasil = ApiClient.api.getEdukasi().map { it.keArtikel(requireContext()) }
                if (hasil.isNotEmpty()) {
                    semuaArtikel = hasil
                    adapter.ganti(hasil)
                    // Bukti: data berasal dari server Supabase
                    Log.d("Supabase", "GET /rest/v1/edukasi berhasil: ${hasil.size} baris")
                    Toast.makeText(
                        requireContext(),
                        "Data dimuat dari Supabase: ${hasil.size} artikel",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Server tidak terjangkau, menampilkan data lokal",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

        // Filter kategori
        binding.chipGroupEdukasi.setOnCheckedStateChangeListener { _, checkedIds ->
            val kategori = when (checkedIds.firstOrNull()) {
                R.id.chipLaut -> "Laut"
                R.id.chipKonservasi -> "Konservasi"
                R.id.chipLingkungan -> "Lingkungan"
                R.id.chipAksi -> "Aksi Iklim"
                else -> null // "Semua"
            }
            adapter.ganti(
                if (kategori == null) semuaArtikel
                else semuaArtikel.filter { it.kategori == kategori }
            )
        }
    }

    // Klik kartu -> halaman isi artikel
    private fun bukaArtikel(artikel: ArtikelEdukasi) {
        val intent = Intent(requireContext(), DetailEdukasiActivity::class.java).apply {
            putExtra("judul", artikel.judul)
            putExtra("kategori", artikel.kategori)
            putExtra("ringkas", artikel.ringkas)
            putExtra("isi", artikel.isi)
            putExtra("gambar", artikel.gambar)
        }
        startActivity(intent)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}