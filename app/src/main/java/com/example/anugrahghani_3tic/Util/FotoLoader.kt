package com.example.anugrahghani_3tic.Util

import android.widget.ImageView
import coil.load

/**
 * Menampilkan foto ke ImageView.
 *  - Jika [sumber] berupa alamat web (http...), foto diunduh dari Supabase Storage.
 *  - Jika bukan, dipakai gambar bawaan [fallbackRes] dari res/drawable.
 */
fun ImageView.muatFoto(sumber: String?, fallbackRes: Int) {
    if (!sumber.isNullOrBlank() && sumber.startsWith("http")) {
        load(sumber) {
            crossfade(true)
            placeholder(fallbackRes)
            error(fallbackRes)
        }
    } else {
        setImageResource(fallbackRes)
    }
}