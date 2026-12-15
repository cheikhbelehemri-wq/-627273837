package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.TextPaint
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.CalculatorUiState
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object ReportExporter {

  private fun loadTajawalTypeface(context: Context): Typeface =
    runCatching { ResourcesCompat.getFont(context, R.font.tajawal) }.getOrNull() ?: Typeface.DEFAULT

  private fun exportDir(context: Context): File =
    File(context.cacheDir, "exports").apply { mkdirs() }

  suspend fun exportReportAsPng(
    context: Context,
    state: CalculatorUiState,
  ): Uri =
    withContext(Dispatchers.IO) {
      val typeface = loadTajawalTypeface(context)
      val width = 1080
      val rowHeight = 64
      val baseHeight = 620
      val subjectsCount = state.activeSubjects.size
      val height = (baseHeight + (subjectsCount * rowHeight) + 220).coerceAtLeast(1100)

      val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
      val canvas = Canvas(bitmap)
      canvas.drawColor(Color.parseColor("#F4F6FB"))

      val headerPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#1E1B4B")
        }
      canvas.drawRoundRect(RectF(36f, 36f, width - 36f, 290f), 36f, 36f, headerPaint)

      val titlePaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = Typeface.create(typeface, Typeface.BOLD)
          color = Color.WHITE
          textSize = 44f
          textAlign = Paint.Align.CENTER
        }
      val subTitlePaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = typeface
          color = Color.parseColor("#C7D2FE")
          textSize = 28f
          textAlign = Paint.Align.CENTER
        }
      canvas.drawText("كشف نقاط التلميذ — ${state.currentTrimester.displayName}", width / 2f, 118f, titlePaint)
      canvas.drawText("${state.currentCycle.displayName} • ${state.currentLevel.name}", width / 2f, 174f, subTitlePaint)
      val dateStr = SimpleDateFormat("yyyy/MM/dd", Locale.US).format(Date())
      canvas.drawText("تاريخ التصدير: $dateStr", width / 2f, 226f, subTitlePaint)

      // Result highlight card
      val isPassing = state.finalAverage >= state.currentCycle.passScore && state.hasAnyInput
      val accentColor =
        when {
          !state.hasAnyInput -> Color.parseColor("#4F46E5")
          isPassing -> Color.parseColor("#059669")
          else -> Color.parseColor("#E11D48")
        }

      val cardPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.WHITE
        }
      val borderPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#DCE3F0")
          style = Paint.Style.STROKE
          strokeWidth = 3f
        }
      val summaryRect = RectF(36f, 320f, width - 36f, 520f)
      canvas.drawRoundRect(summaryRect, 32f, 32f, cardPaint)
      canvas.drawRoundRect(summaryRect, 32f, 32f, borderPaint)

      val avgPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = Typeface.create(typeface, Typeface.BOLD)
          color = accentColor
          textSize = 68f
          textAlign = Paint.Align.CENTER
        }
      val mentionPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = Typeface.create(typeface, Typeface.BOLD)
          color = Color.parseColor("#0F172A")
          textSize = 30f
          textAlign = Paint.Align.CENTER
        }
      val metaPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = typeface
          color = Color.parseColor("#475569")
          textSize = 25f
          textAlign = Paint.Align.CENTER
        }

      canvas.drawText("${state.formattedFinalAverage} / ${state.maxScoreInt}", width / 2f, 405f, avgPaint)
      canvas.drawText(state.mentionTier.fullText, width / 2f, 456f, mentionPaint)
      val bonusSuffix =
        if (state.currentCycle != EducationCycle.PRIMARY && state.projectsBonus.totalBonusPoints > 0.0) {
          "  •  تثمين المشاريع والمطالعة: +${state.projectsBonus.formattedTotalBonus}"
        } else {
          ""
        }
      canvas.drawText(
        "المجموع: ${state.formattedTotalPoints}  •  مجموع المعاملات: ${state.totalCoeff}  •  النسبة: ${state.gradeInsights.percentageText}$bonusSuffix",
        width / 2f,
        498f,
        metaPaint,
      )

      // Subjects Table
      val tableTop = 550f
      val tableBottom = (tableTop + 70f + subjectsCount * rowHeight + 24f)
      val tableRect = RectF(36f, tableTop, width - 36f, tableBottom)
      canvas.drawRoundRect(tableRect, 28f, 28f, cardPaint)
      canvas.drawRoundRect(tableRect, 28f, 28f, borderPaint)

      val colHeaderPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = Typeface.create(typeface, Typeface.BOLD)
          color = Color.parseColor("#312E81")
          textSize = 26f
        }
      val rowTextPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = typeface
          color = Color.parseColor("#0F172A")
          textSize = 25f
        }
      val linePaint =
        Paint().apply {
          color = Color.parseColor("#E2E8F0")
          strokeWidth = 2f
        }

      val yHeader = tableTop + 48f
      colHeaderPaint.textAlign = Paint.Align.RIGHT
      canvas.drawText("المادة الدراسية", width - 72f, yHeader, colHeaderPaint)
      colHeaderPaint.textAlign = Paint.Align.CENTER
      canvas.drawText("المعامل", 410f, yHeader, colHeaderPaint)
      canvas.drawText("المعدل", 260f, yHeader, colHeaderPaint)
      canvas.drawText("المجموع", 115f, yHeader, colHeaderPaint)
      canvas.drawLine(60f, tableTop + 68f, width - 60f, tableTop + 68f, linePaint)

      state.activeSubjects.forEachIndexed { idx, sub ->
        val y = tableTop + 114f + idx * rowHeight
        rowTextPaint.textAlign = Paint.Align.RIGHT
        rowTextPaint.color = Color.parseColor("#0F172A")
        canvas.drawText(sub.definition.name, width - 72f, y, rowTextPaint)

        rowTextPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("×${sub.definition.coeff}", 410f, y, rowTextPaint)

        rowTextPaint.color =
          when {
            !sub.hasInput -> Color.parseColor("#64748B")
            sub.isPassing -> Color.parseColor("#059669")
            else -> Color.parseColor("#E11D48")
          }
        canvas.drawText(sub.formattedAverage, 260f, y, rowTextPaint)
        rowTextPaint.color = Color.parseColor("#334155")
        canvas.drawText(sub.formattedTotalPoints, 115f, y, rowTextPaint)

        if (idx < subjectsCount - 1) {
          canvas.drawLine(64f, y + 20f, width - 64f, y + 20f, linePaint)
        }
      }

      // Insights Footer
      val footerPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = typeface
          color = Color.parseColor("#334155")
          textSize = 25f
          textAlign = Paint.Align.CENTER
        }
      canvas.drawText(state.gradeInsights.milestoneHint, width / 2f, tableBottom + 56f, footerPaint)

      val outFile = File(exportDir(context), "dz_grade_report.png")
      FileOutputStream(outFile).use { fos ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 95, fos)
      }
      bitmap.recycle()

      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }

  suspend fun exportReportAsPdf(
    context: Context,
    state: CalculatorUiState,
  ): Uri =
    withContext(Dispatchers.IO) {
      val typeface = loadTajawalTypeface(context)
      val document = PdfDocument()
      val pageWidth = 595
      val pageHeight = 842
      val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
      val page = document.startPage(pageInfo)
      val canvas = page.canvas

      val headerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1E1B4B") }
      canvas.drawRoundRect(RectF(28f, 28f, pageWidth - 28f, 130f), 16f, 16f, headerBg)

      val headerTitle =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = Typeface.create(typeface, Typeface.BOLD)
          color = Color.WHITE
          textSize = 20f
          textAlign = Paint.Align.CENTER
        }
      val headerSub =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = typeface
          color = Color.parseColor("#C7D2FE")
          textSize = 12.5f
          textAlign = Paint.Align.CENTER
        }
      canvas.drawText("كشف النقاط الرسمي — ${state.currentTrimester.displayName}", pageWidth / 2f, 64f, headerTitle)
      canvas.drawText("${state.currentCycle.displayName} • ${state.currentLevel.name}", pageWidth / 2f, 90f, headerSub)
      val dateStr = SimpleDateFormat("yyyy/MM/dd HH:mm", Locale.US).format(Date())
      canvas.drawText("تاريخ الإصدار: $dateStr", pageWidth / 2f, 112f, headerSub)

      // Result summary box
      val summaryStroke =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = Color.parseColor("#CBD5E1")
          style = Paint.Style.STROKE
          strokeWidth = 1.5f
        }
      val summaryBox = RectF(28f, 146f, pageWidth - 28f, 224f)
      canvas.drawRoundRect(summaryBox, 12f, 12f, summaryStroke)

      val bigScorePaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = Typeface.create(typeface, Typeface.BOLD)
          color = Color.parseColor("#312E81")
          textSize = 24f
          textAlign = Paint.Align.CENTER
        }
      val bodyCenterPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = typeface
          color = Color.parseColor("#1E293B")
          textSize = 12f
          textAlign = Paint.Align.CENTER
        }
      canvas.drawText(
        "المعدل العام: ${state.formattedFinalAverage} / ${state.maxScoreInt} (${state.gradeInsights.percentageText})",
        pageWidth / 2f,
        176f,
        bigScorePaint,
      )
      canvas.drawText(state.mentionTier.fullText, pageWidth / 2f, 198f, bodyCenterPaint)
      canvas.drawText(
        "المجموع العام: ${state.formattedTotalPoints}  •  مجموع المعاملات: ${state.totalCoeff}",
        pageWidth / 2f,
        215f,
        bodyCenterPaint,
      )

      // Table
      var y = 258f
      val thPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = Typeface.create(typeface, Typeface.BOLD)
          color = Color.parseColor("#312E81")
          textSize = 12f
        }
      val tdPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = typeface
          color = Color.parseColor("#0F172A")
          textSize = 11.5f
        }
      val dividerPaint =
        Paint().apply {
          color = Color.parseColor("#E2E8F0")
          strokeWidth = 1f
        }

      thPaint.textAlign = Paint.Align.RIGHT
      canvas.drawText("المادة", pageWidth - 36f, y, thPaint)
      thPaint.textAlign = Paint.Align.CENTER
      canvas.drawText("التقويم", 300f, y, thPaint)
      canvas.drawText("الفروض", 235f, y, thPaint)
      canvas.drawText("الاختبار", 170f, y, thPaint)
      canvas.drawText("المعامل", 115f, y, thPaint)
      canvas.drawText("المعدل", 62f, y, thPaint)
      canvas.drawLine(28f, y + 8f, pageWidth - 28f, y + 8f, dividerPaint)

      y += 28f
      for (sub in state.activeSubjects) {
        if (y > pageHeight - 90f) break
        tdPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(sub.definition.name, pageWidth - 36f, y, tdPaint)

        tdPaint.textAlign = Paint.Align.CENTER
        canvas.drawText(sub.input.eval.ifEmpty { "-" }, 300f, y, tdPaint)
        val testsStr =
          when {
            state.currentCycle == EducationCycle.PRIMARY -> "-"
            sub.input.test1.isNotEmpty() && sub.input.test2.isNotEmpty() -> "${sub.input.test1}/${sub.input.test2}"
            sub.input.test1.isNotEmpty() -> sub.input.test1
            sub.input.test2.isNotEmpty() -> sub.input.test2
            else -> "-"
          }
        canvas.drawText(testsStr, 235f, y, tdPaint)
        canvas.drawText(sub.input.exam.ifEmpty { "-" }, 170f, y, tdPaint)
        canvas.drawText("×${sub.definition.coeff}", 115f, y, tdPaint)
        canvas.drawText(sub.formattedAverage, 62f, y, tdPaint)

        canvas.drawLine(32f, y + 8f, pageWidth - 32f, y + 8f, dividerPaint)
        y += 27f
      }

      // Insights note at bottom
      val notePaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
          this.typeface = typeface
          color = Color.parseColor("#334155")
          textSize = 11.5f
          textAlign = Paint.Align.CENTER
        }
      canvas.drawText(state.gradeInsights.milestoneHint, pageWidth / 2f, (y + 24f).coerceAtMost(pageHeight - 36f), notePaint)

      document.finishPage(page)

      val outFile = File(exportDir(context), "dz_grade_report.pdf")
      FileOutputStream(outFile).use { fos ->
        document.writeTo(fos)
      }
      document.close()

      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
    }
}
