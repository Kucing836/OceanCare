
package com.example.anugrahghani_3tic.Home

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.anugrahghani_3tic.databinding.ActivityDetailBinding

class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "OceanCare"

        val namaBiota = listOf(
            "Penyu Laut",
            "Ikan Badut",
            "Lumba-lumba",
            "Hiu Paus",
            "Terumbu Karang"
        )

        // Simple List Item
        val simpleAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            namaBiota
        )

        binding.listSimple.adapter = simpleAdapter

        binding.listSimple.setOnItemClickListener {
                _, _, position, _ ->
            Toast.makeText(
                this,
                namaBiota[position],
                Toast.LENGTH_SHORT
            ).show()
        }

        // Custom Adapter
        val dataBiota = listOf(
            Biota("Penyu Laut", "Reptil laut yang perlu dilindungi."),
            Biota("Ikan Badut", "Ikan yang hidup bersama anemon laut."),
            Biota("Lumba-lumba", "Mamalia laut yang bernapas dengan paru-paru."),
            Biota("Hiu Paus", "Ikan besar pemakan plankton."),
            Biota("Terumbu Karang", "Habitat penting bagi biota laut.")
        )

        binding.listCustom.adapter = BiotaAdapter(this, dataBiota)

        binding.listCustom.setOnItemClickListener {
                _, _, position, _ ->
            Toast.makeText(
                this,
                dataBiota[position].nama,
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}
