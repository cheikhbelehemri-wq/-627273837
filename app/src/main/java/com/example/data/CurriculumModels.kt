package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
enum class EducationCycle(
  val key: String,
  val displayName: String,
  val shortName: String,
  val maxScore: Double,
  val passScore: Double,
  val officialRef: String,
  val formulaDescription: String,
) {
  PRIMARY(
    key = "primary",
    displayName = "التعليم الابتدائي",
    shortName = "الابتدائي",
    maxScore = 10.0,
    passScore = 5.0,
    officialRef = "المرجع: المنشور الوزاري للتقويم البيداغوجي (من 10)",
    formulaDescription = "(التقويم المستمر + الاختبار الفصلي) ÷ 2 — ثم يضرب المعدل في المعامل",
  ),
  MIDDLE(
    key = "middle",
    displayName = "التعليم المتوسط",
    shortName = "المتوسط",
    maxScore = 20.0,
    passScore = 10.0,
    officialRef = "المرجع: مواقيت ومعاملات التعليم المتوسط الرسمية",
    formulaDescription = "(التقويم المستمر + معدل الفروض + الاختبار × 2) ÷ 4 — ثم يضرب المعدل في المعامل",
  ),
  SECONDARY(
    key = "secondary",
    displayName = "التعليم الثانوي",
    shortName = "الثانوي",
    maxScore = 20.0,
    passScore = 10.0,
    officialRef = "المرجع: القرار الوزاري رقم 186 للتعليم الثانوي",
    formulaDescription = "(التقويم المستمر + معدل الفروض + الاختبار × 2) ÷ 4 — ثم يضرب المعدل في المعامل",
  );

  companion object {
    fun fromKey(key: String?): EducationCycle =
      entries.firstOrNull { it.key == key } ?: SECONDARY
  }
}

@Immutable
data class SubjectDefinition(
  val id: String,
  val name: String,
  val coeff: Int,
  val defaultActive: Boolean = true,
  val isOptional: Boolean = false,
) {
  val shortOptionalName: String
    get() =
      when (id) {
        "amazigh" -> "الأمازيغية"
        "sport" -> "التربية البدنية"
        "info" -> "المعلوماتية"
        "art" -> "الفنية / الموسيقية"
        else -> name
      }
}

@Immutable
data class AcademicLevel(
  val id: String,
  val name: String,
  val subjects: List<SubjectDefinition>,
)

@Immutable
data class SubjectGradeInput(
  val eval: String = "",
  val test1: String = "",
  val test2: String = "",
  val exam: String = "",
) {
  val hasAnyValue: Boolean
    get() = eval.isNotBlank() || test1.isNotBlank() || test2.isNotBlank() || exam.isNotBlank()
}

enum class MentionTier(
  val fullText: String,
  val stickyText: String,
) {
  WAITING(
    fullText = "أدخل نقاطك في البطاقات أعلاه لحساب المعدل",
    stickyText = "في انتظار إدخال النقاط...",
  ),
  EXCELLENCE(
    fullText = "التقدير: امتياز! نتائج رائعة ومشرفة جداً 🌟",
    stickyText = "امتياز 🌟",
  ),
  VERY_GOOD(
    fullText = "التقدير: جيد جداً! واصل هذا التألق 👏",
    stickyText = "جيد جداً 👏",
  ),
  GOOD(
    fullText = "التقدير: جيد! أداء مستقر وموفق 👍",
    stickyText = "جيد 👍",
  ),
  PASS(
    fullText = "التقدير: مقبول (ناجح)! يمكنك تحقيق الأفضل 💪",
    stickyText = "مقبول (ناجح) 💪",
  ),
  FAIL(
    fullText = "التقدير: دون المعدل — يحتاج إلى مزيد من الاجتهاد 📚",
    stickyText = "دون المعدل 📚",
  ),
}

@Immutable
data class SubjectPerformanceSummary(
  val id: String,
  val name: String,
  val coeff: Int,
  val average: Double,
  val formattedAverage: String,
  val isPassing: Boolean,
  val hasInput: Boolean,
)

@Immutable
data class GradeInsights(
  val summaryHeadline: String = "في انتظار إدخال النقاط",
  val milestoneHint: String = "أدخل نقاط المواد أعلاه لحساب معدلك الفصلي وتحليل مستواك بدقة.",
  val passingSubjectsCount: Int = 0,
  val failingSubjectsCount: Int = 0,
  val missingSubjectsCount: Int = 0,
  val weakSubjectsHint: String? = null,
  val strongestSubjectHint: String? = null,
  val missingSubjectsHint: String? = null,
  val percentageText: String = "0.0%",
  val ratioFloat: Float = 0f,
)

