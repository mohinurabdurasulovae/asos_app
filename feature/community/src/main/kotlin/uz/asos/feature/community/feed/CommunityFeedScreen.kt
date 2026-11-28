/*
 * CommunityFeedScreen.kt
 * Module: :feature:community   ·   Work package: WP-12
 * Screen: Hamjamiyat (design artboard: Hamjamiyat.dc.html)
 *
 * [CommunityFeedRoute] is stateful (ViewModel, snackbars, navigation, share sheet);
 * [CommunityFeedScreen] is stateless and previewable.
 */
package uz.asos.feature.community.feed

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import uz.asos.core.common.text.UzbekFormatters
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosShapes
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.model.community.PostSort
import uz.asos.core.model.community.PostSummary
import uz.asos.core.ui.preview.AsosPreviews
import uz.asos.core.ui.state.EmptyState
import uz.asos.core.ui.state.ErrorState
import uz.asos.core.ui.state.LoadingState
import uz.asos.feature.community.R
import uz.asos.feature.community.feed.components.AskComposerPrompt
import uz.asos.feature.community.feed.components.AskQuestionButton
import uz.asos.feature.community.feed.components.AskQuestionSheet
import uz.asos.feature.community.feed.components.CommunityTopBar
import uz.asos.feature.community.feed.components.CommunityTopicChips
import uz.asos.feature.community.feed.components.FeedSortTabs
import uz.asos.feature.community.feed.components.PostCard

@Composable
internal fun CommunityFeedRoute(
    onOpenPost: (Int) -> Unit,
    onOpenBookmarks: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CommunityFeedViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is CommunityFeedEvent.Message -> snackbarHostState.showSnackbar(event.text)
                is CommunityFeedEvent.OpenPost -> onOpenPost(event.postId)
                CommunityFeedEvent.RequireSignIn -> onSignIn()
            }
        }
    }
    LifecycleResumeEffect(Unit) {
        viewModel.onAction(CommunityFeedAction.OnResume)
        onPauseOrDispose { }
    }

    CommunityFeedScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = { action ->
            when (action) {
                is CommunityFeedAction.OnPostClick -> onOpenPost(action.postId)
                CommunityFeedAction.OnBookmarksClick -> if (uiState.isSignedIn) onOpenBookmarks() else onSignIn()
                CommunityFeedAction.OnSignInClick -> onSignIn()
                is CommunityFeedAction.OnShareClick ->
                    uiState.posts.firstOrNull { it.id == action.postId }?.let { sharePost(context, it) }
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CommunityFeedScreen(
    uiState: CommunityFeedUiState,
    onAction: (CommunityFeedAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    val listState = rememberLazyListState()
    LoadMoreEffect(listState = listState, enabled = uiState.hasMore && !uiState.isLoadingMore) {
        onAction(CommunityFeedAction.OnLoadMore)
    }

    Scaffold(
        modifier = modifier,
        containerColor = AsosColors.Surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            AskQuestionButton(onClick = { onAction(CommunityFeedAction.OnAskClick()) })
        },
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = uiState.isRefreshing,
            onRefresh = { onAction(CommunityFeedAction.OnResume) },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 96.dp),
            ) {
                item(key = "top") {
                    CommunityTopBar(
                        isSearchOpen = uiState.isSearchOpen,
                        query = uiState.query,
                        onQueryChange = { onAction(CommunityFeedAction.OnQueryChange(it)) },
                        onSearchToggle = { onAction(CommunityFeedAction.OnSearchToggle) },
                        onBookmarksClick = { onAction(CommunityFeedAction.OnBookmarksClick) },
                    )
                }
                item(key = "communities") {
                    CommunityTopicChips(
                        communities = uiState.communities,
                        selectedSlug = uiState.selectedSlug,
                        onSelect = { onAction(CommunityFeedAction.OnCommunityClick(it)) },
                        modifier = Modifier.padding(bottom = 14.dp),
                    )
                }
                item(key = "composer") {
                    AskComposerPrompt(
                        initials = uiState.userInitials,
                        onClick = { onAction(CommunityFeedAction.OnAskClick()) },
                        onAnonymousClick = { onAction(CommunityFeedAction.OnAskClick(anonymous = true)) },
                        modifier = Modifier.padding(horizontal = 20.dp),
                    )
                }
                uiState.articleNumber?.let { number ->
                    item(key = "article-filter") {
                        ArticleFilterChip(
                            number = number,
                            onClear = { onAction(CommunityFeedAction.OnClearArticleFilter) },
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp),
                        )
                    }
                }
                item(key = "sort") {
                    FeedSortTabs(
                        selected = uiState.sort,
                        onSelect = { onAction(CommunityFeedAction.OnSortClick(it)) },
                        modifier = Modifier.padding(top = 10.dp),
                    )
                }

                feedBody(uiState, onAction)
            }
        }
    }

    uiState.askForm?.let { form ->
        AskQuestionSheet(
            form = form,
            communities = uiState.communities,
            onDismiss = { onAction(CommunityFeedAction.OnAskDismiss) },
            onTitleChange = { onAction(CommunityFeedAction.OnAskTitleChange(it)) },
            onBodyChange = { onAction(CommunityFeedAction.OnAskBodyChange(it)) },
            onCommunityChange = { onAction(CommunityFeedAction.OnAskCommunityChange(it)) },
            onArticleChange = { onAction(CommunityFeedAction.OnAskArticleChange(it)) },
            onAnonymousChange = { onAction(CommunityFeedAction.OnAskAnonymousChange(it)) },
            onSubmit = { onAction(CommunityFeedAction.OnAskSubmit) },
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.feedBody(
    uiState: CommunityFeedUiState,
    onAction: (CommunityFeedAction) -> Unit,
) {
    val error = uiState.errorMessage
    when {
        uiState.isLoading -> item(key = "loading") {
            LoadingState(
                modifier = Modifier.padding(20.dp),
                blocks = listOf(150.dp, 150.dp, 150.dp),
            )
        }
        error != null -> item(key = "error") {
            ErrorState(
                message = error,
                onRetry = { onAction(CommunityFeedAction.OnRetry) },
                title = stringResource(R.string.community_load_error),
                modifier = Modifier.padding(vertical = 32.dp),
            )
        }
        uiState.needsSignInForSort -> item(key = "signin") {
            EmptyState(
                title = stringResource(R.string.community_subscriptions_signin),
                icon = AsosIcons.People,
                actionLabel = stringResource(R.string.community_signin_action),
                onAction = { onAction(CommunityFeedAction.OnSignInClick) },
                modifier = Modifier.padding(vertical = 32.dp),
            )
        }
        uiState.posts.isEmpty() -> item(key = "empty") {
            val subscriptions = uiState.sort == PostSort.SUBSCRIPTIONS
            EmptyState(
                title = stringResource(if (subscriptions) R.string.community_subscriptions_empty else R.string.community_empty_title),
                message = stringResource(if (subscriptions) R.string.community_subscriptions_empty_message else R.string.community_empty_message),
                icon = AsosIcons.Comment,
                actionLabel = stringResource(R.string.community_ask),
                onAction = { onAction(CommunityFeedAction.OnAskClick()) },
                modifier = Modifier.padding(vertical = 32.dp),
            )
        }
        else -> {
            items(uiState.posts, key = { it.id }) { post ->
                PostCard(
                    post = post,
                    nowMillis = uiState.nowMillis,
                    onClick = { onAction(CommunityFeedAction.OnPostClick(post.id)) },
                    onUpvote = { onAction(CommunityFeedAction.OnUpvote(post.id)) },
                    onDownvote = { onAction(CommunityFeedAction.OnDownvote(post.id)) },
                    onSave = { onAction(CommunityFeedAction.OnSaveClick(post.id)) },
                    onShare = { onAction(CommunityFeedAction.OnShareClick(post.id)) },
                )
                Spacer(
                    Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(AsosColors.Background),
                )
            }
            if (uiState.isLoadingMore) {
                item(key = "more") {
                    Box(Modifier.fillMaxWidth().padding(20.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = AsosColors.Brand600, strokeWidth = 2.5.dp, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ArticleFilterChip(number: Int, onClear: () -> Unit, modifier: Modifier = Modifier) {
    val clearLabel = stringResource(R.string.community_clear_filter)
    Row(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .clip(AsosShapes.Pill)
                .background(AsosColors.Navy)
                .clickable(role = Role.Button, onClickLabel = clearLabel, onClick = onClear)
                .padding(start = 14.dp, end = 10.dp, top = 7.dp, bottom = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = stringResource(R.string.community_article_filter, number),
                style = AsosTextStyles.Tag,
                color = AsosColors.Surface,
            )
            Icon(AsosIcons.Close, contentDescription = clearLabel, tint = AsosColors.Surface, modifier = Modifier.size(14.dp))
        }
    }
}

/** Asks for the next page when the last few rows come into view. */
@Composable
private fun LoadMoreEffect(listState: LazyListState, enabled: Boolean, onLoadMore: () -> Unit) {
    val nearEnd by remember(listState) {
        derivedStateOf {
            val info = listState.layoutInfo
            val last = info.visibleItemsInfo.lastOrNull()?.index ?: 0
            info.totalItemsCount > 0 && last >= info.totalItemsCount - 3
        }
    }
    LaunchedEffect(listState, enabled) {
        if (!enabled) return@LaunchedEffect
        snapshotFlow { nearEnd }.distinctUntilChanged().filter { it }.collect { onLoadMore() }
    }
}

private fun sharePost(context: Context, post: PostSummary) {
    val text = buildString {
        append(UzbekFormatters.display(post.title))
        post.excerpt?.let { append("\n\n").append(UzbekFormatters.display(it)) }
        append("\n\n— ").append(context.getString(R.string.community_share_footer))
    }
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    context.startActivity(Intent.createChooser(send, context.getString(R.string.community_share)))
}

@AsosPreviews
@Composable
private fun CommunityFeedScreenPreview() {
    AsosTheme {
        CommunityFeedScreen(
            uiState = CommunityFeedUiState(
                isLoading = false,
                isSignedIn = true,
                userInitials = "AK",
                communities = emptyList(),
                posts = emptyList(),
            ),
            onAction = {},
        )
    }
}
