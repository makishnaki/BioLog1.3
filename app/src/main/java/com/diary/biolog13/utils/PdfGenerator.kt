package com.diary.biolog13.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.diary.biolog13.data.local.MeasurementEntity
import com.diary.biolog13.data.local.MedicationEntity
import com.diary.biolog13.data.preferences.UserProfile
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.util.Date
import java.util.Locale

object PdfGenerator {

    fun generateAndSharePdf(
        context: Context,
        profile: UserProfile,
        measurements: List<MeasurementEntity>,
        medications: List<MedicationEntity>
    ) {
        val pdfDocument = PdfDocument()
        val pageWidth = 595
        val pageHeight = 842

        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 18f
            isFakeBoldText = true
        }

        val sectionPaint = Paint().apply {
            color = Color.rgb(27, 94, 32)
            textSize = 14f
            isFakeBoldText = true
        }

        val headerPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 12f
            isFakeBoldText = true
        }

        val textPaint = Paint().apply {
            color = Color.BLACK
            textSize = 11f
        }

        val greenTextPaint = Paint().apply {
            color = Color.rgb(27, 94, 32)
            textSize = 11f
            isFakeBoldText = true
        }

        val alertTextPaint = Paint().apply {
            color = Color.rgb(183, 28, 28)
            textSize = 11f
            isFakeBoldText = true
        }

        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val reportDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
        val todayStr = LocalDate.now().toString()

        var pageNumber = 1
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        var yPosition = 45f

        canvas.drawText("Дневник артериального давления (BioLog)", 40f, yPosition, titlePaint)
        yPosition += 22f

        val ageText = if (profile.age.isNotEmpty()) ", Возраст: ${profile.age}" else ""
        canvas.drawText("Пациент: ${profile.nickname}$ageText", 40f, yPosition, headerPaint)
        yPosition += 16f
        canvas.drawText("Дата формирования отчета: $reportDate", 40f, yPosition, headerPaint)
        yPosition += 22f

        if (measurements.size >= 2) {
            canvas.drawText("График динамики давления за период", 40f, yPosition, sectionPaint)
            yPosition += 14f

            val chartLeft = 75f
            val chartTop = yPosition
            val chartWidth = pageWidth - 115f
            val chartHeight = 130f
            val chartBottom = chartTop + chartHeight

            val borderPaint = Paint().apply {
                color = Color.LTGRAY
                style = Paint.Style.STROKE
                strokeWidth = 1f
            }
            canvas.drawRect(chartLeft, chartTop, chartLeft + chartWidth, chartBottom, borderPaint)

            val minVal = 40f
            val maxVal = 220f
            val range = maxVal - minVal

            val labelPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 9f
            }
            canvas.drawText("220", 45f, chartTop + 8f, labelPaint)
            canvas.drawText("140", 45f, chartBottom - ((140f - minVal) / range) * chartHeight + 3f, alertTextPaint.apply { textSize = 9f })
            canvas.drawText("40", 50f, chartBottom, labelPaint)
            alertTextPaint.textSize = 11f

            val dangerY = chartBottom - ((140f - minVal) / range) * chartHeight
            val dangerLinePaint = Paint().apply {
                color = Color.rgb(183, 28, 28)
                strokeWidth = 1.5f
                pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
            }
            canvas.drawLine(chartLeft, dangerY, chartLeft + chartWidth, dangerY, dangerLinePaint)

            val sysLinePaint = Paint().apply {
                color = Color.rgb(27, 94, 32)
                style = Paint.Style.STROKE
                strokeWidth = 2.5f
            }
            val diaLinePaint = Paint().apply {
                color = Color.rgb(0, 77, 64)
                style = Paint.Style.STROKE
                strokeWidth = 2f
            }
            val sysPointPaint = Paint().apply {
                color = Color.rgb(27, 94, 32)
                style = Paint.Style.FILL
            }
            val highPointPaint = Paint().apply {
                color = Color.rgb(183, 28, 28)
                style = Paint.Style.FILL
            }
            val diaPointPaint = Paint().apply {
                color = Color.rgb(0, 77, 64)
                style = Paint.Style.FILL
            }

            val sysPath = Path()
            val diaPath = Path()
            val stepX = chartWidth / (measurements.size - 1).coerceAtLeast(1)

            measurements.forEachIndexed { index, m ->
                val x = chartLeft + index * stepX
                val ySys = chartBottom - ((m.systolic - minVal) / range) * chartHeight
                val yDia = chartBottom - ((m.diastolic - minVal) / range) * chartHeight

                if (index == 0) {
                    sysPath.moveTo(x, ySys)
                    diaPath.moveTo(x, yDia)
                } else {
                    sysPath.lineTo(x, ySys)
                    diaPath.lineTo(x, yDia)
                }

                val ptPaint = if (m.systolic >= 140 || m.diastolic >= 90) highPointPaint else sysPointPaint
                canvas.drawCircle(x, ySys, 3.5f, ptPaint)
                canvas.drawCircle(x, yDia, 3f, diaPointPaint)
            }

            canvas.drawPath(sysPath, sysLinePaint)
            canvas.drawPath(diaPath, diaLinePaint)

            yPosition = chartBottom + 14f
            canvas.drawText("Верхнее АД (зеленая линия)  |  Нижнее АД (бирюзовая)  |  Порог 140 (красный пунктир)", 40f, yPosition, labelPaint)
            yPosition += 22f
        }
        canvas.drawText("Прием лекарств (статус на $reportDate)", 40f, yPosition, sectionPaint)
        yPosition += 16f

        if (medications.isEmpty()) {
            canvas.drawText("Список назначенных лекарств пуст.", 40f, yPosition, textPaint)
            yPosition += 20f
        } else {
            for (med in medications) {
                if (yPosition > pageHeight - 60) {
                    pdfDocument.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    yPosition = 45f
                }

                val timeStr = String.format(Locale.getDefault(), "%02d:%02d", med.hour, med.minute)
                val isTaken = med.lastTakenDate == todayStr
                val statusStr = if (isTaken) "ПРИНЯТО" else "НЕ ПРИНЯТО"
                val statusPaint = if (isTaken) greenTextPaint else alertTextPaint

                canvas.drawText("$timeStr — ${med.name} (${med.dosage})", 40f, yPosition, textPaint)
                canvas.drawText(statusStr, 430f, yPosition, statusPaint)
                yPosition += 18f
            }
            yPosition += 8f
        }

        if (yPosition > pageHeight - 80) {
            pdfDocument.finishPage(page)
            pageNumber++
            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            yPosition = 45f
        }

        canvas.drawText("Журнал замеров давления и пульса", 40f, yPosition, sectionPaint)
        yPosition += 16f

        canvas.drawLine(40f, yPosition, pageWidth - 40f, yPosition, linePaint)
        yPosition += 15f

        canvas.drawText("Дата и время", 40f, yPosition, headerPaint)
        canvas.drawText("АД (мм рт.ст.)", 170f, yPosition, headerPaint)
        canvas.drawText("Пульс", 275f, yPosition, headerPaint)
        canvas.drawText("Состояние и теги", 340f, yPosition, headerPaint)
        yPosition += 8f
        canvas.drawLine(40f, yPosition, pageWidth - 40f, yPosition, linePaint)
        yPosition += 16f

        val moods = listOf("Плохо", "Нормально", "Хорошо")

        for (item in measurements) {
            if (yPosition > pageHeight - 45) {
                pdfDocument.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = pdfDocument.startPage(pageInfo)
                canvas = page.canvas
                yPosition = 45f
            }

            val isHigh = item.systolic >= 140 || item.diastolic >= 90
            val currentPaint = if (isHigh) alertTextPaint else textPaint

            val dateStr = dateFormat.format(Date(item.timestamp))
            val bpStr = "${item.systolic}/${item.diastolic}"
            val pulseStr = "${item.pulse} уд/м"
            val moodStr = moods.getOrElse(item.moodIndex) { "" }
            val contextStr = if (item.tags.isNotEmpty()) "$moodStr (${item.tags})" else moodStr

            canvas.drawText(dateStr, 40f, yPosition, currentPaint)
            canvas.drawText(bpStr, 170f, yPosition, currentPaint)
            canvas.drawText(pulseStr, 275f, yPosition, currentPaint)
            canvas.drawText(contextStr.take(35), 340f, yPosition, currentPaint)

            yPosition += 18f
        }

        pdfDocument.finishPage(page)

        val reportsDir = File(context.cacheDir, "reports")
        reportsDir.mkdirs()
        val file = File(reportsDir, "BioLog_Report_$reportDate.pdf")

        FileOutputStream(file).use { out ->
            pdfDocument.writeTo(out)
        }
        pdfDocument.close()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Отчет о давлении (${profile.nickname})")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(shareIntent, "Отправить отчет врачу")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
