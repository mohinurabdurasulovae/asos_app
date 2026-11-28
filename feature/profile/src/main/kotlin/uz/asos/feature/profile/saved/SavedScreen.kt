package uz.asos.feature.profile.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.asos.core.designsystem.component.ArticleNumberBadge
import uz.asos.core.designsystem.component.AsosCard
import uz.asos.core.designsystem.component.AsosSegmentedControl
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosSpacing
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.model.user.Bookmark
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.ui.preview.AsosPreviews
import uz.asos.core.ui.state.EmptyState
import uz.asos.core.ui.state.ErrorState
import uz.asos.core.ui.state.LoadingState
import uz.asos.feature.profile.R

private val Tabs = listOf(BookmarkType.ARTICLE, BookmarkType.CASE)

@Composable
internal fun SavedRoute(
    onBack: () -> Unit,
    onOpenArticle: (number: Int) -> Unit,
    onOpenCase: (id: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SavedScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                SavedAction.OnBackClick -> onBack()
                is SavedAction.OnItemClick -> {
                    val bookmark = action.bookmark
                    when (bookmark.type) {
                        BookmarkType.CASE -> onOpenCase(bookmark.id)
                        else -> bookmark.number?.let(onOpenArticle)
                    }
                }
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
internal fun SavedScreen(
    uiState: SavedUiState,
    onAction: (SavedAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AsosColors.Background)
            .statusBarsPadding(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = AsosSpacing.xs, end = AsosSpacing.screenGutter),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onAction(SavedAction.OnBackClick) }) {
                Icon(
                    imageVector = AsosIcons.ChevronLeft,
                    contentDescription = stringResource(R.string.profile_saved_back),
                    tint = AsosColors.Navy,
                    modifier = Modifier.size(24.dp),
                )
            }
            Text(
                text = stringResource(R.string.profile_saved_title),
                style = AsosTextStyles.ScreenTitle,
                color = AsosColors.Navy,
                modifier = Modifier.semantics { heading() },
            )
        }

        AsosSegmentedControl(
            options = Tabs.map { stringResource(it.labelRes()) },
            selectedIndex = Tabs.indexOf(uiState.selectedType).coerceAtLeast(0),
            onSelect = { index -> onAction(SavedAction.OnTypeSelect(Tabs[index])) },
            modifier = Modifier.padding(
                horizontal = AsosSpacing.screenGutter,
                vertical = AsosSpacing.s,
            ),
        )

        when {
            uiState.errorMessage != null && uiState.isEmpty -> ErrorState(
                message = uiState.errorMessage,
                onRetry = { onAction(SavedAction.OnRetry) },
            )

            uiState.isLoading && uiState.isEmpty -> LoadingState(
                blocks = listOf(72.dp, 72.dp, 72.dp),
            )

            uiState.isEmpty -> EmptyState(
                title = stringResource(R.string.profile_saved_empty_title),
                message = stringResource(
                    if (uiState.selectedType == BookmarkType.CASE) {
                        R.string.profile_saved_empty_cases
                    } else {
                        R.string.profile_saved_empty_articles
                    },
                ),
                icon = AsosIcons.Bookmark,
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(AsosSpacing.screenGutter),
                verticalArrangement = Arrangement.spacedBy(AsosSpacing.s),
            ) {
                items(uiState.items, key = { "${it.type.apiValue}-${it.id}" }) { bookmark ->
                    SavedRow(
                        bookmark = bookmark,
                        onClick = { onAction(SavedAction.OnItemClick(bookmark)) },
                        onRemove = { onAction(SavedAction.OnRemoveClick(bookmark)) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SavedRow(bookmark: Bookmark, onClick: () -> Unit, onRemove: () -> Unit) {
    AsosCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(AsosSpacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsosSpacing.m),
        ) {
            bookmark.number?.let { number -> ArticleNumberBadge(text = number.toString()) }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = bookmark.title,
                    style = AsosTextStyles.RowTitle,
                    color = AsosColors.Navy,
                    maxLines = 2,
                )
                if (bookmark.subtitle.isNotBlank()) {
                    Text(
                        text = bookmark.subtitle,
                        style = AsosTextStyles.BodySmall,
                        color = AsosColors.Text2,
                        maxLines = 2,
                    )
                }
            }
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = AsosIcons.BookmarkFilled,
                    contentDescription = stringResource(R.string.profile_saved_remove),
                    tint = AsosColors.Brand600,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

private fun BookmarkType.labelRes(): Int = when (this) {
    BookmarkType.CASE -> R.string.profile_saved_tab_cases
    else -> R.string.profile_saved_tab_articles
}

@AsosPreviews
@Composable
private fun SavedScreenPreview() {
    AsosTheme {
        SavedScreen(
            uiState = SavedUiState(
                isLoading = false,
                items = listOf(
                    Bookmark(1, BookmarkType.ARTICLE, 31, "Shaxsiy hayot daxlsizligi", ""),
                    Bookmark(2, BookmarkType.ARTICLE, 50, "Ta’lim olish huquqi", ""),
                ),
            ),
            onAction = {},
        )
    }
}
