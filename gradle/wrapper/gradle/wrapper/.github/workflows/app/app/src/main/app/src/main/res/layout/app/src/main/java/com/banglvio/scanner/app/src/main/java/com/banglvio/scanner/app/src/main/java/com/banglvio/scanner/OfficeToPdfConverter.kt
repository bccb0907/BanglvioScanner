package com.banglvio.scanner

import android.content.Context
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import org.apache.poi.xssf.usermodel.XSSFWorkbook
import org.apache.poi.xwpf.usermodel.XWPFDocument
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object OfficeToPdfConverter {

    fun wordToPdf(context: Context, docxFile: File, outputPdfName: String): File {
        val fis = FileInputStream(docxFile)
        val document = XWPFDocument(fis)
        val textBuilder = StringBuilder()

        for (paragraph in document.paragraphs) {
            textBuilder.append(paragraph.text).append("\n\n")
        }
        document.close()
        fis.close()

        return generatePdfFromText(context, textBuilder.toString(), outputPdfName)
    }

    fun excelToPdf(context: Context, xlsxFile: File, outputPdfName: String): File {
        val fis = FileInputStream(xlsxFile)
        val workbook = XSSFWorkbook(fis)
        val sheet = workbook.getSheetAt(0)
        val textBuilder = StringBuilder()

        for (row in sheet) {
            for (cell in row) {
                textBuilder.append(cell.toString()).append("  |  ")
            }
            textBuilder.append("\n-----------------------------------\n")
        }
        workbook.close()
        fis.close()

        return generatePdfFromText(context, textBuilder.toString(), outputPdfName)
    }

    private fun generatePdfFromText(context: Context, content: String, fileName: String): File {
        val pdfDocument = PdfDocument()
        val paint = Paint().apply { textSize = 12f }

        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        var yPosition = 50f
        val lines = content.split("\n")

        for (line in lines) {
            if (yPosition > 800f) {
                pdfDocument.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(595, 842, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                yPosition = 50f
            }
            canvas.drawText(line, 40f, yPosition, paint)
            yPosition += 20f
        }

        pdfDocument.finishPage(page)
        val outFile = File(context.getExternalFilesDir(null), fileName)
        FileOutputStream(outFile).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()
        return outFile
    }
}
