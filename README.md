# LineupBoard Football

LineupBoard Football is a native Android football **lineup builder and formation
planning** app, written in Kotlin with Jetpack Compose. You create football
teams, add players, choose a formation, place players on a top-view pitch board,
save multiple lineups, and keep match notes. A secondary **Match Schedule**
screen can load football matches from the football-data.org API v4 as an
optional reference — it is not the core of the app.

The app is portrait-only, stores all user data locally on the device, and uses
the internet only for the optional Match Schedule feature.

---

## Disclaimers

**Lineup planning disclaimer**

> LineupBoard Football is a manual football lineup and formation planning app.
> Teams, players, lineups, and notes are created by the user. The app is not an
> official football tool and does not provide professional coaching advice.

**Match schedule disclaimer**

> Match data is provided by football-data.org. Availability, accuracy,
> competitions, and update frequency depend on the API provider and the current
> API plan.

---

## Features

Lineup planning (the core of the app):

- Create, edit, and delete football **teams** (name, short name, note).
- Add, edit, and delete **players** (name, number 1–99, position, note).
- Filter/group players by position (Goalkeeper, Defender, Midfielder, Forward, Custom).
- Choose from six **formations**: 4-4-2, 4-3-3, 3-5-2, 5-3-2, 4-2-3-1, 4-3-1-2.
- A top-view **pitch board** with circular player markers. Simple **tap-to-assign**
  (no fragile drag-and-drop): tap a slot, pick a player; tap a filled slot to
  replace or clear it.
- Optional **bench** list per lineup.
- Save, open, edit, **duplicate**, and delete multiple **lineups**; view lineup history.
- **Match notes** per lineup (opponent, date, time, venue, attacking, defensive,
  set-piece, and general notes).
- Per-team **dashboard** with player/lineup counts, latest lineup, and quick actions.

Match Schedule (secondary, optional):

- Loads matches from football-data.org `GET /matches`.
- Shows home/away team, date, time, competition name/code, status, and score if available.
- Manual **Refresh** button, cached-data indicator, and demo-data indicator.
- Never dominates the app identity.

No ads, no analytics, no payments, no account registration, no cloud sync, no
betting/odds/bookmakers, no official club/league logos, no real player photos,
no streaming, and no highlights.

---

## Tech stack

- Kotlin, Jetpack Compose, Material 3
- Navigation Compose
- Kotlin Coroutines, ViewModel
- DataStore Preferences storing JSON via Kotlinx Serialization
- Retrofit + OkHttp for the football-data.org integration
- Gradle Kotlin DSL

Architecture is deliberately simple MVVM: one `LocalRepository` for local data,
one `FootballDataRepository` for the API, `AppViewModel` / `MatchViewModel` for
screens, and defensive defaults everywhere.

---

## football-data.org API v4

- Base URL: `https://api.football-data.org/v4`
- Endpoint used: `GET /matches` (full: `https://api.football-data.org/v4/matches`)
- Auth header: `X-Auth-Token: <your token>`
- Only match endpoints are used. The app never calls odds, predictions,
  bookmaker, or betting endpoints.

Get a free token at <https://www.football-data.org/client/register>.

### Configure the token in `local.properties`

The API token is **never** hardcoded in source. It is read from
`local.properties` (for local development) or from an environment variable /
GitHub Secret (for CI), and exposed through `BuildConfig`.

1. Copy the example file:

   ```bash
   cp local.properties.example local.properties
   ```

2. Edit `local.properties`:

   ```properties
   sdk.dir=/Users/you/Library/Android/sdk
   FOOTBALL_DATA_API_TOKEN=your_real_token_here
   FOOTBALL_API_BASE_URL=https://api.football-data.org/v4
   ```

These become:

- `BuildConfig.FOOTBALL_DATA_API_TOKEN`
- `BuildConfig.FOOTBALL_API_BASE_URL`

**Never commit `local.properties` or a real API token** to GitHub. The token
must not appear in source, README, screenshots, tests, or CI logs. `local.properties`
is already listed in `.gitignore`.

### Demo data fallback

If `FOOTBALL_DATA_API_TOKEN` is missing, empty, or still equals
`your_api_token_here`, the app:

- uses bundled **demo match data**,
- shows a friendly message on the Match Schedule screen,
- does **not** crash, and
- does **not** block any other feature.

### API usage & caching policy

- No per-second refresh, no continuous polling, no background refresh.
- A manual **Refresh** button is the only trigger; first open uses the cache.
- The latest successful response is cached locally and shown on start.
- Friendly messages are shown when the API limit is reached (HTTP 429), when
  there is no internet, or when the response is invalid.

---

## Local storage & privacy

All user data (teams, players, lineups, match notes, settings, onboarding flag,
match schedule settings, cached matches, last update time, and last error) is
stored **locally** using DataStore Preferences as a single JSON string
serialized with Kotlinx Serialization.

Loading is defensive: empty storage, missing fields, and corrupted JSON all fall
back to safe defaults. The app never crashes on an empty team/player/lineup list,
a missing selected item, an empty formation slot, empty notes, missing settings,
a missing cache, an invalid date/time, or missing navigation arguments.

**Privacy note**

> LineupBoard Football stores teams, players, lineups, notes, settings, and
> cached match data on this device. The app uses internet only to load football
> match data from football-data.org. No account, no ads, no analytics, no
> payments, no Firebase, no location, no notifications, no sensors, no Google
> Fit, and no Health Connect.

### Internet & permissions

The app declares exactly one permission:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

`INTERNET` is used **only** by the secondary Match Schedule feature to reach
football-data.org. The app does **not** use or request location, camera,
microphone, contacts, storage/gallery, files, notifications, calendar, alarms,
activity recognition, body sensors, Google Fit, Health Connect, or wearable
access. There is no automatic activity tracking.

---

## Visual design

**Style: "Lime Pitch Lineup Board"** — sporty, sharp, clean, and pitch-inspired.

- Bright lime green (`#6BD000`) top bar as the identity color.
- Dark graphite (`#2F3A42`) text, icons, and marker contrast.
- White rounded cards for players, teams, and saved lineups.
- Soft lime panels for secondary sections.
- A green pitch board with white pitch lines and circular lime/graphite markers.
- No casino gold, no betting red/black, no neon glow, no heavy gradients, no
  official branding, and no player photos.

**Layout uniqueness** — the app intentionally avoids the generic
"mascot → title → subtitle → stats card → stack of big buttons → settings"
template. The home screen leads with team cards and the pitch-oriented tools; the
formation board is the main visual identity, and Match Schedule is a small,
calm secondary card.

**App icon concept** — a rounded square bright-lime background with a dark
graphite top-view pitch / formation board and simple player markers. Adaptive
icon (`mipmap-anydpi-v26`) with graphite foreground on lime, plus raster
`mipmap-*` PNG fallbacks for older densities. No logos, photos, betting symbols,
coins, or brand identity.

**Splash screen concept** — a bright lime background with the centered graphite
lineup-board icon and the app name, via the AndroidX SplashScreen API. No default
Android splash, no heavy illustration.

> Color mood only. This app does not copy, imitate, or reference any gambling
> brand identity, name, or logo.

---

## Screens

Welcome/Onboarding, Home, Team List, Create/Edit Team, Team Dashboard, Player
List, Add/Edit Player, Formation Board (with a player-picker bottom sheet),
Saved Lineups, Lineup Detail, Match Notes, Match Schedule, Match Schedule
Settings, and Settings. Navigation uses Navigation Compose and tolerates missing
or invalid arguments (it shows a friendly fallback or returns to a safe screen).

---

## Open the project in Android Studio

1. Install Android Studio (latest stable).
2. `File > Open` and select the `LineupBoardFootball` folder.
3. Create `local.properties` from `local.properties.example` (see above). Android
   Studio sets `sdk.dir` for you; add the two `FOOTBALL_*` lines.
4. Let Gradle sync, then run the `app` configuration on a device/emulator
   (Android 7.0 / API 24 or newer).

If `gradlew` cannot find the wrapper JAR (a fresh checkout without it), generate
it once with a local Gradle install:

```bash
gradle wrapper --gradle-version 8.9
```

Android Studio also regenerates the wrapper automatically on first sync.

---

## Build from the command line

```bash
# Debug build
./gradlew assembleDebug

# Release APK + AAB (see signing below)
./gradlew assembleRelease bundleRelease
```

- `compileSdk` / `targetSdk` = **35**, `minSdk` = **24**.
- The final AAB is compatible with Android 15+ **16 KB memory page sizes**
  (`useLegacyPackaging = false`; the app ships no native libraries).

### Release optimization (R8 / shrinking)

`proguard-rules.pro` keeps kotlinx.serialization, Retrofit, and the app's data
models/DTOs so minified release builds run correctly.

Recommended order:

1. First verify a **non-minified** release launches:
   set `isMinifyEnabled = false` and `isShrinkResources = false` in
   `app/build.gradle.kts`, build, install, and launch.
2. Then enable optimization (the committed default):

   ```kotlin
   isMinifyEnabled = true
   isShrinkResources = true
   proguardFiles(
       getDefaultProguardFile("proguard-android-optimize.txt"),
       "proguard-rules.pro"
   )
   ```

3. Re-test launch after enabling minify/shrink.

---

## Signing (PKCS12)

Release APK and AAB must be signed with a **real PKCS12 keystore**, never the
debug key.

Generate a keystore (use the **same password** for the store and the key):

```bash
keytool -genkeypair -v -storetype PKCS12 \
  -keystore lineupboard-football-release-key.p12 \
  -alias lineupboard_football_key \
  -keyalg RSA -keysize 2048 -validity 10000
```

Keystore files and passwords are **never committed**. Locally, `build.gradle.kts`
reads the keystore location and passwords from environment variables:

- `ANDROID_KEYSTORE_PATH`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

When these are absent on a dev machine, `assembleRelease` falls back to the debug
signing config so the build never fails during development. **CI always supplies
the real keystore**, so CI-produced artifacts are properly release-signed.

### GitHub Secrets

Add these repository secrets:

- `ANDROID_KEYSTORE_BASE64` — the `.p12` file, base64-encoded
  (`base64 -i lineupboard-football-release-key.p12 | tr -d '\n'`)
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`
- `FOOTBALL_DATA_API_TOKEN` — optional; if missing, CI builds with demo data.

---

## GitHub Actions

`.github/workflows/android-build.yml` runs on push to `main` and:

1. Sets up JDK 17 and the Android SDK.
2. Installs `platforms;android-35` and `build-tools;35.0.0`.
3. Creates `local.properties` from secrets or safe placeholders (token optional).
4. Decodes the keystore from `ANDROID_KEYSTORE_BASE64` (when present).
5. Builds the signed release **APK** and **AAB**.
6. Verifies the APK signature with `apksigner verify --print-certs`, prints the
   certificate, and **fails the build if the certificate contains
   `CN=Android Debug`** — preventing a Google Play rejection from a debug-signed
   artifact.
7. Uploads the APK and AAB as workflow artifacts.

The build succeeds even if `FOOTBALL_DATA_API_TOKEN` is missing (the app uses
demo data). No API token is ever printed to logs. No emulator smoke test runs in
CI (kept fast for free runners).

**Google Play** upload target is **`.aab` only** (not `.apk`).

---

## Google Play compatibility notes

- Targets **API 35** (not 34), avoiding target-API rejections.
- Compatible with Android 15+ **16 KB page sizes** (no legacy native libs).
- Release artifacts are signed with a real keystore; the CI signature check
  blocks debug-signed uploads.

---

## Local launch verification checklist

A green CI build is not proof the app launches. Before release, install the
release APK on a device/emulator and confirm a clean launch:

```bash
adb install app/build/outputs/apk/release/app-release.apk
adb logcat
```

Confirm there are **no** errors such as: `ClassNotFoundException`,
`NoSuchMethodError`, serialization crash, DataStore JSON parse crash, missing
navigation argument crash, missing team/player/lineup crash, invalid formation,
invalid date/time, invalid API response, missing API token crash, or signature
misconfiguration.

Manual test pass:

- First launch with empty storage → onboarding → Home.
- Create/edit team; add/edit/delete player.
- Create lineup, select formation, assign players to slots, clear a slot, save.
- Open, duplicate, and delete a lineup; add and edit match notes.
- Open Match Schedule with **no** token (demo data), then with a token.
- Manual refresh; simulate API failure; check cached matches; clear match cache.
- Reset all local data; relaunch; launch in airplane mode.
- Verify the release APK signature; confirm **only** `INTERNET` is requested and
  no location/camera/microphone/contacts/storage/notifications/sensors/Google
  Fit/Health Connect/wearable permissions appear.

---

## Project structure

```
app/src/main/java/com/lineupboard/football/
  MainActivity.kt                # Compose entry + splash gate
  LineupApplication.kt           # simple DI container
  model/                         # data classes, enums, formation coordinates
  data/                          # LocalRepository (DataStore), demo data
  data/remote/                   # Retrofit service, repository, DTOs
  ui/theme/                      # Lime/graphite Material 3 theme
  ui/components/                 # scaffold, cards, pitch board, dialogs
  ui/navigation/                 # routes + NavGraph
  ui/screens/                    # all screens
  ui/                            # AppViewModel, MatchViewModel
```

---

## What this app is not

Not a betting/gambling app, not a live-score clone, not an official football app,
not a streaming or highlights app, not a sports-news feed, not a fantasy app, not
a bookmaker app, not a medical app, not a coaching-certification tool, not a
children's app, and not a game. It is a practical lineup and formation board with
an optional match-reference screen.
