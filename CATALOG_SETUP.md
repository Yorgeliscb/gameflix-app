# Game catalog and cover images

The catalog contains the 11 requested real games: Monster Hunter: World, Fortnite,
Call of Duty: Black Ops 6, Mario Kart 8 Deluxe, Hades, Cuphead, The Legend of Zelda:
Tears of the Kingdom, The Witcher 3: Wild Hunt, Minecraft, Terraria, and Overwatch.
The original 12 fictional demos, their seed file, and their illustrative covers
have been removed. They will not be added again on startup.

## Startup and database

Hibernate uses ddl-auto=update to maintain games, genres, and game_genres.
RealGameSeeder inserts missing slugs from real-games.tsv without overwriting
existing listings. Disable real-game seeding with app.catalog.seed-enabled=false.
LegacyDemoCleanup removes only the original known demo slugs whose store URL is
null and whose cover matches the original bundled SVG path. It preserves real
and edited records, and JPA removes the deleted games' join-table links.
Running it again after cleanup changes nothing. It also runs when seeding is off
so upgrading an older database still removes the original placeholder listings.
Genre filters show only genres that have at least one remaining game.

Games include title, unique slug, description, developer, platforms, release date,
cover path, and official store URL. A game may have multiple genres. Search matches
a literal title substring case-insensitively. The catalog is alphabetically sorted,
with an ID tie-breaker, and returns up to 12 results per page.

## Images and sources

Cover files are in src/main/resources/static/images/games and ship inside the
packaged JAR/Docker image. MySQL stores their local paths rather than image BLOBs.
No external image requests are needed when browsing. fallback.svg is retained for
missing images; it is not a game listing.

Metadata and artwork were retrieved from the official Steam, Epic, Nintendo,
Minecraft, and Call of Duty listings. Exact source URLs and release-date bases
are recorded in src/main/resources/real-games-sources.json. Descriptions are
original summaries. Artwork and trademarks belong to their respective publishers.
Listing a game does not grant a license, download, subscription entitlement, or
play access. Steam release/platform fields refer to the Steam version; other dates
refer to the edition noted in the source manifest. This is a curated snapshot.

## API

- GET /api/profiles/{profileId}/catalog?search=&genreId=&page=0
- GET /api/profiles/{profileId}/catalog/genres
- GET /api/profiles/{profileId}/catalog/{gameId}

A JWT and ownership of the selected profile are required. Missing or foreign
profiles/games return 404. Invalid filters return 400; invalid tokens return 401.

## Run

    mvn -DskipTests clean package
    docker compose up -d --build

The existing .env supplies credentials and signing key. The running app uses
http://localhost:8081 because 8080 was occupied. To launch on 8081 in PowerShell,
set $env:APP_HOST_PORT='8081' before docker compose up. No .env port was changed.
Use a clean build when upgrading, to remove the old demo seeder from target/.

## Verification

33 backend tests pass:

    mvn -Dtest=AuthServiceTest,AccountServiceTest,AccountTokenTest,AccountApiTest,ProfileServiceTest,GameServiceTest,RealGameSeederTest,LegacyDemoCleanupTest test

The cleanup tests cover recognized demos, already-removed demos, and preservation
of edited or real entries. The real-game importer test verifies duplicate-safe
restarts and the presence of all 11 cover files. Run the MySQL integration test
explicitly with configured credentials:

    mvn -Dtest=CatalogDatabaseIT test

It validates real persistence, multiple genres, case-insensitive search, filtering,
and empty results. Its temporary records roll back. Startup migrations and the
initial seed records persist. Favorites, subscriptions, game access, and catalog
administration remain later phases.
