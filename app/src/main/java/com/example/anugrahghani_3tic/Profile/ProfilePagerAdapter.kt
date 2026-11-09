package com.example.anugrahghani_3tic.Profile

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter

/** Menghubungkan dua tab (Akun dan Riwayat Kuis) ke ViewPager2. */
class ProfilePagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment = when (position) {
        0 -> AkunFragment()
        else -> RiwayatKuisFragment()
    }
}