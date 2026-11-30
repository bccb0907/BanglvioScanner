package com.banglvio.scanner

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object ImageToPdfConverter {
    fun convertImagesToPdf(context: Context, uris: List<Uri>, outputName: String): File {
        val pdfDocument = PdfDocument()

        uris.forEachIndexed { index, uri ->
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                val bitmap = BitmapFactory.decodeStream(inputStream) ?: return@forEachIndexed
                val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, index + 1).create()
                val page = pdfDocument.startPage(pageInfo)
                page.canvas.drawBitmap(bitmap, null, Rect(0, 0, bitmap.width, bitmap.height), null)
                pdfDocument.finishPage(page)
                bitmap.recycle()
            }
        }

        val outFile = File(context.getExternalFilesDir(null), outputName)
        FileOutputStream(outFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        return outFile
    }
}
