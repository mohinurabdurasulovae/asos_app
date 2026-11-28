/*
 * PostDetailScreen.kt
 * Module: :feature:community   ·   Work package: WP-12
 * Screen: Muhokama (design artboard: Post.dc.html)
 *
 * [PostDetailRoute] is stateful (ViewModel, snackbars, navigation, share sheet);
 * [PostDetailScreen] is stateless and previewable.
 */
package uz.asos.feature.community.post

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.asos.core.common.text.UzbekFormatters
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.model.community.Comment
import uz.asos.core.model.community.PostDetail
import uz.asos.core.ui.preview.AsosPreviews
import uz.asos.core.ui.state.ErrorState
import uz.asos.core.ui.state.LoadingState
import uz.asos.feature.community.R
import uz.asos.feature.community.post.components.CommentsHeader
import uz.asos.feature.community.post.components.LawyerAnswerCard
import uz.asos.feature.community.post.components.PostActionBar
import uz.asos.feature.community.post.components.PostBody
import uz.asos.feature.community.post.components.PostDetailTopBar
import uz.asos.feature.community.post.components.ReplyComposer
import uz.asos.feature.community.post.components.ReplyThread
import uz.asos.feature.community.post.components.SectionBand

@Composable
internal fun PostDetailRoute(
    onBack: () -> Unit,
    onOpenArticle: (Int) -> Unit,
    onOpenLegalHelp: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PostDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusRequester = remember { FocusRequester() }
    val context = LocalContext.current

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is PostDetailEvent.Message -> snackbarHostState.showSnackbar(event.text)
                PostDetailEvent.RequireSignIn -> onSignIn()
                PostDetailEvent.FocusComposer -> runCatching { focusRequester.requestFocus() }
            }
        }
    }
    LifecycleResumeEffect(Unit) {
        viewModel.onAction(PostDetailAction.OnResume)
        onPauseOrDispose { }
    }

    PostDetailScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        focusRequester = focusRequester,
        onAction = { action ->
            when (action) {
                PostDetailAction.OnBack -> onBack()
                PostDetailAction.OnSignInClick -> onSignIn()
                is PostDetailAction.OnArticleClick -> onOpenArticle(action.number)
                PostDetailAction.OnLegalHelpClick -> onOpenLegalHelp()
                PostDetailAction.OnShareClick -> uiState.post?.let { sharePost(context, it) }
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
internal fun PostDetailScreen(
    uiState: PostDetailUiState,
    onAction: (PostDetailAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    focusRequester: FocusRequester = remember { FocusRequester() },
) {
    val post = uiState.post
    Scaffold(
        modifier = modifier,
        containerColor = AsosColors.Surface,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            PostDetailTopBar(
                communityRef = post?.summary?.community,
                community = uiState.community,
                isJoining = uiState.isJoining,
                onBack = { onAction(PostDetailAction.OnBack) },
                onJoinClick = { onAction(PostDetailAction.OnJoinClick) },
            )
        },
        bottomBar = {
            if (post != null) {
                ReplyComposer(
                    draft = uiState.reply,
                    isSignedIn = uiState.isSignedIn,
                    focusRequester = focusRequester,
                    onTextChange = { onAction(PostDetailAction.OnReplyTextChange(it)) },
                    onAnonymousChange = { onAction(PostDetailAction.OnReplyAnonymousChange(it)) },
                    onCancelReply = { onAction(PostDetailAction.OnCancelReply) },
                    onSend = { onAction(PostDetailAction.OnSendReply) },
                    onSignIn = { onAction(PostDetailAction.OnSignInClick) },
                )
            }
        },
    ) { padding ->
        val error = uiState.errorMessage
        Box(
            Modifier
                .fillMaxSize()
                .padding(padding),
        ) {
            when {
                uiState.isLoading -> LoadingState(
                    modifier = Modifier.padding(20.dp),
                    blocks = listOf(36.dp, 60.dp, 140.dp, 40.dp, 200.dp),
                )
                post == null -> ErrorState(
                    message = error ?: stringResource(R.string.community_post_load_error),
                    title = stringResource(R.string.community_post_load_error),
                    onRetry = { onAction(PostDetailAction.OnRetry) },
                    modifier = Modifier.padding(vertical = 32.dp),
                )
                else -> PostContent(uiState = uiState, post = post, onAction = onAction)
            }
        }
    }
}

@Composable
private fun PostContent(
    uiState: PostDetailUiState,
    post: PostDetail,
    onAction: (PostDetailAction) -> Unit,
) {
    val postAuthorId = post.summary.author.id
    val isPostAuthor: (Comment) -> Boolean = { comment ->
        (postAuthorId != null && comment.author.id == postAuthorId) || (post.isMine && comment.isMine)
    }
    val onReply: (Comment) -> Unit = { comment ->
        onAction(PostDetailAction.OnReplyClick(comment.id, comment.author.name))
    }
    val best = uiState.bestAnswer
    val threads = uiState.threads

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 24.dp),
    ) {
        item(key = "post") {
            PostBody(
                post = post,
                nowMillis = uiState.nowMillis,
                onArticleClick = { onAction(PostDetailAction.OnArticleClick(it)) },
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp),
            )
        }
        item(key = "actions") {
            PostActionBar(
                summary = post.summary,
                onUpvote = { onAction(PostDetailAction.OnUpvote) },
                onDownvote = { onAction(PostDetailAction.OnDownvote) },
                onSave = { onAction(PostDetailAction.OnSaveClick) },
                onShare = { onAction(PostDetailAction.OnShareClick) },
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 18.dp),
            )
        }
        item(key = "band") { SectionBand() }
        item(key = "comments-header") {
            CommentsHeader(
                count = post.summary.commentCount,
                sort = uiState.commentSort,
                isSortLoading = uiState.isSortLoading,
                onSortToggle = { onAction(PostDetailAction.OnCommentSortToggle) },
                modifier = Modifier.padding(start = 20.dp, end = 12.dp, top = 18.dp, bottom = 8.dp),
            )
        }
        best?.let { answer ->
            item(key = "best-${answer.id}") {
                LawyerAnswerCard(
                    comment = answer,
                    myVote = uiState.commentVotes[answer.id] ?: 0,
                    disclaimer = post.disclaimer,
                    nowMillis = uiState.nowMillis,
                    onUpvote = { onAction(PostDetailAction.OnCommentUpvote(answer.id)) },
                    onReply = { onReply(answer) },
                    onArticleClick = { onAction(PostDetailAction.OnArticleClick(it)) },
                    onWriteLawyer = { onAction(PostDetailAction.OnLegalHelpClick) },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            }
        }
        if (best == null && threads.isEmpty()) {
            item(key = "no-comments") {
                Text(
                    text = stringResource(R.string.community_no_comments),
                    style = AsosTextStyles.BodySmall,
                    color = AsosColors.Text2,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                )
            }
        }
        items(threads, key = { "c-${it.id}" }) { comment ->
            ReplyThread(
                comment = comment,
                expanded = comment.id in uiState.expandedThreads,
                isPostAuthor = isPostAuthor,
                myVotes = uiState.commentVotes,
                nowMillis = uiState.nowMillis,
                onUpvote = { onAction(PostDetailAction.OnCommentUpvote(it)) },
                onReply = onReply,
                onToggleReplies = { onAction(PostDetailAction.OnToggleReplies(comment.id)) },
                modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp),
            )
        }
    }
}

private fun sharePost(context: Context, post: PostDetail) {
    val text = buildString {
        append(UzbekFormatters.display(post.summary.title))
        val body = post.body.ifBlank { post.summary.excerpt.orEmpty() }
        if (body.isNotBlank()) append("\n\n").append(UzbekFormatters.display(body.take(600)))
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
private fun PostDetailLoadingPreview() {
    AsosTheme { PostDetailScreen(uiState = PostDetailUiState(postId = 1), onAction = {}) }
}
