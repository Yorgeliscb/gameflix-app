# Game catalog and cover images

The catalog opens after selecting a profile. It provides title search, genre
filtering, 12 results per page, and an accessible game-details dialog. Requests
require a signed JWT and ownership of the selected profile.

## Starter data

The starter library contains 12 fictional demo games. These are sample records,
not commercial games or playable downloads. Each has an original illustrative
SVG cover shipped with the application. Source data is catalog-seed.tsv under
src/main/resources. CatalogSeeder loads it transactionally only when games is
empty, so restarts do not duplicate or overwrite an existing library. Disable
with app.catalog.seed-enabled=false if you want to manage an empty catalog.
Editing catalog-seed.tsv does not update records that are already in MySQL.

## MySQL

Hibernate's existing ddl-auto=update creates games, genres, and game_genres.
Games store title, unique slug, description, developer, platforms, release_date,
and cover_path. game_genres links each game to one or more genres. Both foreign
keys and a unique game/genre pair are enforced by the schema. The query matches
a literal title substring case-insensitively and optionally filters by genre;
a multi-genre game appears once. Pagination is sorted by title, then ID.

## Images

MySQL stores a path, for example /images/games/astral-frontier.svg. Files are in
src/main/resources/static/images/games and are included in the packaged JAR and
Docker image. Covers are public static resources; catalog API data stays protected.
There are no external image requests, hotlinks, image uploads, or database BLOBs.
A missing cover falls back to the bundled fallback.svg. Supply licensed real-game
covers later by adding files and updating cover_path. Never accept untrusted SVG
uploads as-is; this phase has only developer-authored, bundled artwork.
For a larger hosted deployment, an image bucket/CDN plus a URL in MySQL can replace
bundled files without changing the basic data model.

## Endpoints

- GET /api/profiles/{profileId}/catalog?search=&genreId=&page=0
- GET /api/profiles/{profileId}/catalog/genres
- GET /api/profiles/{profileId}/catalog/{gameId}

A foreign profile or missing game returns 404; missing/invalid tokens return 401;
invalid page/search/filter values return 400. Search is limited to 150 characters.

## Run

Build the JAR before rebuilding Docker, since the Dockerfile copies target/*.jar:

    mvn -DskipTests package
    docker compose up -d --build

The existing .env supplies credentials and the signing key. Open the configured
application port (normally http://localhost:8080), sign in, and select a profile.

## Verification

30 service/API/seeder tests pass:

    mvn -Dtest=AuthServiceTest,AccountServiceTest,AccountTokenTest,AccountApiTest,ProfileServiceTest,GameServiceTest,CatalogSeederTest test

The MySQL integration test passed against this project's Docker MySQL database:

    mvn -Dtest=CatalogDatabaseIT test

It verifies actual persistence, the many-to-many genre relationship, case-insensitive
search, filtering, and empty results. Its temporary test records roll back. Initial
catalog seeding is persisted by application startup.
Browser smoke checks with mock API responses cover covers loading, profile entry,
search, genre filters, details, empty results, server-error recovery, missing games,
image fallback, mobile layout, and switching profiles.

Favorites, saved search history, recommendations, subscriptions, game access,
and catalog administration are separate later phases.

## Live deployment check

The rebuilt Docker application is running at http://localhost:8081 because an
existing process was using 8080. No .env port setting was changed. To launch on
8081 again in PowerShell, set $env:APP_HOST_PORT='8081' before docker compose up.
The original .env default continues to use 8080 when the environment override is absent.

A live browser test against Docker and MySQL passed for registration, first-profile
creation, profile selection, all 12 cover images, title search, the RPG filter,
game details, empty results, mobile layout, and unauthorized route rejection.
The temporary account and profile were removed after the test. The 12 demo games
remain persisted. MySQL currently contains 9 genres and 22 game/genre links.

## Real games added

The catalog now includes 11 requested real-game listings alongside the 12 original
fictional demos (23 total). The real titles are Monster Hunter: World, Fortnite,
Call of Duty: Black Ops 6, Mario Kart 8 Deluxe, Hades, Cuphead, The Legend of Zelda:
Tears of the Kingdom, The Witcher 3: Wild Hunt, Minecraft, Terraria, and Overwatch.
The real listings appear first, followed by clearly labeled demos. Results remain
paginated at 12 per page. Real-game details include an official external store link.

RealGameSeeder reads real-games.tsv and inserts missing slugs without overwriting
existing records. It works with an already-populated database and runs after the
demo initializer. Restarting does not duplicate titles. Game now has nullable
store_url; existing demo rows remain null. A null store URL identifies a demo in
the response. Both seeders respect app.catalog.seed-enabled=false.

Cover files were retrieved from the games' official Steam, Epic, Nintendo,
Minecraft, and Call of Duty listings. They are bundled locally, with a record of
the exact source URLs in src/main/resources/real-games-sources.json. Descriptions
are original summaries, not copied store descriptions. Cover art and trademarks
belong to their respective publishers. Listing a game does not grant a license,
subscription entitlement, download, or play access. Steam platform/release data
refer to the Steam version; other dates identify the edition described in the
source manifest. The catalog is a snapshot, not a live metadata feed.

32 service/API/seeder tests pass, including a test that runs the real-game importer
twice and checks there are only 11 inserts. The MySQL integration test passed
with the new store_url schema and real-first ordering. Browser checks verified
all 11 cover files, store links, real/demo labeling, pagination, search, and mobile.
