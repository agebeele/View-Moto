package com.example.model

data class FuelEntry(
    val id: String,
    val dateDisplay: String,
    val liters: Double,
    val costMxn: Double,
    val odometerKm: Double,
    val fullTank: Boolean = true
)

data class FuelStats(
    val estimatedEfficiencyKmPerL: Double = 0.0,
    val lastOdometer: Double = 0.0,
    val averageFuelPricePerLiter: Double = 0.0
)
