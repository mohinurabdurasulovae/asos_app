/*
 * HomeViewModel.kt
 * Module: :feature:home   ·   Work package: WP-11
 * Screen: Bosh sahifa (design artboard: Main.dc.html)
 *
 * API used (through the repositories, see docs/api/openapi.yaml):
 *  - GET  /v1/home                     the whole screen (guests get no user / continue)
 *  - POST /v1/daily-question/answer    "Kunlik savol" answered in place (token required)
 *  - POST /v1/me/bookmarks             "Saqlash" on Kun moddasi (articleNumber)
 */
package uz.asos.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uz.asos.core.common.result.AsosResult
import uz.asos.core.common.text.UzbekFormatters
import uz.asos.core.data.repository.AuthRepository
import uz.asos.core.data.repository.BookmarkRepository
import uz.asos.core.data.repository.HomeRepository
import uz.asos.core.model.home.DailyQuestion
import uz.asos.core.model.home.HomeFeed
import uz.asos.core.model.home.HomePost
import uz.asos.feature.home.ui.difficultyLabelUz
import uz.asos.feature.home.ui.relativeTimeUz
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val homeRepository: HomeRepository,
    private val bookmarkRepository: BookmarkRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _events = Channel<HomeEvent>(Channel.BUFFERED)
    val events: Flow<HomeEvent> = _events.receiveAsFlow()

    private var hasLoaded = false
    private var loadJob: Job? = null
    private var dailyShownAt = 0L

    init {
        load(showSkeleton = true)
        viewModelScope.launch {
            authRepository.isSignedIn.collect { signedIn ->
                val changed = _uiState.value.isSignedIn != signedIn
                _uiState.update { it.copy(isSignedIn = signedIn) }
                if (changed && hasLoaded) load(showSkeleton = false)
            }
        }
    }

    fun onAction(action: HomeAction) {
        when (action) {
            HomeAction.OnRetry -> load(showSkeleton = true)
            HomeAction.OnResume -> if (hasLoaded) load(showSkeleton = false)
            HomeAction.OnSaveArticleOfDay -> saveArticleOfDay()
            is HomeAction.OnDailyOptionClick -> answerDaily(action.optionId)
            HomeAction.OnNotificationsClick -> viewModelScope.launch { _events.send(HomeEvent.Message(MSG_NOTIFICATIONS_SOON)) }
            else -> Unit // navigation, handled by HomeRoute
        }
    }

    private fun load(showSkeleton: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (showSkeleton) _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = homeRepository.getHome()) {
                is AsosResult.Success -> {
                    hasLoaded = true
                    apply(result.data)
                }
                is AsosResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = if (it.hasContent) null else result.message)
                }
            }
        }
    }

    private fun apply(feed: HomeFeed) {
        val user = feed.user
        val previousDaily = _uiState.value.daily
        val daily = feed.dailyQuestion?.toUi(streakDays = user?.streakDays ?: 0)
            // Keep an answer the user just gave if the server still has the old state cached.
            ?.let { fresh -> if (!fresh.isAnswered && previousDaily?.isAnswered == true && previousDaily.body == fresh.body) previousDaily else fresh }
        if (daily != null && !daily.isAnswered) dailyShownAt = System.currentTimeMillis()

        _uiState.update { state ->
            state.copy(
                isLoading = false,
                errorMessage = null,
                header = HomeHeaderUi(
                    greeting = UzbekFormatters.display(feed.greeting),
                    name = user?.name?.substringBefore(' ')?.let(UzbekFormatters::display),
                    initials = user?.initials,
                    hasUnread = feed.unreadNotifications > 0,
                ),
                articleOfDay = feed.articleOfDay?.let {
                    ArticleOfDayUi(
                        number = it.number,
                        quote = "“${it.quote.trim().trim('"', '“', '”')}”",
                        partNo = it.partNo,
                        chapterLine = listOfNotNull(
                            it.chapterRoman?.let { roman -> UzbekFormatters.chapterLabel(roman) },
                            it.chapterTitle?.let(UzbekFormatters::display),
                        ).joinToString(" · ").ifBlank { null },
                    )
                },
                isArticleSaved = if (state.articleOfDay?.number == feed.articleOfDay?.number) state.isArticleSaved else false,
                topics = feed.topics.take(MAX_TOPICS).map {
                    TopicTileUi(
                        slug = it.slug,
                        title = UzbekFormatters.display(it.title),
                        countLabel = "${it.articleCount} modda",
                        iconHint = listOfNotNull(it.icon, it.slug, it.title).joinToString(" "),
                        tone = it.tone,
                    )
                },
                continueReading = feed.continueReading?.let { card ->
                    val target = card.nextArticleNumber ?: card.lastArticleNumber
                    ContinueUi(
                        title = card.chapterTitle?.let(UzbekFormatters::display) ?: UzbekFormatters.article(card.lastArticleNumber),
                        subtitle = card.chapterRoman?.let { UzbekFormatters.chapterLabel(it) },
                        progressLabel = "${card.chapterReadCount} / ${card.chapterArticleCount} modda o‘qildi",
                        percent = card.chapterPercent.coerceIn(0, 100),
                        nextLabel = buildString {
                            append(if (card.nextArticleNumber != null) "Keyingi: " else "Davom etish: ")
                            append(UzbekFormatters.article(target))
                            card.nextArticleTitle?.let { append(" · ").append(UzbekFormatters.display(it)) }
                            append(" →")
                        },
                        articleNumber = target,
                    )
                },
                caseCard = feed.caseOfWeek?.takeIf { it.myStatus != "solved" }?.let { case ->
                    CaseCardUi(
                        key = case.slug.ifBlank { case.number.toString() },
                        title = UzbekFormatters.display(case.title),
                        stepLabel = case.myStep?.takeIf { it > 0 }?.let { "$it / $CASE_STEPS bosqich" },
                        percent = (case.myPercent ?: ((case.myStep ?: 0) * 100 / CASE_STEPS)).coerceIn(0, 100),
                    )
                },
                daily = daily,
                help = HelpUi(
                    lawyersOnline = feed.lawyersOnline,
                    termOfDay = feed.termOfDay?.term?.let(UzbekFormatters::display),
                    termSlug = feed.termOfDay?.slug.orEmpty(),
                ),
                posts = feed.communityPosts.take(MAX_POSTS).map { it.toUi() },
            )
        }
    }

    private fun saveArticleOfDay() {
        val article = _uiState.value.articleOfDay ?: return
        if (_uiState.value.isArticleSaved) return
        if (!_uiState.value.isSignedIn) {
            viewModelScope.launch { _events.send(HomeEvent.Message(MSG_SIGN_IN_TO_SAVE)) }
            return
        }
        _uiState.update { it.copy(isArticleSaved = true) }
        viewModelScope.launch {
            when (val result = bookmarkRepository.saveArticleNumber(article.number)) {
                is AsosResult.Success -> _events.send(HomeEvent.Message(MSG_SAVED))
                is AsosResult.Error -> {
                    _uiState.update { it.copy(isArticleSaved = false) }
                    _events.send(HomeEvent.Message(result.message))
                }
            }
        }
    }

    private fun answerDaily(optionId: Int) {
        val daily = _uiState.value.daily ?: return
        if (daily.isAnswered || daily.isSubmitting) return
        if (!_uiState.value.isSignedIn) {
            viewModelScope.launch { _events.send(HomeEvent.Message(MSG_SIGN_IN_TO_ANSWER)) }
            return
        }
        val seconds = ((System.currentTimeMillis() - dailyShownAt) / 1000L).toInt().coerceIn(0, 3600)
        _uiState.update { it.copy(daily = daily.copy(selectedOptionId = optionId, isSubmitting = true)) }

        viewModelScope.launch {
            when (val result = homeRepository.answerDailyQuestion(optionId, seconds)) {
                is AsosResult.Success -> {
                    val answer = result.data
                    _uiState.update { state ->
                        state.copy(
                            daily = state.daily?.copy(
                                isSubmitting = false,
                                isAnswered = true,
                                selectedOptionId = optionId,
                                correctOptionId = answer.correctOptionId ?: optionId.takeIf { answer.isCorrect },
                                isCorrect = answer.isCorrect,
                                pointsEarned = answer.pointsEarned,
                                explanation = answer.explanation?.let(UzbekFormatters::display),
                                articleNumber = answer.article?.number,
                                streakLabel = answer.streakDays.takeIf { it > 0 }?.let { "$it kun ketma-ket" }
                                    ?: daily.streakLabel,
                            ),
                        )
                    }
                }
                is AsosResult.Error -> {
                    _uiState.update { it.copy(daily = it.daily?.copy(isSubmitting = false, selectedOptionId = null)) }
                    _events.send(HomeEvent.Message(result.message))
                }
            }
        }
    }

    private companion object {
        const val MAX_TOPICS = 6
        const val MAX_POSTS = 3
        const val CASE_STEPS = 3
        const val MSG_SAVED = "Saqlanganlarga qo‘shildi."
        const val MSG_SIGN_IN_TO_SAVE = "Saqlash uchun tizimga kiring."
        const val MSG_SIGN_IN_TO_ANSWER = "Javob berish uchun tizimga kiring."
        const val MSG_NOTIFICATIONS_SOON = "Bildirishnomalar bo‘limi tez orada."
    }
}

// ---------------------------------------------------------------------- mapping to UI models

internal fun DailyQuestion.toUi(streakDays: Int) = DailyQuestionUi(
    meta = listOfNotNull(topic?.let(UzbekFormatters::display), difficultyLabelUz(difficulty)).joinToString(" · ").ifBlank { null },
    streakLabel = streakDays.takeIf { it > 0 }?.let { "$it kun ketma-ket" },
    body = UzbekFormatters.display(body),
    options = options.map { DailyOptionUi(id = it.id, text = UzbekFormatters.display(it.body)) },
    points = points,
    selectedOptionId = myOptionId,
    correctOptionId = options.firstOrNull { it.isCorrect == true }?.id ?: myOptionId.takeIf { isCorrect == true },
    isAnswered = answered,
    isCorrect = isCorrect,
    explanation = explanation?.let(UzbekFormatters::display),
    articleNumber = article?.number,
)

internal fun HomePost.toUi(nowMillis: Long = System.currentTimeMillis()) = PostUi(
    id = id,
    communityTitle = communityTitle?.let(UzbekFormatters::display),
    communityTone = communityTone,
    meta = listOfNotNull(
        authorName.takeUnless { isAnonymous || it.isNullOrBlank() }?.let(UzbekFormatters::display) ?: "Anonim",
        relativeTimeUz(createdAt, nowMillis),
    ).joinToString(" · "),
    title = UzbekFormatters.display(title),
    upvotes = upvotes,
    comments = commentCount,
    badge = if (status == "answered") PostBadge.LAWYER_ANSWERED else PostBadge.IN_DISCUSSION,
)
