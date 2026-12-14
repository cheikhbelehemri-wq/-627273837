package com.example

import com.example.data.CurriculumRepository
import com.example.data.EducationCycle
import com.example.data.GradeCalculatorLogic
import com.example.data.MentionTier
import com.example.data.SubjectGradeInput
import com.example.data.SubjectPerformanceSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GradeCalculatorLogicTest {

  @Test
  fun primaryCycleCalculation_usesTwoInputsAndCoeff() {
    val result =
      GradeCalculatorLogic.calculateSubject(
        cycle = EducationCycle.PRIMARY,
        coeff = 3,
        input = SubjectGradeInput(eval = "8.5", exam = "9.5"),
      )
    assertEquals(9.0, result.average, 0.001)
    assertEquals(27.0, result.totalPoints, 0.001)
    assertTrue(result.isPassing)
    assertTrue(result.hasInput)
  }

  @Test
  fun secondaryCycleCalculation_handlesSingleAndDualTests() {
    val singleTest =
      GradeCalculatorLogic.calculateSubject(
        cycle = EducationCycle.SECONDARY,
        coeff = 5,
        input = SubjectGradeInput(eval = "16", test1 = "14", exam = "15"),
      )
    // (16 + 14 + 30) / 4 = 15.0
    assertEquals(15.0, singleTest.average, 0.001)
    assertEquals(75.0, singleTest.totalPoints, 0.001)

    val dualTests =
      GradeCalculatorLogic.calculateSubject(
        cycle = EducationCycle.SECONDARY,
        coeff = 4,
        input = SubjectGradeInput(eval = "16", test1 = "12", test2 = "16", exam = "15"),
      )
    // testsAvg = 14, (16 + 14 + 30) / 4 = 15.0
    assertEquals(15.0, dualTests.average, 0.001)
    assertEquals(60.0, dualTests.totalPoints, 0.001)

    val secondTestOnly =
      GradeCalculatorLogic.calculateSubject(
        cycle = EducationCycle.MIDDLE,
        coeff = 2,
        input = SubjectGradeInput(eval = "12", test2 = "14", exam = "13"),
      )
    // (12 + 14 + 26) / 4 = 13.0
    assertEquals(13.0, secondTestOnly.average, 0.001)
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
  fun mentionTier_matchesAllOfficialThresholds() {
    assertEquals(MentionTier.WAITING, GradeCalculatorLogic.determineMention(0.0, 20.0, false))
    assertEquals(MentionTier.EXCELLENCE, GradeCalculatorLogic.determineMention(16.0, 20.0, true))
    assertEquals(MentionTier.VERY_GOOD, GradeCalculatorLogic.determineMention(14.0, 20.0, true))
    assertEquals(MentionTier.GOOD, GradeCalculatorLogic.determineMention(12.0, 20.0, true))
    assertEquals(MentionTier.PASS, GradeCalculatorLogic.determineMention(10.0, 20.0, true))
    assertEquals(MentionTier.FAIL, GradeCalculatorLogic.determineMention(9.99, 20.0, true))
    assertEquals(MentionTier.EXCELLENCE, GradeCalculatorLogic.determineMention(8.0, 10.0, true))
  }

  @Test
  fun buildGradeInsights_reportsCountsWeakSubjectsAndDistancesAccurately() {
    val summaries =
      listOf(
        SubjectPerformanceSummary("math", "الرياضيات", 5, 8.5, "8.50", false, true),
        SubjectPerformanceSummary("phys", "الفيزياء", 4, 15.5, "15.50", true, true),
        SubjectPerformanceSummary("arab", "اللغة العربية", 3, 0.0, "0.00", false, false),
      )

    val insights =
      GradeCalculatorLogic.buildGradeInsights(
        cycle = EducationCycle.SECONDARY,
        finalAverage = 11.25,
        mentionTier = MentionTier.PASS,
        subjects = summaries,
        enteredCount = 2,
        hasAnyInput = true,
      )

    assertEquals(1, insights.passingSubjectsCount)
    assertEquals(1, insights.failingSubjectsCount)
    assertEquals(1, insights.missingSubjectsCount)
    assertEquals("56.3%", insights.percentageText)
    assertTrue(insights.milestoneHint.contains("0.75"))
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
        enteredCount = 0,
        hasAnyInput = false,
      )
    assertNull(emptyInsights.weakSubjectsHint)
    assertEquals(0f, emptyInsights.ratioFloat, 0.001f)
  }

  @Test
  fun curriculumRepository_containsAllCyclesAndValidCoefficients() {
    assertEquals(3, CurriculumRepository.getLevels(EducationCycle.PRIMARY).size)
    assertEquals(3, CurriculumRepository.getLevels(EducationCycle.MIDDLE).size)
    assertEquals(14, CurriculumRepository.getLevels(EducationCycle.SECONDARY).size)

    EducationCycle.entries.forEach { cycle ->
      CurriculumRepository.getLevels(cycle).forEach { level ->
        assertTrue(level.subjects.isNotEmpty())
        level.subjects.forEach { subject ->
          assertTrue(subject.coeff > 0)
        }
      }
    }
  }
}
