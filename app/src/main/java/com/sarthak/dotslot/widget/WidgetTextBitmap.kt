package com.sarthak.dotslot.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import android.util.TypedValue
import kotlin.math.ceil

/**
 * Renders single-line text into a density-aware Bitmap using an app-bundled Typeface.
 * Needed because launchers like Nothing Launcher ignore @font/... resources inside RemoteViews.
 */
object WidgetTextBitmap {
    fun render(
        context: Context,
        text: String,
        fontResId: Int,
        textSizeSp: Float,
        color: Int,
        maxWidthDp: Float,
        letterSpacingEm: Float = 0f,
        uppercase: Boolean = false
    ): Bitmap {
        val metrics = context.resources.displayMetrics
        val typeface: Typeface = try {
            context.resources.getFont(fontResId)
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        val content = if (uppercase) text.uppercase() else text
        val textPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, textSizeSp, metrics)
        val maxWidthPx = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, maxWidthDp, metrics)
            .coerceAtLeast(16f)

        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG or Paint.SUBPIXEL_TEXT_FLAG).apply {
            this.typeface = typeface
            this.textSize = textPx
            this.color = color
            this.letterSpacing = letterSpacingEm
        }

        val ellipsized = TextUtils.ellipsize(content, paint, maxWidthPx, TextUtils.TruncateAt.END).toString()
        val measuredW = paint.measureText(ellipsized).coerceAtLeast(1f)
        val fm = paint.fontMetrics
        val height = ceil(fm.descent - fm.ascent).toInt().coerceAtLeast(1)
        val width = ceil(measuredW + 2f).toInt().coerceAtLeast(1)

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.density = metrics.densityDpi
        val canvas = Canvas(bitmap)
        canvas.drawText(ellipsized, 0f, -fm.ascent, paint)
        return bitmap
    }
}
