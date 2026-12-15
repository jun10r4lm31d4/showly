![Build](https://img.shields.io/github/actions/workflow/status/jun10r4lm31d4/showly/android.yml?branch=master)
![License: GPL-3.0](https://img.shields.io/badge/license-GPL--3.0-blue)

# Scrobly

<img src="https://github.com/user-attachments/assets/b31c6ce6-7257-4c90-a13b-b12603e105a9" align="left" width="180" hspace="0" vspace="80" />

Scrobly is a modified version of [Showly](https://github.com/trakt/showly), the modern TV shows and movies tracking app.

The main difference in this fork is the synchronization backend: **Trakt.tv sync has been replaced with a
self-hosted Scrob server.** Trakt is still used, but only as a public, unauthenticated metadata catalog. TMDB
continues to provide images and additional metadata.

> This is an unofficial fork and is not affiliated with Trakt or the Showly maintainers.
> For the original app and its Trakt.tv integration, see [trakt/showly](https://github.com/trakt/showly).

## Sync changed from Trakt.tv to Scrob

| Area | Upstream Showly | This fork (Scrobly) |
| --- | --- | --- |
| Sync backend | Trakt.tv account | Self-hosted Scrob server |
| Trakt usage | Account, sync and metadata | Metadata catalog only, no login |
| Watch history | Two-way with Trakt.tv | Two-way with Scrob |
| Custom lists | Two-way with Trakt.tv | Two-way with Scrob |
| Watchlist | Trakt.tv watchlist | A Scrob list mapped as the watchlist |
| My ratings | Synced with Trakt.tv | Local only |
| Comments | Trakt comments | Removed |
| Sign-in | Trakt OAuth / PKCE | Scrob URL + personal API key |

### How Scrob sync works

- **Configuration:** open **Settings → Scrob Sync** and enter the address of your Scrob instance plus its personal
  `X-Api-Key`. Credentials are stored encrypted with the Android Keystore and sensitive values are kept out of logs.
- **Full sync:** pressing **Sync now** (or saving a new connection) imports the complete watch history and custom
  lists from Scrob. These full imports are manual; the app does not run a periodic background full sync.
- **Quick sync:** every watched-state change is pushed to Scrob automatically, including marking movies, episodes,
  seasons or entire shows as watched/unwatched, plus custom list creation/rename/deletion and adding/removing items
  (including the watchlist).
- **Offline-safe outbox:** every push is first written to a durable Room outbox (`scrob_pending_ops`) and drained by
  WorkManager with retries. Changes made offline or during crashes are not lost and are sent when connectivity returns.
- **Reconciliation:** imported history and lists are treated as the remote source of truth. Items deleted on the
  Scrob server are removed locally, while pending local pushes are protected from being overwritten.
- **Watchlist mirroring:** a Scrob list can be selected as the app's watchlist and is mirrored into the local
  watchlist used by the Progress screen.
- **Status feedback:** full sync progress is shown in the search bar and through notifications.
- **Local network access:** self-hosted servers reachable over IPv6 on the local network require Android's local
  network permission, which the app requests from the Scrob settings screen.

### Scrob server expectations

The app talks to `<your-server>/api/proxy/...` and sends the configured key in the `X-Api-Key` header. Media is
identified by TMDB ids. The relevant endpoints are:

- `GET/POST /api/proxy/history` and `DELETE /api/proxy/history/item`
- `POST /api/proxy/history/season`, `DELETE /api/proxy/history/season`
- `POST /api/proxy/history/show-all`, `DELETE /api/proxy/history/show-all`
- `GET/POST /api/proxy/lists`, `PATCH/DELETE /api/proxy/lists/{id}`
- `GET /api/proxy/lists/{id}` for a list's details/items
- `POST /api/proxy/lists/{id}/items`, `DELETE /api/proxy/lists/{id}/items/{itemId}`

History timestamps may be ISO-8601 with or without a timezone. The history endpoint is consumed as a complete
paginated snapshot.

## Other changes compared to upstream Showly

### Removed

- The entire Trakt.tv synchronization stack: OAuth/PKCE sign-in, token refresh, automatic background sync,
  import/export of watched history, watchlist, ratings and lists, Trakt notifications, VIP/premium features and
  "Remove from Trakt" actions.
- Trakt-specific deep-link handling (IMDb and TMDB deep links are kept).
- The comments feature and all comment-related fields, endpoints and UI.
- The Twitter block on the Discover screen and its ad references.
- The OMDb dependency; external ratings are loaded without OMDb.
- Automatic backup export scheduling. Manual backup export and import remain available.

### Added or updated

- App renamed to **Scrobly** with the application id `io.github.jun10r4lm31d4.showly2` and new launcher icons.
- Dynamic color overlays on supported devices (Android 14+) and an AMOLED theme option.
- Scrob-specific translations across multiple locales, plus Portuguese UI fixes.
- A restyled bottom navigation menu.
- Stability fixes for widgets, app shortcuts, navigation and sorting.

### Build and tooling

- Migrated to Android Gradle Plugin's built-in Kotlin support and a newer toolchain:
  Gradle 9.6, Android Gradle Plugin 9.5.3 and Kotlin 2.4.21.
- Automatic versioning with the Git Semantic Versioning plugin.
- Compile/target SDK 37, minimum SDK 24 and Java 21.
- Non-transitive R classes enabled.

## Screenshots

<div>
   <img src="https://github.com/user-attachments/assets/84f00049-6593-4cb6-bbe3-9cff7ffd313f" width="160" alt="Screenshot 1">
  &nbsp;&nbsp;
   <img src="https://github.com/user-attachments/assets/81dcb5a1-0db0-40bd-bba4-0bb82fbc7a4e" width="160" alt="Screenshot 2">
  &nbsp;&nbsp;
   <img src="https://github.com/user-attachments/assets/a6959690-57d0-40c9-a2e3-f02216aacc71" width="160" alt="Screenshot 3">
  &nbsp;&nbsp;
  <img src="https://github.com/user-attachments/assets/255505c5-ddc4-4ae6-b130-1ef47057e9b8" width="160" alt="Screenshot 4">
</div>

The UI is largely inherited from Showly; only the synchronization layer and the items listed above were changed.

## Project Setup

### Requirements

- Latest Android Studio with JDK 21.
- Android SDK 37 (compile/target SDK), minimum Android 7.0 (API 24).
- A Scrob server with its URL and personal API key.

### Steps

1. Clone this repository and open the project in Android Studio.
2. Create a `keystore.properties` file in the `/app` folder.
3. Add the following properties to `keystore.properties` (the values are not important for local builds):

   ```ini
   keyAlias=github
   keyPassword=github
   storePassword=github
   ```

4. Add the required keys to the `local.properties` file in the project root:

   ```ini
   traktClientId="your trakt client id"
   tmdbApiKey="your tmdb api key (v4)"

   # Optional build-time defaults, used by debug builds only:
   scrobUrl="https://your-scrob-instance"
   scrobApiKey="your personal Scrob X-Api-Key"
   ```

   - `traktClientId` is required for public catalog lookups. It is **not** a Trakt account login.
   - `tmdbApiKey` is required for metadata and images.
   - `scrobUrl` and `scrobApiKey` are optional defaults for debug builds. In release builds these fields are empty,
     so configure the connection in **Settings → Scrob Sync** inside the app.

5. Rebuild and start the app.

## Usage

1. Open **Settings → Scrob Sync**.
2. Enter the URL of your Scrob instance and its personal API key, then save. The first sync starts automatically.
3. Optionally pick which Scrob list should be mirrored as the app's watchlist.
4. Use **Sync now** whenever you want to pull changes made elsewhere. Watched-state and list edits are pushed to the
   server automatically as they happen.

## FAQ

1. **Do I need a Trakt.tv account?**

   No. The Trakt account integration and all direct Trakt.tv synchronization were removed. A Trakt API client id is
   still needed for public catalog lookups, but no login is required.

2. **Can I keep using Trakt.tv for sync?**

   Not in this fork. Use the original [Showly](https://github.com/trakt/showly) app if you need Trakt.tv sync.

3. **What happens when I'm offline?**

   Watched-state and list changes are stored in a durable local outbox and pushed to Scrob once connectivity is
   restored. Nothing is discarded on a crash or a failed request.

4. **Are ratings synced?**

   No. Rating submission to Trakt.tv was removed and Scrob synchronization covers watch history, custom lists and
   the watchlist. Your own ratings are not synchronized and stay local to the device.

5. **Can I watch/stream/download shows and movies with Scrobly?**

   No. Scrobly is a progress tracking app, not a streaming service.

6. **The show/episode/movie I'm looking for seems to be missing. What can I do?**

   Metadata comes from the public Trakt catalog and TMDB, not from your Scrob server. If something is missing,
   import it on Trakt.tv or contact their support.

## Issues & Contributions

Problems and feature requests for this fork should be reported in this repository:

- Issues: https://github.com/jun10r4lm31d4/showly/issues
- Discussions: https://github.com/jun10r4lm31d4/showly/discussions

Pull requests are welcome. Upstream Showly issues belong to [trakt/showly](https://github.com/trakt/showly).

## Translations

Translations are inherited from the original Showly Crowdin projects, with Scrob-specific strings added in multiple
locales. Corrections and new translations can be submitted directly to this repository.

## Credits & License

- Original Showly by Michał Drabik and contributors: https://github.com/trakt/showly
- Scrob integration and the changes described above are maintained in this fork.
- Licensed under the [GNU General Public License v3.0](LICENSE).
