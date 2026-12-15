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
    formulaDescription = "النمط الوزاري المحدث: مجموع علامات الاختبارات الفصلية ÷ عدد المواد الأساسية (بدون معاملات)",
  ),
  MIDDLE(
    key = "middle",
    displayName = "التعليم المتوسط",
    shortName = "المتوسط",
    maxScore = 20.0,
    passScore = 10.0,
    officialRef = "المرجع: مواقيت ومعاملات التعليم المتوسط الرسمية + تثمين المشاريع والمطالعة",
    formulaDescription = "(التقويم + الفروض + [TP/شفوي إن وُجد] + الاختبار × 2) ÷ 4 أو 5 + ما فاق 10 من المشاريع والمطالعة",
  ),
  SECONDARY(
    key = "secondary",
    displayName = "التعليم الثانوي",
    shortName = "الثانوي",
    maxScore = 20.0,
    passScore = 10.0,
    officialRef = "المرجع: القرار الوزاري للتعليم الثانوي والرقمنة (÷4 أو ÷5 مع تثمين المشاريع)",
    formulaDescription = "(التقويم + الفروض + [TP/شفوي إن وُجد] + الاختبار × 2) ÷ 4 أو 5 + ما فاق 10 من المشاريع والمطالعة",
  );

  companion object {
    fun fromKey(key: String?): EducationCycle =
      entries.firstOrNull { it.key == key } ?: SECONDARY
  }
}

@Immutable
enum class PrimaryCalculationMode(
  val key: String,
  val title: String,
  val subtitle: String,
) {
  EXAMS_ONLY(
    key = "exams_only",
    title = "النمط الوزاري المحدث (اختبارات فقط)",
    subtitle = "مجموع علامات الاختبارات ÷ عدد المواد الأساسية دون معاملات ودون مواد الإيقاظ",
  ),
  CLASSIC_WITH_EVAL(
    key = "classic_eval",
    title = "النمط التقليدي (تقويم + اختبار × المعامل)",
    subtitle = "(التقويم المستمر + الاختبار) ÷ 2 مضروباً في المعامل",
  );

  companion object {
    fun fromKey(key: String?): PrimaryCalculationMode =
      entries.firstOrNull { it.key == key } ?: EXAMS_ONLY
  }
}

@Immutable
data class SubjectDefinition(
  val id: String,
  val name: String,
  val coeff: Int,
  val defaultActive: Boolean = true,
  val isOptional: Boolean = false,
  val extraEvalLabel: String? = null,
  val isAwakening: Boolean = false,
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
  val tpOrOral: String = "",
  val exam: String = "",
) {
  val hasAnyValue: Boolean
    get() =
      eval.isNotBlank() ||
        test1.isNotBlank() ||
        test2.isNotBlank() ||
        tpOrOral.isNotBlank() ||
        exam.isNotBlank()
}

@Immutable
data class ProjectAndReadingBonus(
  val enabled: Boolean = true,
  val projectText: String = "",
  val readingText: String = "",
  val projectBonus: Double = 0.0,
  val readingBonus: Double = 0.0,
  val totalBonusPoints: Double = 0.0,
  val formattedProjectBonus: String = "0.00",
  val formattedReadingBonus: String = "0.00",
  val formattedTotalBonus: String = "0.00",
)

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
  FAIR(
    fullText = "التقدير: حسن! مستوى مشجع ويتقدم بثبات ✨",
    stickyText = "حسن ✨",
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
data class SubjectBoostSuggestion(
  val subjectId: String,
  val subjectName: String,
  val coeff: Int,
  val currentFormattedAvg: String,
  val gainPerTwoPointsText: String,
  val maxPossibleGainText: String,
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
  val rescueDeltaHint: String? = null,
  val topBoostSubjects: List<SubjectBoostSuggestion> = emptyList(),
  val percentageText: String = "0.0%",
  val ratioFloat: Float = 0f,
)

@Immutable
enum class Trimester(
  val key: String,
  val displayName: String,
  val shortName: String,
) {
  T1(key = "t1", displayName = "الفصل الأول", shortName = "ف1"),
  T2(key = "t2", displayName = "الفصل الثاني", shortName = "ف2"),
  T3(key = "t3", displayName = "الفصل الثالث", shortName = "ف3");

  companion object {
    fun fromKey(key: String?): Trimester =
      entries.firstOrNull { it.key == key } ?: T1
  }
}

@Immutable
data class TrimesterAverageEntry(
  val trimester: Trimester,
  val average: Double,
  val formattedAverage: String,
  val ratioFloat: Float,
  val hasInput: Boolean,
  val isPassing: Boolean,
  val mentionTier: MentionTier,
)

@Immutable
data class AnnualSummary(
  val entries: List<TrimesterAverageEntry> = emptyList(),
  val enteredTrimestersCount: Int = 0,
  val annualAverage: Double = 0.0,
  val formattedAnnualAverage: String = "0.00",
  val isPassing: Boolean = false,
  val mentionTier: MentionTier = MentionTier.WAITING,
  val trendDelta: Double? = null,
  val trendText: String = "",
  val rescueSummaryText: String = "",
)

enum class TargetExamStatus {
  ACHIEVED,
  NEEDED,
  IMPOSSIBLE,
}

@Immutable
data class TargetExamSubjectNeed(
  val subjectId: String,
  val subjectName: String,
  val coeff: Int,
  val existingExamText: String,
  val requiredExam: Double,
  val formattedRequiredExam: String,
  val status: TargetExamStatus,
)

@Immutable
data class TargetExamPlan(
  val targetAverage: Double,
  val formattedTargetAverage: String,
  val globalRequiredExam: Double?,
  val formattedGlobalRequiredExam: String,
  val globalStatus: TargetExamStatus,
  val summaryMessage: String,
  val subjectNeeds: List<TargetExamSubjectNeed>,
)

@Immutable
enum class OfficialExamMode(
  val key: String,
  val title: String,
  val shortTitle: String,
) {
  BEM(key = "bem", title = "شهادة التعليم المتوسط (BEM)", shortTitle = "BEM"),
  BAC(key = "bac", title = "شهادة البكالوريا (BAC)", shortTitle = "BAC");

  companion object {
    fun fromKey(key: String?): OfficialExamMode =
      entries.firstOrNull { it.key == key } ?: BAC
  }
}

@Immutable
data class OfficialExamSubjectItem(
  val definition: SubjectDefinition,
  val gradeText: String,
  val totalPoints: Double,
  val formattedPoints: String,
  val isPassing: Boolean,
  val hasInput: Boolean,
)

@Immutable
data class OfficialExamSummary(
  val mode: OfficialExamMode = OfficialExamMode.BAC,
  val streamId: String = "3as_science",
  val streamName: String = "",
  val optionalToggles: List<SubjectDefinition> = emptyList(),
  val optionalStates: Map<String, Boolean> = emptyMap(),
  val activeSubjects: List<OfficialExamSubjectItem> = emptyList(),
  val totalCoeff: Int = 0,
  val totalPoints: Double = 0.0,
  val formattedTotalPoints: String = "0.00",
  val average: Double = 0.0,
  val formattedAverage: String = "0.00",
  val hasAnyInput: Boolean = false,
  val isPassing: Boolean = false,
  val mentionLabel: String = "",
  val weightedSubjectId: String = "",
  val weightedSubjectName: String = "",
  val weightedAverage: Double? = null,
  val formattedWeightedAverage: String = "--",
)

@Immutable
data class SavedResultSnapshot(
  val id: String,
  val timestampMillis: Long,
  val dateLabel: String,
  val cycleKey: String,
  val cycleName: String,
  val levelId: String,
  val levelName: String,
  val trimesterKey: String,
  val trimesterName: String,
  val finalAverage: Double,
  val formattedAverage: String,
  val maxScoreInt: Int,
  val mentionLabel: String,
  val isPassing: Boolean,
  val totalCoeff: Int,
)
