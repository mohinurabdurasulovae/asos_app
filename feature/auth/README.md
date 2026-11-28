# :feature:auth · Kirish / Ro‘yxatdan o‘tish

**Work package:** WP-11

| Screen | Design artboard | Entry file | Route |
|---|---|---|---|
| Kirish (sign in + register) | `Kirish.dc.html` | `login/LoginScreen.kt` | `LoginRoute` |

## How sign-in works (no SMS)

SMS codes are not delivered, so people create their own **login + password**:

1. **Register:** name, login, password and repeated password. The account is saved **as JSON on the device** (`core:datastore` → `LocalAccountStore`, DataStore key `local_accounts_json`). Only a salted PBKDF2 hash of the password is stored, never the password itself.
2. **Sign in:** the password is checked against that JSON every time (`DefaultAuthRepository.signIn`).
3. **Server session:** after the check, the app calls `POST /v1/auth/oauth` with a `subject` derived from login + password. The server returns the token that every protected endpoint needs (progress, bookmarks, tests, chat). The same login + password always gives the same subject, so registering again on another phone opens the **same** server account.
4. **Sign out** (Profil → Chiqish): `POST /v1/auth/logout`, then the token is forgotten. The saved account stays on the device.

> Backend note: `/v1/auth/oauth` only accepts `provider` = `oneid` or `google`, so the app sends `google` (`DefaultAuthRepository.ACCOUNT_PROVIDER`). If the backend adds a provider such as `password`, change that one constant.

## Rules (`core:model` → `AuthRules`)

- Login: 3–30 characters; Latin letters, digits, `.` and `_`; case and spaces don't matter.
- Password: 6–64 characters.
- Name: 2–60 characters.

## Done

- [x] Screen styled like the design artboard (navy hero, fields, buttons, divider, footer)
- [x] Field errors, form error, loading state, password show / hide
- [x] "Mehmon sifatida davom etish" closes the screen
- [x] `LoginViewModelTest` on `FakeAuthRepository`
