package com.example.anugrahghani_3tic.Api

import retrofit2.http.GET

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
}