package com.example.anugrahghani_3tic.Profile

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.anugrahghani_3tic.Database.AppDatabase
import com.example.anugrahghani_3tic.Kuis.KuisProgress
import com.example.anugrahghani_3tic.Login_Activity
import com.example.anugrahghani_3tic.databinding.FragmentAkunBinding
import com.example.anugrahghani_3tic.databinding.ItemInfoAkunBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Tab 1: informasi akun pengguna. */
class AkunFragment : Fragment() {

    private var _binding: FragmentAkunBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentAkunBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnKeluar.setOnClickListener { tampilkanDialogKeluar() }
    }

    // Dimuat setiap kali tab tampil agar angka favorit dan level selalu terbaru
    override fun onResume() {
        super.onResume()
        if (_binding == null) return
        val context = requireContext()

        val akun = context.getSharedPreferences("oceancare_user", Context.MODE_PRIVATE)
        val nama = akun.getString("nama", "User") ?: "User"
        val email = akun.getString("email", "-") ?: "-"
        val username = akun.getString("username", "-") ?: "-"
        val levelTertinggi = KuisProgress.levelTerbuka(context)

        binding.tvNamaAkun.text = nama
        binding.tvEmailAkun.text = email

        isiBaris(binding.rowUsername, "Username", username)
        isiBaris(binding.rowEmail, "Email", email)
        isiBaris(binding.rowLevel, "Level kuis saat ini", "Level $levelTertinggi")

        // Jumlah favorit dihitung dari database Room
        viewLifecycleOwner.lifecycleScope.launch {
            val jumlah = withContext(Dispatchers.IO) {
                AppDatabase.getInstance(context).favoritDao().jumlah()
            }
            isiBaris(binding.rowFavorit, "Biota favorit", "$jumlah biota")
        }
    }

    private fun isiBaris(baris: ItemInfoAkunBinding, label: String, nilai: String) {
        baris.tvLabel.text = label
        baris.tvNilai.text = nilai
    }

    private fun tampilkanDialogKeluar() {
        AlertDialog.Builder(requireContext())
            .setTitle("Keluar")
            .setMessage("Apakah Anda yakin ingin keluar?")
            .setPositiveButton("Ya") { dialog, _ ->
                // Data akun ("oceancare_user") tidak dihapus agar bisa login lagi
                requireContext().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
                    .edit().clear().apply()
                // Hapus sesi login supaya berikutnya diminta login lagi
                requireContext().getSharedPreferences("app_pref", Context.MODE_PRIVATE)
                    .edit().putBoolean("sudah_login", false).apply()
                dialog.dismiss()
                val intent = Intent(requireContext(), Login_Activity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
            .setNegativeButton("Batal") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}