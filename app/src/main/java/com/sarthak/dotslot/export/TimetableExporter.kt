package com.sarthak.dotslot.export

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Environment
import android.provider.MediaStore
import com.sarthak.dotslot.R
import com.sarthak.dotslot.data.ScheduleData
import java.time.DayOfWeek
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.roundToInt

object TimetableExporter {
    private val WEEK_DAYS = listOf(
        DayOfWeek.MONDAY to "MON",
        DayOfWeek.TUESDAY to "TUE",
        DayOfWeek.WEDNESDAY to "WED",
        DayOfWeek.THURSDAY to "THU",
        DayOfWeek.FRIDAY to "FRI",
        DayOfWeek.SATURDAY to "SAT"
    )
    private val SLOTS = (8..16).toList() // 8:00-8:50 ... 4:00-4:50

    fun saveToGallery(
        context: Context,
        profileLabel: String,
        data: ScheduleData
    ): Result<String> = runCatching {
        val bitmap = renderGridBitmap(context, profileLabel, data)
        val fileName = "DotSlot-${profileLabel}-Sem6-Even2027.png"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/DotSlot")
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: error("Could not create MediaStore entry")
        resolver.openOutputStream(uri)?.use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        } ?: error("Could not open output stream")
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        bitmap.recycle()
        "Pictures/DotSlot/$fileName"
    }

    private fun renderGridBitmap(
        context: Context,
        profileLabel: String,
        data: ScheduleData
    ): Bitmap {
        val doto = runCatching { context.resources.getFont(R.font.doto_static) }.getOrDefault(Typeface.DEFAULT_BOLD)
        val serif = runCatching { context.resources.getFont(R.font.instrument_serif) }.getOrDefault(Typeface.SERIF)
        val sans = runCatching { context.resources.getFont(R.font.space_grotesk_regular) }.getOrDefault(Typeface.SANS_SERIF)
        val sansBold = runCatching { context.resources.getFont(R.font.space_grotesk_bold) }.getOrDefault(Typeface.DEFAULT_BOLD)

        val pad = 48f
        val headerH = 120f
        val timeW = 140f
        val colW = 240f
        val gap = 14f
        val dayHdrH = 56f
        val rowH = 112f

        val gridW = timeW + gap + WEEK_DAYS.size * colW + (WEEK_DAYS.size - 1) * gap
        val gridH = dayHdrH + gap + SLOTS.size * rowH + (SLOTS.size - 1) * gap

        val entries = data.subjects.entries.toList()
        val keyCols = 2
        val keyRows = max(1, ceil(entries.size / keyCols.toDouble()).toInt())
        val keyH = 72f + keyRows * 38f + 22f

        val width = (pad * 2 + gridW).roundToInt()
        val height = (pad + headerH + gridH + 28f + keyH + pad).roundToInt()

        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(Color.parseColor("#000000"))

        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        // Title
        paint.color = Color.parseColor("#F2F2F2")
        paint.typeface = doto
        paint.textSize = 44f
        paint.letterSpacing = 0.08f
        canvas.drawText("DOTSLOT · ${profileLabel.uppercase()}", pad, pad + 48f, paint)

        paint.color = Color.parseColor("#A0A0A8")
        paint.typeface = sans
        paint.textSize = 22f
        paint.letterSpacing = 0f
        canvas.drawText("ECE · SEM VI · EVEN 2027 · 50-MIN PERIODS", pad, pad + 86f, paint)

        val gy = pad + headerH

        // TIME header
        drawRoundRect(canvas, pad, gy, timeW, dayHdrH, 16f, Color.parseColor("#1B1C20"), paint)
        paint.color = Color.parseColor("#A0A0A8")
        paint.typeface = doto
        paint.textSize = 19f
        paint.textAlign = Paint.Align.CENTER
        canvas.drawText("TIME", pad + timeW / 2f, gy + dayHdrH / 2f + 7f, paint)

        // Day headers
        WEEK_DAYS.forEachIndexed { cIdx, (_, short) ->
            val x = pad + timeW + gap + cIdx * (colW + gap)
            drawRoundRect(canvas, x, gy, colW, dayHdrH, 16f, Color.parseColor("#F2F2F2"), paint)
            paint.color = Color.parseColor("#000000")
            paint.typeface = doto
            paint.textSize = 20f
            paint.textAlign = Paint.Align.CENTER
            canvas.drawText(short, x + colW / 2f, gy + dayHdrH / 2f + 7f, paint)
        }

        // Time slot labels
        paint.textAlign = Paint.Align.CENTER
        SLOTS.forEachIndexed { rIdx, hour ->
            val y = gy + dayHdrH + gap + rIdx * (rowH + gap)
            val disp = if (hour % 12 == 0) 12 else hour % 12
            val ampm = if (hour >= 12) "PM" else "AM"
            paint.color = Color.parseColor("#A0A0A8")
            paint.typeface = sansBold
            paint.textSize = 20f
            canvas.drawText("$disp:00–$disp:50", pad + timeW / 2f, y + rowH / 2f - 4f, paint)
            paint.textSize = 16f
            paint.typeface = sans
            paint.color = Color.parseColor("#6E6E77")
            canvas.drawText(ampm, pad + timeW / 2f, y + rowH / 2f + 20f, paint)
        }

        // Cells
        WEEK_DAYS.forEachIndexed { cIdx, (day, _) ->
            val x = pad + timeW + gap + cIdx * (colW + gap)
            val dayEntries = data.allEntriesFor(day)
            SLOTS.forEachIndexed { rIdx, slot ->
                if (dayEntries.any { slot > it.start && slot < it.end }) return@forEachIndexed
                val match = dayEntries.firstOrNull { it.start.toInt() == slot }
                val span = if (match != null) max(1, (match.end - match.start).roundToInt()) else 1
                val y = gy + dayHdrH + gap + rIdx * (rowH + gap)
                val h = span * rowH + (span - 1) * gap

                if (match != null && match.isClass) {
                    val info = data.subjectOrFallback(match.subj.orEmpty())
                    val (room, faculty) = match.roomAndFaculty()
                    drawRoundRect(canvas, x, y, colW, h, 20f, Color.parseColor("#1B1C20"), paint)

                    // Subtle left dot indicator for Lab vs Lecture
                    val dotColor = if (match.type == "P") "#E10600" else "#A0A0A8"
                    paint.color = Color.parseColor(dotColor)
                    canvas.drawCircle(x + 22f, y + 26f, 6f, paint)

                    paint.textAlign = Paint.Align.LEFT
                    paint.color = Color.parseColor("#A0A0A8")
                    paint.typeface = sansBold
                    paint.textSize = 16f
                    val tag = if (span > 1) "${match.typeLabel.uppercase()} · ${span}H" else match.typeLabel.uppercase()
                    canvas.drawText(tag, x + 36f, y + 32f, paint)

                    paint.color = Color.parseColor("#F2F2F2")
                    paint.typeface = serif
                    paint.textSize = if (span > 1) 34f else 28f
                    canvas.drawText(info.short, x + 18f, y + (if (span > 1) h / 2f + 8f else 70f), paint)

                    paint.color = Color.parseColor("#A0A0A8")
                    paint.typeface = sans
                    paint.textSize = 16f
                    val vText = listOf(room, faculty).filter { it.isNotBlank() }.joinToString(" · ")
                    canvas.drawText(vText.take(24), x + 18f, y + (if (span > 1) h / 2f + 36f else 95f), paint)
                } else if (match != null && !match.isClass) {
                    drawRoundRect(canvas, x, y, colW, h, 20f, Color.parseColor("#111216"), paint)
                    paint.textAlign = Paint.Align.CENTER
                    paint.color = Color.parseColor("#6E6E77")
                    paint.typeface = doto
                    paint.textSize = 18f
                    canvas.drawText((match.label ?: "BREAK").uppercase(), x + colW / 2f, y + h / 2f + 6f, paint)
                } else {
                    drawRoundRect(canvas, x, y, colW, h, 20f, Color.parseColor("#0B0B0E"), paint)
                }
            }
        }

        // Subject Key
        val ky = gy + gridH + 28f
        drawRoundRect(canvas, pad, ky, gridW, keyH, 22f, Color.parseColor("#1B1C20"), paint)
        paint.textAlign = Paint.Align.LEFT
        paint.color = Color.parseColor("#A0A0A8")
        paint.typeface = doto
        paint.textSize = 20f
        canvas.drawText("SUBJECT KEY", pad + 28f, ky + 40f, paint)

        val colWidth = (gridW - 56f) / keyCols
        entries.forEachIndexed { idx, (_, info) ->
            val col = idx / keyRows
            val row = idx % keyRows
            val tx = pad + 28f + col * colWidth
            val ty = ky + 78f + row * 38f
            paint.color = Color.parseColor("#F2F2F2")
            paint.typeface = sansBold
            paint.textSize = 19f
            canvas.drawText(info.short, tx, ty, paint)
            paint.color = Color.parseColor("#A0A0A8")
            paint.typeface = sans
            paint.textSize = 18f
            canvas.drawText("${info.full} (${info.code})", tx + 150f, ty, paint)
        }

        return bitmap
    }

    private fun drawRoundRect(
        canvas: Canvas,
        x: Float,
        y: Float,
        w: Float,
        h: Float,
        r: Float,
        color: Int,
        paint: Paint
    ) {
        paint.style = Paint.Style.FILL
        paint.color = color
        canvas.drawRoundRect(RectF(x, y, x + w, y + h), r, r, paint)
    }
}
