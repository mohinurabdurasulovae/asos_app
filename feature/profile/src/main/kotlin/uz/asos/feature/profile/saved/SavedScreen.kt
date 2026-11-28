/*
 * SavedScreen.kt
 * Module: :feature:profile   ·   Work package: WP-11
 * Screen: Saqlanganlar
 *
 * Not drawn in the design canvas; built from the Profil pieces: back button + title, kind chips
 * with counts, and a white card with one row per saved item (tile, title, excerpt, remove).
 */
package uz.asos.feature.profile.saved

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.asos.core.designsystem.component.AsosChip
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.designsystem.theme.softShadow
import uz.asos.core.model.user.BookmarkType
import uz.asos.core.ui.preview.AsosPreviews
import uz.asos.core.ui.state.EmptyState
import uz.asos.core.ui.state.ErrorState
import uz.asos.core.ui.state.LoadingState
import uz.asos.feature.profile.R
import uz.asos.feature.profile.components.SavedTypeTile
import uz.asos.feature.profile.components.savedLabel

@Composable
internal fun SavedRoute(
    onBack: () -> Unit,
    onOpenItem: (SavedItemUi) -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is SavedEvent.Message -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }
    SavedScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = { action ->
            when (action) {
                SavedAction.OnBack -> onBack()
                SavedAction.OnSignIn -> onSignIn()
                is SavedAction.OnItemClick -> onOpenItem(action.item)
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
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AsosColors.Background),
    ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding()) {
            TopBar(onBack = { onAction(SavedAction.OnBack) })
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                BookmarkType.entries.forEach { type ->
                    val count = uiState.counts[type]
                    AsosChip(
                        label = if (count != null) "${savedLabel(type)} · $count" else savedLabel(type),
                        selected = type == uiState.selected,
                        onClick = { onAction(SavedAction.OnTabSelect(type)) },
                    )
                }
            }
            Box(modifier = Modifier.weight(1f)) {
                when {
                    !uiState.isSignedIn -> EmptyState(
                        title = stringResource(R.string.profile_saved_signin_title),
                        message = stringResource(R.string.profile_saved_signin_message),
                        icon = AsosIcons.Lock,
                        actionLabel = stringResource(R.string.profile_guest_action),
                        onAction = { onAction(SavedAction.OnSignIn) },
                        modifier = Modifier.align(Alignment.Center),
                    )
                    uiState.isLoading && uiState.items.isEmpty() -> LoadingState(blocks = listOf(72.dp, 72.dp, 72.dp))
                    uiState.errorMessage != null -> ErrorState(
                        title = stringResource(R.string.profile_saved_load_error),
                        message = uiState.errorMessage,
                        onRetry = { onAction(SavedAction.OnRetry) },
                    )
                    uiState.items.isEmpty() -> EmptyState(
                        title = stringResource(R.string.profile_saved_empty_title),
                        message = stringResource(R.string.profile_saved_empty_message),
                        icon = AsosIcons.Bookmark,
                        modifier = Modifier.align(Alignment.Center),
                    )
                    else -> SavedList(items = uiState.items, onAction = onAction)
                }
            }
        }
        SnackbarHost(snackbarHostState, Modifier.align(Alignment.BottomCenter).padding(bottom = 16.dp))
    }
}

@Composable
private fun TopBar(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val backLabel = stringResource(R.string.profile_saved_back)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(AsosShapes.R14)
                .background(AsosColors.Surface)
                .clickable(role = Role.Button, onClick = onBack)
                .clearAndSetSemantics { contentDescription = backLabel },
            contentAlignment = Alignment.Center,
        ) {
            Icon(AsosIcons.ChevronLeft, contentDescription = null, tint = AsosColors.Navy, modifier = Modifier.size(22.dp))
        }
        Text(
            text = stringResource(R.string.profile_saved),
            style = AsosTextStyles.ScreenTitle.copy(fontSize = 22.sp, lineHeight = 28.sp),
            color = AsosColors.Navy,
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun SavedList(items: List<SavedItemUi>, onAction: (SavedAction) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 32.dp),
    ) {
        itemsIndexed(items, key = { _, item -> "${item.type}-${item.id}" }) { index, item ->
            val shape = when {
                items.size == 1 -> AsosShapes.R22
                index == 0 -> RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                index == items.lastIndex -> RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
                else -> RoundedCornerShape(0.dp)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(if (items.size == 1) Modifier.softShadow(AsosShapes.R22) else Modifier)
                    .clip(shape)
                    .background(AsosColors.Surface),
            ) {
                SavedRow(item = item, onClick = { onAction(SavedAction.OnItemClick(item)) }, onRemove = { onAction(SavedAction.OnRemove(item)) })
                if (index < items.lastIndex) HorizontalDivider(thickness = 1.dp, color = AsosColors.Divider)
            }
        }
    }
}

@Composable
private fun SavedRow(item: SavedItemUi, onClick: () -> Unit, onRemove: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 16.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        if (item.type == BookmarkType.ARTICLE && item.number != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(AsosColors.Navy, AsosShapes.R12),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.number.toString(),
                    style = AsosTextStyles.SerifRoman.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                    color = AsosColors.Surface,
                )
            }
        } else {
            SavedTypeTile(item.type)
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
                text = item.title,
                style = AsosTextStyles.CardTitle.copy(fontSize = 15.sp, fontWeight = FontWeight.Bold),
                color = AsosColors.Navy,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (item.subtitle != null) {
                Text(
                    text = item.subtitle,
                    style = AsosTextStyles.Meta.copy(lineHeight = 17.sp),
                    color = AsosColors.Text2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        val removeLabel = stringResource(R.string.profile_saved_remove)
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(AsosShapes.R12)
                .clickable(role = Role.Button, onClick = onRemove)
                .clearAndSetSemantics { contentDescription = removeLabel },
            contentAlignment = Alignment.Center,
        ) {
            Icon(AsosIcons.BookmarkFilled, contentDescription = null, tint = AsosColors.Brand600, modifier = Modifier.size(20.dp))
        }
    }
}

@AsosPreviews
@Composable
private fun SavedScreenPreview() {
    AsosTheme {
        SavedScreen(
            uiState = SavedUiState(
                selected = BookmarkType.ARTICLE,
                counts = mapOf(BookmarkType.ARTICLE to 2, BookmarkType.POST to 5, BookmarkType.TERM to 12, BookmarkType.CASE to 0),
                isLoading = false,
                items = listOf(
                    SavedItemUi(BookmarkType.ARTICLE, 51, 50, "50-modda", "Ta’lim olish huquqi", "Har kim ta’lim olish huquqiga ega."),
                    SavedItemUi(BookmarkType.ARTICLE, 28, 27, "27-modda", "27-modda", "Har kim shaxsiy erkinlik va daxlsizlik huquqiga ega."),
                ),
            ),
            onAction = {},
        )
    }
}
