package com.example.anugrahghani_3tic.Tutorial

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.anugrahghani_3tic.R

/**
 * Kerangka satu halaman tutorial.
 * Tutorial1Fragment, Tutorial2Fragment, dan Tutorial3Fragment hanya mengisi
 * judul, deskripsi, dan gambarnya masing-masing.
 */
abstract class TutorialPageFragment : Fragment() {

    abstract val judul: String
    abstract val deskripsi: String
    abstract val gambar: Int

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_tutorial_page, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<ImageView>(R.id.imgTutorial).setImageResource(gambar)
        view.findViewById<TextView>(R.id.tvJudulTutorial).text = judul
        view.findViewById<TextView>(R.id.tvDeskripsiTutorial).text = deskripsi
    }
}