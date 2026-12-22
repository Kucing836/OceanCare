package com.example.anugrahghani_3tic.Api

import java.net.URI

/**
 * Alamat dasar proyek Supabase, tanpa jalur apa pun di belakangnya.
 * Contoh: "https://abcd.supabase.co/rest/v1/" otomatis menjadi "https://abcd.supabase.co".
 * Jadi walaupun SUPABASE_URL terisi dengan alamat yang kelebihan jalur, aplikasi tetap benar.
 */
object SupabaseUrl {
    val dasar: String
        get() {
            var url = SupabaseConfig.SUPABASE_URL.trim()
            if (!url.startsWith("http")) url = "https://$url"
            return try {
                val uri = URI(url)
                "${uri.scheme}://${uri.authority}"
            } catch (e: Exception) {
                url.trimEnd('/')
            }
        }
}