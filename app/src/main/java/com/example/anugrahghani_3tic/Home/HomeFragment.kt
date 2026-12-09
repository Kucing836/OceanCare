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
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.Edukasi.EdukasiFragment
import com.example.anugrahghani_3tic.Ensiklopedia.BiotaAdapter
import com.example.anugrahghani_3tic.Ensiklopedia.BiotaData
import com.example.anugrahghani_3tic.Ensiklopedia.BiotaLaut
import com.example.anugrahghani_3tic.Ensiklopedia.EnsiklopediaFragment
import com.example.anugrahghani_3tic.Ensiklopedia.gambarRes
import com.example.anugrahghani_3tic.Kuis.KuisFragment
import com.example.anugrahghani_3tic.R
import kotlinx.coroutines.launch


class HomeFragment : Fragment() {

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
    ): View = inflater.inflate(R.layout.fragment_home, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Muat data biota terbaru dari server agar pencarian memakai data terbaru
        viewLifecycleOwner.lifecycleScope.launch { BiotaData.muatDariApi() }

        // Menu Ensiklopedia
        view.findViewById<ImageView>(R.id.menuEnsiklopedia).setOnClickListener {
            pindahKe(EnsiklopediaFragment())
        }

        // Menu Edukasi
        view.findViewById<ImageView>(R.id.menuEdukasi).setOnClickListener {
            pindahKe(EdukasiFragment())
        }

        // Menu Kuis
        view.findViewById<ImageView>(R.id.menuKuis).setOnClickListener {
            pindahKe(KuisFragment())
        }

        pasangPencarian(view)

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
        view.findViewById<TextView>(R.id.btnLihatDetail).setOnClickListener(bukaDetail)
        view.findViewById<View>(R.id.cardUnggulan).setOnClickListener(bukaDetail)

        // Tahukah Kamu?: fakta acak, ketuk teksnya untuk ganti fakta
        val tvFakta = view.findViewById<TextView>(R.id.tvFakta)
        tvFakta.text = daftarFakta.random()
        tvFakta.setOnClickListener {
            var baru = daftarFakta.random()
            while (baru == tvFakta.text.toString()) baru = daftarFakta.random()
            tvFakta.text = baru
        }

        // Nama pengguna dari data register
        val pref = requireContext().getSharedPreferences("oceancare_user", Context.MODE_PRIVATE)
        val nama = pref.getString("nama", "User")
        view.findViewById<TextView>(R.id.tvGreeting).text = "Halo, $nama!"
    }

    /**
     * Pencarian langsung: begitu pengguna mengetik, kartu biota yang cocok
     * (mis. "penyu") tampil di Home menggantikan isi Home. Kolom dikosongkan -> Home kembali.
     */
    private fun pasangPencarian(view: View) {
        val edtSearch = view.findViewById<EditText>(R.id.edtSearch)
        val layoutKonten = view.findViewById<View>(R.id.layoutKonten)
        val layoutHasil = view.findViewById<View>(R.id.layoutHasil)
        val tvJudulHasil = view.findViewById<TextView>(R.id.tvJudulHasil)
        val tvHasilKosong = view.findViewById<TextView>(R.id.tvHasilKosong)
        val rvHasil = view.findViewById<RecyclerView>(R.id.rvHasilCari)

        val adapterHasil = BiotaAdapter(emptyList()) { biota -> bukaDetailBiota(biota) }
        rvHasil.adapter = adapterHasil

        edtSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val kata = s.toString().trim()
                if (kata.isEmpty()) {
                    layoutHasil.visibility = View.GONE
                    layoutKonten.visibility = View.VISIBLE
                    return
                }

                val hasil = BiotaData.cari(kata)
                adapterHasil.ganti(hasil)
                tvJudulHasil.text = "${hasil.size} hasil untuk \"$kata\""
                tvHasilKosong.visibility = if (hasil.isEmpty()) View.VISIBLE else View.GONE
                rvHasil.visibility = if (hasil.isEmpty()) View.GONE else View.VISIBLE

                layoutKonten.visibility = View.GONE
                layoutHasil.visibility = View.VISIBLE
            }
        })

        // Tombol cari di keyboard hanya menyembunyikan keyboard, hasil sudah tampil
        edtSearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                sembunyikanKeyboard(edtSearch)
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
}