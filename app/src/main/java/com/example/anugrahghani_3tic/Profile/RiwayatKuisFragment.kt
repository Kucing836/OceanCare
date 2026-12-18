package com.example.anugrahghani_3tic.Profile

import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.Kuis.KuisProgress
import com.example.anugrahghani_3tic.databinding.FragmentRiwayatKuisBinding
import com.example.anugrahghani_3tic.databinding.ItemRiwayatKuisBinding

/** Satu baris riwayat: level yang sudah diselesaikan dan bintangnya. */
data class RiwayatKuis(val level: Int, val bintang: Int)

class RiwayatAdapter(private var data: List<RiwayatKuis>) :
    RecyclerView.Adapter<RiwayatAdapter.VH>() {

    class VH(val binding: ItemRiwayatKuisBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val binding = ItemRiwayatKuisBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return VH(binding)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        holder.binding.tvNomor.text = item.level.toString()
        holder.binding.tvLevel.text = "Level ${item.level}"

        // Bintang yang diraih berwarna kuning, sisanya abu kebiruan
        val teks = SpannableString("★★★")
        val dapat = item.bintang.coerceIn(0, 3)
        teks.setSpan(
            ForegroundColorSpan(Color.parseColor("#FFC107")), 0, dapat,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        teks.setSpan(
            ForegroundColorSpan(Color.parseColor("#B9D9E8")), dapat, 3,
            Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
        holder.binding.tvBintang.text = teks
    }

    override fun getItemCount(): Int = data.size

    fun ganti(dataBaru: List<RiwayatKuis>) {
        data = dataBaru
        notifyDataSetChanged()
    }
}

/** Tab 2: riwayat hasil kuis. */
class RiwayatKuisFragment : Fragment() {

    private var _binding: FragmentRiwayatKuisBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: RiwayatAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatKuisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = RiwayatAdapter(emptyList())
        binding.rvRiwayat.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        if (_binding == null) return
        val context = requireContext()

        // Level yang sudah selesai = semua level sebelum level yang sedang terbuka
        val terbuka = KuisProgress.levelTerbuka(context)
        val riwayat = (1 until terbuka).map { level ->
            RiwayatKuis(level, KuisProgress.bintang(context, level))
        }
        adapter.ganti(riwayat)

        if (riwayat.isEmpty()) {
            binding.tvKosong.visibility = View.VISIBLE
            binding.rvRiwayat.visibility = View.GONE
            binding.tvRingkasan.visibility = View.GONE
        } else {
            binding.tvKosong.visibility = View.GONE
            binding.rvRiwayat.visibility = View.VISIBLE
            binding.tvRingkasan.visibility = View.VISIBLE
            binding.tvRingkasan.text =
                "Level selesai: ${riwayat.size}  |  Total bintang: ${riwayat.sumOf { it.bintang }}"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}