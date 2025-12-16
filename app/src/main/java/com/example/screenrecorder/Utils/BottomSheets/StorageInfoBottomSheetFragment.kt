package com.example.screenrecorder.Utils.BottomSheets

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.screenrecorder.R
import com.example.screenrecorder.Utils.Extension.formatSize
import com.example.screenrecorder.Utils.Extension.getStorageInfo
import com.example.screenrecorder.databinding.FragmentStorageInfoBottomSheetBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class StorageInfoBottomSheetFragment : BottomSheetDialogFragment() {
    private val binding by lazy { FragmentStorageInfoBottomSheetBinding.inflate(layoutInflater) }
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val storageInfo = getStorageInfo()

        binding.remainingStorage.text = formatSize(storageInfo.freeBytes)
        binding.usedStorage.text = formatSize(storageInfo.usedBytes)
        binding.storageProgressBar.setProgress(storageInfo.percentage)
        binding.storageText.text = getString(
            R.string.of_used,
            formatSize(storageInfo.usedBytes),
            formatSize(storageInfo.totalBytes)
        )
    }

    override fun getTheme() = R.style.CustomBottomSheetDialog

}