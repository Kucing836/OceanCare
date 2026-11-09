package com.example.anugrahghani_3tic.Profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.viewpager2.widget.ViewPager2
import com.example.anugrahghani_3tic.R
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

/** Halaman Profil dengan TabLayout: tab "Akun" dan tab "Riwayat Kuis". */
class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View = inflater.inflate(R.layout.fragment_profile, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val tabLayout = view.findViewById<TabLayout>(R.id.tabLayout)
        val viewPager = view.findViewById<ViewPager2>(R.id.viewPager)

        viewPager.adapter = ProfilePagerAdapter(this)

        // Menghubungkan tab dengan halaman di ViewPager2
        TabLayoutMediator(tabLayout, viewPager) { tab, posisi ->
            tab.text = when (posisi) {
                0 -> "Akun"
                else -> "Riwayat Kuis"
            }
        }.attach()
    }
}