package com.example.screenrecorder.Adapter

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.screenrecorder.Fragments.Onbaording.FacecamRecordingFragment
import com.example.screenrecorder.Fragments.Onbaording.ScreenRecordingFragment
import com.example.screenrecorder.Fragments.Onbaording.VideoCompressorFragment
import com.example.screenrecorder.Fragments.Onbaording.VideoEditingFragment
import com.example.screenrecorder.Fragments.Onbaording.VideoToGifFragment

class OnBoardingViewPagerAdapter(
    activity: FragmentActivity
) : FragmentStateAdapter(activity) {

    override fun getItemCount(): Int = 5

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> ScreenRecordingFragment()
            1 -> FacecamRecordingFragment()
            2 -> VideoEditingFragment()
            3 -> VideoCompressorFragment()
            4 -> VideoToGifFragment()
            else -> throw IllegalStateException("Invalid position: $position")
        }
    }
}