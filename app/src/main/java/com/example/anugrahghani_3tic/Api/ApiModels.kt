package com.example.anugrahghani_3tic.Api

import android.content.Context
import com.example.anugrahghani_3tic.Edukasi.ArtikelEdukasi
import com.example.anugrahghani_3tic.Ensiklopedia.BiotaLaut
import com.example.anugrahghani_3tic.R
import com.google.gson.annotations.SerializedName

/** Satu baris tabel "biota" di Supabase (9 atribut selain id). */
data class BiotaDto(
    val id: Long? = null,
    val nama: String? = null,
    val latin: String? = null,
    val kategori: String? = null,
    val status: String? = null,
    val habitat: String? = null,
    val makanan: String? = null,
    val ciri: String? = null,
    val fakta: String? = null,
    @SerializedName("foto_nama") val fotoNama: String? = null
)

/** Satu baris tabel "edukasi" di Supabase (4 atribut selain id). */
data class EdukasiDto(
    val id: Long? = null,
    val judul: String? = null,
    val ringkas: String? = null,
    val kategori: String? = null,
    @SerializedName("gambar_nama") val gambarNama: String? = null,
    val isi: String? = null
)

/** Mengubah data dari server menjadi data yang dipakai layar Ensiklopedia. */
fun BiotaDto.keBiotaLaut(): BiotaLaut = BiotaLaut(
    nama = nama ?: "-",
    latin = latin ?: "-",
    kategori = kategori ?: "-",
    status = status ?: "-",
    habitat = habitat ?: "-",
    makanan = makanan ?: "-",
    ciri = ciri ?: "-",
    fakta = fakta ?: "-",
    fotoNama = fotoNama ?: ""
)

/** Mengubah data dari server menjadi data yang dipakai layar Edukasi. */
fun EdukasiDto.keArtikel(context: Context): ArtikelEdukasi {
    val id = context.resources.getIdentifier(gambarNama ?: "", "drawable", context.packageName)
    val gambar = if (id != 0) id else R.drawable.img_biota_unggulan
    return ArtikelEdukasi(
        judul = judul ?: "-",
        ringkas = ringkas ?: "",
        kategori = kategori ?: "",
        gambar = gambar,
        isi = isi ?: "",
        gambarUrl = gambarNama?.takeIf { it.startsWith("http") }
    )
}