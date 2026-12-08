package com.example.anugrahghani_3tic.Api

/**
 * Pengaturan koneksi ke Supabase.
 * Isi dari: Supabase Dashboard -> Project Settings -> API
 *  - Project URL            -> SUPABASE_URL
 *  - anon / publishable key -> SUPABASE_ANON_KEY
 *
 * Gunakan HANYA kunci anon/publishable. Jangan pernah memasukkan kunci "service_role" ke aplikasi.
 */
object SupabaseConfig {
    const val SUPABASE_URL = "https://tscssbigkgfnfalbfzgc.supabase.co/rest/v1/"
    const val SUPABASE_ANON_KEY = "sb_publishable_IZv2dAG3ncnRI5TrDFy7GA_Gg885PMI"
}