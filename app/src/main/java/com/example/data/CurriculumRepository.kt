package com.example.data

object CurriculumRepository {

  private val primaryLevels =
    listOf(
      AcademicLevel(
        id = "1ap_2ap",
        name = "السنة الأولى والثانية ابتدائي (1AP - 2AP)",
        subjects =
          listOf(
            SubjectDefinition("arabic", "اللغة العربية", coeff = 2),
            SubjectDefinition("math", "الرياضيات", coeff = 2),
            SubjectDefinition("islamic", "التربية الإسلامية", coeff = 1),
            SubjectDefinition("science", "التربية العلمية والتكنولوجية", coeff = 1),
            SubjectDefinition("civic", "التربية المدنية", coeff = 1),
            SubjectDefinition("art", "التربية التشكيلية / الموسيقية", coeff = 1, isOptional = true, isAwakening = true),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true, isAwakening = true),
          ),
      ),
      AcademicLevel(
        id = "3ap",
        name = "السنة الثالثة ابتدائي (3AP)",
        subjects =
          listOf(
            SubjectDefinition("arabic", "اللغة العربية", coeff = 3),
            SubjectDefinition("math", "الرياضيات", coeff = 2),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 1),
            SubjectDefinition("islamic", "التربية الإسلامية", coeff = 1),
            SubjectDefinition("science", "التربية العلمية والتكنولوجية", coeff = 1),
            SubjectDefinition("civic", "التربية المدنية", coeff = 1),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 1),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 1, defaultActive = false, isOptional = true),
            SubjectDefinition("art", "التربية التشكيلية / الموسيقية", coeff = 1, isOptional = true, isAwakening = true),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true, isAwakening = true),
          ),
      ),
      AcademicLevel(
        id = "4ap_5ap",
        name = "السنة الرابعة والخامسة ابتدائي (4AP - 5AP)",
        subjects =
          listOf(
            SubjectDefinition("arabic", "اللغة العربية", coeff = 3),
            SubjectDefinition("math", "الرياضيات", coeff = 2),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 1),
            SubjectDefinition("islamic", "التربية الإسلامية", coeff = 1),
            SubjectDefinition("science", "التربية العلمية والتكنولوجية", coeff = 1),
            SubjectDefinition("civic", "التربية المدنية", coeff = 1),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 1),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true),
            SubjectDefinition("art", "التربية التشكيلية / الموسيقية", coeff = 1, isOptional = true, isAwakening = true),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true, isAwakening = true),
          ),
      ),
    )

  private val middleLevels =
    listOf(
      AcademicLevel(
        id = "1am",
        name = "السنة الأولى متوسط (1AM)",
        subjects =
          listOf(
            SubjectDefinition("arabic", "اللغة العربية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("math", "الرياضيات", coeff = 2),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 1, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 1, extraEvalLabel = "شفوي"),
            SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 1, extraEvalLabel = "TP"),
            SubjectDefinition("physics", "العلوم الفيزيائية والتكنولوجيا", coeff = 1, extraEvalLabel = "TP"),
            SubjectDefinition("islamic", "التربية الإسلامية", coeff = 1),
            SubjectDefinition("civic", "التربية المدنية", coeff = 1),
            SubjectDefinition("info", "المعلوماتية (الإعلام الآلي)", coeff = 1, isOptional = true, extraEvalLabel = "TP"),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 1, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("art", "التربية الفنية / الموسيقية", coeff = 1, isOptional = true),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "2am_3am",
        name = "السنة الثانية والثالثة متوسط (2AM - 3AM)",
        subjects =
          listOf(
            SubjectDefinition("arabic", "اللغة العربية", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("math", "الرياضيات", coeff = 3),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 2, extraEvalLabel = "TP"),
            SubjectDefinition("physics", "العلوم الفيزيائية والتكنولوجيا", coeff = 2, extraEvalLabel = "TP"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 1, extraEvalLabel = "شفوي"),
            SubjectDefinition("islamic", "التربية الإسلامية", coeff = 1),
            SubjectDefinition("civic", "التربية المدنية", coeff = 1),
            SubjectDefinition("info", "المعلوماتية (الإعلام الآلي)", coeff = 1, isOptional = true, extraEvalLabel = "TP"),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("art", "التربية الفنية / الموسيقية", coeff = 1, isOptional = true),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "4am",
        name = "السنة الرابعة متوسط (4AM / BEM)",
        subjects =
          listOf(
            SubjectDefinition("arabic", "اللغة العربية", coeff = 5, extraEvalLabel = "شفوي"),
            SubjectDefinition("math", "الرياضيات", coeff = 4),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 3),
            SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 2, extraEvalLabel = "TP"),
            SubjectDefinition("physics", "العلوم الفيزيائية والتكنولوجيا", coeff = 2, extraEvalLabel = "TP"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("islamic", "التربية الإسلامية", coeff = 2),
            SubjectDefinition("civic", "التربية المدنية", coeff = 1),
            SubjectDefinition("info", "المعلوماتية (الإعلام الآلي)", coeff = 1, defaultActive = false, isOptional = true, extraEvalLabel = "TP"),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("art", "التربية الفنية / الموسيقية", coeff = 1, isOptional = true),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
    )

  private val secondaryLevels =
    listOf(
      AcademicLevel(
        id = "1as_science",
        name = "1 ثانوي — جذع مشترك علوم وتكنولوجيا",
        subjects =
          listOf(
            SubjectDefinition("math", "الرياضيات", coeff = 5),
            SubjectDefinition("physics", "العلوم الفيزيائية", coeff = 4, extraEvalLabel = "TP"),
            SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 4, extraEvalLabel = "TP"),
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("tech", "التكنولوجيا", coeff = 2, extraEvalLabel = "TP"),
            SubjectDefinition("info", "المعلوماتية", coeff = 2, isOptional = true, extraEvalLabel = "TP"),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "1as_arts",
        name = "1 ثانوي — جذع مشترك آداب",
        subjects =
          listOf(
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 5, extraEvalLabel = "شفوي"),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 3),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("math", "الرياضيات", coeff = 2),
            SubjectDefinition("physics", "العلوم الفيزيائية", coeff = 2, extraEvalLabel = "TP"),
            SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 2, extraEvalLabel = "TP"),
            SubjectDefinition("info", "المعلوماتية", coeff = 2, isOptional = true, extraEvalLabel = "TP"),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "2as_science",
        name = "2 ثانوي — علوم تجريبية",
        subjects =
          listOf(
            SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 6, extraEvalLabel = "TP"),
            SubjectDefinition("math", "الرياضيات", coeff = 5),
            SubjectDefinition("physics", "العلوم الفيزيائية", coeff = 5, extraEvalLabel = "TP"),
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "2as_math",
        name = "2 ثانوي — رياضيات",
        subjects =
          listOf(
            SubjectDefinition("math", "الرياضيات", coeff = 7),
            SubjectDefinition("physics", "العلوم الفيزيائية", coeff = 6, extraEvalLabel = "TP"),
            SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 2, extraEvalLabel = "TP"),
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "2as_tech",
        name = "2 ثانوي — تقني رياضي (جميع الهندسات)",
        subjects =
          listOf(
            SubjectDefinition("tech", "التكنولوجيا (الهندسة)", coeff = 6, extraEvalLabel = "TP"),
            SubjectDefinition("math", "الرياضيات", coeff = 6),
            SubjectDefinition("physics", "العلوم الفيزيائية", coeff = 5, extraEvalLabel = "TP"),
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "2as_gestion",
        name = "2 ثانوي — تسيير واقتصاد",
        subjects =
          listOf(
            SubjectDefinition("accounting", "التسيير المحاسبي والمالي", coeff = 5, extraEvalLabel = "TP"),
            SubjectDefinition("economics", "الاقتصاد والمناجمنت", coeff = 4),
            SubjectDefinition("math", "الرياضيات", coeff = 3),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 3),
            SubjectDefinition("law", "القانون", coeff = 2),
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "2as_philo",
        name = "2 ثانوي — آداب وفلسفة",
        subjects =
          listOf(
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 5, extraEvalLabel = "شفوي"),
            SubjectDefinition("philo", "الفلسفة", coeff = 5),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 4),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("math", "الرياضيات", coeff = 2),
            SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 1, extraEvalLabel = "TP"),
            SubjectDefinition("physics", "العلوم الفيزيائية", coeff = 1, extraEvalLabel = "TP"),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "2as_lang",
        name = "2 ثانوي — لغات أجنبية",
        subjects =
          listOf(
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 4, extraEvalLabel = "شفوي"),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 4, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 4, extraEvalLabel = "شفوي"),
            SubjectDefinition("lang3", "اللغة الأجنبية الثالثة", coeff = 4, extraEvalLabel = "شفوي"),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 4),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("math", "الرياضيات", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "2as_arts_stream",
        name = "2 ثانوي — شعبة الفنون (تشكيلية/موسيقى/مسرح/سمعي بصري)",
        subjects =
          listOf(
            SubjectDefinition("arts_major", "مادة التخصص الفني (الأداء / الإبداع)", coeff = 5, extraEvalLabel = "TP"),
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("math", "الرياضيات", coeff = 2),
            SubjectDefinition("physics", "العلوم الفيزيائية", coeff = 2, extraEvalLabel = "TP"),
            SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 2, extraEvalLabel = "TP"),
            SubjectDefinition("philo", "الفلسفة", coeff = 2),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "3as_science",
        name = "3 ثانوي (BAC) — علوم تجريبية",
        subjects =
          listOf(
            SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 6, extraEvalLabel = "TP"),
            SubjectDefinition("math", "الرياضيات", coeff = 5),
            SubjectDefinition("physics", "العلوم الفيزيائية", coeff = 5, extraEvalLabel = "TP"),
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("philo", "الفلسفة", coeff = 2),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "3as_math",
        name = "3 ثانوي (BAC) — رياضيات",
        subjects =
          listOf(
            SubjectDefinition("math", "الرياضيات", coeff = 7),
            SubjectDefinition("physics", "العلوم الفيزيائية", coeff = 6, extraEvalLabel = "TP"),
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 2, extraEvalLabel = "TP"),
            SubjectDefinition("philo", "الفلسفة", coeff = 2),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "3as_tech",
        name = "3 ثانوي (BAC) — تقني رياضي",
        subjects =
          listOf(
            SubjectDefinition("tech", "التكنولوجيا (الهندسة)", coeff = 7, extraEvalLabel = "TP"),
            SubjectDefinition("math", "الرياضيات", coeff = 6),
            SubjectDefinition("physics", "العلوم الفيزيائية", coeff = 6, extraEvalLabel = "TP"),
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("philo", "الفلسفة", coeff = 2),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "3as_gestion",
        name = "3 ثانوي (BAC) — تسيير واقتصاد",
        subjects =
          listOf(
            SubjectDefinition("accounting", "التسيير المحاسبي والمالي", coeff = 6, extraEvalLabel = "TP"),
            SubjectDefinition("economics", "الاقتصاد والمناجمنت", coeff = 5),
            SubjectDefinition("math", "الرياضيات", coeff = 5),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 4),
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("law", "القانون", coeff = 2),
            SubjectDefinition("philo", "الفلسفة", coeff = 2),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "3as_philo",
        name = "3 ثانوي (BAC) — آداب وفلسفة",
        subjects =
          listOf(
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 6, extraEvalLabel = "شفوي"),
            SubjectDefinition("philo", "الفلسفة", coeff = 6),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 4),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("math", "الرياضيات", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "3as_lang",
        name = "3 ثانوي (BAC) — لغات أجنبية",
        subjects =
          listOf(
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 5, extraEvalLabel = "شفوي"),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 5, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 5, extraEvalLabel = "شفوي"),
            SubjectDefinition("lang3", "اللغة الأجنبية الثالثة", coeff = 4, extraEvalLabel = "شفوي"),
            SubjectDefinition("philo", "الفلسفة", coeff = 2),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("math", "الرياضيات", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
      AcademicLevel(
        id = "3as_arts_stream",
        name = "3 ثانوي (BAC) — شعبة الفنون (تشكيلية/موسيقى/مسرح/سمعي بصري)",
        subjects =
          listOf(
            SubjectDefinition("arts_major", "مادة التخصص الفني (الأداء / الإبداع)", coeff = 5, extraEvalLabel = "TP"),
            SubjectDefinition("arabic", "اللغة العربية وآدابها", coeff = 3, extraEvalLabel = "شفوي"),
            SubjectDefinition("philo", "الفلسفة", coeff = 2),
            SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 2),
            SubjectDefinition("french", "اللغة الفرنسية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2, extraEvalLabel = "شفوي"),
            SubjectDefinition("islamic", "العلوم الإسلامية", coeff = 2),
            SubjectDefinition("math", "الرياضيات", coeff = 2),
            SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true, extraEvalLabel = "شفوي"),
            SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
          ),
      ),
    )

  fun getLevels(cycle: EducationCycle): List<AcademicLevel> =
    when (cycle) {
      EducationCycle.PRIMARY -> primaryLevels
      EducationCycle.MIDDLE -> middleLevels
      EducationCycle.SECONDARY -> secondaryLevels
    }

  fun getLevel(cycle: EducationCycle, levelId: String): AcademicLevel {
    val levels = getLevels(cycle)
    return levels.firstOrNull { it.id == levelId } ?: levels.first()
  }

  fun defaultLevelId(cycle: EducationCycle): String =
    when (cycle) {
      EducationCycle.PRIMARY -> "1ap_2ap"
      EducationCycle.MIDDLE -> "1am"
      EducationCycle.SECONDARY -> "1as_science"
    }

  private val bemExamLevel =
    AcademicLevel(
      id = "bem_official",
      name = "شهادة التعليم المتوسط (BEM)",
      subjects =
        listOf(
          SubjectDefinition("arabic", "اللغة العربية", coeff = 5),
          SubjectDefinition("math", "الرياضيات", coeff = 4),
          SubjectDefinition("french", "اللغة الفرنسية", coeff = 3),
          SubjectDefinition("histgeo", "التاريخ والجغرافيا", coeff = 3),
          SubjectDefinition("science", "علوم الطبيعة والحياة", coeff = 2),
          SubjectDefinition("physics", "العلوم الفيزيائية والتكنولوجيا", coeff = 2),
          SubjectDefinition("english", "اللغة الإنجليزية", coeff = 2),
          SubjectDefinition("islamic", "التربية الإسلامية", coeff = 2),
          SubjectDefinition("civic", "التربية المدنية", coeff = 1),
          SubjectDefinition("amazigh", "اللغة الأمازيغية", coeff = 2, defaultActive = false, isOptional = true),
          SubjectDefinition("sport", "التربية البدنية والرياضية", coeff = 1, isOptional = true),
        ),
    )

  fun getBemLevel(): AcademicLevel = bemExamLevel

  fun getBacLevels(): List<AcademicLevel> =
    secondaryLevels.filter { it.id.startsWith("3as_") }

  fun getBacLevel(streamId: String): AcademicLevel {
    val bac = getBacLevels()
    return bac.firstOrNull { it.id == streamId } ?: bac.first()
  }
}
