package com.example.screenrecorder.Activities.SavedRecording

import android.os.Bundle
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.screenrecorder.R
import com.example.screenrecorder.Utils.Extension.setupEdgeToEdge
import com.example.screenrecorder.databinding.ActivitySavedRecordingsBinding

class SavedRecordingsActivity : AppCompatActivity() {
    private val binding by lazy { ActivitySavedRecordingsBinding.inflate(layoutInflater) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        setupEdgeToEdge(binding.root)



    }

    override fun onResume() {
        super.onResume()
        onBackPressedDispatcher.addCallback(this,object : OnBackPressedCallback(true){
            override fun handleOnBackPressed() {
                finish()
            }
        })
    }
}