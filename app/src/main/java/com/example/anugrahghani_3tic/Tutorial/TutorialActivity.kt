package com.example.anugrahghani_3tic.Tutorial

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.anugrahghani_3tic.Login_Activity
import com.example.anugrahghani_3tic.R

class TutorialActivity : AppCompatActivity() {

    companion object {
        // true  = tutorial selalu tampil setiap aplikasi dibuka (cocok untuk demo/penilaian)
        // false = tutorial hanya tampil sekali, pada pembukaan pertama
        const val TAMPILKAN_SELALU = true
    }

    private lateinit var viewPager: ViewPager2
    private lateinit var layoutDots: LinearLayout
    private lateinit var btnLanjut: Button
    private lateinit var tvLewati: TextView

    private val halaman: List<Fragment> = listOf(
        Tutorial1Fragment(),
        Tutorial2Fragment(),
        Tutorial3Fragment()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Jika tutorial sudah pernah dilihat dan tidak diminta tampil terus, langsung ke Login
        val pref = getSharedPreferences("app_pref", MODE_PRIVATE)
        if (!TAMPILKAN_SELALU && pref.getBoolean("tutorial_selesai", false)) {
            keLogin()
            return
        }

        setContentView(R.layout.activity_tutorial)

        viewPager = findViewById(R.id.viewPager)
        layoutDots = findViewById(R.id.layoutDots)
        btnLanjut = findViewById(R.id.btnLanjut)
        tvLewati = findViewById(R.id.tvLewati)

        viewPager.adapter = TutorialPagerAdapter(this, halaman)

        buatDots(halaman.size)
        perbaruiTampilan(0)

        // Berubah saat halaman digeser
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                perbaruiTampilan(position)
            }
        })

        btnLanjut.setOnClickListener {
            val berikut = viewPager.currentItem + 1
            if (berikut < halaman.size) viewPager.currentItem = berikut else selesai()
        }

        tvLewati.setOnClickListener { selesai() }
    }

    /** Teks tombol, tombol Lewati, dan titik indikator mengikuti halaman aktif. */
    private fun perbaruiTampilan(posisi: Int) {
        val terakhir = posisi == halaman.size - 1
        btnLanjut.text = if (terakhir) "Mulai" else "Lanjut"
        tvLewati.visibility = if (terakhir) android.view.View.INVISIBLE else android.view.View.VISIBLE

        for (i in 0 until layoutDots.childCount) {
            (layoutDots.getChildAt(i) as ImageView).setImageResource(
                if (i == posisi) R.drawable.dot_active else R.drawable.dot_inactive
            )
        }
    }

    private fun buatDots(jumlah: Int) {
        layoutDots.removeAllViews()
        repeat(jumlah) {
            val dot = ImageView(this)
            val ukuran = dp(10)
            val params = LinearLayout.LayoutParams(ukuran, ukuran)
            params.setMargins(dp(5), 0, dp(5), 0)
            dot.layoutParams = params
            dot.setImageResource(R.drawable.dot_inactive)
            layoutDots.addView(dot)
        }
    }

    private fun dp(nilai: Int): Int = (nilai * resources.displayMetrics.density).toInt()

    private fun selesai() {
        getSharedPreferences("app_pref", MODE_PRIVATE)
            .edit().putBoolean("tutorial_selesai", true).apply()
        keLogin()
    }

    private fun keLogin() {
        startActivity(Intent(this, Login_Activity::class.java))
        finish()
    }
}