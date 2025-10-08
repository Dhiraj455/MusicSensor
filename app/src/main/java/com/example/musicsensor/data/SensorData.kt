package com.example.musicsensor.data

data class SensorData(
    val deviceAddress: String, // to identify left/right
    val timestamp: Long,
    val pressure: List<Int> = emptyList(),
    val acceleration: List<Float> = emptyList(),
    val angularRate: List<Float> = emptyList(),
    val totalForce: Int = 0,
    val cop: List<Float> = emptyList(),
    val connectionState: ConnectionState
)

