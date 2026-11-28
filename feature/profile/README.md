# :feature:profile · Profil + Saqlanganlar

**Work package:** WP-11

| Screen | Design artboard | Entry file | Route |
|---|---|---|---|
| Profil | `Profil.dc.html` | `ProfileScreen.kt` | `ProfileRoute` (tab) |
| Saqlanganlar | — (built from Profil pieces) | `saved/SavedScreen.kt` | `BookmarksRoute(kind)` |

## API endpoints used

| Endpoint | Used for |
|---|---|
| `GET /v1/me/profile` | Header, stats, "Bu hafta", level, achievements, saved counts |
| `PATCH /v1/me` (`notifyDaily`) | "Kunlik eslatmalar" switch |
| `POST /v1/auth/logout` | "Chiqish" (then the token is forgotten; the saved login stays) |
| `GET /v1/me/bookmarks?kind=…` | Saqlanganlar list |
| `DELETE /v1/me/bookmarks/{kind}/{id}` | Remove from Saqlanganlar |

All need a token. Guests see a sign-in header and only the device settings (Til, Matn o‘lchami).

## Settings

- **Shaxsiy ma’lumotlar** — name, login, city (read-only for now).
- **Kunlik eslatmalar** — saved on the server; rolled back if the request fails.
- **Til** — only O‘zbekcha (lotin) for now.
- **Matn o‘lchami** — device setting, same as the Modda reader's "Aa".
- **Maxfiylik va xavfsizlik** — explains how the login + password is stored.
- **Chiqish** — asks first.

## Done

- [x] Profil matches the design artboard; Saqlanganlar uses the same look
- [x] Loading, error, guest states; quiet refresh when coming back
- [x] `ProfileViewModelTest`, `SavedViewModelTest`
