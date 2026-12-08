package com.example.anugrahghani_3tic.Database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

/** DAO: kumpulan perintah untuk membaca dan mengubah tabel "favorit". */
@Dao
interface FavoritDao {

    // CREATE: tambah favorit baru
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun tambah(favorit: FavoritEntity)

    // READ: semua favorit, yang terbaru di atas
    @Query("SELECT * FROM favorit ORDER BY waktuDitambahkan DESC")
    suspend fun semua(): List<FavoritEntity>

    // READ: cari satu biota berdasarkan nama (null jika belum difavoritkan)
    @Query("SELECT * FROM favorit WHERE nama = :nama LIMIT 1")
    suspend fun cari(nama: String): FavoritEntity?

    // READ: jumlah favorit
    @Query("SELECT COUNT(*) FROM favorit")
    suspend fun jumlah(): Int

    // DELETE: hapus favorit berdasarkan nama
    @Query("DELETE FROM favorit WHERE nama = :nama")
    suspend fun hapus(nama: String)
}