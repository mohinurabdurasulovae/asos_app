/*
 * ProfileScreen.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Profil (design artboard: Profil.dc.html)
 *
 * Layout: navy ProfileHeader (with StatsRow), then 20 dp gutters / 20 dp gaps:
 *   WeeklyActivityChart · AchievementsGrid · SavedItemsSection · SettingsSection (+ Chiqish)
 * Guests: GuestProfileHeader + SettingsSection (Til, Matn o‘lchami).
 *
 * ProfileRoute collects the ViewModel; ProfileScreen(uiState, onAction) is stateless.
 */
package uz.asos.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.model.user.ReaderTextSize
import uz.asos.core.ui.preview.AsosPreviews
import uz.asos.core.ui.state.ErrorState
import uz.asos.core.ui.state.LoadingState
import uz.asos.feature.profile.components.AchievementsGrid
import uz.asos.feature.profile.components.GuestProfileHeader
import uz.asos.feature.profile.components.LogoutDialog
import uz.asos.feature.profile.components.PersonalInfoDialog
import uz.asos.feature.profile.components.PrivacyDialog
import uz.asos.feature.profile.components.ProfileHeader
import uz.asos.feature.profile.components.SavedItemsSection
import uz.asos.feature.profile.components.SettingsSection
import uz.asos.feature.profile.components.TextSizeDialog
import uz.asos.feature.profile.components.WeeklyActivityChart

@Composable
internal fun ProfileRoute(
    onSignIn: () -> Unit,
    onOpenSaved: (BookmarkType) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is ProfileEvent.Message -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }
    LifecycleResumeEffect(Unit) {
        viewModel.onAction(ProfileAction.OnResume)
        onPauseOrDispose { }
    }

    ProfileScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = { action ->
            when (action) {
                ProfileAction.OnSignInClick -> onSignIn()
                is ProfileAction.OnSavedClick -> onOpenSaved(action.type)
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
internal fun ProfileScreen(
    uiState: ProfileUiState,
    onAction: (ProfileAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val scrollToSettings: () -> Unit = { scope.launch { listState.scrollToSettings() } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AsosColors.Background),
    ) {
        when {
            uiState.isSignedIn && uiState.isLoading && uiState.header == null ->
                LoadingState(
                    modifier = Modifier.statusBarsPadding(),
                    blocks = listOf(220.dp, 230.dp, 24.dp, 90.dp, 180.dp),
                )

            uiState.isSignedIn && uiState.errorMessage != null && uiState.header == null ->
                ErrorState(
                    title = stringResource(R.string.profile_load_error_title),
                    message = uiState.errorMessage,
                    onRetry = { onAction(ProfileAction.OnRetry) },
                    modifier = Modifier.statusBarsPadding(),
                )

            else -> ProfileContent(uiState, onAction, listState, scrollToSettings)
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
        )
    }

    when (uiState.dialog) {
        ProfileDialog.NONE -> Unit
        ProfileDialog.TEXT_SIZE -> TextSizeDialog(
            selected = uiState.textSize,
            onSelect = { onAction(ProfileAction.OnTextSizeSelect(it)) },
            onDismiss = { onAction(ProfileAction.OnDismissDialog) },
        )
        ProfileDialog.LOGOUT -> LogoutDialog(
            onConfirm = { onAction(ProfileAction.OnLogoutConfirm) },
            onDismiss = { onAction(ProfileAction.OnDismissDialog) },
        )
        ProfileDialog.PERSONAL_INFO -> PersonalInfoDialog(
            header = uiState.header,
            onDismiss = { onAction(ProfileAction.OnDismissDialog) },
        )
        ProfileDialog.PRIVACY -> PrivacyDialog(onDismiss = { onAction(ProfileAction.OnDismissDialog) })
    }
}

private const val SETTINGS_KEY = "settings"

private suspend fun LazyListState.scrollToSettings() {
    val index = layoutInfo.totalItemsCount - 1
    if (index >= 0) animateScrollToItem(index)
}

@Composable
private fun ProfileContent(
    uiState: ProfileUiState,
    onAction: (ProfileAction) -> Unit,
    listState: LazyListState,
    onSettingsClick: () -> Unit,
) {
    val gutter = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp)
    LazyColumn(
        state = listState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        item(key = "header") {
            val header = uiState.header
            if (uiState.isSignedIn && header != null) {
                ProfileHeader(header = header, onSettingsClick = onSettingsClick)
            } else {
                GuestProfileHeader(onSignIn = { onAction(ProfileAction.OnSignInClick) }, onSettingsClick = onSettingsClick)
            }
        }

        if (uiState.isSignedIn) {
            uiState.week?.let { week ->
                item(key = "week") { WeeklyActivityChart(week = week, modifier = gutter) }
            }
            uiState.achievements?.takeIf { it.items.isNotEmpty() }?.let { achievements ->
                item(key = "achievements") { AchievementsGrid(achievements = achievements, modifier = gutter) }
            }
            if (uiState.saved.isNotEmpty()) {
                item(key = "saved") {
                    SavedItemsSection(
                        rows = uiState.saved,
                        onRowClick = { onAction(ProfileAction.OnSavedClick(it)) },
                        modifier = gutter,
                    )
                }
            }
        }

        item(key = SETTINGS_KEY) {
            SettingsSection(
                isSignedIn = uiState.isSignedIn,
                notifyDaily = uiState.notifyDaily,
                remindersEnabled = !uiState.isUpdatingReminders,
                textSize = uiState.textSize,
                onPersonalInfoClick = { onAction(ProfileAction.OnPersonalInfoClick) },
                onRemindersChange = { onAction(ProfileAction.OnRemindersChange(it)) },
                onLanguageClick = { onAction(ProfileAction.OnLanguageClick) },
                onTextSizeClick = { onAction(ProfileAction.OnTextSizeClick) },
                onPrivacyClick = { onAction(ProfileAction.OnPrivacyClick) },
                onLogoutClick = { onAction(ProfileAction.OnLogoutClick) },
                modifier = gutter,
            )
        }
    }
}

// ---------------------------------------------------------------------- previews

private val previewState = ProfileUiState(
    isLoading = false,
    isSignedIn = true,
    header = ProfileHeaderUi("Aziza Karimova", "AK", "@aziza.k · Toshkent", "aziza.k", "Toshkent", 3, "Bilimdon", "1 240", 18, 7),
    week = WeekUi(
        bars = listOf(
            WeekBarUi("Du", 8, 0.53f, false), WeekBarUi("Se", 11, 0.73f, false), WeekBarUi("Ch", 5, 0.33f, false),
            WeekBarUi("Pa", 12, 0.8f, false), WeekBarUi("Ju", 0, 0f, false), WeekBarUi("Sh", 7, 0.47f, false),
            WeekBarUi("Ya", 15, 1f, true),
        ),
        totalMinutes = 42,
        activeDays = 6,
        nextLevel = 4,
        pointsLabel = "1 240",
        targetLabel = "1 500",
        levelProgress = 0.83f,
    ),
    achievements = AchievementsUi(
        earned = 3,
        total = 12,
        items = listOf(
            AchievementTileUi("a", "Birinchi qadam", "book", "brand", true),
            AchievementTileUi("b", "7 kunlik seriya", "flame streak_days", null, true),
            AchievementTileUi("c", "Burchlar bilimdoni", "trophy", "teal", true),
            AchievementTileUi("d", "Kazus ustasi", "scales", null, false),
        ),
    ),
    saved = listOf(SavedRowUi(BookmarkType.ARTICLE, 8), SavedRowUi(BookmarkType.POST, 5), SavedRowUi(BookmarkType.TERM, 12)),
    notifyDaily = true,
    textSize = ReaderTextSize.MEDIUM,
)

@AsosPreviews
@Composable
private fun ProfileScreenPreview() {
    AsosTheme { ProfileScreen(uiState = previewState, onAction = {}) }
}

@AsosPreviews
@Composable
private fun ProfileScreenGuestPreview() {
    AsosTheme { ProfileScreen(uiState = ProfileUiState(isLoading = false, isSignedIn = false), onAction = {}) }
}
