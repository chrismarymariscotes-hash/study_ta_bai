package com.example.iptfinal.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.iptfinal.ui.FlashcardsFragment
import com.example.iptfinal.ui.NotesFragment

class ViewPagerAdapter(fragmentActivity: FragmentActivity) : FragmentStateAdapter(fragmentActivity) {

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> FlashcardsFragment()
            1 -> NotesFragment()
            else -> FlashcardsFragment()
        }
    }
}