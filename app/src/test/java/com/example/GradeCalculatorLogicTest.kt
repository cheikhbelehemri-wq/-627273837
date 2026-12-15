package com.example

import com.example.data.CurriculumRepository
import com.example.data.EducationCycle
import com.example.data.GradeCalculatorLogic
import com.example.data.MentionTier
import com.example.data.OfficialExamMode
import com.example.data.PrimaryCalculationMode
import com.example.data.SubjectDefinition
import com.example.data.SubjectGradeInput
import com.example.data.SubjectPerformanceSummary
import com.example.data.TargetExamStatus
import com.example.data.Trimester
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GradeCalculatorLogicTest {

  @Test
  fun primaryCycleCalculation_supportsClassicAndExamsOnlyModes() {
    val classic =
      GradeCalculatorLogic.calculateSubject(
        cycle = EducationCycle.PRIMARY,
        coeff = 3,
        input = SubjectGradeInput(eval = "8.5", exam = "9.5"),
        primaryMode = PrimaryCalculationMode.CLASSIC_WITH_EVAL,
      )
    assertEquals(9.0, classic.average, 0.001)
    assertEquals(27.0, classic.totalPoints, 0.001)
    assertEquals(3, classic.effectiveCoeff)
    assertTrue(classic.isPassing)
    assertTrue(classic.hasInput)

    val examsOnly =
      GradeCalculatorLogic.calculateSubject(
        cycle = EducationCycle.PRIMARY,
        coeff = 3,
        input = SubjectGradeInput(eval = "5.0", exam = "9.5"),
        primaryMode = PrimaryCalculationMode.EXAMS_ONLY,
      )
    assertEquals(9.5, examsOnly.average, 0.001)
    assertEquals(9.5, examsOnly.totalPoints, 0.001)
    assertEquals(1, examsOnly.effectiveCoeff)
    assertTrue(examsOnly.isPassing)
  }

  @Test
  fun secondaryCycleCalculation_handlesSingleDualTestsAndTpOral() {
    val singleTest =
      GradeCalculatorLogic.calculateSubject(
        cycle = EducationCycle.SECONDARY,
        coeff = 5,
        input = SubjectGradeInput(eval = "16", test1 = "14", exam = "15"),
      )
    assertEquals(15.0, singleTest.average, 0.001)
    assertEquals(75.0, singleTest.totalPoints, 0.001)
    assertFalse(singleTest.usesDivisor5)

    val dualTests =
      GradeCalculatorLogic.calculateSubject(
        cycle = EducationCycle.SECONDARY,
        coeff = 4,
        input = SubjectGradeInput(eval = "16", test1 = "12", test2 = "16", exam = "15"),
      )
    assertEquals(15.0, dualTests.average, 0.001)
    assertEquals(60.0, dualTests.totalPoints, 0.001)

    val withTp =
      GradeCalculatorLogic.calculateSubject(
        cycle = EducationCycle.SECONDARY,
        coeff = 4,
        input = SubjectGradeInput(eval = "14", test1 = "12", tpOrOral = "18", exam = "13"),
        supportsTpOral = true,
        tpOralEnabled = true,
      )
    // (14 + 12 + 18 + 26) / 5 = 14.0
    assertTrue(withTp.usesDivisor5)
    assertEquals(14.0, withTp.average, 0.001)
    assertEquals(56.0, withTp.totalPoints, 0.001)

    val tpDisabledFallback =
      GradeCalculatorLogic.calculateSubject(
        cycle = EducationCycle.SECONDARY,
        coeff = 4,
        input = SubjectGradeInput(eval = "14", test1 = "12", tpOrOral = "18", exam = "13"),
        supportsTpOral = true,
        tpOralEnabled = false,
      )
    // (14 + 12 + 26) / 4 = 13.0
    assertFalse(tpDisabledFallback.usesDivisor5)
    assertEquals(13.0, tpDisabledFallback.average, 0.001)
  }

  @Test
  fun projectsAndReadingBonus_awardsOnlyPointsAboveTen() {
    val bonus =
      GradeCalculatorLogic.calculateProjectsAndReadingBonus(
        enabled = true,
        projectText = "15.5",
        readingText = "8.5",
      )
    assertEquals(5.5, bonus.projectBonus, 0.001)
    assertEquals(0.0, bonus.readingBonus, 0.001)
    assertEquals(5.5, bonus.totalBonusPoints, 0.001)

    val bothAbove =
      GradeCalculatorLogic.calculateProjectsAndReadingBonus(
        enabled = true,
        projectText = "14",
        readingText = "13",
      )
    assertEquals(7.0, bothAbove.totalBonusPoints, 0.001)

    val disabled =
      GradeCalculatorLogic.calculateProjectsAndReadingBonus(
        enabled = false,
        projectText = "18",
        readingText = "19",
      )
    assertEquals(0.0, disabled.totalBonusPoints, 0.001)
  }

  @Test
  fun normalizeAndClamp_handlesArabicNumeralsCommasAndMaxScore() {
    val arabicInput = GradeCalculatorLogic.normalizeAndClamp("١٤،٧٥", 20.0)
    assertEquals("14.75", arabicInput.text)
    assertFalse(arabicInput.wasClamped)

    val clampedPrimary = GradeCalculatorLogic.normalizeAndClamp("13.5", 10.0)
    assertEquals("10", clampedPrimary.text)
    assertTrue(clampedPrimary.wasClamped)

    val clampedSecondary = GradeCalculatorLogic.normalizeAndClamp("22,5", 20.0)
    assertEquals("20", clampedSecondary.text)
    assertTrue(clampedSecondary.wasClamped)
  }

  @Test
  fun mentionTier_matchesAllOfficialThresholdsForPrimaryAndSecondary() {
    assertEquals(MentionTier.WAITING, GradeCalculatorLogic.determineMention(0.0, 20.0, false))
    assertEquals(MentionTier.EXCELLENCE, GradeCalculatorLogic.determineMention(16.0, 20.0, true))
    assertEquals(MentionTier.VERY_GOOD, GradeCalculatorLogic.determineMention(14.0, 20.0, true))
    assertEquals(MentionTier.GOOD, GradeCalculatorLogic.determineMention(12.0, 20.0, true))
    assertEquals(MentionTier.PASS, GradeCalculatorLogic.determineMention(10.0, 20.0, true))
    assertEquals(MentionTier.FAIL, GradeCalculatorLogic.determineMention(9.99, 20.0, true))

    // Primary 6-tier scale (/10)
    assertEquals(
      MentionTier.EXCELLENCE,
      GradeCalculatorLogic.determineMention(9.2, 10.0, true, EducationCycle.PRIMARY),
    )
    assertEquals(
      MentionTier.VERY_GOOD,
      GradeCalculatorLogic.determineMention(8.2, 10.0, true, EducationCycle.PRIMARY),
    )
    assertEquals(
      MentionTier.GOOD,
      GradeCalculatorLogic.determineMention(7.2, 10.0, true, EducationCycle.PRIMARY),
    )
    assertEquals(
      MentionTier.FAIR,
      GradeCalculatorLogic.determineMention(6.5, 10.0, true, EducationCycle.PRIMARY),
    )
    assertEquals(
      MentionTier.PASS,
      GradeCalculatorLogic.determineMention(5.2, 10.0, true, EducationCycle.PRIMARY),
    )
    assertEquals(
      MentionTier.FAIL,
      GradeCalculatorLogic.determineMention(4.8, 10.0, true, EducationCycle.PRIMARY),
    )
  }

  @Test
  fun buildGradeInsights_reportsCountsWeakSubjectsTopBoostsAndRescueDelta() {
    val summaries =
      listOf(
        SubjectPerformanceSummary("math", "الرياضيات", 5, 8.5, "8.50", false, true),
        SubjectPerformanceSummary("phys", "الفيزياء", 4, 15.5, "15.50", true, true),
        SubjectPerformanceSummary("arab", "اللغة العربية", 3, 0.0, "0.00", false, false),
      )

    val insights =
      GradeCalculatorLogic.buildGradeInsights(
        cycle = EducationCycle.SECONDARY,
        finalAverage = 9.5,
        mentionTier = MentionTier.FAIL,
        subjects = summaries,
        totalCoeff = 12,
        totalPoints = 114.0,
        enteredCount = 2,
        hasAnyInput = true,
      )

    assertEquals(1, insights.passingSubjectsCount)
    assertEquals(1, insights.failingSubjectsCount)
    assertEquals(1, insights.missingSubjectsCount)
    assertEquals("47.5%", insights.percentageText)
    assertNotNull(insights.rescueDeltaHint)
    assertTrue(insights.rescueDeltaHint!!.contains("منطقة الإنقاذ"))
    assertTrue(insights.topBoostSubjects.isNotEmpty())
    assertNotNull(insights.weakSubjectsHint)
    assertTrue(insights.weakSubjectsHint!!.contains("الرياضيات"))
    assertNotNull(insights.strongestSubjectHint)
    assertTrue(insights.strongestSubjectHint!!.contains("الفيزياء"))
    assertNotNull(insights.missingSubjectsHint)

    val emptyInsights =
      GradeCalculatorLogic.buildGradeInsights(
        cycle = EducationCycle.PRIMARY,
        finalAverage = 0.0,
        mentionTier = MentionTier.WAITING,
        subjects = summaries,
        totalCoeff = 12,
        totalPoints = 0.0,
        enteredCount = 0,
        hasAnyInput = false,
      )
    assertNull(emptyInsights.weakSubjectsHint)
    assertNull(emptyInsights.rescueDeltaHint)
    assertTrue(emptyInsights.topBoostSubjects.isEmpty())
    assertEquals(0f, emptyInsights.ratioFloat, 0.001f)
  }

  @Test
  fun curriculumRepository_containsArtsStreamAllCyclesAndValidCoefficients() {
    assertEquals(3, CurriculumRepository.getLevels(EducationCycle.PRIMARY).size)
    assertEquals(3, CurriculumRepository.getLevels(EducationCycle.MIDDLE).size)
    assertEquals(16, CurriculumRepository.getLevels(EducationCycle.SECONDARY).size)
    assertEquals(7, CurriculumRepository.getBacLevels().size)
    assertTrue(CurriculumRepository.getBemLevel().subjects.isNotEmpty())

    val arts2as = CurriculumRepository.getLevel(EducationCycle.SECONDARY, "2as_arts_stream")
    assertTrue(arts2as.subjects.any { it.id == "arts_major" && it.coeff == 5 })

    val artsBac = CurriculumRepository.getBacLevel("3as_arts_stream")
    assertEquals("3as_arts_stream", artsBac.id)
    assertTrue(artsBac.subjects.any { it.id == "arts_major" && it.coeff == 5 })

    EducationCycle.entries.forEach { cycle ->
      CurriculumRepository.getLevels(cycle).forEach { level ->
        assertTrue(level.subjects.isNotEmpty())
        level.subjects.forEach { subject ->
          assertTrue(subject.coeff > 0)
        }
      }
    }
  }

  @Test
  fun calculateAnnualSummary_averagesEnteredTrimestersTrendAndRescueGuidance() {
    val summary =
      GradeCalculatorLogic.calculateAnnualSummary(
        cycle = EducationCycle.SECONDARY,
        trimesterResults =
          mapOf(
            Trimester.T1 to (8.5 to true),
            Trimester.T2 to (10.5 to true),
            Trimester.T3 to (0.0 to false),
          ),
      )

    assertEquals(2, summary.enteredTrimestersCount)
    assertEquals(9.5, summary.annualAverage, 0.001)
    assertFalse(summary.isPassing)
    assertEquals(2.0, summary.trendDelta ?: 0.0, 0.001)
    assertTrue(summary.trendText.contains("+2.00"))
    // Need 30 - (8.5 + 10.5) = 11.00 in T3
    assertTrue(summary.rescueSummaryText.contains("11.00"))
  }

  @Test
  fun calculateTargetExamPlan_computesGlobalAndPerSubjectExamRequirements() {
    val secondaryInputs =
      listOf(
        GradeCalculatorLogic.TargetExamSubjectInput(
          definition = SubjectDefinition("math", "الرياضيات", coeff = 5),
          input = SubjectGradeInput(eval = "14", test1 = "12", exam = ""),
        ),
        GradeCalculatorLogic.TargetExamSubjectInput(
          definition = SubjectDefinition("arab", "اللغة العربية", coeff = 3),
          input = SubjectGradeInput(eval = "12", test1 = "12", exam = "12"),
        ),
      )

    val plan =
      GradeCalculatorLogic.calculateTargetExamPlan(
        cycle = EducationCycle.SECONDARY,
        targetAverage = 13.0,
        subjects = secondaryInputs,
      )

    assertEquals(TargetExamStatus.NEEDED, plan.globalStatus)
    assertEquals(14.2, plan.globalRequiredExam ?: 0.0, 0.001)
    assertEquals(13.0, plan.subjectNeeds[0].requiredExam, 0.001)

    val primaryClassicInputs =
      listOf(
        GradeCalculatorLogic.TargetExamSubjectInput(
          definition = SubjectDefinition("arab", "اللغة العربية", coeff = 3),
          input = SubjectGradeInput(eval = "6", exam = ""),
        ),
      )
    val primaryPlan =
      GradeCalculatorLogic.calculateTargetExamPlan(
        cycle = EducationCycle.PRIMARY,
        targetAverage = 7.5,
        subjects = primaryClassicInputs,
        primaryMode = PrimaryCalculationMode.CLASSIC_WITH_EVAL,
      )
    assertEquals(TargetExamStatus.NEEDED, primaryPlan.globalStatus)
    assertEquals(9.0, primaryPlan.globalRequiredExam ?: 0.0, 0.001)
  }

  @Test
  fun calculateOfficialExam_computesBemAndBacWeightedUniversityAverage() {
    val bemLevel = CurriculumRepository.getBemLevel()
    val bemGrades =
      bemLevel.subjects
        .filter { !it.isOptional || it.defaultActive }
        .associate { it.id to "14" }
    val bemSummary =
      GradeCalculatorLogic.calculateOfficialExam(
        mode = OfficialExamMode.BEM,
        level = bemLevel,
        optionalStates = emptyMap(),
        grades = bemGrades,
        weightedSubjectId = "",
      )
    assertEquals(14.0, bemSummary.average, 0.001)
    assertTrue(bemSummary.isPassing)
    assertNull(bemSummary.weightedAverage)

    val bacLevel = CurriculumRepository.getBacLevel("3as_science")
    val bacGrades =
      bacLevel.subjects
        .filter { !it.isOptional || it.defaultActive }
        .associate { sub ->
          sub.id to if (sub.id == "science") "18" else "14"
        }
    val bacSummary =
      GradeCalculatorLogic.calculateOfficialExam(
        mode = OfficialExamMode.BAC,
        level = bacLevel,
        optionalStates = emptyMap(),
        grades = bacGrades,
        weightedSubjectId = "science",
      )
    assertTrue(bacSummary.average > 14.0)
    val expectedWeighted = ((bacSummary.average * 2.0) + 18.0) / 3.0
    assertEquals(expectedWeighted, bacSummary.weightedAverage ?: 0.0, 0.001)
  }
}
