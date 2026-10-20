
package com.example.anugrahghani_3tic.Home

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.example.anugrahghani_3tic.R

class BiotaAdapter(
    context: Context,
    private val data: List<Biota>
) : ArrayAdapter<Biota>(
    context,
    R.layout.item_biota,
    data
) {

    override fun getView(
        position: Int,
        convertView: View?,
        parent: ViewGroup
    ): View {
        val view = convertView ?: LayoutInflater.from(context)
            .inflate(R.layout.item_biota, parent, false)

        val biota = getItem(position)!!

        view.findViewById<TextView>(R.id.txtNamaBiota).text =
            biota.nama

        view.findViewById<TextView>(R.id.txtDeskripsiBiota).text =
            biota.deskripsi

        return view
    }
}
