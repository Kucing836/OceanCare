package com.example.anugrahghani_3tic.Profile

import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.RecyclerView
import com.example.anugrahghani_3tic.Kuis.KuisProgress
import com.example.anugrahghani_3tic.R

/** Satu baris riwayat: level yang sudah diselesaikan dan bintangnya. */
data class RiwayatKuis(val level: Int, val bintang: Int)

class RiwayatAdapter(private var data: List<RiwayatKuis>) :
    RecyclerView.Adapter<RiwayatAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val nomor: TextView = itemView.findViewById(R.id.tvNomor)
        val level: TextView = itemView.findViewById(R.id.tvLevel)
        val bintang: TextView = itemView.findViewById(R.id.tvBintang)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_riwayat_kuis, parent, false)
        return VH(view)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = data[position]
        holder.nomor.text = item.level.toString()
        holder.level.text = "Level ${item.level}"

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
        holder.bintang.text = teks
    }

    override fun getItemCount(): Int = data.size

    fun ganti(dataBaru: List<RiwayatKuis>) {
        data = dataBaru
        notifyDataSetChanged()
    }
}

/** Tab 2: riwayat hasil kuis. */
class RiwayatKuisFragment : Fragment() {

    private lateinit var adapter: RiwayatAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_riwayat_kuis, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = RiwayatAdapter(emptyList())
        view.findViewById<RecyclerView>(R.id.rvRiwayat).adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        val view = view ?: return
        val context = requireContext()

        // Level yang sudah selesai = semua level sebelum level yang sedang terbuka
        val terbuka = KuisProgress.levelTerbuka(context)
        val riwayat = (1 until terbuka).map { level ->
            RiwayatKuis(level, KuisProgress.bintang(context, level))
        }
        adapter.ganti(riwayat)

        val tvKosong = view.findViewById<TextView>(R.id.tvKosong)
        val rv = view.findViewById<RecyclerView>(R.id.rvRiwayat)
        val tvRingkasan = view.findViewById<TextView>(R.id.tvRingkasan)

        if (riwayat.isEmpty()) {
            tvKosong.visibility = View.VISIBLE
            rv.visibility = View.GONE
            tvRingkasan.visibility = View.GONE
        } else {
            tvKosong.visibility = View.GONE
            rv.visibility = View.VISIBLE
            tvRingkasan.visibility = View.VISIBLE
            tvRingkasan.text =
                "Level selesai: ${riwayat.size}  |  Total bintang: ${riwayat.sumOf { it.bintang }}"
        }
    }
}