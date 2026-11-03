package com.example.anugrahghani_3tic

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.StyleSpan
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class Login_Activity : AppCompatActivity() {

    private lateinit var edtUsername: EditText
    private lateinit var edtPassword: EditText
    private lateinit var btnLogin: Button
    private lateinit var tvDaftar: TextView
    private lateinit var imgTogglePassword: ImageView

    private var passVisible = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        edtUsername = findViewById(R.id.edtUsername)
        edtPassword = findViewById(R.id.edtPassword)
        btnLogin = findViewById(R.id.btnLogin)
        tvDaftar = findViewById(R.id.tvDaftar)
        imgTogglePassword = findViewById(R.id.imgTogglePassword)

        // Ikon mata: tampil / sembunyikan password
        imgTogglePassword.setOnClickListener {
            passVisible = !passVisible
            edtPassword.inputType = if (passVisible)
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
            else
                InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            edtPassword.setSelection(edtPassword.text.length)
        }

        btnLogin.setOnClickListener { prosesLogin() }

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

        tvDaftar.text = spannable
        tvDaftar.movementMethod = LinkMovementMethod.getInstance()
        tvDaftar.highlightColor = android.graphics.Color.TRANSPARENT
    }

    private fun prosesLogin() {
        val input = edtUsername.text.toString().trim()
        val pass = edtPassword.text.toString()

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
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        } else {
            Toast.makeText(this, "Username/Email atau password salah", Toast.LENGTH_SHORT).show()
        }
    }
}