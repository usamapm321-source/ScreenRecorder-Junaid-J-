package com.example.screenrecorder.Activities.Onboarding

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.screenrecorder.Activities.Dashboard.MainActivity
import com.example.screenrecorder.Adapter.OnBoardingViewPagerAdapter
import com.example.screenrecorder.Utils.Extension.setDebouncedClickListenerWithDisable
import com.example.screenrecorder.Utils.Extension.setupEdgeToEdge
import com.example.screenrecorder.databinding.ActivityOnboardingBinding

class OnboardingActivity : AppCompatActivity() {
    private val binding by lazy { ActivityOnboardingBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        setupEdgeToEdge(binding.root)

        val adapter = OnBoardingViewPagerAdapter(this)
        binding.viewPager.adapter = adapter
        binding.dotTabLayout.setViewPager2(binding.viewPager)

        // Initially hide the start button
        binding.startButton.visibility = View.GONE

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)

                if (position == adapter.itemCount - 1) {
                    binding.startButton.visibility = View.VISIBLE
                    binding.nextButton.visibility = View.GONE
                } else {
                    binding.startButton.visibility = View.GONE
                    binding.nextButton.visibility = View.VISIBLE
                }
            }
        })

        binding.nextButton.setOnClickListener {
            val nextIndex = binding.viewPager.currentItem + 1
            if (nextIndex < adapter.itemCount) {
                binding.viewPager.currentItem = nextIndex
            }
        }

        binding.startButton.setDebouncedClickListenerWithDisable {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

    }

    override fun onResume() {
        super.onResume()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {

            }
        })
    }
}