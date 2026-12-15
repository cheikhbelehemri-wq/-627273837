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
    val usesDivisor5: Boolean = false,
    val effectiveCoeff: Int = 1,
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
    primaryMode: PrimaryCalculationMode = PrimaryCalculationMode.CLASSIC_WITH_EVAL,
    supportsTpOral: Boolean = false,
    tpOralEnabled: Boolean = true,
  ): SubjectCalculation {
    val evalVal = input.eval.toDoubleOrNull()
    val examVal = input.exam.toDoubleOrNull()

    return if (cycle == EducationCycle.PRIMARY) {
      if (primaryMode == PrimaryCalculationMode.EXAMS_ONLY) {
        val avg = examVal ?: 0.0
        SubjectCalculation(
          average = avg,
          totalPoints = avg,
          isPassing = avg >= cycle.passScore,
          hasInput = input.exam.isNotBlank() && examVal != null,
          usesDivisor5 = false,
          effectiveCoeff = 1,
        )
      } else {
        val e = evalVal ?: 0.0
        val ex = examVal ?: 0.0
        val avg = (e + ex) / 2.0
        SubjectCalculation(
          average = avg,
          totalPoints = avg * coeff,
          isPassing = avg >= cycle.passScore,
          hasInput = input.eval.isNotBlank() || input.exam.isNotBlank(),
          usesDivisor5 = false,
          effectiveCoeff = coeff,
        )
      }
    } else {
      val test1Val = input.test1.toDoubleOrNull()
      val test2Val = input.test2.toDoubleOrNull()
      val tpVal = if (supportsTpOral && tpOralEnabled) input.tpOrOral.toDoubleOrNull() else null
      val e = evalVal ?: 0.0
      val ex = examVal ?: 0.0
      val testsAvg =
        when {
          test1Val != null && test2Val != null -> (test1Val + test2Val) / 2.0
          test1Val != null -> test1Val
          test2Val != null -> test2Val
          else -> 0.0
        }
      val usesDivisor5 = tpVal != null
      val avg =
        if (usesDivisor5) {
          (e + testsAvg + tpVal!! + (ex * 2.0)) / 5.0
        } else {
          (e + testsAvg + (ex * 2.0)) / 4.0
        }
      SubjectCalculation(
        average = avg,
        totalPoints = avg * coeff,
        isPassing = avg >= cycle.passScore,
        hasInput = input.hasAnyValue,
        usesDivisor5 = usesDivisor5,
        effectiveCoeff = coeff,
      )
    }
  }

  fun calculateProjectsAndReadingBonus(
    enabled: Boolean,
    projectText: String,
    readingText: String,
  ): ProjectAndReadingBonus {
    if (!enabled) {
      return ProjectAndReadingBonus(
        enabled = false,
        projectText = projectText,
        readingText = readingText,
      )
    }
    val pScore = projectText.toDoubleOrNull() ?: 0.0
    val rScore = readingText.toDoubleOrNull() ?: 0.0
    val pBonus = (pScore - 10.0).coerceAtLeast(0.0)
    val rBonus = (rScore - 10.0).coerceAtLeast(0.0)
    val totalBonus = pBonus + rBonus
    return ProjectAndReadingBonus(
      enabled = true,
      projectText = projectText,
      readingText = readingText,
      projectBonus = pBonus,
      readingBonus = rBonus,
      totalBonusPoints = totalBonus,
      formattedProjectBonus = formatScore(pBonus),
      formattedReadingBonus = formatScore(rBonus),
      formattedTotalBonus = formatScore(totalBonus),
    )
  }

  fun determineMention(
    average: Double,
    maxScore: Double,
    hasAnyInput: Boolean,
    cycle: EducationCycle = EducationCycle.SECONDARY,
  ): MentionTier {
    if (!hasAnyInput) return MentionTier.WAITING
    val ratio = if (maxScore > 0) average / maxScore else 0.0
    return if (cycle == EducationCycle.PRIMARY) {
      when {
        ratio >= 0.90 -> MentionTier.EXCELLENCE
        ratio >= 0.80 -> MentionTier.VERY_GOOD
        ratio >= 0.70 -> MentionTier.GOOD
        ratio >= 0.60 -> MentionTier.FAIR
        ratio >= 0.50 -> MentionTier.PASS
        else -> MentionTier.FAIL
      }
    } else {
      when {
        ratio >= 0.80 -> MentionTier.EXCELLENCE
        ratio >= 0.70 -> MentionTier.VERY_GOOD
        ratio >= 0.60 -> MentionTier.GOOD
        ratio >= 0.50 -> MentionTier.PASS
        else -> MentionTier.FAIL
      }
    }
  }

  fun generateDemoInput(
    cycle: EducationCycle,
    supportsTpOral: Boolean = false,
    tpOralEnabled: Boolean = true,
    random: Random = Random.Default,
  ): SubjectGradeInput {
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
      eval = if (cycle == EducationCycle.PRIMARY) randGrade() else randGrade(),
      test1 = if (cycle == EducationCycle.PRIMARY) "" else randGrade(),
      test2 = "",
      tpOrOral = if (cycle != EducationCycle.PRIMARY && supportsTpOral && tpOralEnabled) randGrade() else "",
      exam = randGrade(),
    )
  }

  fun formatScore(value: Double): String = String.format(Locale.US, "%.2f", value)

  fun buildGradeInsights(
    cycle: EducationCycle,
    finalAverage: Double,
    mentionTier: MentionTier,
    subjects: List<SubjectPerformanceSummary>,
    totalCoeff: Int,
    totalPoints: Double,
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
        rescueDeltaHint = null,
        topBoostSubjects = emptyList(),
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

    val stepDelta = if (cycle == EducationCycle.PRIMARY) 1.0 else 2.0
    val topBoostSubjects =
      if (totalCoeff > 0) {
        subjects
          .asSequence()
          .filter { it.average < cycle.maxScore - 0.5 }
          .sortedByDescending { (cycle.maxScore - it.average) * it.coeff }
          .take(3)
          .map { sub ->
            val maxHeadroom = (cycle.maxScore - sub.average).coerceAtLeast(0.0)
            val effectiveStep = minOf(stepDelta, maxHeadroom)
            val gainPerStep = (effectiveStep * sub.coeff) / totalCoeff
            val maxPossibleGain = (maxHeadroom * sub.coeff) / totalCoeff
            val stepLabel = if (cycle == EducationCycle.PRIMARY) "+1" else "+2"
            SubjectBoostSuggestion(
              subjectId = sub.id,
              subjectName = sub.name,
              coeff = sub.coeff,
              currentFormattedAvg = sub.formattedAverage,
              gainPerTwoPointsText = "رفعها $stepLabel يضيف +${formatScore(gainPerStep)} للمعدل",
              maxPossibleGainText = "أقصى دعم: +${formatScore(maxPossibleGain)}",
            )
          }
          .toList()
      } else {
        emptyList()
      }

    val rescueDeltaHint =
      if (totalCoeff > 0 && finalAverage < cycle.passScore) {
        val pointsNeeded = ((cycle.passScore * totalCoeff) - totalPoints).coerceAtLeast(0.01)
        val avgDeficit = (cycle.passScore - finalAverage).coerceAtLeast(0.01)
        val rescueFloor = if (cycle == EducationCycle.PRIMARY) 4.5 else 9.0
        if (finalAverage >= rescueFloor) {
          "منطقة الإنقاذ القريبة: يفصلك ${formatScore(avgDeficit)} فقط (${formatScore(pointsNeeded)} نقطة إجمالية) لبلوغ عتبة النجاح."
        } else {
          "تحتاج إلى ${formatScore(pointsNeeded)} نقطة إضافية في المجموع العام لبلوغ عتبة النجاح (${formatScore(cycle.passScore)})."
        }
      } else {
        null
      }

    val (headline, milestoneHint) =
      if (cycle == EducationCycle.PRIMARY) {
        when (mentionTier) {
          MentionTier.EXCELLENCE -> {
            val margin = (finalAverage - 9.0).coerceAtLeast(0.0)
            "أداء ممتاز ومتفوق جداً" to
              "تجاوزت عتبة الامتياز (9.00) بفارق +${formatScore(margin)} نقطة."
          }
          MentionTier.VERY_GOOD -> {
            val need = (9.0 - finalAverage).coerceAtLeast(0.01)
            "أداء جيد جداً ومميز" to
              "يفصلك ${formatScore(need)} نقطة فقط عن مرتبة «ممتاز» (9.00)."
          }
          MentionTier.GOOD -> {
            val need = (8.0 - finalAverage).coerceAtLeast(0.01)
            "أداء جيد ومستقر" to
              "يفصلك ${formatScore(need)} نقطة لبلوغ تقدير «جيد جداً» (8.00)."
          }
          MentionTier.FAIR -> {
            val need = (7.0 - finalAverage).coerceAtLeast(0.01)
            "مستوى حسن ومشجع" to
              "يفصلك ${formatScore(need)} نقطة لبلوغ تقدير «جيد» (7.00)."
          }
          MentionTier.PASS -> {
            val need = (6.0 - finalAverage).coerceAtLeast(0.01)
            val margin = (finalAverage - 5.0).coerceAtLeast(0.0)
            "ناجح فوق عتبة المعدل" to
              "أنت أعلى من عتبة النجاح بـ +${formatScore(margin)}، ويفصلك ${formatScore(need)} عن «حسن» (6.00)."
          }
          MentionTier.FAIL -> {
            val need = (5.0 - finalAverage).coerceAtLeast(0.01)
            "دون عتبة النجاح المطلوبة" to
              "تحتاج إلى ${formatScore(need)} نقطة إضافية لبلوغ عتبة الانتقال (5.00)."
          }
          MentionTier.WAITING ->
            "في انتظار إدخال النقاط" to
              "أدخل نقاط المواد أعلاه لحساب معدلك الفصلي وعرض التحليل المفصل."
        }
      } else {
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
          MentionTier.FAIR, MentionTier.PASS -> {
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
      rescueDeltaHint = rescueDeltaHint,
      topBoostSubjects = topBoostSubjects,
      percentageText = percentageText,
      ratioFloat = ratio.toFloat(),
    )
  }

  fun calculateAnnualSummary(
    cycle: EducationCycle,
    trimesterResults: Map<Trimester, Pair<Double, Boolean>>,
  ): AnnualSummary {
    val entries =
      Trimester.entries.map { trimester ->
        val (avg, hasInput) = trimesterResults[trimester] ?: (0.0 to false)
        val ratio = if (hasInput && cycle.maxScore > 0.0) (avg / cycle.maxScore).toFloat().coerceIn(0f, 1f) else 0f
        TrimesterAverageEntry(
          trimester = trimester,
          average = avg,
          formattedAverage = formatScore(avg),
          ratioFloat = ratio,
          hasInput = hasInput,
          isPassing = hasInput && avg >= cycle.passScore,
          mentionTier = determineMention(avg, cycle.maxScore, hasInput, cycle),
        )
      }

    val entered = entries.filter { it.hasInput }
    val enteredCount = entered.size
    val annualAvg = if (enteredCount > 0) entered.sumOf { it.average } / enteredCount else 0.0
    val hasAny = enteredCount > 0
    val trendDelta =
      if (enteredCount >= 2) {
        entered.last().average - entered[entered.lastIndex - 1].average
      } else {
        null
      }
    val trendText =
      when {
        trendDelta == null -> ""
        trendDelta > 0.005 -> "تحسن بمقدار +${formatScore(trendDelta)} مقارنة بالفصل السابق"
        trendDelta < -0.005 -> "تراجع بمقدار ${formatScore(trendDelta)} مقارنة بالفصل السابق"
        else -> "استقرار تام في المعدل مقارنة بالفصل السابق"
      }

    val rescueSummaryText =
      when {
        !hasAny -> ""
        annualAvg >= cycle.passScore ->
          "مقبول للانتقال بفارق +${formatScore(annualAvg - cycle.passScore)} فوق عتبة القبول."
        enteredCount < 3 -> {
          val remainingCount = 3 - enteredCount
          val neededInRemaining = ((cycle.passScore * 3.0) - entered.sumOf { it.average }) / remainingCount
          if (neededInRemaining <= cycle.maxScore) {
            "لبلوغ معدل الانتقال السنوي (${formatScore(cycle.passScore)}) تحتاج إلى معدل ${formatScore(neededInRemaining.coerceAtLeast(0.0))} في الفصول المتبقية."
          } else {
            "بلوغ ${formatScore(cycle.passScore)} سنوياً يتجاوز العلامة الكاملة في الفصول المتبقية، تبقى فرص الإنقاذ حسب المواد الأساسية."
          }
        }
        annualAvg >= (cycle.passScore - 1.0) ->
          "قريب من عتبة الانتقال بفارق ${formatScore(cycle.passScore - annualAvg)} (ضمن نطاق الإنقاذ المحتمل من مجلس القسم)."
        else ->
          "الفارق عن معدل الانتقال السنوي هو ${formatScore(cycle.passScore - annualAvg)} نقطة."
      }

    return AnnualSummary(
      entries = entries,
      enteredTrimestersCount = enteredCount,
      annualAverage = annualAvg,
      formattedAnnualAverage = formatScore(annualAvg),
      isPassing = hasAny && annualAvg >= cycle.passScore,
      mentionTier = determineMention(annualAvg, cycle.maxScore, hasAny, cycle),
      trendDelta = trendDelta,
      trendText = trendText,
      rescueSummaryText = rescueSummaryText,
    )
  }

  data class TargetExamSubjectInput(
    val definition: SubjectDefinition,
    val input: SubjectGradeInput,
  )

  fun calculateTargetExamPlan(
    cycle: EducationCycle,
    targetAverage: Double,
    subjects: List<TargetExamSubjectInput>,
    primaryMode: PrimaryCalculationMode = PrimaryCalculationMode.CLASSIC_WITH_EVAL,
    tpOralEnabled: Boolean = true,
    bonusPoints: Double = 0.0,
  ): TargetExamPlan {
    val clampedTarget = targetAverage.coerceIn(0.0, cycle.maxScore)
    var totalCoeff = 0
    var fixedPoints = 0.0
    var remainingBasePoints = 0.0
    var remainingExamWeight = 0.0

    val subjectNeeds = ArrayList<TargetExamSubjectNeed>(subjects.size)

    for (item in subjects) {
      val effCoeff =
        if (cycle == EducationCycle.PRIMARY && primaryMode == PrimaryCalculationMode.EXAMS_ONLY) {
          1
        } else {
          item.definition.coeff
        }
      totalCoeff += effCoeff

      val evalVal = item.input.eval.toDoubleOrNull() ?: 0.0
      val test1Val = item.input.test1.toDoubleOrNull()
      val test2Val = item.input.test2.toDoubleOrNull()
      val tpVal =
        if (item.definition.extraEvalLabel != null && tpOralEnabled) {
          item.input.tpOrOral.toDoubleOrNull()
        } else {
          null
        }
      val testsAvg =
        when {
          test1Val != null && test2Val != null -> (test1Val + test2Val) / 2.0
          test1Val != null -> test1Val
          test2Val != null -> test2Val
          else -> 0.0
        }

      val requiredInSubject =
        if (cycle == EducationCycle.PRIMARY) {
          if (primaryMode == PrimaryCalculationMode.EXAMS_ONLY) {
            clampedTarget
          } else {
            (clampedTarget * 2.0) - evalVal
          }
        } else if (tpVal != null) {
          ((clampedTarget * 5.0) - evalVal - testsAvg - tpVal) / 2.0
        } else {
          ((clampedTarget * 4.0) - evalVal - testsAvg) / 2.0
        }

      val subjectStatus =
        when {
          requiredInSubject <= 0.0 -> TargetExamStatus.ACHIEVED
          requiredInSubject > cycle.maxScore -> TargetExamStatus.IMPOSSIBLE
          else -> TargetExamStatus.NEEDED
        }

      subjectNeeds.add(
        TargetExamSubjectNeed(
          subjectId = item.definition.id,
          subjectName = item.definition.name,
          coeff = effCoeff,
          existingExamText = item.input.exam,
          requiredExam = requiredInSubject.coerceIn(0.0, cycle.maxScore),
          formattedRequiredExam = formatScore(requiredInSubject.coerceAtLeast(0.0)),
          status = subjectStatus,
        ),
      )

      val existingExam = item.input.exam.toDoubleOrNull()
      if (existingExam != null) {
        val calc =
          calculateSubject(
            cycle = cycle,
            coeff = item.definition.coeff,
            input = item.input,
            primaryMode = primaryMode,
            supportsTpOral = item.definition.extraEvalLabel != null,
            tpOralEnabled = tpOralEnabled,
          )
        fixedPoints += calc.totalPoints
      } else {
        if (cycle == EducationCycle.PRIMARY) {
          if (primaryMode == PrimaryCalculationMode.EXAMS_ONLY) {
            remainingExamWeight += 1.0
          } else {
            remainingBasePoints += (evalVal / 2.0) * effCoeff
            remainingExamWeight += effCoeff / 2.0
          }
        } else if (tpVal != null) {
          remainingBasePoints += ((evalVal + testsAvg + tpVal) / 5.0) * effCoeff
          remainingExamWeight += effCoeff * (2.0 / 5.0)
        } else {
          remainingBasePoints += ((evalVal + testsAvg) / 4.0) * effCoeff
          remainingExamWeight += effCoeff / 2.0
        }
      }
    }

    val appliedBonus = if (cycle != EducationCycle.PRIMARY) bonusPoints else 0.0
    val targetTotalPoints = clampedTarget * totalCoeff
    val formattedTarget = formatScore(clampedTarget)

    val (globalReq, globalStatus, summaryMsg) =
      if (totalCoeff == 0) {
        Triple(null, TargetExamStatus.IMPOSSIBLE, "لا توجد مواد مفعلة للحساب.")
      } else if (remainingExamWeight > 0.0) {
        val needed =
          (targetTotalPoints - appliedBonus - fixedPoints - remainingBasePoints) / remainingExamWeight
        when {
          needed <= 0.0 ->
            Triple(
              0.0,
              TargetExamStatus.ACHIEVED,
              "حققت المعدل المستهدف ($formattedTarget) مسبقاً من النقاط المدخلة!",
            )
          needed > cycle.maxScore ->
            Triple(
              needed,
              TargetExamStatus.IMPOSSIBLE,
              "لبلوغ $formattedTarget تحتاج نظرياً إلى معدل ${formatScore(needed)} في الاختبارات المتبقية (يتجاوز ${cycle.maxScore.toInt()}).",
            )
          else ->
            Triple(
              needed,
              TargetExamStatus.NEEDED,
              "تحتاج إلى معدل ${formatScore(needed)} من ${cycle.maxScore.toInt()} في الاختبارات المتبقية لبلوغ $formattedTarget.",
            )
        }
      } else {
        val currentAvg = (fixedPoints + appliedBonus) / totalCoeff
        if (currentAvg >= clampedTarget) {
          Triple(
            0.0,
            TargetExamStatus.ACHIEVED,
            "جميع الاختبارات مدخلة ومعدلك الحالي (${formatScore(currentAvg)}) يحقق الهدف ($formattedTarget).",
          )
        } else {
          Triple(
            null,
            TargetExamStatus.IMPOSSIBLE,
            "تم إدخال جميع الاختبارات والمعدل النهائي المحقق هو ${formatScore(currentAvg)}.",
          )
        }
      }

    val formattedGlobal =
      if (globalReq != null) formatScore(globalReq.coerceIn(0.0, cycle.maxScore)) else "--"

    return TargetExamPlan(
      targetAverage = clampedTarget,
      formattedTargetAverage = formattedTarget,
      globalRequiredExam = globalReq,
      formattedGlobalRequiredExam = formattedGlobal,
      globalStatus = globalStatus,
      summaryMessage = summaryMsg,
      subjectNeeds = subjectNeeds,
    )
  }

  fun calculateOfficialExam(
    mode: OfficialExamMode,
    level: AcademicLevel,
    optionalStates: Map<String, Boolean>,
    grades: Map<String, String>,
    weightedSubjectId: String,
  ): OfficialExamSummary {
    val optionals = level.subjects.filter { it.isOptional }
    val resolvedOptionals =
      optionals.associate { sub ->
        sub.id to (optionalStates[sub.id] ?: sub.defaultActive)
      }

    val activeDefs =
      level.subjects.filter { sub ->
        if (!sub.isOptional) true else (resolvedOptionals[sub.id] ?: sub.defaultActive)
      }

    var totalCoeff = 0
    var totalPoints = 0.0
    var hasAnyInput = false
    val subjectItems = ArrayList<OfficialExamSubjectItem>(activeDefs.size)

    for (sub in activeDefs) {
      totalCoeff += sub.coeff
      val gradeText = grades[sub.id].orEmpty()
      val numeric = gradeText.toDoubleOrNull()
      val hasInput = gradeText.isNotBlank() && numeric != null
      if (hasInput) hasAnyInput = true
      val gradeVal = numeric ?: 0.0
      val subPoints = gradeVal * sub.coeff
      totalPoints += subPoints
      subjectItems.add(
        OfficialExamSubjectItem(
          definition = sub,
          gradeText = gradeText,
          totalPoints = subPoints,
          formattedPoints = formatScore(subPoints),
          isPassing = gradeVal >= 10.0,
          hasInput = hasInput,
        ),
      )
    }

    val average = if (totalCoeff > 0) totalPoints / totalCoeff else 0.0
    val isPassing = hasAnyInput && average >= 10.0
    val mentionLabel =
      when {
        !hasAnyInput -> "أدخل علاماتك لحساب المعدل الرسمي"
        average >= 16.0 -> "ناجح بتقدير: امتياز 🌟"
        average >= 14.0 -> "ناجح بتقدير: جيد جداً 👏"
        average >= 12.0 -> "ناجح بتقدير: جيد 👍"
        average >= 11.0 -> "ناجح بتقدير: قريب من الجيد ✨"
        average >= 10.0 -> "ناجح بتقدير: مقبول 💪"
        else -> "دون معدل النجاح المطلوب (10.00) 📚"
      }

    val targetWeightedItem =
      if (mode == OfficialExamMode.BAC) {
        subjectItems.firstOrNull { it.definition.id == weightedSubjectId }
          ?: subjectItems.maxByOrNull { it.definition.coeff }
      } else {
        null
      }

    val weightedAvg =
      if (mode == OfficialExamMode.BAC && hasAnyInput && targetWeightedItem != null) {
        val subjScore = targetWeightedItem.gradeText.toDoubleOrNull() ?: 0.0
        ((average * 2.0) + subjScore) / 3.0
      } else {
        null
      }

    return OfficialExamSummary(
      mode = mode,
      streamId = level.id,
      streamName = level.name,
      optionalToggles = optionals,
      optionalStates = resolvedOptionals,
      activeSubjects = subjectItems,
      totalCoeff = totalCoeff,
      totalPoints = totalPoints,
      formattedTotalPoints = formatScore(totalPoints),
      average = average,
      formattedAverage = formatScore(average),
      hasAnyInput = hasAnyInput,
      isPassing = isPassing,
      mentionLabel = mentionLabel,
      weightedSubjectId = targetWeightedItem?.definition?.id.orEmpty(),
      weightedSubjectName = targetWeightedItem?.definition?.name.orEmpty(),
      weightedAverage = weightedAvg,
      formattedWeightedAverage = weightedAvg?.let(::formatScore) ?: "--",
    )
  }
}
