package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.Uri
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.io.File
import java.io.FileOutputStream

object IslamicCardImageGenerator {

    private const val BISMILLAH_LINE = "⊰ ❖  بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ  ❖ ⊱"

    enum class CardTheme(
        val displayName: String,
        val bgStart: Int,
        val bgEnd: Int,
        val accentColor: Int,
        val headerColor: Int,
        val arabicColor: Int,
        val bodyColor: Int,
        val boxBgColor: Int,
        val badgeBgColor: Int,
        val isDark: Boolean
    ) {
        EMERALD_GOLD(
            displayName = "Zümrüt & Altın",
            bgStart = 0xFF064E3B.toInt(),
            bgEnd = 0xFF022C22.toInt(),
            accentColor = 0xFFF59E0B.toInt(),
            headerColor = 0xFFFDE68A.toInt(),
            arabicColor = 0xFFFEF3C7.toInt(),
            bodyColor = 0xFFE2E8F0.toInt(),
            boxBgColor = 0x55042F2C,
            badgeBgColor = 0x44F59E0B,
            isDark = true
        ),
        MIDNIGHT_BLUE(
            displayName = "Gece & Hilal",
            bgStart = 0xFF0F172A.toInt(),
            bgEnd = 0xFF1E293B.toInt(),
            accentColor = 0xFF38BDF8.toInt(),
            headerColor = 0xFF7DD3FC.toInt(),
            arabicColor = 0xFFF8FAFC.toInt(),
            bodyColor = 0xFFCBD5E1.toInt(),
            boxBgColor = 0x660B1329,
            badgeBgColor = 0x4438BDF8,
            isDark = true
        ),
        WARM_PARCHMENT(
            displayName = "Kadim Parşömen",
            bgStart = 0xFFFFFBEB.toInt(),
            bgEnd = 0xFFFEF3C7.toInt(),
            accentColor = 0xFFD97706.toInt(),
            headerColor = 0xFF78350F.toInt(),
            arabicColor = 0xFF451A03.toInt(),
            bodyColor = 0xFF292524.toInt(),
            boxBgColor = 0xAAFFFFFF.toInt(),
            badgeBgColor = 0x33D97706,
            isDark = false
        ),
        PEARL_MINIMAL(
            displayName = "Zarif İnci",
            bgStart = 0xFFF8FAFC.toInt(),
            bgEnd = 0xFFF1F5F9.toInt(),
            accentColor = 0xFF0D9488.toInt(),
            headerColor = 0xFF0F766E.toInt(),
            arabicColor = 0xFF0F172A.toInt(),
            bodyColor = 0xFF334155.toInt(),
            boxBgColor = 0xEEFFFFFF.toInt(),
            badgeBgColor = 0x220D9488,
            isDark = false
        )
    }

    /**
     * Generates a high-resolution 9:16 (1080x1920) Bitmap card for Instagram Story / WhatsApp Status
     */
    fun createCardBitmap(
        context: Context,
        title: String,
        arabicText: String?,
        turkishText: String,
        source: String,
        theme: CardTheme = CardTheme.EMERALD_GOLD,
        appSignature: String = "A Muslim's Day",
        sourcePrefix: String = "Kaynak: %s",
        transliteration: String = "",
        storeLine: String = "Google Play"
    ): Bitmap {
        val width = 1080
        val height = 1920 // Exact 9:16 Aspect Ratio for Instagram Story & WhatsApp Status
        val padding = 76f
        val contentWidth = (width - padding * 2).toInt()

        // 1. Text Paints
        // Arabic is drawn in Amiri (the app's Arabic font) at regular weight: the bold system serif made
        // the harakat run into each other.
        val arabicFace = runCatching { ResourcesCompat.getFont(context, R.font.amiri) }.getOrNull()
            ?: Typeface.create(Typeface.SERIF, Typeface.NORMAL)
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.headerColor
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val bismillahPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            textSize = 38f
            typeface = arabicFace
            textAlign = Paint.Align.CENTER
        }

        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.arabicColor
            textSize = 48f
            typeface = arabicFace
        }

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.bodyColor
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }

        // The transliteration is set apart from the meaning, as on the Du'as page: italic, a little
        // smaller and softer.
        val translitPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.bodyColor
            alpha = 185
            textSize = 33f
            typeface = Typeface.create(Typeface.SERIF, Typeface.ITALIC)
        }

        val sourcePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (theme.isDark) 0xAAFFFFFF.toInt() else 0xAA000000.toInt()
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }

        // Layouts for multi-line text measurement
        val innerBoxPadding = 48
        val innerBoxWidth = contentWidth - innerBoxPadding * 2

        // Long texts (a hadith, a Cevşen part) must stay inside the card: shrink the type first,
        // then shorten the text. The full text still goes out with "copy" and "share as text".
        // Safe bounds for Instagram Story (avoid the top 170px); the bottom keeps room for the app name
        // and the store line, which sit inside the frame.
        val safeTop = 170f
        val safeBottom = height - 280f
        // Room under the Bismillah, measured from how far its kasra marks reach below the line, so they
        // stay clear of the title badge (whose top sits 42px above the next baseline) with a clear margin.
        val bismillahBottom = Rect().also { bismillahPaint.getTextBounds(BISMILLAH_LINE, 0, BISMILLAH_LINE.length, it) }.bottom
        val bismillahGap = maxOf(84f, bismillahBottom + 26f + 42f)
        val translitGap = 26f
        val fixedHeight = 50f + (bismillahGap - 20f) + 64f + 40f + (if (source.isNotBlank()) 65f else 0f) + 60f
        val roomForText = safeBottom - safeTop - fixedHeight
        var arabicSource = arabicText?.trim().orEmpty()
        var bodySource = turkishText.trim()
        var translitSource = transliteration.trim()
        var arabicSize = 48f
        var bodySize = 36f
        var arabicLayout: StaticLayout? = null
        var bodyLayout: StaticLayout? = null
        var translitLayout: StaticLayout? = null
        while (true) {
            arabicPaint.textSize = arabicSize
            bodyPaint.textSize = bodySize
            translitPaint.textSize = bodySize * 0.92f
            arabicLayout = if (arabicSource.isNotBlank()) {
                createStaticLayout(arabicSource, arabicPaint, innerBoxWidth, Layout.Alignment.ALIGN_CENTER, 1.45f)
            } else null
            translitLayout = if (translitSource.isNotBlank()) {
                createStaticLayout(translitSource, translitPaint, innerBoxWidth, Layout.Alignment.ALIGN_NORMAL, 1.3f)
            } else null
            bodyLayout = if (bodySource.isNotBlank()) {
                createStaticLayout(bodySource, bodyPaint, innerBoxWidth, Layout.Alignment.ALIGN_NORMAL, 1.3f)
            } else null
            val textBlock = (translitLayout?.height ?: 0) + (bodyLayout?.height ?: 0) +
                (if (translitLayout != null && bodyLayout != null) translitGap else 0f)
            val used = (arabicLayout?.let { it.height + innerBoxPadding * 2f + 35f } ?: 0f) +
                (if (textBlock > 0f) textBlock + innerBoxPadding * 2f + 35f else 0f)
            if (used <= roomForText) break
            if (bodySize > 24f) {
                arabicSize = maxOf(30f, arabicSize * 0.92f)
                bodySize = maxOf(24f, bodySize * 0.92f)
            } else {
                val shorterArabic = shorten(arabicSource)
                val shorterBody = shorten(bodySource)
                val shorterTranslit = shorten(translitSource)
                if (shorterArabic == arabicSource && shorterBody == bodySource && shorterTranslit == translitSource) break
                arabicSource = shorterArabic
                bodySource = shorterBody
                translitSource = shorterTranslit
            }
        }

        // Measure height of all elements to vertically center nicely within 9:16 safe area
        var measuredContentHeight = 0f
        measuredContentHeight += 50f // Bismillah
        measuredContentHeight += bismillahGap - 20f // Gap
        measuredContentHeight += 64f // Title badge
        measuredContentHeight += 40f // Gap

        val arabicBoxHeight = if (arabicLayout != null) {
            val h = arabicLayout.height + innerBoxPadding * 2f
            measuredContentHeight += h + 35f
            h
        } else 0f

        val textBlockHeight = (translitLayout?.height ?: 0) + (bodyLayout?.height ?: 0) +
            (if (translitLayout != null && bodyLayout != null) translitGap else 0f)
        val bodyBoxHeight = if (textBlockHeight > 0f) {
            val h = textBlockHeight + innerBoxPadding * 2f
            measuredContentHeight += h + 35f
            h
        } else 0f

        if (source.isNotBlank()) {
            measuredContentHeight += 40f + 25f
        }

        measuredContentHeight += 60f // Separator and gap

        val availableSafeHeight = safeBottom - safeTop

        // Calculate starting Y to center content perfectly in the safe area
        var currentY = if (measuredContentHeight < availableSafeHeight) {
            safeTop + (availableSafeHeight - measuredContentHeight) / 2f
        } else {
            safeTop
        }

        // 2. Render to 9:16 Story Bitmap (1080 x 1920)
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Full Background Gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, height.toFloat(),
                theme.bgStart, theme.bgEnd,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Ornate Story Frame (within safe zone)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            style = Paint.Style.STROKE
            strokeWidth = 3.5f
        }
        val outerRect = RectF(36f, 100f, width - 36f, height - 120f)
        canvas.drawRoundRect(outerRect, 32f, 32f, borderPaint)

        val innerBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            alpha = 65
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val innerRect = RectF(48f, 112f, width - 48f, height - 132f)
        canvas.drawRoundRect(innerRect, 24f, 24f, innerBorderPaint)

        // Corner Islamic Ornaments
        drawCornerOrnaments(canvas, outerRect, theme.accentColor)

        // Top Bismillah Banner
        canvas.drawText(BISMILLAH_LINE, width / 2f, currentY, bismillahPaint)
        currentY += bismillahGap

        // Title Badge
        val titleText = title.uppercase()
        val titleBounds = Rect()
        titlePaint.getTextBounds(titleText, 0, titleText.length, titleBounds)
        val badgeW = (titleBounds.width() + 84).toFloat()
        val badgeH = 64f
        val badgeRect = RectF((width - badgeW) / 2f, currentY - 42f, (width + badgeW) / 2f, currentY - 42f + badgeH)

        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.badgeBgColor
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(badgeRect, 20f, 20f, badgePaint)

        val badgeStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            style = Paint.Style.STROKE
            strokeWidth = 2f
            alpha = 150
        }
        canvas.drawRoundRect(badgeRect, 20f, 20f, badgeStroke)

        canvas.drawText(titleText, width / 2f, currentY + 2f, titlePaint)
        currentY += 60f

        // Arabic Container
        if (arabicLayout != null) {
            val boxRect = RectF(padding, currentY, width - padding, currentY + arabicBoxHeight)

            val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.boxBgColor
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(boxRect, 24f, 24f, boxPaint)

            val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.accentColor
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
                alpha = 90
            }
            canvas.drawRoundRect(boxRect, 24f, 24f, boxStroke)

            canvas.save()
            canvas.translate(padding + innerBoxPadding, currentY + innerBoxPadding)
            arabicLayout.draw(canvas)
            canvas.restore()

            currentY += arabicBoxHeight + 35f
        }

        // Transliteration + meaning container
        if (bodyBoxHeight > 0f) {
            val boxRect = RectF(padding, currentY, width - padding, currentY + bodyBoxHeight)

            val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = theme.boxBgColor
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(boxRect, 24f, 24f, boxPaint)

            val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (theme.isDark) 0x33FFFFFF else 0x22000000
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            canvas.drawRoundRect(boxRect, 24f, 24f, boxStroke)

            var textY = currentY + innerBoxPadding
            translitLayout?.let {
                canvas.save()
                canvas.translate(padding + innerBoxPadding, textY)
                it.draw(canvas)
                canvas.restore()
                textY += it.height + translitGap
            }
            if (translitLayout != null && bodyLayout != null) {
                // a short accent rule between the transliteration and the meaning
                val rule = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = theme.accentColor
                    alpha = 110
                    strokeWidth = 2f
                }
                val ruleY = textY - translitGap / 2f
                canvas.drawLine(padding + innerBoxPadding, ruleY, padding + innerBoxPadding + 60f, ruleY, rule)
            }
            bodyLayout?.let {
                canvas.save()
                canvas.translate(padding + innerBoxPadding, textY)
                it.draw(canvas)
                canvas.restore()
            }

            currentY += bodyBoxHeight + 35f
        }

        // Source Reference
        if (source.isNotBlank()) {
            val sourceText = if (sourcePrefix.contains("%s")) {
                "📖 " + String.format(sourcePrefix, source)
            } else {
                "📖 $source"
            }
            canvas.drawText(sourceText, width / 2f, currentY + 10f, sourcePaint)
            currentY += 45f
        }

        // Ornate Separator Divider
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            alpha = 110
            strokeWidth = 1.5f
        }
        val divY = height - 255f
        canvas.drawLine(width * 0.22f, divY, width * 0.78f, divY, divPaint)

        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            style = Paint.Style.FILL
        }
        canvas.drawCircle(width / 2f, divY, 5f, dotPaint)
        canvas.drawCircle(width / 2f - 24f, divY, 3f, dotPaint)
        canvas.drawCircle(width / 2f + 24f, divY, 3f, dotPaint)

        // Footer App Branding in Bottom Safe Zone
        val footerBrand = if (appSignature.startsWith("✦") || appSignature.startsWith("✧")) {
            appSignature
        } else {
            "✦ $appSignature ✦"
        }
        // App name and the store line sit well inside the frame (it was cut off by the frame before).
        canvas.drawText(footerBrand, width / 2f, height - 205f, footerPaint)
        canvas.drawText(storeLine, width / 2f, height - 166f, storeLinePaint(theme))

        return bitmap
    }

    /** "on Google Play" (or the app's language) under the app name, readable instead of the long link. */
    private fun storeLinePaint(theme: CardTheme) = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = if (theme.isDark) 0xBBFFFFFF.toInt() else 0xBB000000.toInt()
        textSize = 25f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.04f
    }

    private fun drawCornerOrnaments(canvas: Canvas, rect: RectF, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.STROKE
            strokeWidth = 2f
            alpha = 180
        }
        val size = 30f
        val offset = 18f

        // Top Left
        canvas.drawLine(rect.left + offset, rect.top + offset + size, rect.left + offset, rect.top + offset, paint)
        canvas.drawLine(rect.left + offset, rect.top + offset, rect.left + offset + size, rect.top + offset, paint)

        // Top Right
        canvas.drawLine(rect.right - offset - size, rect.top + offset, rect.right - offset, rect.top + offset, paint)
        canvas.drawLine(rect.right - offset, rect.top + offset, rect.right - offset, rect.top + offset + size, paint)

        // Bottom Left
        canvas.drawLine(rect.left + offset, rect.bottom - offset - size, rect.left + offset, rect.bottom - offset, paint)
        canvas.drawLine(rect.left + offset, rect.bottom - offset, rect.left + offset + size, rect.bottom - offset, paint)

        // Bottom Right
        canvas.drawLine(rect.right - offset - size, rect.bottom - offset, rect.right - offset, rect.bottom - offset, paint)
        canvas.drawLine(rect.right - offset, rect.bottom - offset, rect.right - offset, rect.bottom - offset - size, paint)
    }

    private fun createStaticLayout(
        text: CharSequence,
        paint: TextPaint,
        width: Int,
        alignment: Layout.Alignment,
        lineSpacingMultiplier: Float
    ): StaticLayout {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
                .setAlignment(alignment)
                .setLineSpacing(0f, lineSpacingMultiplier)
                .setIncludePad(true)
                .build()
        } else {
            @Suppress("DEPRECATION")
            StaticLayout(text, paint, width, alignment, lineSpacingMultiplier, 0f, true)
        }
    }

    /**
     * Ensures any bitmap is scaled and centered into a 9:16 (1080x1920) Instagram Story frame
     */
    fun fitBitmapToStory9x16(
        bitmap: Bitmap,
        theme: CardTheme = CardTheme.EMERALD_GOLD,
        appSignature: String = "A Muslim's Day",
        chooserTitle: String = "Paylaş",
        storeLine: String = "Google Play"
    ): Bitmap {
        val targetWidth = 1080
        val targetHeight = 1920

        // If already 1080x1920, return as is
        if (bitmap.width == targetWidth && bitmap.height == targetHeight) {
            return bitmap
        }

        val storyBitmap = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(storyBitmap)

        // Gradient Background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, 0f, targetHeight.toFloat(),
                theme.bgStart, theme.bgEnd,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, targetWidth.toFloat(), targetHeight.toFloat(), bgPaint)

        // Ornate Story Outer Frame
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.accentColor
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val outerRect = RectF(36f, 100f, targetWidth - 36f, targetHeight - 120f)
        canvas.drawRoundRect(outerRect, 28f, 28f, borderPaint)
        drawCornerOrnaments(canvas, outerRect, theme.accentColor)

        // Scale and draw input bitmap in center (safe area between 160f and 1720f)
        val availableWidth = targetWidth - 100f
        val availableHeight = targetHeight - 410f
        val scale = Math.min(availableWidth / bitmap.width.toFloat(), availableHeight / bitmap.height.toFloat())

        val scaledW = bitmap.width * scale
        val scaledH = bitmap.height * scale
        val startX = (targetWidth - scaledW) / 2f
        val startY = 170f + (availableHeight - scaledH) / 2f

        val destRect = RectF(startX, startY, startX + scaledW, startY + scaledH)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(bitmap, null, destRect, paint)

        // Footer App Branding
        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (theme.isDark) 0xAAFFFFFF.toInt() else 0xAA000000.toInt()
            textSize = 26f
            textAlign = Paint.Align.CENTER
        }
        val footerBrand = if (appSignature.startsWith("✦") || appSignature.startsWith("✧")) {
            appSignature
        } else {
            "✦ $appSignature ✦"
        }
        canvas.drawText(footerBrand, targetWidth / 2f, targetHeight - 205f, footerPaint)
        canvas.drawText(storeLine, targetWidth / 2f, targetHeight - 166f, storeLinePaint(theme))

        return storyBitmap
    }

    /**
     * Saves the generated card bitmap to the app cache directory and returns a shareable content Uri
     */
    /** Cuts about a fifth off a long text at a word boundary and marks the cut. */
    private fun shorten(text: String): String {
        val clean = text.removeSuffix("…").trimEnd()
        if (clean.length < 160) return text
        val target = (clean.length * 0.8f).toInt()
        val cut = clean.lastIndexOf(' ', target).takeIf { it > target / 2 } ?: target
        return clean.substring(0, cut).trimEnd() + "…"
    }

    fun saveCardToCacheAndGetUri(context: Context, bitmap: Bitmap): Uri? {
        return try {
            val imagesFolder = File(context.cacheDir, "images").apply {
                if (!exists()) mkdirs()
            }
            val imageFile = File(imagesFolder, "islamic_story_${System.currentTimeMillis()}.png")
            val outputStream = FileOutputStream(imageFile)
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            outputStream.flush()
            outputStream.close()

            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                imageFile
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Shares a captured or generated Bitmap directly as a 9:16 PNG image to WhatsApp, Instagram, Telegram, etc.
     * Shares ONLY the 9:16 story image without text caption as requested.
     */
    fun shareBitmapAsImage(
        context: Context,
        bitmap: Bitmap,
        title: String,
        theme: CardTheme = CardTheme.EMERALD_GOLD,
        appSignature: String = "A Muslim's Day",
        chooserTitle: String = "Paylaş",
        storeLine: String = "Google Play"
    ) {
        try {
            val storyBitmap = fitBitmapToStory9x16(bitmap, theme, appSignature, chooserTitle, storeLine)
            val uri = saveCardToCacheAndGetUri(context, storyBitmap)
            if (uri != null) {
                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "image/png"
                    putExtra(Intent.EXTRA_STREAM, uri)
                    putExtra(Intent.EXTRA_SUBJECT, title)
                    clipData = android.content.ClipData.newRawUri(title, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                try {
                    val resInfoList = context.packageManager.queryIntentActivities(sendIntent, 0)
                    for (resolveInfo in resInfoList) {
                        val packageName = resolveInfo.activityInfo.packageName
                        context.grantUriPermission(packageName, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                context.startActivity(chooser)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Launches the system share sheet with the generated 9:16 Instagram Story Image Card
     */
    fun shareCardImage(
        context: Context,
        title: String,
        arabicText: String?,
        turkishText: String,
        source: String,
        theme: CardTheme,
        appSignature: String = "A Muslim's Day",
        sourcePrefix: String = "Kaynak: %s",
        chooserTitle: String = "Paylaş",
        transliteration: String = "",
        storeLine: String = "Google Play"
    ) {
        try {
            val bitmap = createCardBitmap(context, title, arabicText, turkishText, source, theme, appSignature, sourcePrefix, transliteration, storeLine)
            shareBitmapAsImage(context, bitmap, title, theme, appSignature, chooserTitle, storeLine)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
