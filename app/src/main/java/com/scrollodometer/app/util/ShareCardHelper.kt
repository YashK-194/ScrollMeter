package com.scrollodometer.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.scrollodometer.app.data.SettingsRepository.UnitSystem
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
        unitSystem: UnitSystem = UnitSystem.METRIC
    ) {
        val formattedDistance = UnitUtils.formatDistance(todayMeters, unitSystem)
        val landmark = UnitUtils.getLandmarkComparison(todayMeters)
        val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.US).format(Date())

        val shareText = "I scrolled $formattedDistance today on Scroll Meter! ($landmark.description)"

        try {
            val bitmap = renderAchievementCardBitmap(
                formattedDistance = formattedDistance,
                landmarkDescription = landmark.description,
                scrollMeters = todayMeters,
                reelsSwiped = todayReelsSwiped,
                dateString = dateStr,
                unitSystem = unitSystem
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

    private fun renderAchievementCardBitmap(
        formattedDistance: String,
        landmarkDescription: String,
        scrollMeters: Double,
        reelsSwiped: Int,
        dateString: String,
        unitSystem: UnitSystem
    ): Bitmap {
        val width = 1080
        val height = 1350
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Background Gradient
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                Color.parseColor("#1A142A"),
                Color.parseColor("#0D0A16"),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Card Container Outer Border
        val cardMargin = 48f
        val cardRect = RectF(
            cardMargin,
            cardMargin,
            width.toFloat() - cardMargin,
            height.toFloat() - cardMargin
        )
        val cardBgPaint = Paint().apply {
            color = Color.parseColor("#231C38")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRoundRect(cardRect, 44f, 44f, cardBgPaint)

        val cardBorderPaint = Paint().apply {
            shader = LinearGradient(
                cardMargin, cardMargin, cardRect.right, cardRect.bottom,
                Color.parseColor("#7C4DFF"),
                Color.parseColor("#00E5FF"),
                Shader.TileMode.CLAMP
            )
            style = Paint.Style.STROKE
            strokeWidth = 6f
            isAntiAlias = true
        }
        canvas.drawRoundRect(cardRect, 44f, 44f, cardBorderPaint)

        // 2. Header Branding
        val headerTitlePaint = Paint().apply {
            color = Color.WHITE
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val headerSubtitlePaint = Paint().apply {
            color = Color.parseColor("#B388FF")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        val centerX = width / 2f
        canvas.drawText("SCROLL METER", centerX, 170f, headerTitlePaint)
        canvas.drawText("TODAY'S SCROLL ACHIEVEMENT", centerX, 220f, headerSubtitlePaint)

        // 3. Main Distance Circle / Glow Banner
        val glowPaint = Paint().apply {
            color = Color.parseColor("#651FFF")
            alpha = 60
            isAntiAlias = true
        }
        canvas.drawCircle(centerX, 420f, 160f, glowPaint)

        val distanceValuePaint = Paint().apply {
            color = Color.parseColor("#00E5FF")
            textSize = 104f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val distanceLabelPaint = Paint().apply {
            color = Color.parseColor("#E0E0E0")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        canvas.drawText(formattedDistance, centerX, 440f, distanceValuePaint)
        canvas.drawText("Total Distance Today", centerX, 500f, distanceLabelPaint)

        // 4. Landmark Comparison Card
        val landmarkBgRect = RectF(96f, 570f, width - 96f, 710f)
        val landmarkBgPaint = Paint().apply {
            color = Color.parseColor("#31264E")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRoundRect(landmarkBgRect, 28f, 28f, landmarkBgPaint)

        val landmarkIconPaint = Paint().apply {
            color = Color.parseColor("#FFD700")
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(landmarkDescription, centerX, 650f, landmarkIconPaint)

        // 5. Split Stats Box (Scroll vs Swipes)
        val statsBoxRect = RectF(96f, 750f, width - 96f, 1020f)
        val statsBoxPaint = Paint().apply {
            color = Color.parseColor("#1B162B")
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        canvas.drawRoundRect(statsBoxRect, 28f, 28f, statsBoxPaint)

        // Vertical divider
        val dividerPaint = Paint().apply {
            color = Color.parseColor("#42385D")
            strokeWidth = 3f
            isAntiAlias = true
        }
        canvas.drawLine(centerX, 770f, centerX, 1000f, dividerPaint)

        val statLabelPaint = Paint().apply {
            color = Color.parseColor("#B0BEC5")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val statValuePaint = Paint().apply {
            color = Color.WHITE
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }

        val leftCenterX = 96f + (centerX - 96f) / 2f
        val rightCenterX = centerX + (width - 96f - centerX) / 2f

        canvas.drawText("SCROLL DISTANCE", leftCenterX, 830f, statLabelPaint)
        canvas.drawText(UnitUtils.formatDistance(scrollMeters, unitSystem), leftCenterX, 920f, statValuePaint)

        canvas.drawText("REELS SWIPED", rightCenterX, 830f, statLabelPaint)
        canvas.drawText("$reelsSwiped swipes", rightCenterX, 920f, statValuePaint)

        // 6. Footer Information
        val footerDatePaint = Paint().apply {
            color = Color.parseColor("#90A4AE")
            textSize = 30f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
        }
        val footerTaglinePaint = Paint().apply {
            color = Color.parseColor("#7C4DFF")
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
