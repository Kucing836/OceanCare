package com.example.anugrahghani_3tic.Kuis

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.anugrahghani_3tic.R

/** Halaman mengerjakan kuis: 10 soal per level, ada timer, skor, dan bintang. */
class KuisSoalActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_LEVEL = "level"
        private const val WAKTU_MS = 10 * 60 * 1000L   // 10 menit
    }

    private var level = 1
    private lateinit var daftarSoal: List<SoalKuis>
    private var indeks = 0
    private var jumlahBenar = 0
    private var sudahJawab = false
    private var timer: CountDownTimer? = null

    private lateinit var tvProgress: TextView
    private lateinit var progressSoal: ProgressBar
    private lateinit var tvPertanyaan: TextView
    private lateinit var tvTimer: TextView
    private lateinit var btnLanjut: Button
    private lateinit var opsi: List<Button>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_kuis_soal)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        level = intent.getIntExtra(EXTRA_LEVEL, 1)
        daftarSoal = BankSoal.untukLevel(level)

        tvProgress = findViewById(R.id.tvProgress)
        progressSoal = findViewById(R.id.progressSoal)
        tvPertanyaan = findViewById(R.id.tvPertanyaan)
        tvTimer = findViewById(R.id.tvTimer)
        btnLanjut = findViewById(R.id.btnLanjut)
        opsi = listOf(
            findViewById(R.id.opsiA), findViewById(R.id.opsiB),
            findViewById(R.id.opsiC), findViewById(R.id.opsiD)
        )

        findViewById<TextView>(R.id.tvLevel).text = "Level $level"
        progressSoal.max = daftarSoal.size

        opsi.forEachIndexed { nomor, tombol -> tombol.setOnClickListener { jawab(nomor) } }
        btnLanjut.setOnClickListener { soalBerikutnya() }

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { konfirmasiKeluar() }
        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() = konfirmasiKeluar()
        })

        tampilkanSoal()
        mulaiTimer()
    }

    override fun onDestroy() {
        timer?.cancel()
        super.onDestroy()
    }

    // ---------- Tampilan soal ----------

    private fun tampilkanSoal() {
        val soal = daftarSoal[indeks]
        sudahJawab = false

        tvProgress.text = "Soal ${indeks + 1} dari ${daftarSoal.size}"
        progressSoal.progress = indeks + 1
        tvPertanyaan.text = soal.pertanyaan

        opsi.forEachIndexed { nomor, tombol ->
            tombol.text = soal.pilihan[nomor]
            tombol.isEnabled = true
            tombol.backgroundTintList = null
            tombol.setTextColor(Color.parseColor("#00336C"))
        }
        btnLanjut.visibility = View.INVISIBLE
    }

    private fun jawab(pilihan: Int) {
        if (sudahJawab) return
        sudahJawab = true

        val benar = daftarSoal[indeks].benar
        if (pilihan == benar) jumlahBenar++

        // Jawaban benar diberi warna hijau, pilihan yang salah diberi warna merah
        warnai(opsi[benar], "#2E9E5B")
        if (pilihan != benar) warnai(opsi[pilihan], "#E5484D")
        opsi.forEach { it.isEnabled = false }
        // Tombol yang dinonaktifkan tetap terbaca jelas
        opsi[benar].setTextColor(Color.WHITE)
        if (pilihan != benar) opsi[pilihan].setTextColor(Color.WHITE)

        btnLanjut.text = if (indeks == daftarSoal.size - 1) "Lihat Hasil" else "Lanjut"
        btnLanjut.visibility = View.VISIBLE
    }

    private fun warnai(tombol: Button, warna: String) {
        tombol.backgroundTintList = ColorStateList.valueOf(Color.parseColor(warna))
    }

    private fun soalBerikutnya() {
        if (indeks < daftarSoal.size - 1) {
            indeks++
            tampilkanSoal()
        } else {
            selesai(waktuHabis = false)
        }
    }

    // ---------- Timer ----------

    private fun mulaiTimer() {
        timer = object : CountDownTimer(WAKTU_MS, 1000) {
            override fun onTick(sisaMs: Long) {
                val detik = sisaMs / 1000
                tvTimer.text = String.format("%02d:%02d", detik / 60, detik % 60)
            }

            override fun onFinish() {
                tvTimer.text = "00:00"
                selesai(waktuHabis = true)
            }
        }.start()
    }

    // ---------- Hasil ----------

    private fun hitungBintang(benar: Int): Int = when {
        benar >= 9 -> 3
        benar >= 7 -> 2
        benar >= 5 -> 1
        else -> 0
    }

    private fun selesai(waktuHabis: Boolean) {
        timer?.cancel()

        val skor = jumlahBenar * 10
        val bintang = hitungBintang(jumlahBenar)
        val lulus = bintang >= 1

        // Simpan hasil, dan level berikutnya otomatis terbuka jika lulus
        KuisProgress.simpanHasil(this, level, bintang)

        val gambarBintang = "★".repeat(bintang) + "☆".repeat(3 - bintang)
        val pesan = buildString {
            append("Skor: $skor\n")
            append("Jawaban benar: $jumlahBenar dari ${daftarSoal.size}\n")
            append("Bintang: $gambarBintang\n\n")
            append(
                if (lulus) "Kerja bagus! Kamu lolos level ini."
                else "Belum lolos. Butuh minimal 5 jawaban benar, coba lagi!"
            )
        }

        val punyaLevelBerikutnya = lulus && level < KuisProgress.TOTAL_LEVEL
        val dialog = AlertDialog.Builder(this)
            .setTitle(if (waktuHabis) "Waktu Habis" else "Kuis Selesai")
            .setMessage(pesan)
            .setCancelable(false)
            .setNegativeButton("Keluar") { _, _ -> finish() }

        if (punyaLevelBerikutnya) {
            dialog.setPositiveButton("Level Berikutnya") { _, _ -> mulaiLevel(level + 1) }
            dialog.setNeutralButton("Ulangi") { _, _ -> mulaiLevel(level) }
        } else {
            dialog.setPositiveButton("Ulangi") { _, _ -> mulaiLevel(level) }
        }
        dialog.show()
    }

    private fun mulaiLevel(nomor: Int) {
        startActivity(Intent(this, KuisSoalActivity::class.java).putExtra(EXTRA_LEVEL, nomor))
        finish()
    }

    private fun konfirmasiKeluar() {
        AlertDialog.Builder(this)
            .setTitle("Keluar dari kuis?")
            .setMessage("Jawabanmu di level ini tidak akan disimpan.")
            .setPositiveButton("Keluar") { _, _ -> finish() }
            .setNegativeButton("Lanjut mengerjakan", null)
            .show()
    }
}