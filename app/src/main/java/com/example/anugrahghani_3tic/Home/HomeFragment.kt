package com.example.anugrahghani_3tic.Home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.anugrahghani_3tic.Database.AppDatabase
import com.example.anugrahghani_3tic.Edukasi.EdukasiFragment
import com.example.anugrahghani_3tic.Ensiklopedia.BiotaAdapter
import com.example.anugrahghani_3tic.Ensiklopedia.BiotaData
import com.example.anugrahghani_3tic.Ensiklopedia.BiotaLaut
import com.example.anugrahghani_3tic.Ensiklopedia.EnsiklopediaFragment
import com.example.anugrahghani_3tic.Ensiklopedia.gambarRes
import com.example.anugrahghani_3tic.Kuis.KuisFragment
import com.example.anugrahghani_3tic.R
import com.example.anugrahghani_3tic.databinding.FragmentHomeBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext


class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapterFavorit: BiotaFavoriteAdapter

    // Kumpulan fakta untuk bagian "Tahukah Kamu?"
    private val daftarFakta = listOf(
        "Terumbu karang hanya menutupi sebagian kecil dasar laut, tetapi menjadi habitat bagi banyak spesies laut.",
        "Paus biru adalah hewan terbesar yang pernah hidup di bumi.",
        "Penyu hijau dapat bermigrasi ribuan kilometer lalu kembali ke pantai tempatnya menetas.",
        "Ikan badut hidup bersimbiosis dengan anemon laut dan kebal terhadap sengatannya.",
        "Hiu paus adalah ikan terbesar di dunia, tetapi hanya memakan plankton.",
        "Dugong sering dianggap sebagai asal-usul legenda putri duyung.",
        "Belangkas sudah ada sejak ratusan juta tahun lalu, sehingga sering disebut fosil hidup.",
        "Pukulan udang mantis termasuk yang tercepat di dunia hewan.",
        "Tentakel ubur-ubur singa bisa memanjang hingga lebih dari 30 meter.",
        "Padang lamun menjadi tempat asuhan bagi banyak ikan kecil dan membantu menyerap karbon."
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Muat data biota terbaru dari server agar pencarian memakai data terbaru
        viewLifecycleOwner.lifecycleScope.launch { BiotaData.muatDariApi() }

        // Menu utama
        binding.menuEnsiklopedia.setOnClickListener { pindahKe(EnsiklopediaFragment()) }
        binding.menuEdukasi.setOnClickListener { pindahKe(EdukasiFragment()) }
        binding.menuKuis.setOnClickListener { pindahKe(KuisFragment()) }

        pasangPencarian()

        // Biota Favorite: daftar horizontal, isinya dimuat dari Room di onResume()
        adapterFavorit = BiotaFavoriteAdapter(emptyList()) { fav ->
            val lengkap = BiotaData.semua.find { it.nama == fav.nama }
            if (lengkap != null) {
                bukaDetailBiota(lengkap)
            } else {
                startActivity(Intent(requireContext(), DetailActivity::class.java).apply {
                    putExtra("nama", fav.nama)
                    putExtra("gambar", fav.gambar)
                })
            }
        }
        binding.rvFavorit.adapter = adapterFavorit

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
        binding.btnLihatDetail.setOnClickListener(bukaDetail)
        binding.cardUnggulan.setOnClickListener(bukaDetail)

        // Tahukah Kamu?: fakta acak, ketuk teksnya untuk ganti fakta
        binding.tvFakta.text = daftarFakta.random()
        binding.tvFakta.setOnClickListener {
            var baru = daftarFakta.random()
            while (baru == binding.tvFakta.text.toString()) baru = daftarFakta.random()
            binding.tvFakta.text = baru
        }

        // Nama pengguna dari data register
        val pref = requireContext().getSharedPreferences("oceancare_user", Context.MODE_PRIVATE)
        val nama = pref.getString("nama", "User")
        binding.tvGreeting.text = "Halo, $nama!"
    }

    // Dimuat ulang setiap Home tampil, supaya favorit yang baru ditambah/dihapus langsung terlihat
    override fun onResume() {
        super.onResume()
        muatFavorit()
    }

    private fun muatFavorit() {
        viewLifecycleOwner.lifecycleScope.launch {
            val dao = AppDatabase.getInstance(requireContext()).favoritDao()
            val hasil = withContext(Dispatchers.IO) { dao.semua() }
            if (_binding == null) return@launch

            val daftar = hasil.map { f ->
                val id = resources.getIdentifier(f.fotoNama, "drawable", requireContext().packageName)
                BiotaFavorite(f.nama, if (id != 0) id else R.drawable.img_biota_unggulan)
            }
            adapterFavorit.ganti(daftar)

            val kosong = daftar.isEmpty()
            binding.rvFavorit.visibility = if (kosong) View.GONE else View.VISIBLE
            binding.tvKosongFavorit.visibility = if (kosong) View.VISIBLE else View.GONE
        }
    }

    /**
     * Pencarian langsung: begitu pengguna mengetik, kartu biota yang cocok
     * (mis. "penyu") tampil di Home menggantikan isi Home. Kolom dikosongkan -> Home kembali.
     */
    private fun pasangPencarian() {
        val adapterHasil = BiotaAdapter(emptyList()) { biota -> bukaDetailBiota(biota) }
        binding.rvHasilCari.adapter = adapterHasil

        binding.edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val kata = s.toString().trim()
                if (kata.isEmpty()) {
                    binding.layoutHasil.visibility = View.GONE
                    binding.layoutKonten.visibility = View.VISIBLE
                    return
                }

                val hasil = BiotaData.cari(kata)
                adapterHasil.ganti(hasil)
                binding.tvJudulHasil.text = "${hasil.size} hasil untuk \"$kata\""
                binding.tvHasilKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
                binding.rvHasilCari.visibility = if (hasil.isEmpty()) View.GONE else View.VISIBLE

                binding.layoutKonten.visibility = View.GONE
                binding.layoutHasil.visibility = View.VISIBLE
            }
        })

        // Tombol cari di keyboard hanya menyembunyikan keyboard, hasil sudah tampil
        binding.edtSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                sembunyikanKeyboard(binding.edtSearch)
                true
            } else {
                false
            }
        }
    }

    private fun bukaDetailBiota(biota: BiotaLaut) {
        val intent = Intent(requireContext(), DetailActivity::class.java).apply {
            putExtra("nama", biota.nama)
            putExtra("latin", biota.latin)
            putExtra("status", biota.status)
            putExtra("gambar", biota.gambarRes(requireContext()))
            putExtra("habitat", biota.habitat)
            putExtra("makanan", biota.makanan)
            putExtra("ciri", biota.ciri)
            putExtra("fakta", biota.fakta)
            putExtra("konservasi", biota.konservasi)
        }
        startActivity(intent)
    }

    private fun pindahKe(fragment: Fragment) {
        parentFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null)
            .commit()
    }

    private fun sembunyikanKeyboard(view: View) {
        val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(view.windowToken, 0)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}