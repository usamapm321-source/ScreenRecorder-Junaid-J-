package com.example.screenrecorder.Activities.Language

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.screenrecorder.Activities.Onboarding.OnboardingActivity
import com.example.screenrecorder.Adapter.LanguageAdapter
import com.example.screenrecorder.Models.LanguageSelectionItem
import com.example.screenrecorder.Utils.Extension.setDebouncedClickListenerWithDisable
import com.example.screenrecorder.Utils.Extension.setupEdgeToEdge
import com.example.screenrecorder.Utils.Objects.LocalizationManager
import com.example.screenrecorder.databinding.ActivityLanguageBinding

class LanguageActivity : AppCompatActivity() {
    private val binding by lazy { ActivityLanguageBinding.inflate(layoutInflater) }
    private lateinit var selectedLanguageNew: LanguageSelectionItem
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(binding.root)
        setupEdgeToEdge(binding.root)

        val savedLanguageCode = LocalizationManager.getLanguage(this@LanguageActivity)

        val languageList = mutableListOf(
            LanguageSelectionItem("English", "en", com.hbb20.R.drawable.flag_united_kingdom, false),
            LanguageSelectionItem("Arabic", "ar", com.hbb20.R.drawable.flag_saudi_arabia, false),
            LanguageSelectionItem("German", "de", com.hbb20.R.drawable.flag_germany, false),
            LanguageSelectionItem("Persian", "fa", com.hbb20.R.drawable.flag_iran, false),
            LanguageSelectionItem("French", "fr", com.hbb20.R.drawable.flag_france, false),
            LanguageSelectionItem("Indonesian", "in", com.hbb20.R.drawable.flag_indonesia, false),
            LanguageSelectionItem("Italian", "it", com.hbb20.R.drawable.flag_italy, false),
            LanguageSelectionItem("Japanese", "ja", com.hbb20.R.drawable.flag_japan, false),
            LanguageSelectionItem("Korean", "ko", com.hbb20.R.drawable.flag_south_korea, false),
            LanguageSelectionItem("Malay", "ms", com.hbb20.R.drawable.flag_malaysia, false),
            LanguageSelectionItem("Dutch", "nl", com.hbb20.R.drawable.flag_netherlands, false),
            LanguageSelectionItem("Portuguese", "pt", com.hbb20.R.drawable.flag_portugal, false),
            LanguageSelectionItem(
                "Russian", "ru", com.hbb20.R.drawable.flag_russian_federation, false
            ),
            LanguageSelectionItem("Turkish", "tr", com.hbb20.R.drawable.flag_turkey, false),
            LanguageSelectionItem("Chinese", "zh", com.hbb20.R.drawable.flag_china, false)
        )

        languageList.forEach { it.isSelected = it.isoCode == savedLanguageCode }

        languageList.sortWith(compareByDescending<LanguageSelectionItem> { it.isoCode == savedLanguageCode }.thenBy { it.name })

        selectedLanguageNew = languageList.first { it.isoCode == savedLanguageCode }

        val adapter = LanguageAdapter(languageList) { selectedLanguage ->
            selectedLanguageNew = selectedLanguage
        }

        binding.languageRecyclerView.layoutManager = LinearLayoutManager(this@LanguageActivity)
        binding.languageRecyclerView.adapter = adapter

        binding.languageSearchEditText.addTextChangedListener { text ->
            adapter.filter(text?.toString().orEmpty())
            if (adapter.isListEmpty()) {
                binding.languageRecyclerView.visibility = View.GONE
                binding.languageNotFoundText.visibility = View.VISIBLE
            } else {
                binding.languageRecyclerView.visibility = View.VISIBLE
                binding.languageNotFoundText.visibility = View.GONE
            }
        }

        binding.applyButton.setDebouncedClickListenerWithDisable {
            startActivity(Intent(this, OnboardingActivity::class.java))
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