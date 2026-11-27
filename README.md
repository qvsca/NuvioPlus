<div align="center">

<img src="composeApp/src/commonMain/composeResources/drawable/app_icon_original.png" alt="Nuvio+ app icon" width="96" />

# Nuvio+

**A cinematic, atmospheric Nuvio, with an optional ASCII identity.**

<sub>An unofficial, personal redesign of the open-source Nuvio media app, built on Kotlin Multiplatform and Compose Multiplatform.</sub>

<br />

![Status](https://img.shields.io/badge/status-in%20development-4D8DFF?style=flat-square&labelColor=1B1D22)
![Version](https://img.shields.io/badge/version-1.1.0--beta.3-5B6270?style=flat-square&labelColor=1B1D22)
![Kotlin](https://img.shields.io/badge/Kotlin-2.4.10-4D8DFF?style=flat-square&labelColor=1B1D22&logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose%20Multiplatform-1.13.0--beta01-4D8DFF?style=flat-square&labelColor=1B1D22&logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-5B6270?style=flat-square&labelColor=1B1D22&logo=android&logoColor=white)
![License](https://img.shields.io/badge/code%20license-GPL--3.0-5B6270?style=flat-square&labelColor=1B1D22)

[Overview](#-overview) · [Features](#-features) · [Screenshots](#-screenshots) · [Architecture](#-technical-documentation) · [Setup](#-getting-started) · [Roadmap](#-roadmap) · [License](#-license-and-legal)

</div>

> [!IMPORTANT]
> **Nuvio+ is not an official Nuvio product.** It is a personal fork of [NuvioMedia/NuvioMobile](https://github.com/NuvioMedia/NuvioMobile) (`cmp-rewrite` branch) with a new visual identity. It is not affiliated with or endorsed by Nuvio Media. The code is GPL-3.0; see [License and legal](#-license-and-legal) for what that covers and what it doesn't (the Nuvio name, logos and hosted service).

---

## ✦ Overview

Nuvio is a media hub: you bring your own sources (Stremio-protocol addons, debrid services, personal media servers) and Nuvio turns them into one library with artwork, ratings, subtitles and synced watch progress.

**Nuvio+** keeps that engine as it is and changes how it looks and feels.

### Philosophy

- **The content is the interface.** Artwork fills the screen and the app UI stays out of the way.
- **Atmosphere, not decoration.** Screens sit in a quiet environment of fog and soft light, rendered once and never animated behind content.
- **Glass where it helps.** Floating surfaces (dock, player controls, menus, sheets) are smoky glass; lists and reading surfaces stay solid and legible.
- **Two identities, one app.** The default Cinematic style and the optional Nuvio+ ASCII style share every feature, but each has its own palette, surfaces and details.
- **Don't fork the plumbing.** Authentication, server discovery, sync and playback match upstream, so Nuvio+ talks to the official Nuvio service exactly as Nuvio does.

### What makes it different

| | Upstream Nuvio | Nuvio+ |
|---|---|---|
| **Identity** | Nuvio wordmark and blue mark | New lowercase `nuvio` wordmark with a raised `+`, and an `n+` monogram for launcher icons |
| **Typography** | Upstream type scale | Manrope (400–800) for UI and titles; JetBrains Mono only for ASCII-style details |
| **Visual styles** | One theme with colour accents | **Cinematic** (default): near-black cool layers, silver-blue accent, smoky glass, fog backgrounds. **Nuvio+ ASCII** (optional): black, restrained pink, monospaced framing |
| **Home** | Hero and catalog rows | Full-screen hero with a scroll cue. A large 16:10 feature row appears every third row |
| **Search** | Search screen | Search field floats at the bottom of the screen |
| **Launch** | Splash | Cinematic: a silver beam forms the plus, the letters arrive, an iris opens. ASCII: a cursor types `nuvio+`, letters decode, a shutter opens |
| **Player** | Upstream controls | Redesigned controls, timeline and every player menu on one shared kit that follows the active style |
| **Backend, sync, playback** | Nuvio | **Unchanged.** Same code, same official servers |

### Development status

| Area | Status |
|---|---|
| Android, `full` distribution | 🟢 Builds and runs. Sign-in, profiles, watch-history pull and settings sync were verified on one physical device |
| Android, `playstore` distribution | 🟡 Shares the same code but hasn't been built or tested in this fork |
| iOS | 🟡 Source is shared and the Xcode project is present, but it hasn't been built or tested in this fork |
| Desktop | ⚪ A `desktopMain` source set holds stub implementations only. No desktop target is configured |
| Public releases | ⚪ None published yet. A release build needs your own signing key (see [Build system](#build-system-and-android-configuration)) |

The version number (`1.1.0-beta.3`, build `161`) is inherited from upstream through `iosApp/Configuration/Version.xcconfig`.

---

## ✦ Features

Nuvio+ inherits the full upstream feature set. Each feature below maps to a module under `composeApp/src/commonMain/kotlin/com/nuvio/app/features/`.

### ✅ Implemented

<table>
<tr><td width="50%" valign="top">

**🎬 Discover and browse**
- Home with hero, catalog rows and continue-watching
- Catalogs from installed **Stremio-protocol addons**
- Search, discovery and search history
- TMDB-powered details, cast and person pages, and entity browsing
- IMDb episode ratings, parental guide and trailers
- Collections and folders, with sync
- Random-episode **shuffle**

</td><td width="50%" valign="top">

**▶️ Playback**
- Android engines: **Auto**, **ExoPlayer (Media3)** or **libmpv** (`gpu-next` or `gpu` output)
- iOS playback through MPV ([MPVKit](https://github.com/NuvioMedia/MPVKit))
- External players, including Infuse
- Picture-in-picture and chapters
- **Skip intro** (IntroDB, AniSkip, Anime-Skip)
- Next-episode autoplay and a resume prompt
- Subtitle styling, custom fonts and libass rendering for ASS/SSA
- **Subtitle AutoSync** (Android ExoPlayer only, see below)

</td></tr>
<tr><td valign="top">

**📚 Library and tracking**
- Library, watched state and continue watching
- **Trakt**: auth, library, comments and scrobbling
- **Simkl** and **MDBList** sync
- One tracking abstraction shared across providers
- Episode-release notifications

</td><td valign="top">

**🔌 Sources**
- Addon management
- **Debrid**: TorBox (device-code sign-in) and Premiumize
- Cloud library for debrid accounts
- **Media servers**: Plex, Jellyfin, Emby and Silo
- **P2P streaming**, behind an explicit consent dialog
- Downloads with a dedicated downloads screen

</td></tr>
<tr><td valign="top">

**👤 Accounts and profiles**
- Nuvio account sign-in (email or **Sign In with Link**) on the official server, or **Continue Without Account**
- Multiple profiles with avatars, backgrounds and PIN locks
- Profile-scoped settings sync
- Supporter memberships and their cosmetics

</td><td valign="top">

**🍿 Social and more**
- **Watch Party** with synced playback, chat and a companion screen
- **Plugins** (JavaScript runtime on QuickJS, `full` only)
- In-app updater code (inherited; **disabled in Nuvio+**, see [Known issues](#known-issues))
- UI translations in 29 languages

</td></tr>
</table>

### ✨ The Nuvio+ design layer

| Element | Implementation |
|---|---|
| Visual styles | `NuvioVisualStyle` (Cinematic / ASCII), persisted per profile in theme settings and resolved into tokens in `NuvioTheme` (`NuvioStyleTokens.kt`) |
| Palette | Cinematic: `#090B0E` layers, silver-blue `#B9C7D9` accent. ASCII: `#070708` black, pink `#F0559A` accent |
| Type | Manrope 400–800; JetBrains Mono 400–700 for decorative ASCII details only (`Theme.kt`) |
| Brand | `NuvioPlusLogo` / `NuvioWordmark` plus a regenerated `n+` launcher icon set with five alternate colourways |
| Surfaces | `nuvioGlass`: real blur through Haze where a blur source exists (the dock), a smoky tint elsewhere; flat framed panels in ASCII |
| Backgrounds | `nuvioBackground(NuvioAtmosphere.*)`: fog (Cinematic) or a sparse glyph field (ASCII), rendered once into a small cached bitmap and drawn window-aligned |
| Player kit | `PlayerMenuKit.kt`: surfaces, row colours, selection marks and titles shared by every player control and menu |
| ASCII details | `NuvioAscii.kt`: section tags, captions, rules, corner frames; each is a no-op when ASCII is off |
| Motion | `NuvioMotion` springs with high damping |
| Intro | `NuvioIntro`: a Cinematic and an ASCII sequence, same timing and tap-to-skip |
| Home | Full-screen `HomeHeroSection`, `HomeFeatureCard` 16:10 rows and a floating `SearchBottomBar` |

### 🧭 Distribution matrix

The Android flavour selects an `AppFeaturePolicy` implementation (`composeApp/src/androidFull` vs `androidPlaystore`):

| Capability | `full` | `playstore` |
|---|:---:|:---:|
| Plugins | ✅ | — |
| In-app trailers and hero trailer playback | ✅ | External only |
| In-app updater | — (disabled in Nuvio+) | — |
| Custom (self-hosted) server connections | ✅ | — |
| Foreground services for playback and downloads | ✅ | — |
| IMDb rating logo | ✅ | — |
| Donation actions | ✅ | — |
| Donation progress | — | ✅ |
| In-app account deletion | — | ✅ |
| P2P streaming | ✅ | ✅ |

### 🟡 Partially implemented

| Feature | Current state |
|---|---|
| **Real-Debrid** | The provider is registered in code but hidden from the UI (`visibleInUi = false`) |
| **Subtitle AutoSync** | Android ExoPlayer with HTTP(S) streams only. libass, libmpv, external players and iOS keep their normal subtitle behaviour |
| **iOS** | Shared code compiles for `iosArm64` and `iosSimulatorArm64` upstream. It hasn't been verified with the Nuvio+ redesign |
| **Login-link sign-in** | Present in code (`DeviceLinkAuthRepository`) but wasn't observed in device testing |
| **In-app updater** | Disabled in Nuvio+ because its feed is upstream NuvioMobile releases. Needs a Nuvio+ release feed before it can return |

### 🗓️ Planned

See the [Roadmap](#-roadmap). Planned items are intentions, not commitments.

---

## ✦ Screenshots

> [!NOTE]
> These are placeholders. No real device screenshots are committed yet. To add one, save the image at the listed path under `assets/screenshots/` and replace the placeholder cell with the commented `<img>` tag. Use `assets/` rather than `docs/`, because `Docs` is gitignored and a `docs/` folder would be ignored on case-insensitive file systems.

| Intro | Home | Feature rows |
|:---:|:---:|:---:|
| <!-- <img src="assets/screenshots/intro.png" width="240" alt="Intro animation" /> --> `🖼️ assets/screenshots/intro.png` | <!-- <img src="assets/screenshots/home.png" width="240" alt="Home with full-screen hero" /> --> `🖼️ assets/screenshots/home.png` | <!-- <img src="assets/screenshots/home-feature-rows.png" width="240" alt="Home feature rows" /> --> `🖼️ assets/screenshots/home-feature-rows.png` |
| **Search** | **Details** | **Player** |
| <!-- <img src="assets/screenshots/search.png" width="240" alt="Search with bottom bar" /> --> `🖼️ assets/screenshots/search.png` | <!-- <img src="assets/screenshots/details.png" width="240" alt="Title details" /> --> `🖼️ assets/screenshots/details.png` | <!-- <img src="assets/screenshots/player.png" width="240" alt="Player" /> --> `🖼️ assets/screenshots/player.png` |
| **Library** | **Downloads** | **Settings** |
| <!-- <img src="assets/screenshots/library.png" width="240" alt="Library" /> --> `🖼️ assets/screenshots/library.png` | <!-- <img src="assets/screenshots/downloads.png" width="240" alt="Downloads" /> --> `🖼️ assets/screenshots/downloads.png` | <!-- <img src="assets/screenshots/settings.png" width="240" alt="Settings" /> --> `🖼️ assets/screenshots/settings.png` |
| **Profiles** | **Sign in** | **Watch Party** |
| <!-- <img src="assets/screenshots/profiles.png" width="240" alt="Profile selection" /> --> `🖼️ assets/screenshots/profiles.png` | <!-- <img src="assets/screenshots/sign-in.png" width="240" alt="Sign in" /> --> `🖼️ assets/screenshots/sign-in.png` | <!-- <img src="assets/screenshots/watch-party.png" width="240" alt="Watch Party" /> --> `🖼️ assets/screenshots/watch-party.png` |

<details>
<summary><b>Preview renders without a device</b></summary>

<br />

`DesignShotsTest` (Robolectric) renders home, browse, details, player, the subtitle and audio menus, profile selection, settings, the Appearance card and the intro with sample data into `composeApp/build/design-shots/`. Set `NUVIO_SHOT_STYLE=ascii` to render the ASCII style (`*-ascii.png`). These renders are build outputs for design review. They're useful for checking layout, but they don't replace real screenshots.

```bash
./gradlew :composeApp:testAndroidHostTest --tests "com.nuvio.app.design.DesignShotsTest" -Pnuvio.android.distribution=full
```

</details>

---

## ✦ Technical documentation

### Stack

| Layer | Technology |
|---|---|
| Language | Kotlin **2.4.10** (Multiplatform) |
| UI | Compose Multiplatform **1.13.0-beta01** and Material 3 |
| Navigation | JetBrains Navigation 3 (`navigation3-ui` 1.2.0) |
| Networking | Ktor **3.4.1** |
| Backend client | supabase-kt **3.4.1**: Auth, Postgrest, Functions and Realtime |
| Images | Coil **3.6.3**, plus kmpalette for artwork colours |
| Playback (Android) | AndroidX Media3 **1.8.0** (ExoPlayer), `mpv-android-lib` 0.2.1 and Nuvio libass |
| Playback (iOS) | MPV through the MPVKit submodule |
| Plugins | quickjs-kt 1.0.15 and ksoup 0.2.6 (`full` only) |
| Serialization and concurrency | kotlinx.serialization 1.10.0, kotlinx.coroutines 1.10.2 and atomicfu |
| Crash reporting | Sentry 8.47.0. It only reports when a `SENTRY_DSN` is configured |
| Build | Gradle with AGP **9.2.0**. compileSdk 37.1, targetSdk 36, minSdk 24 |

### Architecture

```mermaid
flowchart LR
    subgraph Shells["Platform shells"]
        A["androidApp"]
        I["iosApp (Xcode)"]
    end

    subgraph Shared["composeApp: shared Kotlin Multiplatform module"]
        F["features/*<br/>Compose screens, repositories, controllers"]
        C["core/*<br/>network · auth · sync · storage · ui · i18n"]
        P["Platform actuals<br/>androidMain · iosMain"]
        F --> C
        C --> P
    end

    A --> Shared
    I --> Shared

    C --> N[("Nuvio service<br/>Supabase API")]
    F --> X[("Addons · TMDB · Trakt · Simkl · MDBList<br/>Debrid · Plex / Jellyfin / Emby / Silo")]
```

- Nearly all UI and logic lives in `composeApp/src/commonMain`. Platform specifics, such as the player, storage, PiP and notifications, are `expect`/`actual` declarations in `androidMain` and `iosMain`.
- Each feature is a package with its screens plus repository and controller objects. Shared infrastructure lives in `core/`.
- The distribution source sets (`androidFull`, `androidPlaystore`, `iosFull`, `iosAppStore`, `fullCommonMain`) swap in feature flags and full-only code at build time.

### Project structure

```text
.
├── androidApp/              Android application: flavours, signing, ABI splits, Sentry, baseline profiles
├── baselineprofile/         Baseline Profile generator module
├── composeApp/              Shared KMP module
│   └── src/
│       ├── commonMain/      core/ (network, auth, sync, storage, ui, i18n…) and features/ (33 feature packages)
│       │   └── composeResources/   Strings (29 languages), fonts (Manrope), drawables
│       ├── androidMain/     Android actuals: ExoPlayer/libmpv player, storage, PiP, notifications
│       ├── iosMain/         iOS actuals
│       ├── androidFull/ · androidPlaystore/   Per-flavour AppFeaturePolicy and Android-only extras
│       ├── fullCommonMain/  Full-distribution code: plugin runtime, in-app trailer extraction
│       ├── iosFull/ · iosAppStore/            iOS distribution variants
│       ├── desktopMain/     Stub actuals only (no desktop target configured)
│       └── commonTest/ · androidHostTest/ · iosTest/
├── iosApp/                  Xcode project, Version.xcconfig, downloads widget extension
├── MPVKit/                  Git submodule → NuvioMedia/MPVKit (branch Nuvio)
├── vendor/                  Vendored third-party sources
├── testFixtures/            Subtitle fixtures for instrumented tests
├── gradle/libs.versions.toml  Version catalog
└── .github/                 Issue templates, PR template, CI workflows
```

### External services

| Service | Used for | Configuration |
|---|---|---|
| **Nuvio service** (Supabase API) | Accounts, profiles, sync, Watch Party, memberships | `NUVIO_SUPABASE_URL` and `NUVIO_SUPABASE_ANON_KEY` (required) |
| **Stremio-protocol addons** | Catalogs, metadata, streams, subtitles | Added by the user in the app |
| **TMDB** | Metadata, artwork, people, discovery | `TMDB_API_KEY` at build time, or a personal key in **Settings → TMDB Enrichment** |
| **Trakt** · **Simkl** · **MDBList** | Tracking and list sync | Client IDs in `local.properties` (optional) |
| **TorBox** · **Premiumize** | Debrid streams and cloud library | User sign-in. `PREMIUMIZE_CLIENT_ID` is optional |
| **Plex** · **Jellyfin** · **Emby** · **Silo** | Personal media servers | User sign-in in the app |
| **IntroDB** · AniSkip · Anime-Skip | Skip-intro segments | `INTRODB_API_URL` (optional) |
| **GitHub Releases API** | In-app updater (inherited) | Disabled in Nuvio+ (see [Known issues](#known-issues)) |
| **Sentry** | Crash reporting | `SENTRY_DSN` (optional, off when empty) |

### Authentication and server architecture

Nuvio+ uses the **same authentication and server code as upstream**. It is not modified in this fork.

1. **Build-time configuration.** The Gradle task `generateRuntimeConfigs` (`composeApp/build.gradle.kts`) writes Kotlin config objects (`SupabaseConfig`, `TmdbConfig`, `TraktConfig`, `SimklConfig`, `MdbListConfig`, `IntroDbConfig`, `PremiumizeConfig`, `AppVersionConfig`, …) into `build/`. These values come from `local.properties`, and a few also from environment variables. The values never live in source control.
2. **Official server.** `ServerConfiguration` builds the official connection from `SupabaseConfig`. The canonical official backend is `https://api.nuvio.tv`, which serves `/auth/v1`, `/rest/v1` and `/functions/v1`.
3. **Custom servers** (`full` only). Through **Connect to custom server**, a self-hosted server is resolved through `/.well-known/nuvio` discovery (`core/network/ServerDiscovery.kt`). The official address can't be added as a "custom" server, and **Use official server** switches back at any time. See the official [server discovery docs](https://nuvio.tv/docs/server-discovery).
4. **Client.** `SupabaseProvider` creates one supabase-kt client with Auth, Postgrest, Functions and Realtime, plus rate-limit and retry plugins.
5. **Sessions.** `core/auth` handles email sign-in, login links and device sessions. Sessions are stored in platform storage.

> [!CAUTION]
> If `NUVIO_SUPABASE_URL` or `NUVIO_SUPABASE_ANON_KEY` is empty, the app builds but **every sign-in fails**. Upstream injects these values in CI. A source build has none of them until you add them yourself.

### Membership and licensing in the app

Supporter memberships (`features/membership`) are entitlements on the user's Nuvio account and are checked against the Nuvio service. Nuvio+ adds **no** licensing, DRM or paywall logic of its own.

### Local storage and sync

| Concern | Implementation |
|---|---|
| Key-value storage | `SharedPreferences` on Android and `NSUserDefaults` on iOS, behind `expect`/`actual` storage objects |
| Per-profile data | Keys are namespaced per profile (`core/storage/ProfileScopedKey.kt`) |
| Sign-out | `LocalAccountDataCleaner` wipes account-scoped local data |
| Cloud sync | `core/sync/SyncManager` coordinates profile settings, provider credentials and media-server sync with the Nuvio service. It pulls again when the app returns to the foreground |
| Library and progress | Feature-level sync adapters for the library, watched state and progress. Trakt, Simkl and MDBList sync via their own engines |
| Downloads | `DownloadsRepository` and `DownloadsStorage`, with a foreground service in `full` |

### Build system and Android configuration

| Setting | Value |
|---|---|
| Modules | `:composeApp`, `:androidApp`, `:baselineprofile` |
| Application ID | `com.nuvioplus.app` for release, so Nuvio+ installs beside the official Nuvio app (`com.nuvio.app`). Debug and benchmark builds use `com.nuviodebug.com` |
| Flavours | `full` · `playstore` (dimension `distribution`) |
| Version | Read from `iosApp/Configuration/Version.xcconfig`. Can be overridden with `-Pnuvio.app.versionName=…` |
| ABI splits | `armeabi-v7a`, `arm64-v8a`, `x86` and `x86_64`, enabled **only for release assembles**. Debug builds produce one APK |
| Release minification | R8 and resource shrinking are on by default. Disable them with `-PreleaseMinifyEnabled=false` |
| Release signing | `NUVIO_RELEASE_STORE_FILE`, `NUVIO_RELEASE_STORE_PASSWORD`, `NUVIO_RELEASE_KEY_ALIAS` and `NUVIO_RELEASE_KEY_PASSWORD` in `local.properties` |
| Gradle memory | `org.gradle.jvmargs=-Xmx12288M` in `gradle.properties`. Builds need a machine with plenty of RAM |
| JVM target | Java 11 bytecode. Build with **JDK 17** (the version CI uses) |

---

## ✦ Getting started

### Prerequisites

| Tool | Notes |
|---|---|
| **JDK 17** | For building. **JDK 21** is needed to run the Robolectric host tests |
| **Android SDK** | Platform 37 and the build tools. Android Studio installs them, or use the command-line tools |
| **Git** | Including submodules, if you build for iOS |
| **adb** | For installing on a device (part of Android SDK platform-tools) |
| **macOS and Xcode** | iOS builds only |
| **RAM** | About 16 GB or more, because the Gradle daemon is configured for a 12 GB heap |

### 1. Clone

```bash
git clone <your-nuvio-plus-repo-url> NuvioPlus
cd NuvioPlus
# Only needed for iOS builds:
git submodule update --init --recursive
```

> There is no public Nuvio+ repository URL. Replace `<your-nuvio-plus-repo-url>` with your own private remote.

### 2. Create `local.properties`

Create `local.properties` in the project root. It is listed in `.gitignore`. **Never commit it**, because it holds your SDK path and any keys or signing secrets.

```properties
# Android SDK location (Android Studio writes this automatically)
sdk.dir=/path/to/Android/Sdk

# Official Nuvio service — required for sign-in and sync
NUVIO_SUPABASE_URL=https://api.nuvio.tv
NUVIO_SUPABASE_ANON_KEY=<published-public-client-key>

# Leave empty: no official fallback URL is documented
NUVIO_SUPABASE_FALLBACK_URL=
```

Copy the **published public client key** from the official [Nuvio server API docs](https://nuvio.tv/docs/server-api). It is a public client key (`sb_publishable_…`), not a secret, but this README deliberately doesn't hard-code it. Never use a Supabase *service-role* or secret key here.

> [!WARNING]
> Don't replace the official server URL with another backend. To use your own server, use the in-app **custom server** flow (`full` distribution), which leaves the official configuration untouched.

### 3. Configuration reference

All keys are optional except the two marked **required**. When a key is empty, its feature is disabled or falls back to the default.

| Key | Purpose | Where it's read |
|---|---|---|
| `NUVIO_SUPABASE_URL` | **Required.** Official Nuvio service URL | `local.properties`, then environment |
| `NUVIO_SUPABASE_ANON_KEY` | **Required.** Published public client key | `local.properties`, then environment |
| `NUVIO_SUPABASE_FALLBACK_URL` | Fallback service URL. **Leave empty** | `local.properties`, then environment |
| `TMDB_API_KEY` | Default TMDB key. Kept separate from the Nuvio config; users can also enter their own key in **Settings → TMDB Enrichment** | `local.properties`, then environment |
| `SENTRY_DSN` | Crash reporting | `local.properties`, then environment |
| `TRAKT_CLIENT_ID` · `TRAKT_CLIENT_SECRET` · `TRAKT_REDIRECT_URI` | Trakt OAuth app. The redirect defaults to `nuvio://auth/trakt` | `local.properties` |
| `SIMKL_CLIENT_ID` · `SIMKL_REDIRECT_URI` · `SIMKL_APP_NAME` | Simkl app. The redirect defaults to `nuvio://auth/simkl` | `local.properties` |
| `MDBLIST_CLIENT_ID` | MDBList app | `local.properties` |
| `PREMIUMIZE_CLIENT_ID` | Premiumize OAuth client | `local.properties` |
| `INTRODB_API_URL` | Skip-intro database endpoint | `local.properties` |
| `IMDB_RATINGS_API_BASE_URL` · `IMDB_TAPFRAME_API_BASE_URL` | IMDb episode-ratings sources | `local.properties` |
| `CONTRIBUTIONS_URL` · `SUPPORTERS_WALL_URL` · `DONATIONS_BASE_URL` · `DONATIONS_DONATE_URL` | Community links. The supporters wall has an upstream default | `local.properties` |
| `NUVIO_ANDROID_DISTRIBUTION` | Default distribution, `full` or `playstore` | `local.properties` (or `-P`) |
| `NUVIO_IOS_DISTRIBUTION` | `appstore` (default) or `full` | `-P`, then environment, then `local.properties` |
| `NUVIO_RELEASE_*` | Release signing (see above) | `local.properties` |
| `SENTRY_AUTH_TOKEN` · `SENTRY_ORG` · `SENTRY_PROJECT` | Mapping upload for release builds | Environment, then `local.properties` |

> [!NOTE]
> Values are compiled into the generated config objects, so **rebuild after changing them**. Never commit real credentials, and use placeholders when sharing configuration.

### 4. Build the APK

```bash
./gradlew :androidApp:assembleFullDebug -Pnuvio.android.distribution=full -Pnuvio.ios.distribution=appstore
```

On Windows, use `gradlew.bat` in `cmd`/PowerShell, or the same command in Git Bash.

The output is `androidApp/build/outputs/apk/full/debug/androidApp-full-debug.apk`.

| Variant | Command |
|---|---|
| Full debug | `./gradlew :androidApp:assembleFullDebug -Pnuvio.android.distribution=full` |
| Play Store debug | `./gradlew :androidApp:assemblePlaystoreDebug -Pnuvio.android.distribution=playstore` |
| Full release (needs your own keystore) | `./gradlew :androidApp:assembleFullRelease -Pnuvio.android.distribution=full` |

### 5. Install and run

```bash
adb devices                    # confirm the device is listed and authorised
adb install -r androidApp/build/outputs/apk/full/debug/androidApp-full-debug.apk
adb shell monkey -p com.nuviodebug.com -c android.intent.category.LAUNCHER 1
```

On first launch, sign in with your Nuvio account (the official server is the default), or choose **Continue Without Account**.

### 6. Run the tests

```bash
# Use JDK 21 for Robolectric host tests
./gradlew :composeApp:testAndroidHostTest -Pnuvio.android.distribution=full
```

### iOS (untested in this fork)

These are the upstream steps. They require macOS and Xcode.

```bash
git submodule update --init --recursive
./scripts/prepare-ios-dependencies.sh
env NUVIO_IOS_DISTRIBUTION=full xcodebuild \
  -project iosApp/iosApp.xcodeproj \
  -scheme iosApp \
  -configuration Debug \
  -sdk iphonesimulator \
  -derivedDataPath build/ios-derived-full-simulator \
  CODE_SIGNING_ALLOWED=NO \
  build
```

### Troubleshooting

<details>
<summary><b>Sign-in always fails</b></summary>

`NUVIO_SUPABASE_URL` or `NUVIO_SUPABASE_ANON_KEY` is missing, so the generated `SupabaseConfig` is blank. Add both values to `local.properties` and **rebuild**. The values are compiled in, so reinstalling the old APK won't help.
</details>

<details>
<summary><b>Artwork or metadata is missing, or TMDB returns 401</b></summary>

No TMDB key is configured. Set `TMDB_API_KEY` in `local.properties`, or enter a personal key in **Settings → TMDB Enrichment**. This is unrelated to sign-in problems.
</details>

<details>
<summary><b><code>Set -Pnuvio.android.distribution=full|playstore for aggregate Android assemble/bundle tasks.</code></b></summary>

You ran a general task such as `assemble` or `build`. Use a flavoured task (`assembleFullDebug`), or pass `-Pnuvio.android.distribution=full`.
</details>

<details>
<summary><b><code>Build Android full and playstore distributions separately…</code></b></summary>

A single Gradle invocation can't build both flavours. Run them one after the other.
</details>

<details>
<summary><b><code>SDK location not found</code></b></summary>

Add `sdk.dir=…` to `local.properties` or set `ANDROID_HOME`.
</details>

<details>
<summary><b>The Gradle daemon runs out of memory or the machine stalls</b></summary>

`gradle.properties` requests a 12 GB heap. Close other heavy applications. On smaller machines, lower `org.gradle.jvmargs` locally and don't commit that change.
</details>

<details>
<summary><b>Some host tests fail on Windows</b></summary>

A few download and subtitle-font tests rely on `File.renameTo` semantics that differ on Windows. They're known to fail there and aren't caused by Nuvio+. Robolectric tests also need **JDK 21**.
</details>

<details>
<summary><b>The release build installs but won't update, or isn't signed</b></summary>

Release builds use **your** keystore through `NUVIO_RELEASE_*`. They can never be signed with Nuvio's key, so they won't install over the official app. The debug build uses a separate package ID (`com.nuviodebug.com`).
</details>

---

## ✦ Roadmap

### ✅ Completed
- [x] Cinematic visual identity: atmospheric fog backgrounds, smoky glass, silver-blue accent, Manrope typography
- [x] Nuvio+ ASCII: optional second visual style (Settings → Appearance → Nuvio+), persisted per profile
- [x] Player redesign: controls, timeline and every player menu on one shared kit
- [x] Profile selection redesign with a short selection hand-off into the app
- [x] Glass floating dock with real blur and style-aware selection
- [x] Release ID `com.nuvioplus.app`; in-app updater disabled until Nuvio+ has its own feed
- [x] New Nuvio+ wordmark, `n+` monogram and regenerated launcher icons (Android and iOS asset sets)
- [x] Full-screen home hero with a scroll cue, plus 16:10 feature rows
- [x] Floating bottom search bar
- [x] Animated launch intro
- [x] Official-server sign-in, profiles and sync verified on a physical Android device
- [x] Design-review renders with `DesignShotsTest`

### 🔧 In development
- [ ] Real device screenshots for this README
- [ ] Verify the `playstore` flavour
- [ ] Verify the iOS build with the redesign
- [ ] Verify login-link sign-in end to end

### 🧭 Planned
- [ ] Remove the retired upstream logo assets that are still bundled but unused
- [ ] A Nuvio+ release feed for the in-app updater
- [ ] A dedicated release signing key (see [Build system](#build-system-and-android-configuration))
- [ ] Before a public release: sign with a dedicated release key, publish the matching source, and review Nuvio's trademark rules for the name

### Known issues
- The **in-app updater** is disabled: its feed is upstream Nuvio releases.
- The default launcher icon keeps the pink `+` from the previous identity; alternate icons (Arctic Blue, Graphite and others) are in Settings → Appearance → App icon.
- Old wordmark and splash assets from upstream are still in `composeResources/drawable` but are no longer referenced by the UI.

---

## ✦ Contributing

Nuvio+ is a personal fork, and contributions are welcome within the limits below. Upstream Nuvio has a strict policy in [`CONTRIBUTING.md`](CONTRIBUTING.md), and it applies to anything you plan to send upstream. **Upstream does not accept redesign or cosmetic PRs**, so Nuvio+ design changes stay in this fork.

### Bug reports

Use the [bug report template](.github/ISSUE_TEMPLATE/bug_report.yml) and include:

- A specific title (not just `[Bug]:`)
- App version or commit, and the distribution (`full` or `playstore`)
- Platform, device model and OS version
- Install method (built from source)
- Exact steps to reproduce, expected vs actual behaviour, and how often it happens
- Logs **for crashes**, for example `adb logcat -d | tail -n 300`

**Before reporting**, check whether the bug also happens in upstream Nuvio. If it does, it belongs [upstream](https://github.com/NuvioMedia/NuvioMobile/issues).

### Feature requests

Use the [feature request template](.github/ISSUE_TEMPLATE/feature_request.yml). Describe the problem, your proposed solution and any alternatives. Discuss large changes before you implement them.

### Development guidelines

- **Don't touch the plumbing.** Leave authentication, server discovery, official endpoints and sync logic as they are, so they stay identical to upstream.
- **Never commit secrets.** That includes `local.properties`, keystores and tokens. Use placeholders in docs and examples.
- **Follow the design system.** Read colours and surfaces from tokens (`MaterialTheme.nuvio`, `nuvioGlass`, `nuvioBackground`, the player kit) instead of hard-coding them, so both visual styles work. Keep the Cinematic style free of pink, keep ASCII decoration out of titles, icons and body text, and use high-damping springs.
- **Keep changes small and focused**, one problem per PR. Fill in the [PR template](.github/PULL_REQUEST_TEMPLATE.md).
- **UI changes** need before and after screenshots. Check layout with `DesignShotsTest` where possible.
- **Test where the risk is:** run `:composeApp:testAndroidHostTest` and check on a device for playback or sync changes.
- Match the surrounding code: Kotlin official code style, as set in `gradle.properties`.

---

## ✦ License and legal

| | |
|---|---|
| **Source code** | [GNU General Public License v3.0](LICENSE), inherited from upstream Nuvio. The GPL lets anyone copy, modify and redistribute this code, including as built APKs, under its conditions. Distributed builds must stay under GPL-3.0, come with (or offer) the corresponding source, keep the existing copyright and licence notices, and mark what was changed. The [Nuvio Terms](https://nuvio.tv/terms) say the same: the open-source licence controls the rights in the code it covers |
| **Copyright** | The inherited code remains the work of Nuvio Media and its contributors, and its notices stay in place. Nuvio+ claims authorship only of its own changes |
| **Nuvio name, logos and trademarks** | Not licensed by the GPL. The Nuvio Terms reserve the Nuvio name, logos, website design, documentation and trademarks separately. Nuvio+ uses its own wordmark and icons, and describes itself as an independent fork. Check Nuvio's trademark rules before you publish a build under a name that includes "Nuvio" |
| **Hosted Nuvio service** | The [Server API](https://nuvio.tv/docs/server-api) is documented as a public API for third-party clients, using the published publishable key. The code licence doesn't itself grant access to the hosted service. Using it is subject to the Nuvio Terms and any service rules Nuvio sets |
| **Third-party components** | Bundled libraries and fonts keep their own licences: for example Manrope and JetBrains Mono (SIL OFL 1.1), and Haze and AndroidX Media3 (Apache 2.0). See `composeApp/src/androidMain/assets/licenses/` and the in-app **Licenses & Attribution** page |

Nuvio+ hosts, indexes and provides no media content. Users are responsible for the sources and addons they configure.

---

<div align="center">

<sub>Built on <a href="https://github.com/NuvioMedia/NuvioMobile">Nuvio</a> by Nuvio Media and its contributors · Nuvio+ is an unofficial personal fork</sub>

</div>
