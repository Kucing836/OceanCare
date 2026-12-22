package com.example.anugrahghani_3tic.Api

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Membuat satu koneksi Retrofit yang dipakai bersama di seluruh aplikasi. */
object ApiClient {

    // Setiap permintaan otomatis membawa kunci Supabase di header
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val kunci = SupabaseConfig.SUPABASE_ANON_KEY
            val builder = chain.request().newBuilder()
                .addHeader("apikey", kunci)
                .addHeader("Accept", "application/json")
            // Kunci anon lama berbentuk JWT ("eyJ...") dan juga harus dikirim sebagai Bearer
            // (dibutuhkan Supabase Storage). Kunci publishable baru ("sb_publishable_...") cukup di apikey.
            if (kunci.startsWith("eyJ")) builder.addHeader("Authorization", "Bearer $kunci")
            val permintaan = builder.build()
            chain.proceed(permintaan)
        }
        .build()

    val api: SupabaseApi by lazy {
        Retrofit.Builder()
            .baseUrl(SupabaseUrl.dasar + "/rest/v1/")
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SupabaseApi::class.java)
    }
}