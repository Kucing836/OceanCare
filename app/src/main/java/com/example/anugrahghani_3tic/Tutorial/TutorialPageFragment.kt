package com.example.anugrahghani_3tic.Tutorial

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.anugrahghani_3tic.databinding.FragmentTutorialPageBinding

/**
 * Kerangka satu halaman tutorial.
 * Tutorial1Fragment, Tutorial2Fragment, dan Tutorial3Fragment hanya mengisi
 * judul, deskripsi, dan gambarnya masing-masing.
 */
abstract class TutorialPageFragment : Fragment() {

    abstract val judul: String
    abstract val deskripsi: String
    abstract val gambar: Int

    private var _binding: FragmentTutorialPageBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTutorialPageBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.imgTutorial.setImageResource(gambar)
        binding.tvJudulTutorial.text = judul
        binding.tvDeskripsiTutorial.text = deskripsi
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}