/*
 * HomeScreen.kt
 * Module: :feature:home   ·   Work package: WP-11
 * Screen: Bosh sahifa (design artboard: Main.dc.html)
 *
 * Layout (20 dp gutters, 28 dp gaps between blocks):
 *   HomeTopBar · headline · HomeSearchBar
 *   ArticleOfTheDayCard
 *   TopicsSection (3-column grid)
 *   ContinueLearningSection (horizontal; signed-in users with progress)
 *   DailyQuizCard
 *   HelpShortcutsSection
 *   CommunityHighlightsSection
 *
 * HomeRoute collects the ViewModel; HomeScreen(uiState, onAction) is stateless and previewable.
 */
package uz.asos.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import uz.asos.core.designsystem.theme.AsosColors
import uz.asos.core.designsystem.theme.AsosTextStyles
import uz.asos.core.designsystem.theme.AsosTheme
import uz.asos.core.ui.preview.AsosPreviews
import uz.asos.core.ui.state.ErrorState
import uz.asos.core.ui.state.LoadingState
import uz.asos.feature.home.components.ArticleOfTheDayCard
import uz.asos.feature.home.components.CommunityHighlightsSection
import uz.asos.feature.home.components.ContinueLearningSection
import uz.asos.feature.home.components.DailyQuizCard
import uz.asos.feature.home.components.HelpShortcutsSection
import uz.asos.feature.home.components.HomeSearchBar
import uz.asos.feature.home.components.HomeTopBar
import uz.asos.feature.home.components.TopicsSection

/** Where Bosh sahifa can send the user. Implemented by HomeNavigation. */
internal interface HomeNavigator {
    fun openProfile()
    fun openConstitution()
    fun openSearch()
    fun openArticle(number: Int)
    fun openLearn()
    fun openCase(key: String)
    fun openLegalHelp()
    fun openDictionary(termSlug: String)
    fun openCommunity()
    fun openPost(postId: Int)
    fun openSignIn()
}

@Composable
internal fun HomeRoute(
    navigator: HomeNavigator,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is HomeEvent.Message -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }
    LifecycleResumeEffect(Unit) {
        viewModel.onAction(HomeAction.OnResume)
        onPauseOrDispose { }
    }

    HomeScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onAction = { action ->
            when (action) {
                HomeAction.OnProfileClick -> navigator.openProfile()
                HomeAction.OnSearchClick -> navigator.openSearch()
                HomeAction.OnAllTopicsClick, is HomeAction.OnTopicClick -> navigator.openConstitution()
                is HomeAction.OnArticleClick -> navigator.openArticle(action.number)
                HomeAction.OnAllContinueClick -> navigator.openLearn()
                is HomeAction.OnCaseClick -> navigator.openCase(action.key)
                HomeAction.OnLegalHelpClick, HomeAction.OnAiClick -> navigator.openLegalHelp()
                is HomeAction.OnDictionaryClick -> navigator.openDictionary(action.termSlug)
                HomeAction.OnAllPostsClick -> navigator.openCommunity()
                is HomeAction.OnPostClick -> navigator.openPost(action.postId)
                HomeAction.OnSignInClick -> navigator.openSignIn()
                is HomeAction.OnDailyOptionClick ->
                    if (uiState.isSignedIn) viewModel.onAction(action) else navigator.openSignIn()
                HomeAction.OnSaveArticleOfDay ->
                    if (uiState.isSignedIn) viewModel.onAction(action) else navigator.openSignIn()
                else -> viewModel.onAction(action)
            }
        },
        modifier = modifier,
    )
}

@Composable
internal fun HomeScreen(
    uiState: HomeUiState,
    onAction: (HomeAction) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AsosColors.Background),
    ) {
        when {
            uiState.isLoading && !uiState.hasContent ->
                LoadingState(
                    modifier = Modifier.statusBarsPadding(),
                    blocks = listOf(46.dp, 72.dp, 54.dp, 250.dp, 24.dp, 220.dp),
                )

            uiState.errorMessage != null && !uiState.hasContent ->
                ErrorState(
                    title = stringResource(R.string.home_load_error_title),
                    message = uiState.errorMessage,
                    onRetry = { onAction(HomeAction.OnRetry) },
                    modifier = Modifier.statusBarsPadding(),
                )

            else -> HomeContent(uiState = uiState, onAction = onAction)
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp),
        )
    }
}

private val Gutter = 20.dp

@Composable
private fun HomeContent(
    uiState: HomeUiState,
    onAction: (HomeAction) -> Unit,
) {
    val topInset = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = topInset + 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(28.dp),
    ) {
        item(key = "header") {
            Column(
                modifier = Modifier.padding(horizontal = Gutter),
                verticalArrangement = Arrangement.spacedBy(20.dp),
            ) {
                HomeTopBar(
                    header = uiState.header,
                    onProfileClick = { onAction(HomeAction.OnProfileClick) },
                    onNotificationsClick = { onAction(HomeAction.OnNotificationsClick) },
                )
                val headline = stringResource(R.string.home_headline)
                val accent = stringResource(R.string.home_headline_accent)
                Text(
                    text = buildAnnotatedString {
                        append(headline)
                        append(" ")
                        withStyle(SpanStyle(color = AsosColors.Brand500)) { append(accent) }
                    },
                    style = AsosTextStyles.ScreenTitle.copy(fontSize = 31.sp, lineHeight = 35.3.sp, letterSpacing = (-0.025).em),
                    color = AsosColors.Navy,
                    modifier = Modifier.semantics { heading() },
                )
                HomeSearchBar(onClick = { onAction(HomeAction.OnSearchClick) })
            }
        }

        uiState.articleOfDay?.let { article ->
            item(key = "article-of-day") {
                ArticleOfTheDayCard(
                    article = article,
                    isSaved = uiState.isArticleSaved,
                    onReadClick = { onAction(HomeAction.OnArticleClick(article.number)) },
                    onSaveClick = { onAction(HomeAction.OnSaveArticleOfDay) },
                    modifier = Modifier.padding(horizontal = Gutter),
                )
            }
        }

        if (uiState.topics.isNotEmpty()) {
            item(key = "topics") {
                TopicsSection(
                    topics = uiState.topics,
                    onTopicClick = { onAction(HomeAction.OnTopicClick(it)) },
                    onSeeAll = { onAction(HomeAction.OnAllTopicsClick) },
                    modifier = Modifier.padding(horizontal = Gutter),
                )
            }
        }

        if (uiState.continueReading != null || uiState.caseCard != null) {
            item(key = "continue") {
                ContinueLearningSection(
                    reading = uiState.continueReading,
                    case = uiState.caseCard,
                    onReadingClick = { onAction(HomeAction.OnArticleClick(it)) },
                    onCaseClick = { onAction(HomeAction.OnCaseClick(it)) },
                    onSeeAll = { onAction(HomeAction.OnAllContinueClick) },
                    gutter = Gutter,
                )
            }
        }

        uiState.daily?.let { daily ->
            item(key = "daily") {
                DailyQuizCard(
                    daily = daily,
                    onOptionClick = { onAction(HomeAction.OnDailyOptionClick(it)) },
                    onArticleClick = { onAction(HomeAction.OnArticleClick(it)) },
                    modifier = Modifier.padding(horizontal = Gutter),
                )
            }
        }

        item(key = "help") {
            HelpShortcutsSection(
                help = uiState.help,
                onLegalHelpClick = { onAction(HomeAction.OnLegalHelpClick) },
                onDictionaryClick = { onAction(HomeAction.OnDictionaryClick(it)) },
                onAiClick = { onAction(HomeAction.OnAiClick) },
                modifier = Modifier.padding(horizontal = Gutter),
            )
        }

        if (uiState.posts.isNotEmpty()) {
            item(key = "community") {
                CommunityHighlightsSection(
                    posts = uiState.posts,
                    onPostClick = { onAction(HomeAction.OnPostClick(it)) },
                    onSeeAll = { onAction(HomeAction.OnAllPostsClick) },
                    modifier = Modifier.padding(horizontal = Gutter),
                )
            }
        }
    }
}

// ---------------------------------------------------------------------- previews

private val previewState = HomeUiState(
    isLoading = false,
    isSignedIn = true,
    header = HomeHeaderUi("Xayrli kech", "Aziza", "AK", hasUnread = true),
    articleOfDay = ArticleOfDayUi(33, "“Har kim fikrlash, so‘z va e’tiqod erkinligi huquqiga ega.”", 1, "VII bob · Shaxsiy huquqlar"),
    topics = listOf(
        TopicTileUi("shaxsiy", "Shaxsiy huquqlar", "11 modda", "shield", "brand"),
        TopicTileUi("siyosiy", "Siyosiy huquqlar", "5 modda", "ballot", "purple"),
        TopicTileUi("ijtimoiy", "Ijtimoiy huquqlar", "13 modda", "briefcase", "teal"),
        TopicTileUi("burchlar", "Burchlar", "6 modda", "clipboard", "orange"),
        TopicTileUi("oila", "Oila va yoshlar", "5 modda", "family", "pink"),
        TopicTileUi("sud", "Sud hokimiyati", "11 modda", "scales", "navy"),
    ),
    continueReading = ContinueUi("Ijtimoiy huquqlar", "IX bob", "8 / 13 modda o‘qildi", 62, "Keyingi: 50-modda · Ta’lim →", 50),
    caseCard = CaseCardUi("direktor", "Direktor va telefon: shaxsiy hayot daxlsizligi", "2 / 3 bosqich", 66),
    daily = DailyQuestionUi(
        meta = "Shaxsiy huquqlar · O‘rta",
        streakLabel = "7 kun ketma-ket",
        body = "Konstitutsiyaga ko‘ra, shaxs sud qarorisiz necha soatdan ortiq ushlab turilishi mumkin emas?",
        options = listOf(DailyOptionUi(1, "24 soat"), DailyOptionUi(2, "48 soat"), DailyOptionUi(3, "72 soat"), DailyOptionUi(4, "12 soat")),
        points = 20,
    ),
    help = HelpUi(lawyersOnline = 3, termOfDay = "Daxlsizlik", termSlug = "daxlsizlik"),
    posts = listOf(
        PostUi(1, "Uy-joy", "teal", "Anonim · 2 soat oldin", "Uy egasi ruxsatsiz kvartiraga kirib turibdi. Bu qonuniymi?", 128, 34, PostBadge.LAWYER_ANSWERED),
        PostUi(2, "Ta’lim", "brand", "Jasur T. · 5 soat oldin", "Kontrakt to‘lovi kechiksa, talabani darsga kiritmaslik mumkinmi?", 76, 19, PostBadge.IN_DISCUSSION),
    ),
)

@AsosPreviews
@Composable
private fun HomeScreenPreview() {
    AsosTheme { HomeScreen(uiState = previewState, onAction = {}) }
}

@AsosPreviews
@Composable
private fun HomeScreenGuestPreview() {
    AsosTheme {
        HomeScreen(
            uiState = previewState.copy(isSignedIn = false, header = HomeHeaderUi("Xayrli kech"), continueReading = null),
            onAction = {},
        )
    }
}
