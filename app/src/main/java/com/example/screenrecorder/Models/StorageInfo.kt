package com.example.screenrecorder.Models

data class StorageInfo(
    val totalBytes: Long,
    val usedBytes: Long,
    val freeBytes: Long,
    val percentage: Float
)