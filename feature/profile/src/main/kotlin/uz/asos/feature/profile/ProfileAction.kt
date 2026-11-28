/*
 * ProfileAction.kt
 * Module: :feature:profile   ·   Work package: WP-11
 */
package uz.asos.feature.profile

import uz.asos.core.model.user.BookmarkType
import uz.asos.core.model.user.ReaderTextSize

sealed interface ProfileAction {
    data object OnRetry : ProfileAction
    data object OnResume : ProfileAction
    data object OnSignInClick : ProfileAction

    /** Saqlanganlar row → the list of that kind. */
    data class OnSavedClick(val type: BookmarkType) : ProfileAction

    data class OnRemindersChange(val enabled: Boolean) : ProfileAction
    data object OnPersonalInfoClick : ProfileAction
    data object OnLanguageClick : ProfileAction
    data object OnTextSizeClick : ProfileAction
    data class OnTextSizeSelect(val size: ReaderTextSize) : ProfileAction
    data object OnPrivacyClick : ProfileAction
    data object OnLogoutClick : ProfileAction
    data object OnLogoutConfirm : ProfileAction
    data object OnDismissDialog : ProfileAction
}
