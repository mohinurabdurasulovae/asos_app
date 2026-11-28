# :feature:home · Bosh sahifa

**Work package:** WP-11

| Screen | Design artboard | Entry file | Route |
|---|---|---|---|
| Bosh sahifa | `Main.dc.html` | `HomeScreen.kt` | `HomeRoute` (tab, start screen) |

## API endpoints used

| Endpoint | Token | Used for |
|---|---|---|
| `GET /v1/home` | optional | The whole screen in one call. Guests get no user / continue card. |
| `POST /v1/daily-question/answer` | required | "Kunlik savol" answered on the card. |
| `POST /v1/me/bookmarks` (`articleNumber`) | required | "Saqlash" on Kun moddasi. |

## Where things go

| Tap | Opens |
|---|---|
| Avatar | Profil tab |
| Search bar, Mavzular, "Barchasi" | Konstitutsiya tab (its search finds articles) |
| "Sodda tilda o‘qish", reading card, daily-question article link | Modda reader |
| "Hammasi" (Davom ettiring) | O‘rganish tab |
| Case card | `CaseRoute` (Kazus — not built yet, shows "Tez orada") |
| Huquqiy yordam, Asos AI | Huquqiy yordam |
| Lug‘at | `DictionaryRoute` (not built yet) |
| "Barchasi" (Hamjamiyatda), post | Hamjamiyat / `PostRoute` (not built yet) |
| Daily question / Saqlash as a guest | Kirish |

## Done

- [x] Screen matches the design artboard
- [x] Loading, error, guest states; quiet refresh when coming back
- [x] `HomeViewModelTest` on `FakeHomeRepository`
