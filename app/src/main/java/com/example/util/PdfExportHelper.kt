package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import com.example.data.model.HealthRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PdfExportHelper {

    private const val PAGE_WIDTH = 595 // A4 standard width in points (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 standard height in points (72 dpi)

    suspend fun generateHealthReportPdf(
        context: Context,
        records: List<HealthRecord>,
        patientName: String = "Pengguna"
    ): File? = withContext(Dispatchers.IO) {
        try {
            val pdfDir = File(context.cacheDir, "reports")
            if (!pdfDir.exists()) pdfDir.mkdirs()

            val fileName = "Laporan_Kesehatan_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.pdf"
            val file = File(pdfDir, fileName)

            val document = PdfDocument()
            val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
            val shortDateFormat = SimpleDateFormat("dd/MM/yy HH:mm", Locale("id", "ID"))

            // Paints
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(30, 41, 59)
                textSize = 9f
                typeface = Typeface.DEFAULT
            }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(0, 105, 92)
                textSize = 15f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(71, 85, 105)
                textSize = 8.5f
            }
            val tableHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 7.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val cellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.rgb(15, 23, 42)
                textSize = 7f
            }
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 0.5f
                color = Color.rgb(203, 213, 225)
            }

            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas

            var yPos = 36f

            // Helper to draw Header
            fun drawHeader(canvas: Canvas) {
                // Header Top Banner Background
                bgPaint.color = Color.rgb(224, 242, 241)
                canvas.drawRoundRect(RectF(24f, 20f, (PAGE_WIDTH - 24).toFloat(), 86f), 8f, 8f, bgPaint)

                // App Title & Header Info
                canvas.drawText("LAPORAN REKAM PARAMETER KESEHATAN", 36f, 44f, titlePaint)
                canvas.drawText("Nama Pasien/Pengguna: $patientName | Total Catatan: ${records.size}", 36f, 60f, subtitlePaint)
                canvas.drawText("Dicetak pada: ${dateFormat.format(Date())}", 36f, 74f, subtitlePaint)

                yPos = 98f
            }

            fun drawReferenceGuide(canvas: Canvas) {
                // Reference Table Box
                bgPaint.color = Color.rgb(248, 250, 252)
                canvas.drawRoundRect(RectF(24f, yPos, (PAGE_WIDTH - 24).toFloat(), yPos + 48f), 6f, 6f, bgPaint)
                canvas.drawRoundRect(RectF(24f, yPos, (PAGE_WIDTH - 24).toFloat(), yPos + 48f), 6f, 6f, strokePaint)

                val refHeaderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(0, 77, 64)
                    textSize = 7.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val refTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.rgb(51, 65, 85)
                    textSize = 6.5f
                }

                canvas.drawText("PANDUAN NILAI RUJUKAN NORMAL MEDIS:", 32f, yPos + 12f, refHeaderPaint)
                canvas.drawText("• Tekanan Darah: <120 / <80 mmHg   • Gula Darah Puasa: 70-99 mg/dL | Sewaktu: <140 mg/dL   • Asam Urat: 3.4 - 7.0 mg/dL", 32f, yPos + 24f, refTextPaint)
                canvas.drawText("• Kolesterol Total: <200 mg/dL   • Trigliserida: <150 mg/dL   • Ureum: 15-45 mg/dL | Kreatinin: 0.6-1.2 mg/dL   • FibroScan: <7.0 kPa", 32f, yPos + 36f, refTextPaint)

                yPos += 58f
            }

            fun drawTableHeader(canvas: Canvas) {
                // Table header background
                bgPaint.color = Color.rgb(0, 121, 107)
                canvas.drawRoundRect(RectF(24f, yPos, (PAGE_WIDTH - 24).toFloat(), yPos + 18f), 3f, 3f, bgPaint)

                // Columns: [No | Waktu | TD | Gula | Asam Urat | Kolesterol | Trigliserida | Ureum | Kreatinin | FibroScan | Catatan]
                canvas.drawText("No", 26f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Waktu", 40f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("TD/Nadi", 100f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Gula", 145f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("A.Urat", 180f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Kol/TG", 215f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("HDL/LDL", 260f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Ur/Cr", 310f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("SGOT/PT", 350f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("FScan", 400f, yPos + 12f, tableHeaderPaint)
                canvas.drawText("Catatan", 440f, yPos + 12f, tableHeaderPaint)

                yPos += 20f
            }

            drawHeader(canvas)
            drawReferenceGuide(canvas)
            drawTableHeader(canvas)

            val rowHeight = 22f

            records.forEachIndexed { index, record ->
                if (yPos + rowHeight > PAGE_HEIGHT - 45f) {
                    // Footer for current page
                    drawFooter(canvas, pageNumber)
                    document.finishPage(page)

                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                    page = document.startPage(pageInfo)
                    canvas = page.canvas
                    yPos = 36f

                    drawHeader(canvas)
                    drawTableHeader(canvas)
                }

                // Row background (zebra striping)
                bgPaint.color = if (index % 2 == 0) Color.WHITE else Color.rgb(241, 245, 249)
                canvas.drawRect(RectF(24f, yPos, (PAGE_WIDTH - 24).toFloat(), yPos + rowHeight), bgPaint)
                canvas.drawRect(RectF(24f, yPos, (PAGE_WIDTH - 24).toFloat(), yPos + rowHeight), strokePaint)

                val eval = HealthEvaluationHelper.evaluateRecord(record)

                // Fill columns
                val numStr = "${index + 1}"
                val dateStr = shortDateFormat.format(Date(record.timestamp))
                val tdStr = if (record.systolic != null && record.diastolic != null) "${record.systolic}/${record.diastolic}" + (if (record.heartRate != null) " (${record.heartRate})" else "") else if (record.heartRate != null) "(${record.heartRate})" else "-"
                val sugarStr = if (record.bloodGlucose != null) "${record.bloodGlucose} (${if (record.bloodGlucoseType == "FASTING") "P" else "S"})" else "-"
                val uricStr = if (record.uricAcid != null) "${record.uricAcid}" else "-"
                val kolTgStr = "${record.totalCholesterol ?: "-"}/${record.triglycerides ?: "-"}"
                val hdlLdlStr = "${record.hdl ?: "-"}/${record.ldl ?: "-"}"
                val urCrStr = "${record.ureumBun ?: "-"}/${record.creatinine ?: "-"}"
                val sgotSgptStr = "${record.sgot ?: "-"}/${record.sgpt ?: "-"}"
                val fibroStr = if (record.fibroScanKpa != null) "${record.fibroScanKpa} kPa" else "-"
                val statusSummary = if (eval.hasAbnormal) "! ${eval.abnormalCount} Abnormal" else "Normal"

                val textY = yPos + 13.5f
                val isBpAbnormal = eval.evaluations.find { it.parameterType.name == "BLOOD_PRESSURE" }?.isAbnormal == true || eval.evaluations.find { it.parameterType.name == "HEART_RATE" }?.isAbnormal == true
                val isGluAbnormal = eval.evaluations.find { it.parameterType.name == "BLOOD_GLUCOSE" }?.isAbnormal == true
                val isUricAbnormal = eval.evaluations.find { it.parameterType.name == "URIC_ACID" }?.isAbnormal == true
                val isCholAbnormal = eval.evaluations.find { it.parameterType.name == "TOTAL_CHOLESTEROL" }?.isAbnormal == true || eval.evaluations.find { it.parameterType.name == "TRIGLYCERIDES" }?.isAbnormal == true
                val isHdlLdlAbnormal = eval.evaluations.find { it.parameterType.name == "HDL" }?.isAbnormal == true || eval.evaluations.find { it.parameterType.name == "LDL" }?.isAbnormal == true
                val isUrCrAbnormal = eval.evaluations.find { it.parameterType.name == "KIDNEY_UREUM" }?.isAbnormal == true || eval.evaluations.find { it.parameterType.name == "KIDNEY_CREATININE" }?.isAbnormal == true
                val isSgotSgptAbnormal = eval.evaluations.find { it.parameterType.name == "SGOT" }?.isAbnormal == true || eval.evaluations.find { it.parameterType.name == "SGPT" }?.isAbnormal == true
                val isFibroAbnormal = eval.evaluations.find { it.parameterType.name == "FIBRO_SCAN" }?.isAbnormal == true
                
                fun getCellPaint(abnormal: Boolean) = Paint(cellPaint).apply {
                    if (abnormal) {
                        color = android.graphics.Color.rgb(185, 28, 28)
                        typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                    }
                }

                canvas.drawText(numStr, 26f, textY, cellPaint)
                canvas.drawText(dateStr, 40f, textY, cellPaint)
                canvas.drawText(tdStr, 100f, textY, getCellPaint(isBpAbnormal))
                canvas.drawText(sugarStr, 145f, textY, getCellPaint(isGluAbnormal))
                canvas.drawText(uricStr, 180f, textY, getCellPaint(isUricAbnormal))
                canvas.drawText(kolTgStr, 215f, textY, getCellPaint(isCholAbnormal))
                canvas.drawText(hdlLdlStr, 260f, textY, getCellPaint(isHdlLdlAbnormal))
                canvas.drawText(urCrStr, 310f, textY, getCellPaint(isUrCrAbnormal))
                canvas.drawText(sgotSgptStr, 350f, textY, getCellPaint(isSgotSgptAbnormal))
                canvas.drawText(fibroStr, 400f, textY, getCellPaint(isFibroAbnormal))

                // Status text with color hint
                val statusPaint = Paint(cellPaint).apply {
                    color = if (eval.hasAbnormal) Color.rgb(185, 28, 28) else Color.rgb(22, 101, 52)
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                }
                val notesText = if (record.notes.isNotBlank()) record.notes else "Status: ${eval.overallStatus.name}"
                if (notesText.length > 30) {
                    val split1 = notesText.substring(0, 30)
                    canvas.drawText(split1 + "...", 440f, textY, Paint(cellPaint).apply { textSize = 7.5f })
                } else {
                    canvas.drawText(notesText, 440f, textY, Paint(cellPaint).apply { textSize = 7.5f })
                }

                yPos += rowHeight
            }

            drawFooter(canvas, pageNumber)
            document.finishPage(page)

            val outStream = FileOutputStream(file)
            document.writeTo(outStream)
            outStream.flush()
            outStream.close()
            document.close()

            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun drawFooter(canvas: Canvas, pageNumber: Int) {
        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.rgb(148, 163, 184)
            textSize = 7f
        }
        val disclaimer = "Dokumen ini dicetak otomatis dari Aplikasi Catatan Kesehatan sebagai arsip pribadi. Konsultasikan selalu hasil uji lab ke dokter berwenang."
        canvas.drawText(disclaimer, 24f, PAGE_HEIGHT - 20f, footerPaint)
        canvas.drawText("Halaman $pageNumber", (PAGE_WIDTH - 64).toFloat(), PAGE_HEIGHT - 20f, footerPaint)
    }

    fun sharePdf(context: Context, pdfFile: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Laporan Rekam Kesehatan")
                putExtra(Intent.EXTRA_TEXT, "Berikut adalah lampiran file PDF Laporan Riwayat Parameter Kesehatan.")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(shareIntent, "Bagikan Laporan PDF via"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun openPdf(context: Context, pdfFile: File) {
        try {
            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(Intent.createChooser(viewIntent, "Buka Laporan PDF dengan"))
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
