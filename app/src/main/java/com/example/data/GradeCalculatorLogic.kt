package com.example.data

import java.util.Locale
import kotlin.math.floor
import kotlin.random.Random

object GradeCalculatorLogic {

  data class NormalizedResult(
    val text: String,
    val wasClamped: Boolean,
  )

  data class SubjectCalculation(
    val average: Double,
    val totalPoints: Double,
    val isPassing: Boolean,
    val hasInput: Boolean,
  )

  fun normalizeAndClamp(raw: String, maxScore: Double): NormalizedResult {
    if (raw.isEmpty()) return NormalizedResult("", false)

    val builder = StringBuilder()
    var hasDot = false
    for (ch in raw) {
      val mapped =
        when (ch) {
          in '٠'..'٩' -> ('0' + (ch - '٠'))
          in '۰'..'۹' -> ('0' + (ch - '۰'))
          ',', '،', '٫' -> '.'
          else -> ch
        }
      if (mapped in '0'..'9') {
        builder.append(mapped)
      } else if (mapped == '.' && !hasDot) {
        if (builder.isEmpty()) builder.append('0')
        builder.append('.')
        hasDot = true
      }
    }

    var cleaned = builder.toString()
    if (cleaned.isEmpty()) return NormalizedResult("", false)

    // Keep at most 2 fractional digits
    val dotIndex = cleaned.indexOf('.')
    if (dotIndex != -1 && cleaned.length - dotIndex - 1 > 2) {
      cleaned = cleaned.substring(0, dotIndex + 3)
    }

    val numeric = cleaned.toDoubleOrNull()
    if (numeric != null && numeric > maxScore) {
      val maxText =
        if (maxScore % 1.0 == 0.0) maxScore.toInt().toString() else formatScore(maxScore)
      return NormalizedResult(maxText, true)
    }

    return NormalizedResult(cleaned, false)
  }

  fun calculateSubject(
    cycle: EducationCycle,
    coeff: Int,
    input: SubjectGradeInput,
  ): SubjectCalculation {
    val evalVal = input.eval.toDoubleOrNull()
    val examVal = input.exam.toDoubleOrNull()

    val avg =
      if (cycle == EducationCycle.PRIMARY) {
        val e = evalVal ?: 0.0
        val ex = examVal ?: 0.0
        (e + ex) / 2.0
      } else {
        val test1Val = input.test1.toDoubleOrNull()
        val test2Val = input.test2.toDoubleOrNull()
        val e = evalVal ?: 0.0
        val ex = examVal ?: 0.0
        val testsAvg =
          when {
            test1Val != null && test2Val != null -> (test1Val + test2Val) / 2.0
            test1Val != null -> test1Val
            test2Val != null -> test2Val
            else -> 0.0
          }
        (e + testsAvg + (ex * 2.0)) / 4.0
      }

    val hasInput = input.hasAnyValue
    return SubjectCalculation(
      average = avg,
      totalPoints = avg * coeff,
      isPassing = avg >= cycle.passScore,
      hasInput = hasInput,
    )
  }

  fun determineMention(
    average: Double,
    maxScore: Double,
    hasAnyInput: Boolean,
  ): MentionTier {
    if (!hasAnyInput) return MentionTier.WAITING
    val ratio = if (maxScore > 0) average / maxScore else 0.0
    return when {
      ratio >= 0.8 -> MentionTier.EXCELLENCE
      ratio >= 0.7 -> MentionTier.VERY_GOOD
      ratio >= 0.6 -> MentionTier.GOOD
      ratio >= 0.5 -> MentionTier.PASS
      else -> MentionTier.FAIL
    }
  }

  fun generateDemoInput(cycle: EducationCycle, random: Random = Random.Default): SubjectGradeInput {
    fun randGrade(): String {
      val value =
        if (cycle.maxScore == 10.0) {
          (floor(random.nextDouble() * 14.0) + 24.0) / 4.0
        } else {
          (floor(random.nextDouble() * 15.0) + 22.0) / 2.0
        }
      return formatScore(value)
    }

    return SubjectGradeInput(
      eval = randGrade(),
      test1 = if (cycle == EducationCycle.PRIMARY) "" else randGrade(),
      test2 = "",
      exam = randGrade(),
    )
  }

  fun formatScore(value: Double): String = String.format(Locale.US, "%.2f", value)

  fun buildGradeInsights(
    cycle: EducationCycle,
    finalAverage: Double,
    mentionTier: MentionTier,
    subjects: List<SubjectPerformanceSummary>,
    enteredCount: Int,
    hasAnyInput: Boolean,
  ): GradeInsights {
    val totalCount = subjects.size
    val missingCount = (totalCount - enteredCount).coerceAtLeast(0)

    if (!hasAnyInput) {
      return GradeInsights(
        summaryHeadline = "في انتظار إدخال النقاط",
        milestoneHint = "أدخل نقاط المواد أعلاه لحساب معدلك الفصلي وعرض التحليل المفصل.",
        passingSubjectsCount = 0,
        failingSubjectsCount = 0,
        missingSubjectsCount = totalCount,
        weakSubjectsHint = null,
        strongestSubjectHint = null,
        missingSubjectsHint = null,
        percentageText = "0.0%",
        ratioFloat = 0f,
      )
    }

    val ratio = if (cycle.maxScore > 0.0) (finalAverage / cycle.maxScore).coerceIn(0.0, 1.0) else 0.0
    val percentageText = String.format(Locale.US, "%.1f%%", ratio * 100.0)

    var passingCount = 0
    var failingCount = 0
    var strongest: SubjectPerformanceSummary? = null

    for (sub in subjects) {
      if (!sub.hasInput) continue
      if (sub.isPassing) {
        passingCount++
      } else {
        failingCount++
      }
      if (strongest == null || sub.average > strongest.average) {
        strongest = sub
      }
    }

    val weakSubjects =
      subjects
        .asSequence()
        .filter { it.hasInput && !it.isPassing }
        .sortedByDescending { (cycle.passScore - it.average) * it.coeff }
        .take(2)
        .toList()

    val weakSubjectsHint =
      if (weakSubjects.isNotEmpty()) {
        weakSubjects.joinToString("، ") { "${it.name} (${it.formattedAverage} • ×${it.coeff})" }
      } else {
        null
      }

    val strongestSubjectHint =
      if (strongest != null && strongest.isPassing) {
        "${strongest.name} (${strongest.formattedAverage})"
      } else {
        null
      }

    val missingSubjectsHint =
      if (missingCount > 0) {
        when (missingCount) {
          1 -> "توجد مادة واحدة غير مدخلة وتُحتسب مؤقتاً كـ 0 في المعدل العام."
          2 -> "توجد مادتان غير مدخلتين وتُحتسبان مؤقتاً كـ 0 في المعدل العام."
          else -> "توجد $missingCount مواد غير مدخلة وتُحتسب مؤقتاً كـ 0 في المعدل العام."
        }
      } else {
        null
      }

    val (headline, milestoneHint) =
      when (mentionTier) {
        MentionTier.EXCELLENCE -> {
          val threshold = cycle.maxScore * 0.8
          val margin = (finalAverage - threshold).coerceAtLeast(0.0)
          "أداء متفوق واستثنائي" to
            "تجاوزت عتبة الامتياز (${formatScore(threshold)}) بفارق +${formatScore(margin)} نقطة."
        }
        MentionTier.VERY_GOOD -> {
          val nextTarget = cycle.maxScore * 0.8
          val need = (nextTarget - finalAverage).coerceAtLeast(0.01)
          "أداء متميز وقريب من الامتياز" to
            "يفصلك ${formatScore(need)} نقطة فقط لبلوغ مرتبة الامتياز (${formatScore(nextTarget)})."
        }
        MentionTier.GOOD -> {
          val nextTarget = cycle.maxScore * 0.7
          val need = (nextTarget - finalAverage).coerceAtLeast(0.01)
          "أداء جيد ومستقر" to
            "يفصلك ${formatScore(need)} نقطة عن تقدير «جيد جداً» (${formatScore(nextTarget)})."
        }
        MentionTier.PASS -> {
          val nextTarget = cycle.maxScore * 0.6
          val need = (nextTarget - finalAverage).coerceAtLeast(0.01)
          val margin = (finalAverage - cycle.passScore).coerceAtLeast(0.0)
          "ناجح فوق عتبة المعدل" to
            "أنت أعلى من عتبة النجاح بـ +${formatScore(margin)} نقطة، ويفصلك ${formatScore(need)} عن «جيد»."
        }
        MentionTier.FAIL -> {
          val need = (cycle.passScore - finalAverage).coerceAtLeast(0.01)
          "دون عتبة النجاح المطلوبة" to
            "تحتاج إلى ${formatScore(need)} نقطة إضافية لبلوغ عتبة النجاح (${formatScore(cycle.passScore)})."
        }
        MentionTier.WAITING ->
          "في انتظار إدخال النقاط" to
            "أدخل نقاط المواد أعلاه لحساب معدلك الفصلي وعرض التحليل المفصل."
      }

    return GradeInsights(
      summaryHeadline = headline,
      milestoneHint = milestoneHint,
      passingSubjectsCount = passingCount,
      failingSubjectsCount = failingCount,
      missingSubjectsCount = missingCount,
      weakSubjectsHint = weakSubjectsHint,
      strongestSubjectHint = strongestSubjectHint,
      missingSubjectsHint = missingSubjectsHint,
      percentageText = percentageText,
      ratioFloat = ratio.toFloat(),
    )
  }
}
