package com.example.anugrahghani_3tic.Profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.anugrahghani_3tic.databinding.FragmentProfileBinding
import com.google.android.material.tabs.TabLayoutMediator

/** Halaman Profil dengan TabLayout: tab "Akun" dan tab "Riwayat Kuis". */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.viewPager.adapter = ProfilePagerAdapter(this)

        // Menghubungkan tab dengan halaman di ViewPager2
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, posisi ->
            tab.text = when (posisi) {
                0 -> "Akun"
                else -> "Riwayat Kuis"
            }
        }.attach()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}