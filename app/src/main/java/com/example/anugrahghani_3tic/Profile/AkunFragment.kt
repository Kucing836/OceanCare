package com.example.anugrahghani_3tic.Profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.anugrahghani_3tic.Database.AppDatabase
import com.example.anugrahghani_3tic.Kuis.KuisProgress
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.example.anugrahghani_3tic.Login_Activity
import com.example.anugrahghani_3tic.R

/** Tab 1: informasi akun pengguna. */
class AkunFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_akun, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<Button>(R.id.btnKeluar).setOnClickListener { tampilkanDialogKeluar() }
    }

    // Dimuat setiap kali tab tampil agar angka favorit dan level selalu terbaru
    override fun onResume() {
        super.onResume()
        val view = view ?: return
        val context = requireContext()

        val akun = context.getSharedPreferences("oceancare_user", Context.MODE_PRIVATE)
        val nama = akun.getString("nama", "User") ?: "User"
        val email = akun.getString("email", "-") ?: "-"
        val username = akun.getString("username", "-") ?: "-"

        val levelTertinggi = KuisProgress.levelTerbuka(context)

        view.findViewById<TextView>(R.id.tvNamaAkun).text = nama
        view.findViewById<TextView>(R.id.tvEmailAkun).text = email

        isiBaris(view, R.id.rowUsername, "Username", username)
        isiBaris(view, R.id.rowEmail, "Email", email)
        // Jumlah favorit dihitung dari database Room
        viewLifecycleOwner.lifecycleScope.launch {
            val jumlah = withContext(Dispatchers.IO) {
                AppDatabase.getInstance(context).favoritDao().jumlah()
            }
            isiBaris(view, R.id.rowFavorit, "Biota favorit", "$jumlah biota")
        }
        isiBaris(view, R.id.rowLevel, "Level kuis saat ini", "Level $levelTertinggi")
    }

    private fun isiBaris(root: View, rowId: Int, label: String, nilai: String) {
        val row = root.findViewById<View>(rowId)
        row.findViewById<TextView>(R.id.tvLabel).text = label
        row.findViewById<TextView>(R.id.tvNilai).text = nilai
    }

    private fun tampilkanDialogKeluar() {
        AlertDialog.Builder(requireContext())
            .setTitle("Keluar")
            .setMessage("Apakah Anda yakin ingin keluar?")
            .setPositiveButton("Ya") { dialog, _ ->
                // Data akun ("oceancare_user") tidak dihapus agar bisa login lagi
                requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
                    .edit().clear().apply()
                dialog.dismiss()
                val intent = Intent(requireContext(), Login_Activity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }
}