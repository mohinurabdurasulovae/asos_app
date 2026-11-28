/*
 * ProfileUiState.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Profil (design artboard: Profil.dc.html)
 *
 * Everything ProfileScreen draws. No Android UI types, so the ViewModel stays testable.
 */
package uz.asos.feature.profile

import uz.asos.core.model.user.BookmarkType
import uz.asos.core.model.user.ReaderTextSize

data class ProfileUiState(
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val isSignedIn: Boolean = false,
    val header: ProfileHeaderUi? = null,
    val week: WeekUi? = null,
    val achievements: AchievementsUi? = null,
    val saved: List<SavedRowUi> = emptyList(),
    val notifyDaily: Boolean = false,
    val isUpdatingReminders: Boolean = false,
    val textSize: ReaderTextSize = ReaderTextSize.MEDIUM,
    val dialog: ProfileDialog = ProfileDialog.NONE,
    val isSigningOut: Boolean = false,
)

enum class ProfileDialog { NONE, TEXT_SIZE, LOGOUT, PERSONAL_INFO, PRIVACY }

data class ProfileHeaderUi(
    val name: String,
    val initials: String,
    /** "@aziza.k · Toshkent" */
    val handle: String?,
    val login: String?,
    val city: String?,
    val levelNumber: Int?,
    val levelTitle: String?,
    /** "1 240" */
    val pointsLabel: String,
    val quizzesDone: Int,
    val casesSolved: Int,
)

data class WeekUi(
    val bars: List<WeekBarUi>,
    val totalMinutes: Int,
    val activeDays: Int,
    /** Next level number; null at the top level. */
    val nextLevel: Int?,
    /** "1 240" */
    val pointsLabel: String,
    /** "1 500"; null at the top level. */
    val targetLabel: String?,
    val levelProgress: Float,
)

data class WeekBarUi(
    /** "Du" */
    val label: String,
    val minutes: Int,
    /** 0..1 of the tallest day. */
    val fraction: Float,
    val isToday: Boolean,
)

data class AchievementsUi(
    val earned: Int,
    val total: Int,
    val items: List<AchievementTileUi>,
)

data class AchievementTileUi(
    val slug: String,
    val title: String,
    val iconHint: String,
    val tone: String?,
    val earned: Boolean,
)

data class SavedRowUi(
    val type: BookmarkType,
    val count: Int,
)

sealed interface ProfileEvent {
    data class Message(val text: String) : ProfileEvent
}
