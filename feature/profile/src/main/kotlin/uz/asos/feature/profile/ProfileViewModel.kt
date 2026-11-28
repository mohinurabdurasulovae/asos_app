/*
 * ProfileViewModel.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Profil (design artboard: Profil.dc.html)
 *
 * API used (through the repositories, see docs/api/openapi.yaml):
 *  - GET   /v1/me/profile     header, stats, week, achievements, saved counts (token required)
 *  - PATCH /v1/me             "Kunlik eslatmalar" (notifyDaily)
 *  - POST  /v1/auth/logout    "Chiqish" (then the token is forgotten)
 * Text size is a device setting (same one the Modda reader uses).
 */
package uz.asos.feature.profile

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
import uz.asos.core.data.repository.UserRepository
import uz.asos.core.model.auth.LocalAccount
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.model.user.ProfileOverview
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events: Flow<ProfileEvent> = _events.receiveAsFlow()

    private var account: LocalAccount? = null
    private var lastProfile: ProfileOverview? = null
    private var loadJob: Job? = null

    init {
        viewModelScope.launch {
            userRepository.readerTextSize.collect { size -> _uiState.update { it.copy(textSize = size) } }
        }
        viewModelScope.launch {
            authRepository.currentAccount.collect { current ->
                account = current
                lastProfile?.let(::apply)
            }
        }
        viewModelScope.launch {
            authRepository.isSignedIn.collect { signedIn ->
                _uiState.update { it.copy(isSignedIn = signedIn) }
                if (signedIn) {
                    load(showSkeleton = _uiState.value.header == null)
                } else {
                    loadJob?.cancel()
                    lastProfile = null
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = null, header = null, week = null, achievements = null, saved = emptyList())
                    }
                }
            }
        }
    }

    fun onAction(action: ProfileAction) {
        when (action) {
            ProfileAction.OnRetry -> load(showSkeleton = true)
            ProfileAction.OnResume -> if (_uiState.value.isSignedIn && lastProfile != null) load(showSkeleton = false)
            is ProfileAction.OnRemindersChange -> setReminders(action.enabled)
            ProfileAction.OnTextSizeClick -> showDialog(ProfileDialog.TEXT_SIZE)
            is ProfileAction.OnTextSizeSelect -> viewModelScope.launch {
                userRepository.setReaderTextSize(action.size)
                _uiState.update { it.copy(dialog = ProfileDialog.NONE) }
            }
            ProfileAction.OnPersonalInfoClick -> showDialog(ProfileDialog.PERSONAL_INFO)
            ProfileAction.OnPrivacyClick -> showDialog(ProfileDialog.PRIVACY)
            ProfileAction.OnLanguageClick -> viewModelScope.launch { _events.send(ProfileEvent.Message(MSG_ONLY_UZBEK)) }
            ProfileAction.OnLogoutClick -> showDialog(ProfileDialog.LOGOUT)
            ProfileAction.OnLogoutConfirm -> signOut()
            ProfileAction.OnDismissDialog -> showDialog(ProfileDialog.NONE)
            // Navigation, handled by ProfileRoute.
            ProfileAction.OnSignInClick, is ProfileAction.OnSavedClick -> Unit
        }
    }

    private fun showDialog(dialog: ProfileDialog) = _uiState.update { it.copy(dialog = dialog) }

    private fun load(showSkeleton: Boolean) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (showSkeleton) _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = userRepository.getProfile()) {
                is AsosResult.Success -> {
                    lastProfile = result.data
                    apply(result.data)
                }
                is AsosResult.Error -> _uiState.update {
                    it.copy(isLoading = false, errorMessage = if (it.header == null) result.message else null)
                }
            }
        }
    }

    private fun apply(profile: ProfileOverview) {
        val user = profile.user
        val login = account?.login ?: user.username
        val level = user.level
        val points = profile.stats.points.takeIf { it > 0 } ?: user.points
        val target = level?.nextAt?.let { next -> if (next > points) next else points + next }
        val maxMinutes = profile.week.days.maxOfOrNull { it.minutes }?.takeIf { it > 0 } ?: 1

        _uiState.update { state ->
            state.copy(
                isLoading = false,
                errorMessage = null,
                header = ProfileHeaderUi(
                    name = UzbekFormatters.display(user.name.ifBlank { account?.displayName.orEmpty() }),
                    initials = user.initials,
                    handle = listOfNotNull(login?.let { "@$it" }, user.city?.let(UzbekFormatters::display))
                        .joinToString(" · ").ifBlank { null },
                    login = login,
                    city = user.city,
                    levelNumber = level?.number,
                    levelTitle = level?.title?.let(UzbekFormatters::display),
                    pointsLabel = UzbekFormatters.groupThousands(points),
                    quizzesDone = profile.stats.quizzesDone,
                    casesSolved = profile.stats.casesSolved,
                ),
                week = WeekUi(
                    bars = profile.week.days.map { day ->
                        WeekBarUi(
                            label = day.label,
                            minutes = day.minutes,
                            fraction = (day.minutes.toFloat() / maxMinutes).coerceIn(0f, 1f),
                            isToday = day.isToday,
                        )
                    },
                    totalMinutes = profile.week.totalMinutes,
                    activeDays = profile.week.activeDays,
                    nextLevel = level?.number?.plus(1)?.takeIf { target != null },
                    pointsLabel = UzbekFormatters.groupThousands(points),
                    targetLabel = target?.let { UzbekFormatters.groupThousands(it) },
                    levelProgress = if (target != null && target > 0) (points.toFloat() / target).coerceIn(0f, 1f) else 1f,
                ),
                achievements = AchievementsUi(
                    earned = profile.achievementsEarned,
                    total = profile.achievementsTotal.takeIf { it > 0 } ?: profile.achievements.size,
                    items = profile.achievements.sortedByDescending { it.earned }.take(MAX_ACHIEVEMENTS).map {
                        AchievementTileUi(
                            slug = it.slug,
                            title = UzbekFormatters.display(it.title),
                            iconHint = listOfNotNull(it.icon, it.metric, it.slug).joinToString(" "),
                            tone = it.tone,
                            earned = it.earned,
                        )
                    },
                ),
                saved = SAVED_ORDER.mapNotNull { type ->
                    val count = profile.bookmarkCounts[type] ?: 0
                    // Kazuslar only appears when something is saved there (the design shows 3 rows).
                    if (type == BookmarkType.CASE && count == 0) null else SavedRowUi(type, count)
                },
                notifyDaily = if (state.isUpdatingReminders) state.notifyDaily else user.notifyDaily,
            )
        }
    }

    private fun setReminders(enabled: Boolean) {
        val previous = _uiState.value.notifyDaily
        _uiState.update { it.copy(notifyDaily = enabled, isUpdatingReminders = true) }
        viewModelScope.launch {
            val result = userRepository.setDailyReminders(enabled)
            _uiState.update {
                if (result is AsosResult.Error) {
                    it.copy(notifyDaily = previous, isUpdatingReminders = false)
                } else {
                    it.copy(isUpdatingReminders = false)
                }
            }
            if (result is AsosResult.Error) _events.send(ProfileEvent.Message(result.message))
        }
    }

    private fun signOut() {
        if (_uiState.value.isSigningOut) return
        _uiState.update { it.copy(isSigningOut = true, dialog = ProfileDialog.NONE) }
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.update { it.copy(isSigningOut = false) }
        }
    }

    private companion object {
        const val MAX_ACHIEVEMENTS = 8
        val SAVED_ORDER = listOf(BookmarkType.ARTICLE, BookmarkType.POST, BookmarkType.TERM, BookmarkType.CASE)
        const val MSG_ONLY_UZBEK = "Hozircha ilova faqat o‘zbek (lotin) tilida."
    }
}
