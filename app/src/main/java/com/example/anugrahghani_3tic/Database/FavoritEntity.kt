package com.example.anugrahghani_3tic.Database

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Tabel "favorit": menyimpan biota laut yang ditandai pengguna.
 * Jumlah atribut (kolom): 7.
 */
@Entity(
    tableName = "favorit",
    indices = [Index(value = ["nama"], unique = true)]   // satu biota hanya boleh sekali
)
data class FavoritEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,                                      // 1. kunci utama, nomor otomatis
    val nama: String,                                     // 2. nama biota, mis. "Penyu Hijau"
    val latin: String,                                    // 3. nama latin
    val kategori: String,                                 // 4. kategori, mis. "Reptil Laut"
    val status: String,                                   // 5. status konservasi
    val fotoNama: String,                                 // 6. nama file foto di res/drawable
    val waktuDitambahkan: Long = System.currentTimeMillis() // 7. waktu disimpan (milidetik)
)