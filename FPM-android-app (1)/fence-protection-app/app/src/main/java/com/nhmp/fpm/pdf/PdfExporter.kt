package com.nhmp.fpm.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.nhmp.fpm.R
import java.io.File
import java.io.FileOutputStream

/**
 * Print-ready official documents (FPM.md §2B). Renders plain-text documents
 * to multi-page A4 PDFs and shares them via a FileProvider.
 */
object PdfExporter {

    private const val PAGE_W = 595   // A4 @72dpi
    private const val PAGE_H = 842
    private const val MARGIN = 42

    fun toPdf(context: Context, title: String, body: String): File {
        val titlePaint = Paint().apply {
            textSize = 15f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            textSize = 10.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
            isAntiAlias = true
        }

        val lines = wrapLines(body, bodyPaint, PAGE_W - 2 * MARGIN)
        val lineHeight = bodyPaint.textSize * 1.4f

        // Official NHMP crest for the document header (first page)
        val crest: Bitmap? = try {
            BitmapFactory.decodeResource(context.resources, R.drawable.nhmp_crest)
        } catch (_: Exception) { null }

        val doc = PdfDocument()
        var pageNumber = 1
        var idx = 0
        while (idx < lines.size) {
            val info = PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, pageNumber).create()
            val page = doc.startPage(info)
            val canvas = page.canvas
            var y = MARGIN.toFloat()

            canvas.drawText(title, MARGIN.toFloat(), y, titlePaint)
            if (pageNumber == 1 && crest != null) {
                val scaled = Bitmap.createScaledBitmap(crest, 64, 64, true)
                canvas.drawBitmap(scaled, (PAGE_W - MARGIN - 64).toFloat(), MARGIN - 24f, null)
                y += 22f // keep body text clear of the crest
            }
            y += 26f

            while (idx < lines.size && y < PAGE_H - MARGIN) {
                canvas.drawText(lines[idx], MARGIN.toFloat(), y, bodyPaint)
                y += lineHeight
                idx++
            }
            canvas.drawText(
                "Page $pageNumber",
                (PAGE_W - MARGIN - 60).toFloat(), (PAGE_H - 24).toFloat(), bodyPaint
            )
            doc.finishPage(page)
            pageNumber++
        }

        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, "SEW_Sector_Report_${System.currentTimeMillis()}.pdf")
        FileOutputStream(file).use { doc.writeTo(it) }
        doc.close()
        return file
    }

    fun sharePdf(context: Context, file: File) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "SEW Sector Report")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, "Share Sector Report")
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    private fun wrapLines(text: String, paint: Paint, maxWidth: Int): List<String> {
        val out = mutableListOf<String>()
        for (para in text.split('\n')) {
            if (para.isBlank()) { out.add(""); continue }
            val line = StringBuilder()
            for (word in para.split(' ')) {
                val candidate = if (line.isEmpty()) word else "${line} $word"
                if (paint.measureText(candidate) <= maxWidth.toFloat()) {
                    line.setLength(0); line.append(candidate)
                } else {
                    out.add(line.toString())
                    line.setLength(0); line.append(word)
                }
            }
            out.add(line.toString())
        }
        return out
    }
}
