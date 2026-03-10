package com.example.caexam.ui.main

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.caexam.ui.calendar.CalendarFragment
import com.example.caexam.ui.dashboard.DashboardFragment
import com.example.caexam.ui.profile.ProfileFragment
import com.example.caexam.ui.settings.SettingsFragment
import com.example.caexam.ui.task.AddTaskFragment

class MainPagerAdapter(
    activity: FragmentActivity
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 5

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> DashboardFragment()
            1 -> CalendarFragment()
            2 -> AddTaskFragment()
            3 -> SettingsFragment()
            4 -> ProfileFragment()
            else -> DashboardFragment()
        }
    }
}
