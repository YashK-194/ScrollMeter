package com.scrollodometer.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.scrollodometer.app.data.SettingsRepository.UnitSystem
import com.scrollodometer.app.ui.theme.AppThemeMode
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ShareCardHelper {

    fun shareTodayCard(
        context: Context,
        todayMeters: Double,
        todayReelsSwiped: Int,
        unitSystem: UnitSystem = UnitSystem.METRIC,
        appThemeMode: AppThemeMode = AppThemeMode.CREAM_BROWN
    ) {
        val formattedDistance = UnitUtils.formatDistance(todayMeters, unitSystem)
        val landmark = UnitUtils.getLandmarkComparison(todayMeters)
        val roadState = MilestoneRoadCalculator.calculateRoadState(todayMeters, todayReelsSwiped)
        val latestMilestoneName = roadState.recentPassed.lastOrNull()?.name ?: landmark.name

        val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())

        val shareText = "I scrolled $formattedDistance today on Scroll Meter! ($landmark.description)"

        try {
            val bitmap = renderAchievementCardBitmap(
                formattedDistance = formattedDistance,
                landmarkDescription = landmark.description,
                latestMilestoneName = latestMilestoneName,
                scrollMeters = todayMeters,
                reelsSwiped = todayReelsSwiped,
                dateString = dateStr,
                unitSystem = unitSystem,
                appThemeMode = appThemeMode
            )

            val imagesDir = File(context.cacheDir, "images")
            if (!imagesDir.exists()) {
                imagesDir.mkdirs()
            }
            val imageFile = File(imagesDir, "today_scroll_card.png")
            FileOutputStream(imageFile).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, contentUri)
                putExtra(Intent.EXTRA_TEXT, shareText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            val chooser = Intent.createChooser(shareIntent, "Share Today's Achievement")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (e: Exception) {
            // Plain text fallback if bitmap/FileProvider creation fails
            val textIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            val chooser = Intent.createChooser(textIntent, "Share Today's Achievement")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        }
    }

    fun renderAchievementCardBitmap(
        formattedDistance: String,
        landmarkDescription: String,
        latestMilestoneName: String,
        scrollMeters: Double,
        reelsSwiped: Int,
        dateString: String,
        unitSystem: UnitSystem,
        appThemeMode: AppThemeMode = AppThemeMode.CREAM_BROWN
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Palette definitions based on appThemeMode
        val outerBgHex = if (appThemeMode == AppThemeMode.CREAM_BROWN) "#F3EADB" else "#000000"
        val cardBgHex = if (appThemeMode == AppThemeMode.CREAM_BROWN) "#FBF5E9" else "#141414"
        val cardBorderHex = if (appThemeMode == AppThemeMode.CREAM_BROWN) "#DCCBB0" else "#2E2E2E"
        val inkHex = if (appThemeMode == AppThemeMode.CREAM_BROWN) "#3A2A1E" else "#FFFFFF"
        val mutedHex = if (appThemeMode == AppThemeMode.CREAM_BROWN) "#7C6652" else "#A8A8A8"
        val accentHex = if (appThemeMode == AppThemeMode.CREAM_BROWN) "#7A4B27" else "#FFFFFF"
        val boxBgHex = if (appThemeMode == AppThemeMode.CREAM_BROWN) "#EBE0CF" else "#1F1F1F"
        val landmarkBgHex = if (appThemeMode == AppThemeMode.CREAM_BROWN) "#E3D4BE" else "#2A2A2A"

        // 1. Outer Background
        val outerPaint = Paint().apply {
            color = Color.parseColor(outerBgHex)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), outerPaint)

        // 2. Main Card Container
        val cardMargin = 48f
        val cardRect = RectF(
            cardMargin,
            cardMargin,
            width.toFloat() - cardMargin,
            height.toFloat() - cardMargin
        )
        val cardBgPaint = Paint().apply {
            color = Color.parseColor(cardBgHex)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRoundRect(cardRect, 44f, 44f, cardBgPaint)

        val cardBorderPaint = Paint().apply {
            color = Color.parseColor(cardBorderHex)
            style = Paint.Style.STROKE
            strokeWidth = 4f
            isAntiAlias = true
        }
        canvas.drawRoundRect(cardRect, 44f, 44f, cardBorderPaint)

        val centerX = width / 2f

        // 3. Header Branding
        val headerTitlePaint = Paint().apply {
            color = Color.parseColor(inkHex)
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val headerSubtitlePaint = Paint().apply {
            color = Color.parseColor(mutedHex)
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("SCROLL METER", centerX, 160f, headerTitlePaint)
        canvas.drawText("TODAY'S SCROLL ACHIEVEMENT", centerX, 210f, headerSubtitlePaint)

        // 4. Distance Hero Section
        val glowPaint = Paint().apply {
            color = Color.parseColor(accentHex)
            alpha = if (appThemeMode == AppThemeMode.CREAM_BROWN) 30 else 50
            isAntiAlias = true
        }
        canvas.drawCircle(centerX, 420f, 170f, glowPaint)

        val distanceValuePaint = Paint().apply {
            color = Color.parseColor(accentHex)
            textSize = 100f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val distanceLabelPaint = Paint().apply {
            color = Color.parseColor(mutedHex)
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(formattedDistance, centerX, 435f, distanceValuePaint)
        canvas.drawText("Total Distance Today", centerX, 495f, distanceLabelPaint)

        // 5. Milestone Reached & Landmark Box
        val landmarkBgRect = RectF(96f, 560f, width - 96f, 720f)
        val landmarkBgPaint = Paint().apply {
            color = Color.parseColor(landmarkBgHex)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRoundRect(landmarkBgRect, 28f, 28f, landmarkBgPaint)

        val milestoneTitlePaint = Paint().apply {
            color = Color.parseColor(accentHex)
            textSize = 32f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val landmarkTextPaint = Paint().apply {
            color = Color.parseColor(inkHex)
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("🏆 Milestone: $latestMilestoneName", centerX, 625f, milestoneTitlePaint)
        canvas.drawText(landmarkDescription, centerX, 680f, landmarkTextPaint)

        // 6. Split Stats Box (Distance vs Swipes)
        val statsBoxRect = RectF(96f, 760f, width - 96f, 1020f)
        val statsBoxPaint = Paint().apply {
            color = Color.parseColor(boxBgHex)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRoundRect(statsBoxRect, 28f, 28f, statsBoxPaint)

        // Divider Line
        val dividerPaint = Paint().apply {
            color = Color.parseColor(cardBorderHex)
            strokeWidth = 3f
            isAntiAlias = true
        }
        canvas.drawLine(centerX, 780f, centerX, 1000f, dividerPaint)

        val statLabelPaint = Paint().apply {
            color = Color.parseColor(mutedHex)
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val statValuePaint = Paint().apply {
            color = Color.parseColor(inkHex)
            textSize = 46f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        val leftCenterX = 96f + (centerX - 96f) / 2f
        val rightCenterX = centerX + (width - 96f - centerX) / 2f

        canvas.drawText("SCROLL DISTANCE", leftCenterX, 835f, statLabelPaint)
        canvas.drawText(UnitUtils.formatDistance(scrollMeters, unitSystem), leftCenterX, 925f, statValuePaint)

        canvas.drawText("TOTAL SWIPES", rightCenterX, 835f, statLabelPaint)
        canvas.drawText("$reelsSwiped swipes", rightCenterX, 925f, statValuePaint)

        // 7. Footer Branding
        val footerDatePaint = Paint().apply {
            color = Color.parseColor(mutedHex)
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val footerTaglinePaint = Paint().apply {
            color = Color.parseColor(accentHex)
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText("Recorded on $dateString", centerX, 1140f, footerDatePaint)
        canvas.drawText("100% On-Device Privacy • Scroll Meter", centerX, 1190f, footerTaglinePaint)

        return bitmap
    }
}
