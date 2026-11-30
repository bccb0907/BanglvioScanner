package com.banglvio.scanner

import android.app.Activity
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import java.io.File
import java.io.FileOutputStream

class MainActivity : AppCompatActivity() {

    private lateinit var tvStatus: TextView

    private val scannerLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val scanResult = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
            scanResult?.pages?.forEachIndexed { index, page ->
                saveUriToAppDir(page.imageUri, "Banglvio_Scan_${System.currentTimeMillis()}_$index.jpg")
            }
            scanResult?.pdf?.let { pdf ->
                val savedPdf = saveUriToAppDir(pdf.uri, "Banglvio_Doc_${System.currentTimeMillis()}.pdf")
                updateStatus("স্ক্যান সম্পন্ন! সেভ হয়েছে: ${savedPdf.name}")
            }
        }
    }

    private val multiImagePicker = registerForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val outPdf = ImageToPdfConverter.convertImagesToPdf(
                this,
                uris,
                "Banglvio_Images_${System.currentTimeMillis()}.pdf"
            )
            updateStatus("PDF তৈরি হয়েছে: ${outPdf.name}")
        }
    }

    private val wordPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val tempDocx = saveUriToAppDir(it, "temp_doc.docx")
            val pdfFile = OfficeToPdfConverter.wordToPdf(
                this,
                tempDocx,
                "Banglvio_Word_${System.currentTimeMillis()}.pdf"
            )
            tempDocx.delete()
            updateStatus("Word to PDF সম্পন্ন: ${pdfFile.name}")
        }
    }

    private val excelPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val tempXlsx = saveUriToAppDir(it, "temp_sheet.xlsx")
            val pdfFile = OfficeToPdfConverter.excelToPdf(
                this,
                tempXlsx,
                "Banglvio_Excel_${System.currentTimeMillis()}.pdf"
            )
            tempXlsx.delete()
            updateStatus("Excel to PDF সম্পন্ন: ${pdfFile.name}")
        }
    }

    private val pdfPicker = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val tempPdf = saveUriToAppDir(it, "temp_input.pdf")
            val jpgFiles = PdfToImageConverter.convertPdfToJpg(this, tempPdf)
            tempPdf.delete()
            updateStatus("PDF to JPG সম্পন্ন! মোট পেজ: ${jpgFiles.size}")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvStatus = findViewById(R.id.tvStatus)

        val options = GmsDocumentScannerOptions.Builder()
            .setGalleryImportAllowed(true)
            .setPageLimit(50)
            .setResultFormats(
                GmsDocumentScannerOptions.RESULT_FORMAT_JPEG,
                GmsDocumentScannerOptions.RESULT_FORMAT_PDF
            )
            .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
            .build()

        val scanner = GmsDocumentScanning.getClient(options)

        findViewById<Button>(R.id.btnScan).setOnClickListener {
            scanner.getStartScanIntent(this)
                .addOnSuccessListener { intentSender ->
                    scannerLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                }
                .addOnFailureListener {
                    updateStatus("স্ক্যানার ত্রুটি: ${it.message}")
                }
        }

        findViewById<Button>(R.id.btnImgToPdf).setOnClickListener {
            multiImagePicker.launch("image/*")
        }

        findViewById<Button>(R.id.btnWordToPdf).setOnClickListener {
            wordPicker.launch("application/vnd.openxmlformats-officedocument.wordprocessingml.document")
        }

        findViewById<Button>(R.id.btnExcelToPdf).setOnClickListener {
            excelPicker.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
        }

        findViewById<Button>(R.id.btnPdfToJpg).setOnClickListener {
            pdfPicker.launch("application/pdf")
        }
    }

    private fun saveUriToAppDir(uri: Uri, fileName: String): File {
        val outputFile = File(getExternalFilesDir(null), fileName)
        contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(outputFile).use { output ->
                input.copyTo(output)
            }
        }
        return outputFile
    }

    private fun updateStatus(message: String) {
        tvStatus.text = "Status: $message"
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}
