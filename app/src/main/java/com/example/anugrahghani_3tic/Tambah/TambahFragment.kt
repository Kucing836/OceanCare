package com.example.anugrahghani_3tic.Tambah

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.anugrahghani_3tic.Api.ApiClient
import com.example.anugrahghani_3tic.Api.BiotaDto
import com.example.anugrahghani_3tic.Api.EdukasiDto
import com.example.anugrahghani_3tic.Api.SupabaseConfig
import com.example.anugrahghani_3tic.Api.keBiotaLaut
import com.example.anugrahghani_3tic.Ensiklopedia.BiotaData
import com.example.anugrahghani_3tic.databinding.FragmentTambahBinding
import com.google.android.material.tabs.TabLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.ByteArrayOutputStream

/** Dilempar jika foto gagal diunggah ke Supabase Storage. */
class GagalUnggah(val kode: Int) : Exception("Unggah foto gagal ($kode)")

/**
 * Halaman "Tambah Data": form untuk menambah biota atau artikel edukasi baru.
 * Data dikirim ke Supabase lewat REST API (POST).
 */
class TambahFragment : Fragment() {

    private val kategoriBiota = listOf(
        "Ikan", "Ubur - ubur", "Mamalia Laut", "Terumbu Karang", "Arthropoda", "Reptil Laut"
    )
    private val statusBiota = listOf(
        "Least Concern", "Near Threatened", "Vulnerable",
        "Endangered", "Critically Endangered", "Data Deficient"
    )
    private val kategoriEdukasi = listOf("Laut", "Konservasi", "Lingkungan", "Aksi Iklim")

    // Foto yang dipilih dari galeri (belum diunggah sampai tombol Simpan ditekan)
    private var uriFotoBiota: Uri? = null
    private var uriFotoEdukasi: Uri? = null

    private val pilihFotoBiota =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                uriFotoBiota = uri
                _binding?.imgPreviewBiota?.setImageURI(uri)
            }
        }

    private val pilihFotoEdukasi =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                uriFotoEdukasi = uri
                _binding?.imgPreviewEdukasi?.setImageURI(uri)
            }
        }

    private var _binding: FragmentTambahBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTambahBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        isiSpinner(binding.spKategoriBiota, kategoriBiota)
        isiSpinner(binding.spStatus, statusBiota)
        isiSpinner(binding.spKategoriEdukasi, kategoriEdukasi)

        // Tab Biota / Edukasi menukar form yang tampil
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val biota = tab.position == 0
                binding.formBiota.visibility = if (biota) View.VISIBLE else View.GONE
                binding.formEdukasi.visibility = if (biota) View.GONE else View.VISIBLE
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        val hanyaGambar = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        binding.btnPilihFotoBiota.setOnClickListener { pilihFotoBiota.launch(hanyaGambar) }
        binding.btnPilihFotoEdukasi.setOnClickListener { pilihFotoEdukasi.launch(hanyaGambar) }

        binding.btnSimpanBiota.setOnClickListener { simpanBiota() }
        binding.btnSimpanEdukasi.setOnClickListener { simpanEdukasi() }
    }

    private fun isiSpinner(spinner: Spinner, data: List<String>) {
        spinner.adapter = ArrayAdapter(
            requireContext(), android.R.layout.simple_spinner_dropdown_item, data
        )
    }

    // ---------------- Biota ----------------

    private fun simpanBiota() {
        val nama = binding.edtNama.text.toString().trim()
        val latin = binding.edtLatin.text.toString().trim()

        if (nama.isEmpty()) { binding.edtNama.error = "Nama wajib diisi"; return }
        if (latin.isEmpty()) { binding.edtLatin.error = "Nama latin wajib diisi"; return }

        val dto = BiotaDto(
            nama = nama,
            latin = latin,
            kategori = binding.spKategoriBiota.selectedItem.toString(),
            status = binding.spStatus.selectedItem.toString(),
            habitat = binding.edtHabitat.text.toString().trim().ifEmpty { null },
            makanan = binding.edtMakanan.text.toString().trim().ifEmpty { null },
            ciri = binding.edtCiri.text.toString().trim().ifEmpty { null },
            fakta = binding.edtFakta.text.toString().trim().ifEmpty { null }
        )

        kirim(binding.btnSimpanBiota, "Biota berhasil ditambahkan") {
            // 1) unggah foto (jika ada) -> dapat alamat URL, 2) kirim data biota beserta URL itu
            val lengkap = uriFotoBiota?.let { dto.copy(fotoNama = unggahFoto(it, "biota")) } ?: dto
            val respons = ApiClient.api.tambahBiota(lengkap)
            if (respons.isSuccessful) {
                // Langsung tampil di Ensiklopedia tanpa menunggu muat ulang dari server
                BiotaData.semua = BiotaData.semua + lengkap.keBiotaLaut()
                uriFotoBiota = null
                _binding?.let {
                    it.edtNama.text?.clear(); it.edtLatin.text?.clear()
                    it.edtHabitat.text?.clear(); it.edtMakanan.text?.clear()
                    it.edtCiri.text?.clear(); it.edtFakta.text?.clear()
                    it.imgPreviewBiota.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            }
            respons
        }
    }

    // ---------------- Edukasi ----------------

    private fun simpanEdukasi() {
        val judul = binding.edtJudul.text.toString().trim()
        val ringkas = binding.edtRingkas.text.toString().trim()

        if (judul.isEmpty()) { binding.edtJudul.error = "Judul wajib diisi"; return }
        if (ringkas.isEmpty()) { binding.edtRingkas.error = "Ringkasan wajib diisi"; return }

        val dto = EdukasiDto(
            judul = judul,
            ringkas = ringkas,
            kategori = binding.spKategoriEdukasi.selectedItem.toString(),
            isi = binding.edtIsi.text.toString().trim().ifEmpty { null }
        )

        kirim(binding.btnSimpanEdukasi, "Artikel berhasil ditambahkan") {
            val lengkap = uriFotoEdukasi?.let { dto.copy(gambarNama = unggahFoto(it, "edukasi")) } ?: dto
            val respons = ApiClient.api.tambahEdukasi(lengkap)
            if (respons.isSuccessful) {
                uriFotoEdukasi = null
                _binding?.let {
                    it.edtJudul.text?.clear(); it.edtRingkas.text?.clear()
                    it.edtIsi.text?.clear()
                    it.imgPreviewEdukasi.setImageResource(android.R.drawable.ic_menu_gallery)
                }
            }
            respons
        }
    }

    // ---------------- Foto ----------------

    /** Mengecilkan foto, mengunggahnya ke bucket "foto", lalu mengembalikan alamat URL publiknya. */
    private suspend fun unggahFoto(uri: Uri, awalan: String): String = withContext(Dispatchers.IO) {
        val bytes = kompres(uri)
        val nama = "${awalan}_${System.currentTimeMillis()}.jpg"
        val dasar = SupabaseConfig.SUPABASE_URL.trimEnd('/')

        val badan = bytes.toRequestBody("image/jpeg".toMediaType())
        val respons = ApiClient.api.unggahFoto("$dasar/storage/v1/object/foto/$nama", badan)
        if (!respons.isSuccessful) throw GagalUnggah(respons.code())

        "$dasar/storage/v1/object/public/foto/$nama"
    }

    /** Foto dari galeri bisa berukuran belasan MB; di sini diperkecil (maks. sisi 1600 px) dan dijadikan JPEG. */
    private fun kompres(uri: Uri): ByteArray {
        val resolver = requireContext().contentResolver

        val batas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, batas) }

        var skala = 1
        while (maxOf(batas.outWidth, batas.outHeight) / skala > 1600) skala *= 2

        val opsi = BitmapFactory.Options().apply { inSampleSize = skala }
        val bitmap = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opsi) }
            ?: throw IllegalStateException("Foto tidak dapat dibaca")

        val keluaran = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 80, keluaran)
        bitmap.recycle()
        return keluaran.toByteArray()
    }

    /** Menjalankan permintaan ke server di latar belakang, menampilkan progres dan hasilnya. */
    private fun kirim(tombol: View, pesanSukses: String, permintaan: suspend () -> Response<Unit>) {
        tombol.isEnabled = false
        binding.progressKirim.visibility = View.VISIBLE

        viewLifecycleOwner.lifecycleScope.launch {
            val pesan = try {
                val respons = permintaan()
                when {
                    respons.isSuccessful -> pesanSukses
                    respons.code() == 401 || respons.code() == 403 ->
                        "Ditolak server (${respons.code()}). Jalankan supabase_tambah_data.sql di Supabase."
                    else -> "Gagal menyimpan (kode ${respons.code()})"
                }
            } catch (e: GagalUnggah) {
                "Foto ditolak server (${e.kode}). Jalankan supabase_tambah_data.sql lalu coba lagi."
            } catch (e: Exception) {
                "Tidak dapat terhubung ke server. Periksa internet."
            }

            if (_binding == null) return@launch
            binding.progressKirim.visibility = View.INVISIBLE
            tombol.isEnabled = true
            Toast.makeText(requireContext(), pesan, Toast.LENGTH_LONG).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}