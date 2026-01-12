package com.example.objectdetector

data class DetectedObject(
    val label: String,
    val confidence: Float,
    val timestamp: Long = System.currentTimeMillis()
)
