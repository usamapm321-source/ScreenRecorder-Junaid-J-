package com.example.screenrecorder.Fragments.Onbaording

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.screenrecorder.databinding.FragmentVideoCompressorBinding


class VideoCompressorFragment : Fragment() {
    private val binding by lazy { FragmentVideoCompressorBinding.inflate(layoutInflater) }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return binding.root
    }
}