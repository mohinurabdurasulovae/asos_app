package uz.asos.feature.search

import androidx.compose.foundation.background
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
import uz.asos.core.designsystem.component.AsosChip
import uz.asos.core.designsystem.component.AsosSearchField
import uz.asos.core.designsystem.icon.AsosIcons
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosSpacing
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.model.search.SearchArticle
import uz.asos.core.model.search.SearchPost
import uz.asos.core.model.search.SearchResults
import uz.asos.core.model.search.SearchTerm
import uz.asos.core.ui.preview.AsosPreviews
import uz.asos.core.ui.state.EmptyState
import uz.asos.core.ui.state.ErrorState
import uz.asos.core.ui.state.LoadingState

@Composable
internal fun SearchRoute(
    onBack: () -> Unit,
    onOpenArticle: (number: Int) -> Unit,
    onOpenTerm: (slug: String) -> Unit,
    onOpenPost: (postId: Int) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    SearchScreen(
        uiState = uiState,
        onAction = { action ->
            when (action) {
                SearchAction.OnBackClick -> onBack()
                is SearchAction.OnArticleClick -> onOpenArticle(action.number)
                is SearchAction.OnTermClick -> onOpenTerm(action.slug)
                is SearchAction.OnPostClick -> onOpenPost(action.postId)
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
internal fun SearchScreen(
    uiState: SearchUiState,
    onAction: (SearchAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AsosColors.Background)
            .statusBarsPadding(),
    ) {
        SearchHeader(
            query = uiState.query,
            onQueryChange = { onAction(SearchAction.OnQueryChange(it)) },
            onClear = { onAction(SearchAction.OnQueryClear) },
            onBack = { onAction(SearchAction.OnBackClick) },
        )

        Box(modifier = Modifier.fillMaxSize()) {
            when {
                uiState.errorMessage != null -> ErrorState(
                    message = uiState.errorMessage,
                    onRetry = { onAction(SearchAction.OnRetry) },
                )

                uiState.isIdle -> SuggestionsBlock(onPick = { onAction(SearchAction.OnQueryChange(it)) })

                uiState.isLoading && uiState.results.isEmpty -> LoadingState(
                    blocks = listOf(24.dp, 72.dp, 72.dp, 72.dp),
                )

                uiState.showEmpty -> EmptyState(
                    title = stringResource(R.string.search_empty_title),
                    message = stringResource(R.string.search_empty_message),
                )

                else -> ResultsList(results = uiState.results, onAction = onAction)
            }
        }
    }
}

@Composable
private fun SearchHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit,
    onBack: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = AsosSpacing.xs, end = AsosSpacing.screenGutter, top = AsosSpacing.s, bottom = AsosSpacing.s),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AsosSpacing.xs),
    ) {
        IconButton(onClick = onBack) {
            Icon(
                imageVector = AsosIcons.ChevronLeft,
                contentDescription = stringResource(R.string.search_back),
                tint = AsosColors.Navy,
                modifier = Modifier.size(24.dp),
            )
        }
        /* Tozalash tugmasi maydonning o'z ichida — bu yerda takrorlamaymiz. */
        AsosSearchField(
            value = query,
            onValueChange = { input -> if (input.isEmpty()) onClear() else onQueryChange(input) },
            placeholder = stringResource(R.string.search_placeholder),
            accessibilityLabel = stringResource(R.string.search_title),
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun SuggestionsBlock(onPick: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(AsosSpacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(AsosSpacing.m),
    ) {
        Text(
            text = stringResource(R.string.search_hint_title),
            style = AsosTextStyles.SectionTitle,
            color = AsosColors.Navy,
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = stringResource(R.string.search_hint_message),
            style = AsosTextStyles.BodySmall,
            color = AsosColors.Text2,
        )
        Text(
            text = stringResource(R.string.search_suggestions_title),
            style = AsosTextStyles.Overline,
            color = AsosColors.Text2,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(AsosSpacing.s)) {
            SearchUiState.SUGGESTIONS.take(3).forEach { suggestion ->
                AsosChip(label = suggestion, selected = false, onClick = { onPick(suggestion) })
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(AsosSpacing.s)) {
            SearchUiState.SUGGESTIONS.drop(3).forEach { suggestion ->
                AsosChip(label = suggestion, selected = false, onClick = { onPick(suggestion) })
            }
        }
    }
}

@Composable
private fun ResultsList(results: SearchResults, onAction: (SearchAction) -> Unit) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(AsosSpacing.screenGutter),
        verticalArrangement = Arrangement.spacedBy(AsosSpacing.s),
    ) {
        if (results.articles.isNotEmpty()) {
            item(key = "articles") { ResultSectionTitle(stringResource(R.string.search_section_articles)) }
            items(results.articles, key = { "a${it.number}" }) { article ->
                ArticleResultCard(article = article, onClick = { onAction(SearchAction.OnArticleClick(article.number)) })
            }
        }
        if (results.terms.isNotEmpty()) {
            item(key = "terms") { ResultSectionTitle(stringResource(R.string.search_section_terms)) }
            items(results.terms, key = { "t${it.slug}" }) { term ->
                TermResultCard(term = term, onClick = { onAction(SearchAction.OnTermClick(term.slug)) })
            }
        }
        if (results.posts.isNotEmpty()) {
            item(key = "posts") { ResultSectionTitle(stringResource(R.string.search_section_posts)) }
            items(results.posts, key = { "p${it.id}" }) { post ->
                PostResultCard(post = post, onClick = { onAction(SearchAction.OnPostClick(post.id)) })
            }
        }
    }
}

@Composable
private fun ResultSectionTitle(title: String) {
    Text(
        text = title,
        style = AsosTextStyles.Overline,
        color = AsosColors.Text2,
        modifier = Modifier
            .padding(top = AsosSpacing.s, bottom = AsosSpacing.xxs)
            .semantics { heading() },
    )
}

@Composable
private fun ArticleResultCard(article: SearchArticle, onClick: () -> Unit) {
    AsosCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(AsosSpacing.m),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AsosSpacing.m),
        ) {
            val numberLabel = stringResource(R.string.search_article_number, article.number)
            /* Ba'zi moddalarning nomi yo'q — unda raqamning o'zi sarlavha bo'ladi,
             * aks holda «44-modda» ikki marta chiqib qolardi. */
            val name = article.title.trim().takeIf { it.isNotEmpty() && it != numberLabel }
            ArticleNumberBadge(text = article.number.toString())
            Column(modifier = Modifier.weight(1f)) {
                if (name == null) {
                    Text(text = numberLabel, style = AsosTextStyles.RowTitle, color = AsosColors.Navy)
                } else {
                    Text(text = numberLabel, style = AsosTextStyles.Meta, color = AsosColors.Text2)
                    Text(text = name, style = AsosTextStyles.RowTitle, color = AsosColors.Navy)
                }
            }
            Icon(
                imageVector = AsosIcons.ChevronRight,
                contentDescription = null,
                tint = AsosColors.Text2,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun TermResultCard(term: SearchTerm, onClick: () -> Unit) {
    AsosCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(AsosSpacing.m),
            verticalArrangement = Arrangement.spacedBy(AsosSpacing.xxs),
        ) {
            Text(text = term.term, style = AsosTextStyles.RowTitle, color = AsosColors.Navy)
            if (term.shortDefinition.isNotBlank()) {
                Text(
                    text = term.shortDefinition,
                    style = AsosTextStyles.BodySmall,
                    color = AsosColors.Text2,
                    maxLines = 2,
                )
            }
        }
    }
}

@Composable
private fun PostResultCard(post: SearchPost, onClick: () -> Unit) {
    AsosCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(AsosSpacing.m),
            verticalArrangement = Arrangement.spacedBy(AsosSpacing.xxs),
        ) {
            Text(text = post.title, style = AsosTextStyles.RowTitle, color = AsosColors.Navy, maxLines = 2)
            Text(
                text = stringResource(R.string.search_post_meta, post.upvotes, post.commentCount),
                style = AsosTextStyles.Meta,
                color = AsosColors.Text2,
            )
        }
    }
}

@AsosPreviews
@Composable
private fun SearchScreenPreview() {
    AsosTheme {
        SearchScreen(
            uiState = SearchUiState(
                query = "ta’lim",
                results = SearchResults(
                    query = "ta’lim",
                    articles = listOf(SearchArticle(50, "Ta’lim olish huquqi", "50")),
                    terms = listOf(SearchTerm("talim", "Ta’lim", "Bilim olish jarayoni.")),
                    posts = listOf(SearchPost(1, "Maktabda majburiy to‘lov bo‘ladimi?", 12, 4)),
                ),
            ),
            onAction = {},
        )
    }
}

@AsosPreviews
@Composable
private fun SearchScreenIdlePreview() {
    AsosTheme {
        SearchScreen(uiState = SearchUiState(), onAction = {})
    }
}
