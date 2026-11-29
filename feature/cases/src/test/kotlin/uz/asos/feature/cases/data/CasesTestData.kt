package uz.asos.feature.cases.data

import uz.asos.feature.cases.data.model.ArticleOption
import uz.asos.feature.cases.data.model.CaseDifficulty
import uz.asos.feature.cases.data.model.CaseItem
import uz.asos.feature.cases.data.model.CaseStatus
import uz.asos.feature.cases.data.model.CaseTopic
import uz.asos.feature.cases.data.model.LawyerComment

/** Testlar uchun kazuslar — serverdagi ma'lumotning kichik nusxasi. */
internal object CasesTestData {

    val shaxsiyHayot = CaseTopic(slug = "shaxsiy-hayot", label = "Shaxsiy hayot", tone = "brand")
    val talim = CaseTopic(slug = "talim", label = "Ta’lim", tone = "teal")
    val sud = CaseTopic(slug = "sud", label = "Sud", tone = "navy")
    val mehnat = CaseTopic(slug = "mehnat", label = "Mehnat", tone = "orange")
    val uyJoy = CaseTopic(slug = "uy-joy", label = "Uy-joy", tone = "pink")

    val topics = listOf(shaxsiyHayot, talim, sud, mehnat, uyJoy)

    private val lawyerComment = LawyerComment(
        initials = "AH",
        fullName = "Asos huquqshunosi",
        role = "Huquqshunos izohi",
        paragraphs = listOf("31-modda yozishmalar sirini kafolatlaydi."),
        practicalSteps = listOf("Maktab ma’muriyatiga yozma murojaat qiling."),
    )

    val allCases: List<CaseItem> = listOf(
        case(
            id = 14,
            title = "Direktor va telefon",
            topic = shaxsiyHayot,
            difficulty = CaseDifficulty.ORTA,
            minutes = 6,
            featured = true,
            correct = setOf(31),
        ),
        case(
            id = 13,
            title = "Inklyuziv sinf",
            topic = talim,
            difficulty = CaseDifficulty.OSON,
            minutes = 5,
            status = CaseStatus.YECHILGAN,
            correct = setOf(50),
        ),
        case(
            id = 12,
            title = "Qirq sakkiz soat",
            topic = sud,
            difficulty = CaseDifficulty.MURAKKAB,
            minutes = 8,
            correct = setOf(27),
        ),
        case(
            id = 11,
            title = "Ish haqi kechikdi",
            topic = mehnat,
            difficulty = CaseDifficulty.ORTA,
            minutes = 7,
            correct = setOf(42),
        ),
        case(
            id = 10,
            title = "Ijara shartnomasi",
            topic = uyJoy,
            difficulty = CaseDifficulty.OSON,
            minutes = 4,
            correct = setOf(36),
        ),
    )

    private fun case(
        id: Int,
        title: String,
        topic: CaseTopic,
        difficulty: CaseDifficulty,
        minutes: Int,
        correct: Set<Int>,
        featured: Boolean = false,
        status: CaseStatus = CaseStatus.YANGI,
    ) = CaseItem(
        id = id,
        number = id,
        title = title,
        shortDescription = "$title — qisqacha tavsif.",
        topic = topic,
        difficulty = difficulty,
        estimatedMinutes = minutes,
        isFeaturedOfWeek = featured,
        initialStatus = status,
        personaInitials = "T",
        personaName = "Temur, 16 yosh",
        personaSubtitle = "10-sinf o‘quvchisi",
        storyText = "Vaziyat matni.",
        questionText = "Qaysi modda tegishli?",
        options = (correct + setOf(27, 31, 33, 50)).sorted().map { number ->
            ArticleOption(number = number, title = "$number-modda")
        },
        correctArticleNumbers = correct,
        lawyerComment = lawyerComment,
        sampleSolution = "Namunaviy yechim.",
    )
}
