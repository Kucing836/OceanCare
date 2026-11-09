package com.example.anugrahghani_3tic.Tutorial

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

/** Menghubungkan daftar fragment tutorial ke ViewPager2. */
class TutorialPagerAdapter(
    activity: FragmentActivity,
    private val halaman: List<Fragment>
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = halaman.size

    override fun createFragment(position: Int): Fragment = halaman[position]
}