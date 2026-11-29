package uz.asos.feature.cases.data.model

/**
 * Kazus toifasi serverdan keladi (`/v1/case-categories`), shuning uchun bu
 * ro'yxat qat'iy emas: yangi toifa qo'shilsa, ilova uni o'zi ko'rsatadi.
 */
data class CaseTopic(
    val slug: String,
    val label: String,
    val tone: String = "",
)

enum class CaseDifficulty(val label: String, val level: Int) {
    OSON("Oson", 1),
    ORTA("O‘rta", 2),
    MURAKKAB("Murakkab", 3),
    ;

    companion object {
        fun ofLevel(level: Int): CaseDifficulty = entries.firstOrNull { it.level == level } ?: ORTA
    }
}

enum class CaseStatus(val label: String, val apiValue: String) {
    YANGI("Yangi", "new"),
    JARAYONDA("Jarayonda", "in_progress"),
    YECHILGAN("Yechilgan", "solved"),
    ;

    companion object {
        fun ofApiValue(value: String?): CaseStatus =
            entries.firstOrNull { it.apiValue == value } ?: YANGI
    }
}

data class ArticleOption(
    val number: Int,
    val title: String,
    val officialText: String = "",
    val simpleExplanation: String = "",
)

data class LawyerComment(
    val initials: String,
    val fullName: String,
    val role: String,
    val paragraphs: List<String>,
    val practicalSteps: List<String>,
)

data class CaseItem(
    val id: Int,
    val number: Int,
    val title: String,
    val shortDescription: String,
    val topic: CaseTopic,
    val difficulty: CaseDifficulty,
    val estimatedMinutes: Int,
    val isFeaturedOfWeek: Boolean = false,
    val initialStatus: CaseStatus = CaseStatus.YANGI,
    val initialProgressFraction: Float = 0f,
    val personaInitials: String = "",
    val personaName: String = "",
    val personaSubtitle: String = "",
    val storyText: String = "",
    val questionText: String = "",
    val options: List<ArticleOption> = emptyList(),
    val correctArticleNumbers: Set<Int> = emptySet(),
    val rewardPoints: Int = DEFAULT_REWARD,
    val lawyerComment: LawyerComment? = null,
    val sampleSolution: String = "",
) {
    companion object {
        const val DEFAULT_REWARD = 40
    }
}

data class CaseProgress(
    val selectedArticles: Set<Int> = emptySet(),
    val userSolution: String = "",
    val isSubmitted: Boolean = false,
    val isCorrect: Boolean = false,
    val isBookmarked: Boolean = false,
    val status: CaseStatus = CaseStatus.YANGI,
)
