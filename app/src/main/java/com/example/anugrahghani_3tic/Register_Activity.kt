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
import android.util.Patterns
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class Register_Activity : AppCompatActivity() {

    private lateinit var edtNama: EditText
    private lateinit var edtEmail: EditText
    private lateinit var edtUsername: EditText
    private lateinit var edtPassword: EditText
    private lateinit var edtKonfirmasi: EditText
    private lateinit var btnDaftar: Button
    private lateinit var tvLogin: TextView
    private lateinit var imgTogglePassword: ImageView
    private lateinit var imgToggleKonfirmasi: ImageView

    private var passVisible = false
    private var konfVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        edtNama = findViewById(R.id.edtNama)
        edtEmail = findViewById(R.id.edtEmail)
        edtUsername = findViewById(R.id.edtUsername)
        edtPassword = findViewById(R.id.edtPassword)
        edtKonfirmasi = findViewById(R.id.edtKonfirmasi)
        btnDaftar = findViewById(R.id.btnDaftar)
        tvLogin = findViewById(R.id.tvLogin)
        imgTogglePassword = findViewById(R.id.imgTogglePassword)
        imgToggleKonfirmasi = findViewById(R.id.imgToggleKonfirmasi)

        // Ikon mata: tampil / sembunyikan password
        imgTogglePassword.setOnClickListener {
            passVisible = !passVisible
            togglePassword(edtPassword, passVisible)
        }
        imgToggleKonfirmasi.setOnClickListener {
            konfVisible = !konfVisible
            togglePassword(edtKonfirmasi, konfVisible)
        }

        // Tombol Daftar + validasi
        btnDaftar.setOnClickListener { validasiDanDaftar() }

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
                ds.color = android.graphics.Color.parseColor("#00336C")
            }
        }, mulai, akhir, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

        spannable.setSpan(
            StyleSpan(Typeface.BOLD), mulai, akhir, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )

        tvLogin.text = spannable
        tvLogin.movementMethod = LinkMovementMethod.getInstance()
        tvLogin.highlightColor = android.graphics.Color.TRANSPARENT
    }

    private fun togglePassword(edt: EditText, visible: Boolean) {
        edt.inputType = if (visible)
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        else
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        edt.setSelection(edt.text.length)
    }

    private fun validasiDanDaftar() {
        val nama = edtNama.text.toString().trim()
        val email = edtEmail.text.toString().trim()
        val username = edtUsername.text.toString().trim()
        val pass = edtPassword.text.toString()
        val konfirmasi = edtKonfirmasi.text.toString()

        when {
            nama.isEmpty() || email.isEmpty() || username.isEmpty() || pass.isEmpty() ->
                Toast.makeText(this, "Semua kolom wajib diisi", Toast.LENGTH_SHORT).show()

            !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                edtEmail.error = "Format email tidak valid"

            pass.length < 6 ->
                edtPassword.error = "Password minimal 6 karakter"

            pass != konfirmasi ->
                edtKonfirmasi.error = "Konfirmasi password tidak sama"

            else -> simpanAkun(nama, email, username, pass)
        }
    }

    // Penyimpanan sederhana pakai SharedPreferences (untuk tahap belajar/demo).
    // Nanti bisa diganti SQLite / Room / Firebase / API.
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