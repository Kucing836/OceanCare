package com.example.anugrahghani_3tic.Kuis

import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.R

/** Satu kotak level pada halaman Kuis. */
data class LevelKuis(
    val nomor: Int,
    val terbuka: Boolean,
    val bintang: Int      // 0 sampai 3
)

/**
 * Penyimpan kemajuan kuis (SharedPreferences "kuis_pref").
 * Halaman soal nanti cukup memanggil KuisProgress.simpanHasil(context, level, bintang)
 * setelah kuis selesai, maka level berikutnya otomatis terbuka.
 */
object KuisProgress {
    const val TOTAL_LEVEL = 24

    // true  = tampilan awal meniru desain (level 1-3 sudah bintang 3, level 4 terbuka)
    // false = tampilan sungguhan (hanya level 1 terbuka, belum ada bintang)
    const val MODE_DEMO_DESAIN = false
    private const val PREF = "kuis_pref"

    fun levelTerbuka(context: android.content.Context): Int =
        context.getSharedPreferences(PREF, android.content.Context.MODE_PRIVATE)
            .getInt("level_terbuka", if (MODE_DEMO_DESAIN) 4 else 1)

    fun bintang(context: android.content.Context, level: Int): Int =
        context.getSharedPreferences(PREF, android.content.Context.MODE_PRIVATE)
            .getInt("bintang_$level", if (MODE_DEMO_DESAIN && level <= 3) 3 else 0)

    /** Simpan bintang (disimpan hanya jika lebih baik dari sebelumnya) dan buka level berikutnya. */
    fun simpanHasil(context: android.content.Context, level: Int, bintang: Int) {
        val pref = context.getSharedPreferences(PREF, android.content.Context.MODE_PRIVATE)
        val editor = pref.edit()
        if (bintang > KuisProgress.bintang(context, level)) editor.putInt("bintang_$level", bintang)
        if (bintang >= 1 && level + 1 > levelTerbuka(context) && level < TOTAL_LEVEL) {
            editor.putInt("level_terbuka", level + 1)
        }
        editor.apply()
    }
}

class LevelAdapter(
    private var data: List<LevelKuis>,
    private val onClick: (LevelKuis) -> Unit
) : RecyclerView.Adapter<LevelAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nomor: TextView = itemView.findViewById(R.id.tvNomorLevel)
        val gembok: ImageView = itemView.findViewById(R.id.imgGembok)
        val bintang: TextView = itemView.findViewById(R.id.tvBintang)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_level_kuis, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val level = data[position]

        if (level.terbuka) {
            holder.gembok.visibility = View.GONE
            holder.nomor.visibility = View.VISIBLE
            holder.nomor.text = level.nomor.toString()

            // Bintang: yang didapat kuning, sisanya abu kebiruan
            val teks = SpannableString("★★★")
            teks.setSpan(
                ForegroundColorSpan(Color.parseColor("#FFC107")),
                0, level.bintang.coerceIn(0, 3), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            teks.setSpan(
                ForegroundColorSpan(Color.parseColor("#B9D9E8")),
                level.bintang.coerceIn(0, 3), 3, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )
            holder.bintang.text = teks
            holder.bintang.visibility = View.VISIBLE
        } else {
            holder.nomor.visibility = View.GONE
            holder.gembok.visibility = View.VISIBLE
            holder.bintang.visibility = View.INVISIBLE
        }

        holder.itemView.setOnClickListener { onClick(level) }
    }

    override fun getItemCount(): Int = data.size

    fun ganti(dataBaru: List<LevelKuis>) {
        data = dataBaru
        notifyDataSetChanged()
    }
}