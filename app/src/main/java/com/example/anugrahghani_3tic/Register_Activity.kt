package com.example.anugrahghani_3tic

import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.text.InputType
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.anugrahghani_3tic.databinding.ActivityRegisterBinding

class Register_Activity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private var passVisible = false
    private var konfVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ikon mata: tampil / sembunyikan password
        binding.imgTogglePassword.setOnClickListener {
            passVisible = !passVisible
            togglePassword(binding.edtPassword, passVisible)
        }
        binding.imgToggleKonfirmasi.setOnClickListener {
            konfVisible = !konfVisible
            togglePassword(binding.edtKonfirmasi, konfVisible)
        }

        // Tombol Daftar + validasi
        binding.btnDaftar.setOnClickListener { validasiDanDaftar() }

        // Kata "Login" bisa diklik -> kembali ke halaman Login
        setupLinkLogin()
    }

    private fun setupLinkLogin() {
        val teks = "Sudah punya akun? Login"
        val kataLink = "Login"
        val mulai = teks.indexOf(kataLink)
        val akhir = mulai + kataLink.length

        val spannable = SpannableString(teks)

        spannable.setSpan(object : ClickableSpan() {
            override fun onClick(widget: View) {
                startActivity(Intent(this@Register_Activity, Login_Activity::class.java))
                finish()
            }

            override fun updateDrawState(ds: TextPaint) {
                ds.isUnderlineText = false
                ds.color = Color.parseColor("#00336C")
            }
        }, mulai, akhir, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        spannable.setSpan(
            StyleSpan(Typeface.BOLD), mulai, akhir, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        binding.tvLogin.text = spannable
        binding.tvLogin.movementMethod = LinkMovementMethod.getInstance()
        binding.tvLogin.highlightColor = Color.TRANSPARENT
    }

    private fun togglePassword(edt: EditText, visible: Boolean) {
        edt.inputType = if (visible)
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        else
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        edt.setSelection(edt.text.length)
    }

    private fun validasiDanDaftar() {
        val nama = binding.edtNama.text.toString().trim()
        val email = binding.edtEmail.text.toString().trim()
        val username = binding.edtUsername.text.toString().trim()
        val pass = binding.edtPassword.text.toString()
        val konfirmasi = binding.edtKonfirmasi.text.toString()

        when {
            nama.isEmpty() || email.isEmpty() || username.isEmpty() || pass.isEmpty() ->
                Toast.makeText(this, "Semua kolom wajib diisi", Toast.LENGTH_SHORT).show()

            !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                binding.edtEmail.error = "Format email tidak valid"

            pass.length < 6 ->
                binding.edtPassword.error = "Password minimal 6 karakter"

            pass != konfirmasi ->
                binding.edtKonfirmasi.error = "Konfirmasi password tidak sama"

            else -> simpanAkun(nama, email, username, pass)
        }
    }

    // Penyimpanan sederhana pakai SharedPreferences (tahap belajar/demo).
    private fun simpanAkun(nama: String, email: String, username: String, pass: String) {
        val pref = getSharedPreferences("oceancare_user", MODE_PRIVATE)
        pref.edit()
            .putString("nama", nama)
            .putString("email", email)
            .putString("username", username)
            .putString("password", pass)
            .apply()

        Toast.makeText(this, "Akun berhasil dibuat, silakan login", Toast.LENGTH_SHORT).show()
        startActivity(Intent(this, Login_Activity::class.java))
        finish()
    }
}