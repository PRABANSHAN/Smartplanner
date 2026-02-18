package com.harmony.smarttaskplanner.pdf

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresPermission
import com.harmony.smarttaskplanner.data.repo.MonthlySummary
import com.harmony.smarttaskplanner.util.DateTimeUtils
import java.io.File
import java.io.FileOutputStream

class MonthlyPdfExporter {
    fun export(context: Context, summary: MonthlySummary, monthStartMillis: Long): Uri? {
        val doc = PdfRenderer.buildMonthly(summary, monthStartMillis)
        val fileName = "smart-planner-${DateTimeUtils.formatDate(monthStartMillis, "yyyy-MM")}.pdf"

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveViaMediaStore(context, doc, fileName)
        } else {
            @Suppress("DEPRECATION")
            saveToLegacyDownloads(context, doc, fileName)
        }
    }

    private fun saveViaMediaStore(context: Context, doc: android.graphics.pdf.PdfDocument, fileName: String): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, fileName)
            put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + File.separator + "SmartPlanner")
        }

        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return null
        resolver.openOutputStream(uri)?.use { out ->
            doc.writeTo(out)
        }
        doc.close()
        return uri
    }

    @RequiresPermission(android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
    private fun saveToLegacyDownloads(context: Context, doc: android.graphics.pdf.PdfDocument, fileName: String): Uri? {
        @Suppress("DEPRECATION")
        val downloads = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
        val dir = File(downloads, "SmartPlanner")
        if (!dir.exists()) dir.mkdirs()
        val file = File(dir, fileName)
        FileOutputStream(file).use { out -> doc.writeTo(out) }
        doc.close()
        return Uri.fromFile(file)
    }
}

