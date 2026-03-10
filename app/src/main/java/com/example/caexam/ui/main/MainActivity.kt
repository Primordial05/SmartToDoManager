package com.example.caexam.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.viewpager2.widget.ViewPager2
import com.google.firebase.auth.FirebaseAuth
import com.example.caexam.R
import com.example.caexam.databinding.ActivityMainBinding
import com.example.caexam.ui.auth.LoginActivity
import com.example.caexam.ui.base.BaseActivity

class MainActivity : BaseActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var pagerAdapter: MainPagerAdapter

    private val navItemToPosition = mapOf(
        R.id.dashboardFragment to 0,
        R.id.calendarFragment to 1,
        R.id.addTaskFragment to 2,
        R.id.settingsFragment to 3,
        R.id.profileFragment to 4
    )

    private val positionToNavItem = mapOf(
        0 to R.id.dashboardFragment,
        1 to R.id.calendarFragment,
        2 to R.id.addTaskFragment,
        3 to R.id.settingsFragment,
        4 to R.id.profileFragment
    )

    private var isNavigating = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (FirebaseAuth.getInstance().currentUser == null) {
            startActivity(
                Intent(this, LoginActivity::class.java)
            )
            finish()
            return
        }

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewPager()
        setupBottomNavigation()
        setupFab()
        setupBackPress()
    }

    private fun setupViewPager() {
        pagerAdapter = MainPagerAdapter(this)
        binding.viewPager.adapter = pagerAdapter
        binding.viewPager.offscreenPageLimit = 4

        binding.viewPager.registerOnPageChangeCallback(
            object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    if (isNavigating) return
                    isNavigating = true
                    binding.bottomNav.selectedItemId =
                        positionToNavItem[position]
                            ?: binding.bottomNav.selectedItemId
                    isNavigating = false
                }
            }
        )
    }

    private fun setupBottomNavigation() {
        binding.bottomNav.setOnItemSelectedListener { item ->
            if (isNavigating) return@setOnItemSelectedListener true
            isNavigating = true
            val position =
                navItemToPosition[item.itemId] ?: 0
            binding.viewPager.setCurrentItem(
                position, true
            )
            isNavigating = false
            true
        }
    }

    private fun setupFab() {
        binding.fabAddTask.setOnClickListener {
            isNavigating = true
            binding.viewPager.setCurrentItem(2, true)
            binding.bottomNav.selectedItemId = R.id.addTaskFragment
            isNavigating = false
        }
    }

    private fun setupBackPress() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                    if (binding.fragmentContainer.visibility == View.VISIBLE) {
                        hideFragmentContainer()
                    } else {
                        isEnabled = false
                        onBackPressedDispatcher.onBackPressed()
                    }
                }
            }
        )
    }

    fun showFragmentContainer() {
        binding.fragmentContainer.visibility = View.VISIBLE
        binding.viewPager.visibility = View.GONE
        binding.bottomNav.visibility = View.GONE
        binding.fabAddTask.visibility = View.GONE
    }

    fun hideFragmentContainer() {
        binding.fragmentContainer.visibility = View.GONE
        binding.viewPager.visibility = View.VISIBLE
        binding.bottomNav.visibility = View.VISIBLE
        binding.fabAddTask.visibility = View.VISIBLE
        supportFragmentManager.popBackStack()
    }

    fun navigateToDashboard() {
        // Switch ViewPager2 to the first tab
        // which is the dashboard
        binding.viewPager.setCurrentItem(0, true)
        // Sync the bottom nav to match
        binding.bottomNav.selectedItemId =
            R.id.dashboardFragment
    }
}
