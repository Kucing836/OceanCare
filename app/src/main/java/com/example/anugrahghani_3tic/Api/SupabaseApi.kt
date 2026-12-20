package com.example.anugrahghani_3tic.Api

import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Url

/**
 * Daftar endpoint REST API Supabase (PostgREST).
 * Alamat lengkapnya: {SUPABASE_URL}/rest/v1/{nama_tabel}
 */
interface SupabaseApi {

    // GET {SUPABASE_URL}/rest/v1/biota?order=id.asc
    @GET("biota?order=id.asc")
    suspend fun getBiota(): List<BiotaDto>

    // GET {SUPABASE_URL}/rest/v1/edukasi?order=id.asc
    @GET("edukasi?order=id.asc")
    suspend fun getEdukasi(): List<EdukasiDto>

    // POST {SUPABASE_URL}/rest/v1/biota  (menambah satu baris; "id" dibuat otomatis oleh server)
    @Headers("Prefer: return=minimal")
    @POST("biota")
    suspend fun tambahBiota(@Body biota: BiotaDto): Response<Unit>

    // POST {SUPABASE_URL}/rest/v1/edukasi
    @Headers("Prefer: return=minimal")
    @POST("edukasi")
    suspend fun tambahEdukasi(@Body edukasi: EdukasiDto): Response<Unit>

    // POST {SUPABASE_URL}/storage/v1/object/foto/{namafile}  (unggah foto ke Supabase Storage)
    // Alamat penuh dikirim lewat @Url karena Storage berada di jalur berbeda dari /rest/v1/.
    @POST
    suspend fun unggahFoto(@Url url: String, @Body foto: RequestBody): Response<Unit>
}