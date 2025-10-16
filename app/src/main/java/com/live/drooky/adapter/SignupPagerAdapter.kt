package com.live.drooky.adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.live.drooky.fragment.CancelledOrderFragment
import com.live.drooky.fragment.CompletedOrderFragment
import com.live.drooky.fragment.InProgressOrderFragment
import com.live.drooky.fragment.SignupFirstFragment
import com.live.drooky.fragment.SignupSecondFragment

class SignupPagerAdapter(activity: FragmentActivity) : FragmentStateAdapter(activity) {
    override fun getItemCount(): Int = 3

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> SignupFirstFragment()
            1 -> SignupSecondFragment()
            else -> throw IllegalArgumentException("Invalid position")
        }
    }
}
