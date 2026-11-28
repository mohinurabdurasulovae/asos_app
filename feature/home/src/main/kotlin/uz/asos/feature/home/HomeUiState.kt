/*
 * HomeUiState.kt
 * Module: :feature:home   ·   Work package: WP-11
 * Screen: Bosh sahifa (design artboard: Main.dc.html)
 *
 * Everything HomeScreen draws. No Android UI types, so the ViewModel stays testable.
 */
package uz.asos.feature.home

data class HomeUiState(
    val isLoading: Boolean = true,
    /** Shown full screen only when nothing has loaded yet. */
    val errorMessage: String? = null,
    val isSignedIn: Boolean = false,
    val header: HomeHeaderUi = HomeHeaderUi(),
    val articleOfDay: ArticleOfDayUi? = null,
    val isArticleSaved: Boolean = false,
    val topics: List<TopicTileUi> = emptyList(),
    val continueReading: ContinueUi? = null,
    val caseCard: CaseCardUi? = null,
    val daily: DailyQuestionUi? = null,
    val help: HelpUi = HelpUi(),
    val posts: List<PostUi> = emptyList(),
) {
    val hasContent: Boolean get() = articleOfDay != null || topics.isNotEmpty() || daily != null || posts.isNotEmpty()
}

data class HomeHeaderUi(
    /** "Xayrli kech" */
    val greeting: String = "",
    /** null for guests ("Mehmon"). */
    val name: String? = null,
    /** "AK"; null for guests (person icon). */
    val initials: String? = null,
    val hasUnread: Boolean = false,
)

data class ArticleOfDayUi(
    val number: Int,
    /** With quotes: “…”. */
    val quote: String,
    val partNo: Int,
    /** "VII bob · Shaxsiy huquqlar" */
    val chapterLine: String?,
)

data class TopicTileUi(
    val slug: String,
    val title: String,
    /** "11 modda" */
    val countLabel: String,
    /** Icon name / slug used to pick an icon. */
    val iconHint: String,
    val tone: String?,
)

data class ContinueUi(
    /** Chapter title, e.g. "Ijtimoiy huquqlar". */
    val title: String,
    /** "IX bob" */
    val subtitle: String?,
    /** "8 / 13 modda o‘qildi" */
    val progressLabel: String,
    val percent: Int,
    /** "Keyingi: 50-modda · Ta’lim →" */
    val nextLabel: String,
    /** Article opened by the card. */
    val articleNumber: Int,
)

data class CaseCardUi(
    val key: String,
    val title: String,
    /** "2 / 3 bosqich" */
    val stepLabel: String?,
    val percent: Int,
)

data class DailyQuestionUi(
    /** "Shaxsiy huquqlar · O‘rta" */
    val meta: String?,
    /** "7 kun ketma-ket" (signed in, streak > 0). */
    val streakLabel: String?,
    val body: String,
    val options: List<DailyOptionUi>,
    val points: Int,
    val selectedOptionId: Int? = null,
    val correctOptionId: Int? = null,
    val isSubmitting: Boolean = false,
    val isAnswered: Boolean = false,
    val isCorrect: Boolean? = null,
    val pointsEarned: Int = 0,
    val explanation: String? = null,
    val articleNumber: Int? = null,
)

data class DailyOptionUi(val id: Int, val text: String)

data class HelpUi(
    val lawyersOnline: Int = 0,
    val termOfDay: String? = null,
    val termSlug: String = "",
)

enum class PostBadge { LAWYER_ANSWERED, IN_DISCUSSION }

data class PostUi(
    val id: Int,
    val communityTitle: String?,
    val communityTone: String?,
    /** "Anonim · 2 soat oldin" */
    val meta: String,
    val title: String,
    val upvotes: Int,
    val comments: Int,
    val badge: PostBadge,
)

sealed interface HomeEvent {
    data class Message(val text: String) : HomeEvent
}
