package com.example.screenrecorder.Activities.Dashboard

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.screenrecorder.Fragments.Home.HomeFragment
import com.example.screenrecorder.Fragments.Photos.PhotosFragment
import com.example.screenrecorder.Fragments.Settings.SettingsFragment
import com.example.screenrecorder.Fragments.Videos.VideosFragment
import com.example.screenrecorder.Models.BottomNavState
import com.example.screenrecorder.R
import com.example.screenrecorder.Utils.Extension.setupEdgeToEdge
import com.example.screenrecorder.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private val binding by lazy { ActivityMainBinding.inflate(layoutInflater) }
    private val TAG = "MainActivityDebugging"
    private var currentState = BottomNavState.HOME
    private var lastClickTime = 0L
    private val debounceDelay = 500L
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        setupEdgeToEdge(binding.root)

        updateUIForState(currentState)

        setupBottomNav()
    }

    private fun setupBottomNav() {
        binding.homeLayout.setOnClickListener { handleNavigationClick(BottomNavState.HOME) }
        binding.videosLayout.setOnClickListener { handleNavigationClick(BottomNavState.VIDEOS) }
        binding.photosLayout.setOnClickListener { handleNavigationClick(BottomNavState.PHOTOS) }
        binding.settingsLayout.setOnClickListener { handleNavigationClick(BottomNavState.SETTING) }
    }

    private fun handleNavigationClick(newState: BottomNavState) {
        if (currentState == newState) {
            return
        }

        val currentTime = System.currentTimeMillis()
        if (currentTime - lastClickTime < debounceDelay) {
            return
        }
        lastClickTime = currentTime

        changeState(newState)
    }

    fun changeState(newState: BottomNavState) {
        Log.d(TAG, "changeState: $currentState $newState")
        if (currentState == newState) return
        currentState = newState
        updateUIForState(newState)
    }

    private fun updateUIForState(state: BottomNavState) {
        Log.d(TAG, "updateUIForState: $state")
        when (state) {
            BottomNavState.HOME -> {
                loadFragment(HomeFragment())
            }

            BottomNavState.VIDEOS -> {
                loadFragment(VideosFragment())
            }

            BottomNavState.PHOTOS -> {
                loadFragment(PhotosFragment())
            }

            BottomNavState.SETTING -> {
                loadFragment(SettingsFragment())
            }
        }

        highlightSelectedTab(state)
    }

    private fun highlightSelectedTab(state: BottomNavState) {
        Log.d(TAG, "highlightSelectedTab: $state")

        // Reset all icons
        binding.homeIcon.setBackgroundResource(R.drawable.home_icon_unselected)
        binding.videosIcon.setBackgroundResource(R.drawable.videos_icon_unselected)
        binding.photosIcon.setBackgroundResource(R.drawable.photos_unselected_icon)
        binding.settingsIcon.setBackgroundResource(R.drawable.settings_icon_unselected)

        // Reset all text colors
        val unselectedColor =
            ContextCompat.getColor(this, R.color.bottom_navigation_unselected_color)
        binding.homeText.setTextColor(unselectedColor)
        binding.videosText.setTextColor(unselectedColor)
        binding.photosText.setTextColor(unselectedColor)
        binding.settingsText.setTextColor(unselectedColor)

        // Highlight selected tab
        when (state) {

            BottomNavState.HOME -> {
                binding.homeIcon.setBackgroundResource(R.drawable.home_icon_selected)
                binding.homeText.setTextColor(
                    ContextCompat.getColor(this, R.color.app_orange_text)
                )
            }

            BottomNavState.VIDEOS -> {
                binding.videosIcon.setBackgroundResource(R.drawable.videos_icon_selected)
                binding.videosText.setTextColor(
                    ContextCompat.getColor(this, R.color.app_orange_text)
                )
            }

            BottomNavState.PHOTOS -> {
                binding.photosIcon.setBackgroundResource(R.drawable.photos_icon_selected)
                binding.photosText.setTextColor(
                    ContextCompat.getColor(this, R.color.app_orange_text)
                )
            }

            BottomNavState.SETTING -> {
                binding.settingsIcon.setBackgroundResource(R.drawable.settings_icon_selected)
                binding.settingsText.setTextColor(
                    ContextCompat.getColor(this, R.color.app_orange_text)
                )
            }
        }
    }


    private fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction().replace(R.id.fragmentContainer, fragment)
            .commitAllowingStateLoss()
    }
}