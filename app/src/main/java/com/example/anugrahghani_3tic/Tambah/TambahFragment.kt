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
import com.example.anugrahghani_3tic.Api.SupabaseUrl
import com.example.anugrahghani_3tic.Api.keBiotaLaut
import com.example.anugrahghani_3tic.Ensiklopedia.BiotaData
import com.example.anugrahghani_3tic.databinding.FragmentTambahBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.Response
import java.io.ByteArrayOutputStream

/** Dilempar jika foto gagal diunggah ke Supabase Storage. */
class GagalUnggah(val kode: Int, val alasan: String) : Exception("Unggah foto gagal ($kode)")

/**
 * Halaman "Tambah Biota": form untuk menambah biota baru ke Ensiklopedia.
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

    // Foto yang dipilih dari galeri (belum diunggah sampai tombol Simpan ditekan)
    private var uriFotoBiota: Uri? = null

    private val pilihFotoBiota =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                uriFotoBiota = uri
                _binding?.imgPreviewBiota?.setImageURI(uri)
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

        val hanyaGambar = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        binding.btnPilihFotoBiota.setOnClickListener { pilihFotoBiota.launch(hanyaGambar) }

        binding.btnSimpanBiota.setOnClickListener { simpanBiota() }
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

    // ---------------- Foto ----------------

    /** Mengecilkan foto, mengunggahnya ke bucket "foto", lalu mengembalikan alamat URL publiknya. */
    private suspend fun unggahFoto(uri: Uri, awalan: String): String = withContext(Dispatchers.IO) {
        val bytes = kompres(uri)
        val nama = "${awalan}_${System.currentTimeMillis()}.jpg"
        val dasar = SupabaseUrl.dasar

        val badan = bytes.toRequestBody("image/jpeg".toMediaType())
        val respons = ApiClient.api.unggahFoto("$dasar/storage/v1/object/foto/$nama", badan)
        if (!respons.isSuccessful) {
            // Ambil alasan dari server (mis. "Bucket not found") agar penyebabnya jelas
            val alasan = try { respons.errorBody()?.string().orEmpty() } catch (e: Exception) { "" }
            throw GagalUnggah(respons.code(), alasan.take(200))
        }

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
                    respons.code() == 409 -> "Data dengan nama/judul yang sama sudah ada."
                    respons.code() == 401 || respons.code() == 403 ->
                        "Ditolak server (${respons.code()}). Jalankan supabase_tambah_data.sql di Supabase."
                    else -> "Gagal menyimpan (kode ${respons.code()})"
                }
            } catch (e: GagalUnggah) {
                "Foto ditolak server (${e.kode}): ${e.alasan}"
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