package com.example.anugrahghani_3tic.Tutorial

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.anugrahghani_3tic.Login_Activity
import com.example.anugrahghani_3tic.MainActivity
import com.example.anugrahghani_3tic.R
import com.example.anugrahghani_3tic.databinding.ActivityTutorialBinding

class TutorialActivity : AppCompatActivity() {

    companion object {
        // true  = tutorial selalu tampil setiap aplikasi dibuka (cocok untuk demo/penilaian)
        // false = tutorial hanya tampil sekali, pada pembukaan pertama
        const val TAMPILKAN_SELALU = true
    }

    private lateinit var binding: ActivityTutorialBinding

    private val halaman: List<Fragment> = listOf(
        Tutorial1Fragment(),
        Tutorial2Fragment(),
        Tutorial3Fragment()
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Jika tutorial sudah pernah dilihat dan tidak diminta tampil terus, langsung ke Login
        val pref = getSharedPreferences("app_pref", MODE_PRIVATE)

        // Sudah login sebelumnya -> lewati tutorial dan login, langsung ke Home
        if (pref.getBoolean("sudah_login", false)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        if (!TAMPILKAN_SELALU && pref.getBoolean("tutorial_selesai", false)) {
            keLogin()
            return
        }

        binding = ActivityTutorialBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.viewPager.adapter = TutorialPagerAdapter(this, halaman)

        buatDots(halaman.size)
        perbaruiTampilan(0)

        // Berubah saat halaman digeser
        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                perbaruiTampilan(position)
            }
        })

        binding.btnLanjut.setOnClickListener {
            val berikut = binding.viewPager.currentItem + 1
            if (berikut < halaman.size) binding.viewPager.currentItem = berikut else selesai()
        }

        binding.tvLewati.setOnClickListener { selesai() }
    }

    /** Teks tombol, tombol Lewati, dan titik indikator mengikuti halaman aktif. */
    private fun perbaruiTampilan(posisi: Int) {
        val terakhir = posisi == halaman.size - 1
        binding.btnLanjut.text = if (terakhir) "Mulai" else "Lanjut"
        binding.tvLewati.visibility = if (terakhir) View.INVISIBLE else View.VISIBLE

        for (i in 0 until binding.layoutDots.childCount) {
            (binding.layoutDots.getChildAt(i) as ImageView).setImageResource(
                if (i == posisi) R.drawable.dot_active else R.drawable.dot_inactive
            )
        }
    }

    private fun buatDots(jumlah: Int) {
        binding.layoutDots.removeAllViews()
        repeat(jumlah) {
            val dot = ImageView(this)
            val ukuran = dp(10)
            val params = LinearLayout.LayoutParams(ukuran, ukuran)
            params.setMargins(dp(5), 0, dp(5), 0)
            dot.layoutParams = params
            dot.setImageResource(R.drawable.dot_inactive)
            binding.layoutDots.addView(dot)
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