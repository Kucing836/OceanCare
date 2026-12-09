package com.example.anugrahghani_3tic.Kuis

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.R
import kotlin.jvm.java

class KuisFragment : Fragment() {

    private lateinit var adapter: LevelAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_kuis, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        adapter = LevelAdapter(buatDaftarLevel()) { level ->
            if (level.terbuka) {
                // Buka halaman soal untuk level yang dipilih
                val intent = Intent(requireContext(), KuisSoalActivity::class.java)
                    .putExtra(KuisSoalActivity.EXTRA_LEVEL, level.nomor)
                startActivity(intent)
            } else {
                Toast.makeText(
                    requireContext(),
                    "Selesaikan level sebelumnya untuk membuka level ini",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        view.findViewById<RecyclerView>(R.id.rvLevel).adapter = adapter
    }

    // Perbarui tampilan setiap kali kembali ke halaman ini (mis. setelah selesai mengerjakan kuis)
    override fun onResume() {
        super.onResume()
        if (::adapter.isInitialized) adapter.ganti(buatDaftarLevel())
    }

    private fun buatDaftarLevel(): List<LevelKuis> {
        val context = requireContext()
        val terbuka = KuisProgress.levelTerbuka(context)
        return (1..KuisProgress.TOTAL_LEVEL).map { nomor ->
            LevelKuis(
                nomor = nomor,
                terbuka = nomor <= terbuka,
                bintang = KuisProgress.bintang(context, nomor)
            )
        }
    }
}