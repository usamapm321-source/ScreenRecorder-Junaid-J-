package com.example.screenrecorder.Models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class LanguageSelectionItem(
    val name: String? = null,
    val isoCode: String? = null,
    val flagImage: Int? = null,
    var isSelected: Boolean? = null
) : Parcelable