package com.scrollodometer.app.util

import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import java.util.Locale

object UnitUtils {

    fun formatDistance(meters: Double, unitSystem: UnitSystem): String {
        return when (unitSystem) {
            UnitSystem.METRIC -> {
                if (meters >= 1000.0) {
                    val km = meters / 1000.0
                    String.format(Locale.US, "%.2f km", km)
                } else {
                    String.format(Locale.US, "%.1f m", meters)
                }
            }
            UnitSystem.IMPERIAL -> {
                val feet = meters * 3.28084
                if (feet >= 5280.0) {
                    val miles = feet / 5280.0
                    String.format(Locale.US, "%.2f mi", miles)
                } else {
                    String.format(Locale.US, "%.0f ft", feet)
                }
            }
        }
    }

    data class LandmarkComparison(
        val name: String,
        val heightMeters: Double,
        val ratio: Double,
        val description: String
    )

    fun getLandmarkComparison(meters: Double): LandmarkComparison {
        return when {
            meters < 20.0 -> {
                val ratio = if (meters <= 0.0) 0.0 else meters / 12.0
                LandmarkComparison(
                    name = "City bus",
                    heightMeters = 12.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f City buses (12m)", ratio)
                )
            }
            meters < 50.0 -> {
                val ratio = meters / 30.0
                LandmarkComparison(
                    name = "Blue whale",
                    heightMeters = 30.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Blue whales (30m)", ratio)
                )
            }
            meters < 85.0 -> {
                val ratio = meters / 73.0
                LandmarkComparison(
                    name = "Taj Mahal",
                    heightMeters = 73.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Taj Mahals (73m)", ratio)
                )
            }
            meters < 115.0 -> {
                val ratio = meters / 93.0
                LandmarkComparison(
                    name = "Statue of Liberty",
                    heightMeters = 93.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Statue of Liberties (93m)", ratio)
                )
            }
            meters < 200.0 -> {
                val ratio = meters / 139.0
                LandmarkComparison(
                    name = "Great Pyramid",
                    heightMeters = 139.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Great Pyramids (139m)", ratio)
                )
            }
            meters < 380.0 -> {
                val ratio = meters / 330.0
                LandmarkComparison(
                    name = "Eiffel Tower",
                    heightMeters = 330.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Eiffel Towers (330m)", ratio)
                )
            }
            meters < 600.0 -> {
                val ratio = meters / 443.0
                LandmarkComparison(
                    name = "Empire State Building",
                    heightMeters = 443.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Empire State Buildings (443m)", ratio)
                )
            }
            meters < 1700.0 -> {
                val ratio = meters / 828.0
                LandmarkComparison(
                    name = "Burj Khalifa",
                    heightMeters = 828.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Burj Khalifas (828m)", ratio)
                )
            }
            meters < 5000.0 -> {
                val ratio = meters / 2700.0
                LandmarkComparison(
                    name = "Golden Gate Bridge",
                    heightMeters = 2700.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Golden Gate Bridges (2.7km)", ratio)
                )
            }
            meters < 25000.0 -> {
                val ratio = meters / 8800.0
                LandmarkComparison(
                    name = "Mount Everest",
                    heightMeters = 8800.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.2f Mount Everests (8.8km)", ratio)
                )
            }
            meters < 200000.0 -> {
                val ratio = meters / 42000.0
                LandmarkComparison(
                    name = "Marathon",
                    heightMeters = 42000.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.2f Marathons (42km)", ratio)
                )
            }
            else -> {
                val ratio = meters / 400000.0
                LandmarkComparison(
                    name = "ISS orbit altitude",
                    heightMeters = 400000.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.2f ISS orbit altitudes (400km)", ratio)
                )
            }
        }
    }
}
