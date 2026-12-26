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
            meters < 80.0 -> {
                val ratio = if (meters <= 0.0) 0.0 else meters / 73.0
                LandmarkComparison(
                    name = "Taj Mahal",
                    heightMeters = 73.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Taj Mahals (73m)", ratio)
                )
            }
            meters < 120.0 -> {
                val ratio = meters / 93.0
                LandmarkComparison(
                    name = "Statue of Liberty",
                    heightMeters = 93.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Statue of Liberties (93m)", ratio)
                )
            }
            meters < 160.0 -> {
                val ratio = meters / 96.0
                LandmarkComparison(
                    name = "Big Ben",
                    heightMeters = 96.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Big Bens (96m)", ratio)
                )
            }
            meters < 240.0 -> {
                val ratio = meters / 184.0
                LandmarkComparison(
                    name = "Space Needle",
                    heightMeters = 184.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Space Needles (184m)", ratio)
                )
            }
            meters < 500.0 -> {
                val ratio = meters / 300.0
                LandmarkComparison(
                    name = "Eiffel Tower",
                    heightMeters = 300.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Eiffel Towers (300m)", ratio)
                )
            }
            meters < 650.0 -> {
                val ratio = meters / 381.0
                LandmarkComparison(
                    name = "Empire State Building",
                    heightMeters = 381.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Empire State Buildings (381m)", ratio)
                )
            }
            meters < 1800.0 -> {
                val ratio = meters / 828.0
                LandmarkComparison(
                    name = "Burj Khalifa",
                    heightMeters = 828.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Burj Khalifas (828m)", ratio)
                )
            }
            meters < 3200.0 -> {
                val ratio = meters / 2737.0
                LandmarkComparison(
                    name = "Golden Gate Bridge",
                    heightMeters = 2737.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Golden Gate Bridges (2.7km)", ratio)
                )
            }
            meters < 6000.0 -> {
                val ratio = meters / 3776.0
                LandmarkComparison(
                    name = "Mount Fuji",
                    heightMeters = 3776.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.1f Mount Fujis (3.7km)", ratio)
                )
            }
            meters < 10500.0 -> {
                val ratio = meters / 8849.0
                LandmarkComparison(
                    name = "Mount Everest",
                    heightMeters = 8849.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.2f Mount Everests (8,849m)", ratio)
                )
            }
            meters < 25000.0 -> {
                val ratio = meters / 10994.0
                LandmarkComparison(
                    name = "Deep Sea Trench",
                    heightMeters = 10994.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.2f Deep Sea Trenches (11km)", ratio)
                )
            }
            else -> {
                val ratio = meters / 42195.0
                LandmarkComparison(
                    name = "Marathon",
                    heightMeters = 42195.0,
                    ratio = ratio,
                    description = String.format(Locale.US, "%.2f Marathons (42.2km)", ratio)
                )
            }
        }
    }
}
