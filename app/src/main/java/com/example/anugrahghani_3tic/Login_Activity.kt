package com.example.anugrahghani_3tic

import android.content.Intent
import android.os.Bundle
import android.graphics.Typeface
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.anugrahghani_3tic.databinding.ActivityLoginBinding

class Login_Activity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding

    private var passVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Sudah pernah login dan belum keluar -> langsung ke Home
        if (getSharedPreferences("app_pref", MODE_PRIVATE).getBoolean("sudah_login", false)) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ikon mata: tampil / sembunyikan password
        binding.imgTogglePassword.setOnClickListener {
            passVisible = !passVisible
            binding.edtPassword.inputType = if (passVisible)
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            else
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            binding.edtPassword.setSelection(binding.edtPassword.text.length)
        }

        binding.btnLogin.setOnClickListener { prosesLogin() }

        // Kata "Daftar" bisa diklik -> pindah ke halaman Register
        setupLinkDaftar()
    }

    private fun setupLinkDaftar() {
        val teks = "Belum punya akun? Daftar"
        val kataLink = "Daftar"
        val mulai = teks.indexOf(kataLink)
        val akhir = mulai + kataLink.length

        val spannable = SpannableString(teks)

        // Bagian "Daftar" bisa diklik
        spannable.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                startActivity(Intent(this@Login_Activity, Register_Activity::class.java))
            }

            override fun updateDrawState(ds: TextPaint) {
                ds.isUnderlineText = false      // tanpa garis bawah
                ds.color = android.graphics.Color.WHITE
            }
        }, mulai, akhir, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        // Bagian "Daftar" ditebalkan seperti di desain
        spannable.setSpan(
            StyleSpan(Typeface.BOLD), mulai, akhir, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.tvDaftar.text = spannable
        binding.tvDaftar.movementMethod = LinkMovementMethod.getInstance()
        binding.tvDaftar.highlightColor = android.graphics.Color.TRANSPARENT
    }

    private fun prosesLogin() {
        val input = binding.edtUsername.text.toString().trim()
        val pass = binding.edtPassword.text.toString()

        if (input.isEmpty() || pass.isEmpty()) {
            Toast.makeText(this, "Username/Email dan password wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        // Cocokkan dengan data yang disimpan saat register
        val pref = getSharedPreferences("oceancare_user", MODE_PRIVATE)
        val savedUsername = pref.getString("username", null)
        val savedEmail = pref.getString("email", null)
        val savedPass = pref.getString("password", null)

        val cocok = (input == savedUsername || input == savedEmail) && pass == savedPass

        if (cocok) {
            // Simpan sesi supaya pembukaan aplikasi berikutnya tidak perlu login lagi
            getSharedPreferences("app_pref", MODE_PRIVATE)
                .edit().putBoolean("sudah_login", true).apply()
            Toast.makeText(this, "Login berhasil", Toast.LENGTH_SHORT).show()
            // Masuk ke MainActivity (wadah fragment Home + bar navigasi bawah)
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Username/Email atau password salah", Toast.LENGTH_SHORT).show()
        }
    }
}