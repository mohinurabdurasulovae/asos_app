# :feature:community · Hamjamiyat + Muhokama (Community Q&A)

**Work package:** WP-12 (was WP-09). Status: implemented.

| Screen | Design artboard | Entry file | Route |
|---|---|---|---|
| Hamjamiyat | `Hamjamiyat.dc.html` | `feed/CommunityFeedScreen.kt` | `CommunityRoute(articleNumber = 0)` (bottom-bar tab) |
| Muhokama | `Post.dc.html` | `post/PostDetailScreen.kt` | `PostRoute(postId)` |

## Folder layout

```
community/
├── navigation/   communityScreens(navController, onNavigate) — the only file the app module uses
├── feed/         CommunityFeedScreen · ViewModel · UiState · Action
│   └── components/  CommunityTopBar · CommunityTopicChips · AskQuestionButton (composer prompt + FAB)
│                    FeedSortTabs · PostCard (+ VoteColumn) · AskQuestionSheet
├── post/         PostDetailScreen · ViewModel · UiState · Action
│   └── components/  PostHeader (top bar + post body) · PostActionBar · LawyerAnswerCard
│                    ReplyThread (+ CommentsHeader) · ReplyComposer
└── ui/           CommunityFormat (timeAgoUz, compactCountUz) · CommunityVisuals (tones, icons, avatar)
```

## What the screens do

**Hamjamiyat**
- Round community filters (`GET /v1/communities`), "Barchasi" first.
- Sort tabs Ommabop / Yangi / Javobsiz / Obunalar. Obunalar needs an account; guests see a sign-in prompt.
- Search button opens an inline field; the feed reloads 300 ms after typing stops (`q`).
- Opened as `CommunityRoute(articleNumber = 31)` from an article, the feed shows only that article's
  discussions, with a "31-modda bo‘yicha ×" chip to clear the filter.
- Post cards: optimistic up/down votes (rolled back if the request fails), Saqlash, Ulashish (share sheet),
  lawyer's best answer preview, and status chips (awaiting / answered).
- Endless scroll (`page`), pull to refresh, quiet refresh on return.
- "Savol berish" (FAB, composer row or empty state) opens a sheet: community, question (10–255),
  details (20–8000), optional article number (1–155), anonymous switch. After posting, the new
  discussion opens.
- The bookmark button opens Saqlanganlar filtered to posts (`BookmarksRoute(kind = "post")`).

**Muhokama**
- Top bar: community, member count ("2,4 ming a’zo") and Qo‘shilish / A’zosiz.
- Post: author (anonymous authors get a grey avatar), title, body, article chip (opens the article), tags.
- Vote pill, comment count, save, share.
- Comments: "Eng yaxshilari / Yangilari" toggle (`commentSort`), pinned lawyer answer card with the
  article link, disclaimer and "Advokatga yozish" (opens Huquqiy yordam), then threads. Replies show
  the first one until "N ta javobni ko‘rish". The post's author is marked "Muallif".
- Composer at the bottom: answer the post or, after "Javob berish", a comment (the API keeps two
  levels, so a reply to a reply joins the same thread). Optional anonymous answer.

Voting, posting, commenting, saving and joining need an account: guests are sent to Kirish
(`LoginRoute`), which closes itself after signing in and the screen reloads.

## API endpoints used (through `core:data` repositories)

- `GET /v1/communities`, `POST|DELETE /v1/communities/{slug}/join`
- `GET /v1/posts?community&sort&q&article&page&perPage`
- `POST /v1/posts`
- `GET /v1/posts/{id}?commentSort=best|new`
- `POST /v1/posts/{id}/vote`, `POST /v1/comments/{id}/vote`
- `POST /v1/posts/{id}/comments`
- `POST /v1/me/bookmarks`, `DELETE /v1/me/bookmarks/post/{id}`

See [`docs/api/openapi.yaml`](../../docs/api/openapi.yaml).

## Tests

`./gradlew :feature:community:testDebugUnitTest` — feed and discussion ViewModels against
`FakeCommunityRepository` / `CommunitySampleData` from `core:testing`.
