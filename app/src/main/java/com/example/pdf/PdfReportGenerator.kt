package com.example.pdf

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.data.DecodedDtc
import com.example.data.DtcSeverity
import com.example.obd.LiveTelemetry
import com.example.obd.VehicleProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class PdfReportPayload(
    val vehicleProfile: VehicleProfile,
    val connectionSummaryUk: String,
    val dtcs: List<DecodedDtc>,
    val telemetry: LiveTelemetry,
    val notesUk: String = "",
    val dtcNotes: Map<String, String> = emptyMap(),
    val createdAtMillis: Long = System.currentTimeMillis()
)

object PdfReportGenerator {

    private const val PAGE_WIDTH = 595 // A4 in points
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 36f
    private const val CONTENT_WIDTH = PAGE_WIDTH - MARGIN * 2

    fun suggestedFileName(payload: PdfReportPayload): String {
        val fmt = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US)
        val stamp = fmt.format(Date(payload.createdAtMillis))
        return "RogueDiag_${payload.vehicleProfile.generation.code}_$stamp.pdf"
    }

    suspend fun generateToCacheUri(context: Context, payload: PdfReportPayload): Uri =
        withContext(Dispatchers.IO) {
            val dir = File(context.cacheDir, "reports").apply { mkdirs() }
            val file = File(dir, suggestedFileName(payload))
            FileOutputStream(file).use { out ->
                renderPdf(payload, out)
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }

    suspend fun generateToUri(context: Context, targetUri: Uri, payload: PdfReportPayload) =
        withContext(Dispatchers.IO) {
            context.contentResolver.openOutputStream(targetUri)?.use { out ->
                renderPdf(payload, out)
            } ?: throw IllegalStateException("Не вдалося відкрити файл для збереження PDF")
        }

    private fun renderPdf(payload: PdfReportPayload, outputStream: OutputStream) {
        val document = PdfDocument()
        val dateFmt = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.forLanguageTag("uk"))
        val formattedDate = dateFmt.format(Date(payload.createdAtMillis))

        val navyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B1324") }
        val cyanPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0284C7") }
        val crimsonPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#DC2626") }
        val amberPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D97706") }
        val greenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#059669") }
        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F4F7FB") }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val titleWhitePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 20f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val subtitleWhitePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#BAE6FD")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val sectionHeaderPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 13f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val codeBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 12f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val bodyBoldPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 9.8f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val mutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#64748B")
            textSize = 8.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }

        var pageNumber = 1
        var currentPage = document.startPage(
            PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
        )
        var canvas = currentPage.canvas
        var y = 0f

        fun drawFooter(c: Canvas, num: Int) {
            c.drawLine(MARGIN, PAGE_HEIGHT - 36f, PAGE_WIDTH - MARGIN, PAGE_HEIGHT - 36f, borderPaint)
            c.drawText(
                "RogueDiag • Діагностичний звіт Nissan Rogue • $formattedDate",
                MARGIN,
                PAGE_HEIGHT - 20f,
                mutedPaint
            )
            val pageLabel = "Стор. $num"
            val w = mutedPaint.measureText(pageLabel)
            c.drawText(pageLabel, PAGE_WIDTH - MARGIN - w, PAGE_HEIGHT - 20f, mutedPaint)
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - 52f) {
                drawFooter(canvas, pageNumber)
                document.finishPage(currentPage)
                pageNumber++
                currentPage = document.startPage(
                    PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                )
                canvas = currentPage.canvas
                y = MARGIN
            }
        }

        // 1. Header Banner
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 92f, navyPaint)
        canvas.drawRect(0f, 88f, PAGE_WIDTH.toFloat(), 92f, cyanPaint)
        canvas.drawText("RogueDiag — Звіт діагностики OBD-II", MARGIN, 38f, titleWhitePaint)
        canvas.drawText(
            "${payload.vehicleProfile.generation.titleUk} (${payload.vehicleProfile.generation.years})  •  Дата: $formattedDate",
            MARGIN,
            58f,
            subtitleWhitePaint
        )
        canvas.drawText(
            "Джерело: ${payload.connectionSummaryUk}",
            MARGIN,
            74f,
            subtitleWhitePaint
        )
        y = 110f

        // 2. Vehicle Info Card
        val vehicleBox = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 66f)
        canvas.drawRoundRect(vehicleBox, 8f, 8f, cardBgPaint)
        canvas.drawRoundRect(vehicleBox, 8f, 8f, borderPaint)
        val vp = payload.vehicleProfile
        val col2X = MARGIN + CONTENT_WIDTH * 0.52f
        canvas.drawText("Автомобіль: ${vp.generation.titleUk}", MARGIN + 12f, y + 20f, bodyBoldPaint)
        canvas.drawText("Двигун: ${vp.generation.enginesUk}", MARGIN + 12f, y + 36f, bodyPaint)
        canvas.drawText("Трансмісія: ${vp.generation.transmissionUk}", MARGIN + 12f, y + 52f, bodyPaint)
        canvas.drawText("Рік: ${vp.year.ifBlank { "Не вказано" }}", col2X, y + 20f, bodyPaint)
        canvas.drawText("VIN: ${vp.vin.ifBlank { "Не зчитано" }}", col2X, y + 36f, bodyPaint)
        canvas.drawText(
            "Пробіг: ${if (vp.mileageKm.isNotBlank()) "${vp.mileageKm} км" else "Не вказано"}",
            col2X,
            y + 52f,
            bodyPaint
        )
        y += 80f

        // 3. Summary KPI Strip
        val criticalCount = payload.dtcs.count { it.definition.severity == DtcSeverity.CRITICAL }
        val warningCount = payload.dtcs.count { it.definition.severity == DtcSeverity.WARNING }
        val infoCount = payload.dtcs.count { it.definition.severity == DtcSeverity.INFO }
        val pillWidth = (CONTENT_WIDTH - 24f) / 4f
        val kpis = listOf(
            Triple("Всього кодів", payload.dtcs.size.toString(), cyanPaint),
            Triple("Критичні", criticalCount.toString(), crimsonPaint),
            Triple("Середні", warningCount.toString(), amberPaint),
            Triple("Інфо", infoCount.toString(), greenPaint)
        )
        kpis.forEachIndexed { idx, (label, value, accent) ->
            val left = MARGIN + idx * (pillWidth + 8f)
            val rect = RectF(left, y, left + pillWidth, y + 48f)
            canvas.drawRoundRect(rect, 8f, 8f, cardBgPaint)
            canvas.drawRoundRect(rect, 8f, 8f, borderPaint)
            canvas.drawRect(left + 1f, y + 8f, left + 5f, y + 40f, accent)
            val valuePaint = TextPaint(bodyBoldPaint).apply { textSize = 15f; color = accent.color }
            canvas.drawText(value, left + 14f, y + 24f, valuePaint)
            canvas.drawText(label, left + 14f, y + 39f, mutedPaint)
        }
        y += 64f

        // 4. Live ECU Telemetry (if captured)
        if (payload.telemetry.hasAnyReading) {
            ensureSpace(58f)
            canvas.drawText("Показники ЕБУ на момент сканування", MARGIN, y + 12f, sectionHeaderPaint)
            y += 20f
            val metrics = buildList {
                payload.telemetry.batteryVoltage?.let { add("АКБ: ${"%.1f".format(Locale.US, it)} В") }
                payload.telemetry.engineRpm?.let { add("Оберти: $it об/хв") }
                payload.telemetry.coolantTempC?.let { add("ОЖ: $it °C") }
                payload.telemetry.engineLoadPct?.let { add("Навантаження: $it%") }
                payload.telemetry.throttlePct?.let { add("Дросель: $it%") }
            }.joinToString("   •   ")
            val mBox = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 28f)
            canvas.drawRoundRect(mBox, 6f, 6f, cardBgPaint)
            canvas.drawRoundRect(mBox, 6f, 6f, borderPaint)
            canvas.drawText(metrics, MARGIN + 12f, y + 18f, bodyPaint)
            y += 42f
        }

        // 5. Detailed Fault Codes Section
        ensureSpace(34f)
        canvas.drawText("Детальна розшифровка кодів помилок (DTC)", MARGIN, y + 12f, sectionHeaderPaint)
        y += 24f

        if (payload.dtcs.isEmpty()) {
            val okBox = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 50f)
            canvas.drawRoundRect(okBox, 8f, 8f, cardBgPaint)
            canvas.drawRoundRect(okBox, 8f, 8f, borderPaint)
            canvas.drawText(
                "Активних або збережених помилок у пам'яті ЕБУ не виявлено.",
                MARGIN + 14f,
                y + 22f,
                bodyBoldPaint
            )
            canvas.drawText(
                "Усі перевірені електронні системи Nissan Rogue працюють у штатному режимі.",
                MARGIN + 14f,
                y + 38f,
                bodyPaint
            )
            y += 64f
        } else {
            val innerWidth = (CONTENT_WIDTH - 24f).toInt()
            payload.dtcs.forEach { item ->
                val def = item.definition
                val sevPaint = when (def.severity) {
                    DtcSeverity.CRITICAL -> crimsonPaint
                    DtcSeverity.WARNING -> amberPaint
                    DtcSeverity.INFO -> cyanPaint
                }

                val titleLayout = buildStaticLayout(def.titleUk, bodyBoldPaint, innerWidth - 82)
                val metaText = "${def.category.labelUk}  •  ${def.ecuModuleUk}  •  Статус: ${item.status.labelUk}  •  Безпека руху: ${def.driveability.labelUk}"
                val metaLayout = buildStaticLayout(metaText, mutedPaint, innerWidth)
                val explainLayout = buildStaticLayout(
                    "Пояснення: ${def.plainExplanationUk}",
                    bodyPaint,
                    innerWidth
                )
                val causesLayout = buildStaticLayout(
                    "Ймовірні причини (Nissan Rogue): " + def.rogueCausesUk.joinToString("; "),
                    bodyPaint,
                    innerWidth
                )
                val stepsLayout = buildStaticLayout(
                    "Рекомендації: " + def.recommendedStepsUk.joinToString("; "),
                    bodyPaint,
                    innerWidth
                )
                val userDtcNote = payload.dtcNotes[def.code]?.takeIf { it.isNotBlank() }
                val userNoteLayout = userDtcNote?.let {
                    buildStaticLayout("Нотатка власника: $it", bodyBoldPaint, innerWidth)
                }

                val headerBlockH = maxOf(26f, titleLayout.height.toFloat() + 4f)
                val cardHeight = 14f + headerBlockH + 6f +
                    metaLayout.height + 8f +
                    explainLayout.height + 6f +
                    causesLayout.height + 6f +
                    stepsLayout.height +
                    (if (userNoteLayout != null) userNoteLayout.height + 6f else 0f) + 14f

                ensureSpace(cardHeight + 10f)

                val cardRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + cardHeight)
                canvas.drawRoundRect(cardRect, 8f, 8f, cardBgPaint)
                canvas.drawRoundRect(cardRect, 8f, 8f, borderPaint)

                // DTC Code Badge
                val badgeRect = RectF(MARGIN + 12f, y + 12f, MARGIN + 82f, y + 34f)
                canvas.drawRoundRect(badgeRect, 6f, 6f, sevPaint)
                val codeW = codeBoldPaint.measureText(def.code)
                canvas.drawText(
                    def.code,
                    badgeRect.centerX() - codeW / 2f,
                    badgeRect.top + 15f,
                    codeBoldPaint
                )

                // Title beside badge
                var cursorY = y + 13f
                canvas.save()
                canvas.translate(MARGIN + 92f, cursorY)
                titleLayout.draw(canvas)
                canvas.restore()

                cursorY = y + 14f + headerBlockH + 6f
                drawLayout(canvas, metaLayout, MARGIN + 12f, cursorY)
                cursorY += metaLayout.height + 8f

                drawLayout(canvas, explainLayout, MARGIN + 12f, cursorY)
                cursorY += explainLayout.height + 6f

                drawLayout(canvas, causesLayout, MARGIN + 12f, cursorY)
                cursorY += causesLayout.height + 6f

                drawLayout(canvas, stepsLayout, MARGIN + 12f, cursorY)
                if (userNoteLayout != null) {
                    cursorY += stepsLayout.height + 6f
                    drawLayout(canvas, userNoteLayout, MARGIN + 12f, cursorY)
                }

                y += cardHeight + 10f
            }
        }

        if (payload.notesUk.isNotBlank()) {
            val innerW = (CONTENT_WIDTH - 24f).toInt()
            val noteLayout = buildStaticLayout(payload.notesUk, bodyPaint, innerW)
            val noteBoxH = 26f + noteLayout.height + 12f
            ensureSpace(noteBoxH + 12f)
            val nRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + noteBoxH)
            canvas.drawRoundRect(nRect, 8f, 8f, cardBgPaint)
            canvas.drawRoundRect(nRect, 8f, 8f, borderPaint)
            canvas.drawText("Коментар до діагностики", MARGIN + 12f, y + 18f, bodyBoldPaint)
            drawLayout(canvas, noteLayout, MARGIN + 12f, y + 26f)
            y += noteBoxH + 10f
        }

        drawFooter(canvas, pageNumber)
        document.finishPage(currentPage)
        document.writeTo(outputStream)
        document.close()
    }

    private fun buildStaticLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        return StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width.coerceAtLeast(50))
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.0f)
            .setIncludePad(false)
            .build()
    }

    private fun drawLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }
}
