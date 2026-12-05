package com.example.domain

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.preferences.AppLanguage
import com.example.data.preferences.SalarySettings
import com.example.ui.i18n.AppStrings
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object PayslipPdfExporter {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f

    fun writePayslipPdf(
        context: Context,
        summary: MonthlySummary,
        settings: SalarySettings,
        outputStream: OutputStream
    ) {
        val strings = AppStrings.forLanguage(settings.language)
        val baseTypeface = loadTypeface(context, settings.language)
        val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)
        val monoTypeface = ResourcesCompat.getFont(context, R.font.jetbrains_mono) ?: Typeface.MONOSPACE
        val monoBold = Typeface.create(monoTypeface, Typeface.BOLD)

        val document = PdfDocument()
        var pageNumber = 1
        var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
        var canvas = page.canvas
        var y = 0f

        val slateDark = Color.parseColor("#0F172A")
        val slateMid = Color.parseColor("#334155")
        val slateLight = Color.parseColor("#64748B")
        val borderGray = Color.parseColor("#E2E8F0")
        val surfaceBg = Color.parseColor("#F8FAFC")
        val emerald = Color.parseColor("#059669")
        val emeraldLight = Color.parseColor("#ECFDF5")
        val rose = Color.parseColor("#E11D48")
        val amber = Color.parseColor("#D97706")

        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f
            color = borderGray
        }

        // Header banner
        fillPaint.color = slateDark
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 112f, fillPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = boldTypeface
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            textSize = 11f
            typeface = baseTypeface
        }
        canvas.drawText(strings.pdfTitle, MARGIN, 44f, titlePaint)
        val monthLabel = DateTimeUtils.formatMonthLabel(summary.monthKey, settings.language)
        canvas.drawText("${strings.pdfPeriod}: $monthLabel", MARGIN, 66f, subtitlePaint)

        val profileParts = listOfNotNull(
            settings.employeeName.takeIf { it.isNotBlank() },
            settings.workplaceName.takeIf { it.isNotBlank() }
        )
        if (profileParts.isNotEmpty()) {
            canvas.drawText(profileParts.joinToString("  •  "), MARGIN, 86f, subtitlePaint)
        } else {
            val generatedDate = DateTimeUtils.formatDateBadge(DateTimeUtils.todayDateKey(), settings.language)
            canvas.drawText("${strings.pdfGenerated}: $generatedDate", MARGIN, 86f, subtitlePaint)
        }

        // Net salary highlight badge on right of header
        val netBox = RectF(PAGE_WIDTH - MARGIN - 180f, 24f, PAGE_WIDTH - MARGIN, 88f)
        fillPaint.color = emerald
        canvas.drawRoundRect(netBox, 10f, 10f, fillPaint)
        val badgeLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D1FAE5")
            textSize = 9.5f
            typeface = baseTypeface
        }
        val badgeAmountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 18f
            typeface = monoBold
        }
        canvas.drawText(strings.netPayable, netBox.left + 14f, netBox.top + 24f, badgeLabelPaint)
        canvas.drawText(
            DateTimeUtils.formatCurrency(summary.netPayableSalary, settings.currencySymbol),
            netBox.left + 14f,
            netBox.top + 50f,
            badgeAmountPaint
        )

        y = 132f

        // Summary Ledger Box
        val summaryCard = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 148f)
        fillPaint.color = surfaceBg
        canvas.drawRoundRect(summaryCard, 10f, 10f, fillPaint)
        canvas.drawRoundRect(summaryCard, 10f, 10f, strokePaint)

        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slateLight
            textSize = 10f
            typeface = baseTypeface
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slateDark
            textSize = 11.5f
            typeface = monoBold
        }
        val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slateDark
            textSize = 12.5f
            typeface = boldTypeface
        }

        val col1X = MARGIN + 16f
        val col2X = MARGIN + 190f
        val col3X = MARGIN + 364f
        var rowY = y + 24f

        drawMetric(canvas, col1X, rowY, strings.hourlyRate, "${settings.currencySymbol}${formatCleanNumber(settings.hourlyRate)}/h", labelPaint, valuePaint)
        drawMetric(canvas, col2X, rowY, strings.standardHoursShort, "${formatCleanNumber(settings.standardDailyHours)}h (${formatCleanNumber(settings.overtimeMultiplier)}x OT)", labelPaint, valuePaint)
        drawMetric(canvas, col3X, rowY, strings.daysWorked, "${summary.daysWorked} (${strings.paidLeaveShort}: ${summary.paidLeaveDays})", labelPaint, valuePaint)

        rowY += 44f
        drawMetric(canvas, col1X, rowY, strings.totalWorkedHours, DateTimeUtils.formatDurationHm(summary.totalWorkedMillis, settings.language), labelPaint, valuePaint)
        drawMetric(canvas, col2X, rowY, strings.regularPay, DateTimeUtils.formatCurrency(summary.regularPay, settings.currencySymbol), labelPaint, valuePaint)
        drawMetric(canvas, col3X, rowY, strings.overtimePay, DateTimeUtils.formatCurrency(summary.overtimePay, settings.currencySymbol), labelPaint, valuePaint)

        rowY += 44f
        drawMetric(canvas, col1X, rowY, strings.paidLeavePay, DateTimeUtils.formatCurrency(summary.paidLeavePay, settings.currencySymbol), labelPaint, valuePaint)
        drawMetric(canvas, col2X, rowY, strings.bonusAllowance, DateTimeUtils.formatCurrency(summary.bonusAmount, settings.currencySymbol), labelPaint, valuePaint)
        val advancePaint = Paint(valuePaint).apply { color = if (summary.advanceAmount > 0) rose else slateDark }
        drawMetric(canvas, col3X, rowY, strings.advanceDeduction, "-${DateTimeUtils.formatCurrency(summary.advanceAmount, settings.currencySymbol)}", labelPaint, advancePaint)

        y = summaryCard.bottom + 24f

        // Table Section Title
        canvas.drawText(strings.dailyAttendanceLog, MARGIN, y, sectionPaint)
        y += 14f

        fun drawTableHeader(targetCanvas: Canvas, topY: Float): Float {
            val headerRect = RectF(MARGIN, topY, PAGE_WIDTH - MARGIN, topY + 24f)
            fillPaint.color = slateDark
            targetCanvas.drawRoundRect(headerRect, 6f, 6f, fillPaint)
            val thPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 9.5f
                typeface = boldTypeface
            }
            targetCanvas.drawText(strings.colDate, MARGIN + 10f, topY + 15.5f, thPaint)
            targetCanvas.drawText(strings.colShifts, MARGIN + 112f, topY + 15.5f, thPaint)
            targetCanvas.drawText(strings.colDuration, MARGIN + 340f, topY + 15.5f, thPaint)
            targetCanvas.drawText(strings.colPay, PAGE_WIDTH - MARGIN - 75f, topY + 15.5f, thPaint)
            return topY + 30f
        }

        y = drawTableHeader(canvas, y)

        val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slateMid
            textSize = 9.5f
            typeface = baseTypeface
        }
        val cellMonoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = slateDark
            textSize = 9.5f
            typeface = monoTypeface
        }
        val cellPayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald
            textSize = 9.5f
            typeface = monoBold
        }

        val orderedDays = summary.days.sortedBy { it.dateKey }
        if (orderedDays.isEmpty()) {
            canvas.drawText(strings.noRecordsMonth, MARGIN + 10f, y + 18f, labelPaint)
        } else {
            orderedDays.forEachIndexed { idx, day ->
                if (y > PAGE_HEIGHT - 72f) {
                    drawFooter(canvas, pageNumber, strings.appTitle, labelPaint)
                    document.finishPage(page)
                    pageNumber++
                    page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                    canvas = page.canvas
                    y = 36f
                    y = drawTableHeader(canvas, y)
                }

                val rowHeight = 26f
                if (idx % 2 == 0) {
                    fillPaint.color = surfaceBg
                    canvas.drawRect(MARGIN, y - 4f, PAGE_WIDTH - MARGIN, y + rowHeight - 4f, fillPaint)
                }

                val dateLabel = DateTimeUtils.formatShortDayDate(day.dateKey, settings.language)
                val shiftDesc = buildString {
                    if (day.shifts.isNotEmpty()) {
                        append(
                            day.shifts.joinToString(", ") { shift ->
                                val outText = shift.clockOutMillis?.let { DateTimeUtils.formatTime(it) } ?: strings.liveBadge
                                "${DateTimeUtils.formatTime(shift.clockInMillis)}-$outText"
                            }
                        )
                    }
                    if (day.hasPaidLeave) {
                        if (isNotEmpty()) append(" + ")
                        append(strings.paidLeaveShort)
                    }
                }
                val truncatedShifts = if (shiftDesc.length > 38) shiftDesc.take(35) + "..." else shiftDesc
                val durText = if (day.totalWorkedMillis > 0L) {
                    val base = DateTimeUtils.formatDurationHm(day.totalWorkedMillis, settings.language)
                    if (day.overtimeHours > 0.01) "$base (OT)" else base
                } else {
                    strings.paidLeaveShort
                }

                canvas.drawText(dateLabel, MARGIN + 10f, y + 12f, cellTextPaint)
                canvas.drawText(truncatedShifts, MARGIN + 112f, y + 12f, cellTextPaint)
                val durPaint = if (day.hasPaidLeave && day.shifts.isEmpty()) {
                    Paint(cellTextPaint).apply { color = amber; typeface = boldTypeface }
                } else cellMonoPaint
                canvas.drawText(durText, MARGIN + 340f, y + 12f, durPaint)
                canvas.drawText(
                    DateTimeUtils.formatCurrency(day.totalDayEarnings, settings.currencySymbol),
                    PAGE_WIDTH - MARGIN - 75f,
                    y + 12f,
                    cellPayPaint
                )

                canvas.drawLine(MARGIN, y + rowHeight - 4f, PAGE_WIDTH - MARGIN, y + rowHeight - 4f, strokePaint)
                y += rowHeight
            }
        }

        // Totals bar at end of table
        if (y + 44f > PAGE_HEIGHT - 54f) {
            drawFooter(canvas, pageNumber, strings.appTitle, labelPaint)
            document.finishPage(page)
            pageNumber++
            page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            canvas = page.canvas
            y = 48f
        } else {
            y += 12f
        }
        val totalBar = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 34f)
        fillPaint.color = emeraldLight
        canvas.drawRoundRect(totalBar, 8f, 8f, fillPaint)
        canvas.drawText(strings.netPayable, totalBar.left + 14f, totalBar.top + 21f, sectionPaint)
        val netRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = emerald
            textSize = 14f
            typeface = monoBold
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(
            DateTimeUtils.formatCurrency(summary.netPayableSalary, settings.currencySymbol),
            totalBar.right - 14f,
            totalBar.top + 22f,
            netRightPaint
        )

        drawFooter(canvas, pageNumber, strings.appTitle, labelPaint)
        document.finishPage(page)

        try {
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    fun exportToShareableCacheUri(
        context: Context,
        summary: MonthlySummary,
        settings: SalarySettings
    ): Uri {
        val dir = File(context.cacheDir, "pdfs").apply { if (!exists()) mkdirs() }
        val file = File(dir, "SalarySlip_${summary.monthKey}.pdf")
        FileOutputStream(file).use { out ->
            writePayslipPdf(context, summary, settings, out)
        }
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun drawMetric(
        canvas: Canvas,
        x: Float,
        y: Float,
        label: String,
        value: String,
        labelPaint: Paint,
        valuePaint: Paint
    ) {
        canvas.drawText(label, x, y, labelPaint)
        canvas.drawText(value, x, y + 16f, valuePaint)
    }

    private fun drawFooter(canvas: Canvas, pageNumber: Int, appName: String, paint: Paint) {
        canvas.drawText(
            "$appName  •  Page $pageNumber",
            MARGIN,
            PAGE_HEIGHT - 22f,
            paint
        )
    }

    private fun loadTypeface(context: Context, language: AppLanguage): Typeface {
        val resId = when (language) {
            AppLanguage.BN -> R.font.noto_sans_bengali
            AppLanguage.EN -> R.font.plus_jakarta_sans
        }
        return ResourcesCompat.getFont(context, resId) ?: Typeface.SANS_SERIF
    }

    private fun formatCleanNumber(value: Double): String {
        return if (value == value.toLong().toDouble()) value.toLong().toString()
        else String.format(java.util.Locale.US, "%.2f", value)
    }
}
