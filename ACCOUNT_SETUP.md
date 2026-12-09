# Account management

Run GameFlix normally and open http://localhost:8080 (or your configured host port).
The home page now provides registration, login, account-name editing, password
changes, remembered email, and logout. Refreshing the page requires signing in
again; the bearer token stays in memory. Remembered email is stored on this device
only and can be removed by unchecking the option.

## API additions

- PUT /api/users/me: firstName and lastName (100 characters maximum each).
- POST /api/users/me/password: currentPassword and newPassword (8-64 characters,
  at most 72 UTF-8 bytes). Requires the correct current password.
- POST /api/users/me/logout: ends all sessions for the authenticated account.

All endpoints require a bearer token. Account identity comes from the verified
JWT, never from a client-supplied user ID. Password change also ends all sessions.
Email changes, forgotten-password recovery, and multiple gaming profiles are not
implemented in this phase.

## Database change

User now includes token_version, an integer defaulting to 0. The existing
spring.jpa.hibernate.ddl-auto=update setting should add it on startup; existing
rows receive zero. If schema updates are managed manually, apply this once:

    ALTER TABLE users ADD COLUMN token_version INT NOT NULL DEFAULT 0;

Do not run that statement if the column already exists. Logout/password changes
increment this value; JWT validation compares it with the signed ver claim.
Existing tokens without ver use zero until the account's next session revocation.
The API checks the account version in MySQL for every authenticated request.
Transactional row locks serialize concurrent account changes.

## Verification

    mvn -Dtest=AuthServiceTest,AccountServiceTest,AccountTokenTest,AccountApiTest test

15 tests pass. Service tests use mocked persistence with the real password
encoder. API tests exercise real JWT encoding/decoding and the Spring Security
filter chain, with mocked persistence. They cover authentication, name validation,
password validation, profile editing, and token rejection after session revocation.
Live MySQL migration and persistence have not been exercised by these tests.
Browser smoke tests in the working copy covered registration, mismatched passwords,
login, remembered email, account editing, password changes, logout, and mobile
layout using mocked API responses.

## Multiple gaming profiles

Login now loads GET /api/profiles. An account without profiles sees the first
profile form; returning accounts see the profile chooser. Profiles have a name
(up to 40 characters) and one of five avatars. Users can create, select, update,
delete, and switch profiles. Selection is kept in the current browser page's
memory and is cleared on logout; every login asks for a profile again.

API: GET/POST /api/profiles, PUT/DELETE /api/profiles/{id}, and
POST /api/profiles/{id}/select. Account identity comes from the verified JWT.
Selecting, editing, or deleting another account's profile returns 404.
The profiles table links each profile to users through user_id. With ddl-auto=update,
Hibernate creates this table on startup. Live MySQL schema creation is not covered
by the mocked-persistence tests. Per-profile favorites and recommendations will
be added with the catalog/personalization phases. The selected-profile page
currently shows a welcome message, not a game catalog.

Run all implemented service/API tests with:

    mvn -Dtest=AuthServiceTest,AccountServiceTest,AccountTokenTest,AccountApiTest,ProfileServiceTest test

22 tests pass. Browser checks with mocked APIs cover first-time and returning
login, creating multiple profiles, avatar choice, edit, select, switch, remove,
and mobile layout.

## Light and dark appearance

The bottom-right appearance button switches the entire app between cream/gold
light mode and warm charcoal/gold dark mode. The game-details dialog has a second
synchronized button while the rest of the page is inert. No page reload is needed.
The browser remembers the last choice in localStorage under gameflix.theme and
applies it before rendering. Storage being unavailable does not prevent toggling.

Signed-in changes are saved to the account through PUT /api/users/me/preferences
with {"theme":"light"} or {"theme":"dark"}. The current account response includes
its theme; login restores it even in a different browser. The users table has a
theme VARCHAR(5) NOT NULL DEFAULT 'light' column, added by ddl-auto=update.
Changing the appearance does not modify account names/passwords or revoke JWTs.
If saving fails, the browser restores the previous appearance and displays a
retry message. Toggle buttons disable while saving to avoid concurrent updates.

35 backend tests pass, including preference authentication/validation and saving.
Browser checks cover both themes across login, registration, profiles, catalog,
details, and account settings, reload persistence, login restoration, error
rollback, and mobile layout.
