package com.harmony.smarttaskplanner.pdf

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.harmony.smarttaskplanner.data.db.entity.ExpenseEntity
import com.harmony.smarttaskplanner.data.repo.MonthlySummary
import com.harmony.smarttaskplanner.util.DateTimeUtils

object PdfRenderer {
    fun buildMonthly(summary: MonthlySummary, monthStartMillis: Long): PdfDocument {
        val doc = PdfDocument()

        val pageWidth = 595 // A4 @ 72dpi
        val pageHeight = 842
        val margin = 36

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.BLACK
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.DKGRAY
            textSize = 11f
        }

        val lines = mutableListOf<Line>()
        lines += Line("Smart Task & Monthly Planner", Style.TITLE)
        lines += Line(DateTimeUtils.formatDate(monthStartMillis, "MMMM yyyy"), Style.SUBTITLE)
        lines += Line("", Style.TEXT)
        lines += Line("Budget: ${fmt(summary.budget)}", Style.HEADER)
        lines += Line("Total expenses: ${fmt(summary.totalExpenses)}", Style.HEADER)
        lines += Line("", Style.TEXT)
        lines += Line("Category totals", Style.HEADER)
        summary.categoryTotals.forEach { (k, v) ->
            lines += Line("- $k: ${fmt(v)}", Style.TEXT)
        }
        lines += Line("", Style.TEXT)
        lines += Line("Event-wise expenses", Style.HEADER)
        summary.eventExpenses.forEach { row ->
            val date = DateTimeUtils.formatDate(row.event.eventDayMillis, "dd MMM")
            lines += Line("$date • ${row.event.name} • ${fmt(row.total)}", Style.TEXT)
            val ex = row.expense
            if (ex != null) {
                lines += Line("   Food ${fmt(ex.food)} | Travel ${fmt(ex.travel)} | Accommodation ${fmt(ex.accommodation)}", Style.SMALL)
                lines += Line("   Shopping ${fmt(ex.shopping)} | Others ${fmt(ex.others)}", Style.SMALL)
            } else {
                lines += Line("   (no expenses saved)", Style.SMALL)
            }
        }

        var pageNumber = 1
        var y = margin
        var page = newPage(doc, pageWidth, pageHeight, pageNumber)
        var canvas = page.canvas

        fun drawLine(line: Line) {
            val (paint, extraGap) = when (line.style) {
                Style.TITLE -> titlePaint to 14
                Style.SUBTITLE -> headerPaint to 10
                Style.HEADER -> headerPaint to 8
                Style.SMALL -> textPaint to 2
                Style.TEXT -> textPaint to 6
            }
            val lineHeight = (paint.textSize + extraGap).toInt()
            if (y + lineHeight > pageHeight - margin) {
                doc.finishPage(page)
                pageNumber += 1
                page = newPage(doc, pageWidth, pageHeight, pageNumber)
                canvas = page.canvas
                y = margin
            }
            if (line.text.isNotEmpty()) {
                drawWrappedText(canvas, line.text, margin.toFloat(), y.toFloat(), pageWidth - margin * 2, paint)
            }
            y += lineHeight
        }

        lines.forEach { drawLine(it) }
        doc.finishPage(page)
        return doc
    }

    private fun newPage(doc: PdfDocument, w: Int, h: Int, pageNumber: Int): PdfDocument.Page {
        val info = PdfDocument.PageInfo.Builder(w, h, pageNumber).create()
        return doc.startPage(info)
    }

    private fun drawWrappedText(canvas: Canvas, text: String, x: Float, y: Float, maxWidth: Int, paint: Paint) {
        var yy = y
        val words = text.split(" ")
        var line = ""
        for (word in words) {
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) <= maxWidth) {
                line = candidate
            } else {
                canvas.drawText(line, x, yy, paint)
                yy += paint.textSize + 4
                line = word
            }
        }
        if (line.isNotEmpty()) canvas.drawText(line, x, yy, paint)
    }

    private fun fmt(v: Double): String {
        val rounded = kotlin.math.round(v * 100.0) / 100.0
        return if (rounded == 0.0) "0" else rounded.toString()
    }

    private data class Line(val text: String, val style: Style)

    private enum class Style {
        TITLE,
        SUBTITLE,
        HEADER,
        TEXT,
        SMALL,
    }
}

