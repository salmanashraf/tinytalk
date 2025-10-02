# Codex Reference — EchoPersona (persona-ai-chat)

This doc captures what I know about the project and the changes I’m prepared to make next. I’ll keep this up to date as we work.

## Overview
- Android app built with Kotlin + Jetpack Compose.
- Multi-module structure: `app`, `core/*` (data, network, model, designsystem, navigation), and `feature/*` (persona, channels, messages, auth).
- Firebase used for Auth (anonymous supported), Realtime Database (channels/messages), Remote Config (limits, toggles, image base URL), Analytics, Crashlytics, Storage (images), and Firebase AI (Google Gemini backend).
- Ads via AdMob, behind Remote Config/flags.

## Tech Stack
- Kotlin, Jetpack Compose, Hilt, Coroutines/Flow
- Firebase (Auth, Database, Remote Config, Analytics, Crashlytics, Storage, AI)
- Kotlinx Serialization
- OkHttp (logging), Sandwich, Landscapist (image loading)

## Modules
- app: Compose UI shell, navigation host, ads gating, splash/login routes; applies `google-services` plugin only if `google-services.json` exists.
- core:model: Data models (Channel, Message, Persona, GeminiModel, etc.).
- core:data: Repository layer, Firebase wiring, RemoteConfig manager, auth utilities.
- core:network: DI for `DatabaseReference` (uses `REALTIME_DATABASE_URL`), `Json` config.
- core:designsystem: Theme + reusable UI + Ads composables.
- core:navigation: Navigation abstraction wrappers.
- feature:persona: Persona gallery, create persona flow, loads `assets/persona_gallery.json`.
- feature:channels: List of user channels; starts messages.
- feature:messages: Chat UI + ViewModel; uses Firebase AI model `gemini-2.5-flash` with a persona-aware system prompt.
- feature:auth: Login/settings/profile/terms UIs, anonymous auth utilities.

## Key Flows
- Persona Gallery → select persona → navigates to `messages/{index}/{channel}` with channel JSON URI-encoded.
- Messages uses `MessagesViewModel` to:
  - throttle anonymous chats via `ChatLimitManager` and Remote Config limits.
  - persist messages in Realtime DB at `messages/{uid}/{channelId}/{messageId}`.
  - generate AI replies with Firebase AI (Google Gemini backend) using `PersonaPromptBuilder`.
- Channels are stored/read at `channels/{uid}/{channelId}`. Last-used timestamps updated on open.

## Configuration & Secrets
- `secrets.properties` (local, untracked) with defaults in `secrets.defaults.properties`:
  - `REALTIME_DATABASE_URL`, `GEMINI_API_KEY`, `IMAGE_EXTENSION`, subscriptions SKUs, AdMob IDs, `ADS_ENABLED`, etc.
- Remote Config defaults: `core/data/src/main/res/xml/remote_config_defaults.xml`
  - `ai_chat_api_key`, `max_free_messages`, `enable_ads`, `image_base_url`.
- `google-services.json` (place in `app/`) enables the Google Services plugin and Firebase runtime. App compiles without it but Firebase runtime features will fail.

## Build & Run
- Build: `./gradlew assembleDebug`
- Install: `./gradlew installDebug`
- Run UI tests (if any): `./gradlew connectedDebugAndroidTest`
- Baseline profiles module present (`:baselineprofile`); used for startup perf.

## Notable Code Pointers
- Navigation host: `app/src/main/java/com/echopersona/chat/navigation/AIChatNavHost.kt`
- Persona prompt: `feature/messages/.../PersonaPromptBuilder.kt`
- Messages VM (Gemini + persistence): `feature/messages/.../MessagesViewModel.kt`
- Channels Repo: `core/data/.../ChannelsRepositoryImpl.kt`
- Messages Repo: `core/data/.../MessagesRepositoryImpl.kt`
- Remote Config manager: `core/data/.../RemoteConfigManager.kt`
- Persona gallery asset: `feature/persona/src/main/assets/persona_gallery.json`

## Assumptions
- Firebase project is configured for: Auth (Anonymous), Realtime Database, Remote Config, Analytics, Crashlytics, Storage, and Firebase AI access to `gemini-2.5-flash`.
- Realtime DB rules allow read/write under authenticated (including anonymous) users.
- Images are stored in Firebase Storage, referenced by raw storage paths; final URL is constructed at display time using `image_base_url` Remote Config if needed.

## Known Gaps / Observations
- File name typo: `feature/persona/.../DownlaodImages.kt` should be `DownloadImages.kt` (refactor safe but requires updating imports).
- Anonymous chat limits exist; login prompt flow is present but may need UX polishing.
- `google-services.json` is optional at build but required at runtime for most Firebase features.
- Ads are integrated; ensure `enable_ads` and `ADS_ENABLED` are consistent between Remote Config and secrets when testing.

## Proposed Change Backlog (when you say go)
- DX/Docs
  - Add a minimal “Getting Started” in README (Firebase setup, secrets, how to build/run).
  - Document Remote Config keys and expected values per environment.
- Code Quality
  - Rename `DownlaodImages.kt` → `DownloadImages.kt` and update references.
  - Unit tests for `PersonaPromptBuilder` and `MessagesViewModel` prompt boundaries.
  - Guard rails around null Firebase user in more entry points (some already handled).
- Features/UX
  - Enforce daily message cap using `RemoteConfigManager.getDailyMessageLimit()` with per-day reset; surface clear UX on limit reached.
  - Add “Create Persona” tab (logged-in only): free users can create up to 5 persona cards; paid subscribers can exceed the cap. Persist created personas to cloud DB for cross-device sync.
    - Storage schema proposal: `user_personas/{uid}/{personaId}` with fields aligning to `Channel`/`Persona` model; hydrate into gallery and channels.
    - Gating: check subscription status; otherwise enforce free cap client-side and optionally server rules.
  - Improve login gating banner/CTA when anonymous limits are reached.
  - Optional: local cache for channels/messages for faster cold start.
  - Optional: in-app persona creator persistence through repository (currently a stub).
- Ops/Perf
  - CI checks (lint, assemble) and basic unit tests.
  - Validate baseline profiles generation and integration in release builds.

## How I’ll Work
- I’ll update this codex.md as I learn more or after changes.
- I’ll keep changes small and focused; I won’t refactor unrelated areas.
- Before destructive or broad changes, I’ll propose a short plan here.

## Quick Next Steps I Can Take
- Wire up README “Quickstart” with Firebase setup and sample Remote Config.
- Fix the `DownlaodImages.kt` typo.
- Add tests for prompt builder and message persistence behavior.

If you want me to start with any item above, just say the word (e.g., “fix the typo” or “add README quickstart”).

---

2025-10-02 — Project Scan Summary

- Modules
  - `app`: Application and navigation host; sets up AdMob, Firebase Analytics/Crashlytics, subscriptions, and Coil 3 image loader.
  - `core:data`: Firebase modules (Auth/DB/Config/Storage), repositories for channels/messages, SubscriptionManager, ChatLimitManager, DI modules.
  - `core:model`: Core models (`Channel`, `Message`, `Persona`, `MessagesArgs`).
  - `core:navigation`: Compose navigation abstraction and DI bindings.
  - `core:network`: Dispatchers and network DI wiring.
  - `feature:persona`: Gallery and creation flows; resolves Firebase Storage paths to URLs lazily.
  - `feature:channels`: Channels list with avatars, last-used time, and ad banner.
  - `feature:messages`: Message UI + VM; persists to RTDB, generates AI via Firebase AI (Gemini 2.5).
  - `feature:auth`: Sign-in, profile, settings, terms; integrates billing checks.

- Key libraries/versions
  - Kotlin `2.2.20`, AGP `8.12.3`, Compose BOM `2025.09.00`.
  - Hilt `2.57.1`, Coroutines `1.10.2`, Serialization `1.9.0`.
  - Firebase BOM `34.2.0` (Auth, Analytics, Crashlytics, Remote Config, Storage, Realtime DB, AI).
  - Coil 3.3 (compose + okhttp), Google Mobile Ads `24.6.0`, Billing `8.0.0`.

- Navigation & insets
  - `AIChatNavHost` uses `contentWindowInsets = WindowInsets.safeDrawing`, and content calls `.consumeWindowInsets(innerPadding)`.
  - Bottom `NavigationBar` uses `NavigationBarDefaults.windowInsets` (no custom height) to avoid overlap with system navigation.
  - Messages screen avoids root `.navigationBarsPadding()` to prevent double bottom insets.

- Images
  - Firebase Storage paths are resolved per-screen; `AsyncImage` calls are guarded to avoid null models and Coil `NullRequestDataException`.

- Ads/Billing
  - AdMob initialized with test device handling; banner/interstitial wired in UI.
  - SubscriptionManager initialized with SKUs from secrets; free cap enforced by `ChatLimitManager` and prompts.

- Recent fixes (same date)

2025-10-02 — New Tab: Create Persona

- Navigation
  - Added a third bottom tab: `Create` (route: `create_persona`) with plus icon.
  - File: `app/src/main/java/com/echopersona/chat/navigation/AIChatNavHost.kt`
    - Extended `BottomTab` sealed class with `Create` and `Icons.Filled.Add`.
    - Included `Create` in `tabs` and `tabRoutes` only when a non-anonymous user is logged in.
    - Added route composable to show `CreatePersonaScreen` with an `onUpgradeClick` that navigates to `settings`.
    - Guarded route to redirect to `login` if somehow accessed while not logged in.

- ViewModel (shim)
  - File: `feature/persona/src/main/java/com/echopersona/persona/CreatePersonaViewModel.kt`
  - Added a minimal `@HiltViewModel` to support `CreatePersonaScreen`:
    - `canCreate: StateFlow<Boolean?>` initialized to `true` via `checkCap()`.
    - `save(channel: Channel)` delegates to `ChannelsRepository.addChannel(channel)`.
  - Rationale: Ensure the screen composes without missing DI and save persists to user channels.
  - Note: Current `CreatePersonaScreen` signature only accepts `navigator`; the tab calls it without `onUpgradeClick`.

2025-10-02 — Personas: Persistence + Gallery “Mine” tab

- Persistence
  - `core/data/.../PersonaRepositoryImpl.kt` now uses Firebase Realtime Database:
    - Save to `user_personas/{uid}/{personaId}`.
    - Load all personas for the current user.

- ViewModel
  - `feature/persona/.../PersonaViewModel.kt`
    - Added `myChannels: StateFlow<List<Channel>>` and `loadMine()` which converts saved `Persona` to `Channel` with category `"Mine"`.
    - Calls `loadMine()` after saving to refresh state.

- Gallery
  - `feature/persona/.../PersonaGalleryScreen.kt`
    - Adds a `Mine` category/tab (shown when user is logged in). Refreshes when selected.
    - "All" now includes user's personas merged with gallery, de-duped by id.
    - Empty-state for "Mine": shows message and a button to open `create_persona`.
    - Long-press a `Mine` card to open an action dialog with Edit and Delete. Delete shows a confirmation dialog and a snackbar on success.
  - Clicking any card opens chat; for `Mine`, an edit badge appears on the image. Tapping the badge opens `edit_persona/{id}`.
  - `feature/persona/.../design/PersonaCard.kt`
    - Added optional `onEditClick` and `onLongClick` (uses `combinedClickable`) for edit badge and long-press actions.

- Edit/Delete
  - New route `edit_persona/{id}` handled in `AIChatNavHost`.
  - `CreatePersonaScreen` accepts optional `personaId`; pre-fills fields and shows Delete button.
  - `PersonaRepository` now supports `getPersona(id)` and `deletePersona(id)`.

Permissions note (Realtime Database)
- New paths used: `user_personas/{uid}/{personaId}`.
- Add Firebase RTDB rules to allow per-user read/write:
  "rules": {
    "user_personas": {"$uid": {".read": "auth != null && auth.uid == $uid", ".write": "auth != null && auth.uid == $uid"}},
    "channels": {"$uid": {".read": "auth != null && auth.uid == $uid", ".write": "auth != null && auth.uid == $uid"}},
    "messages": {"$uid": {".read": "auth != null && auth.uid == $uid", ".write": "auth != null && auth.uid == $uid"}}
  }
- Repository now catches permission errors and logs them, returning an empty list on read failures.

2025-10-02 — Create Persona UI refresh

- Screen: `feature/persona/.../CreatePersonaScreen.kt`
  - Implemented simple, Character.ai-style creator:
    - Avatar picker (photo picker) with circular preview and edit badge.
    - Name field with 20-char counter; Description with 750-char counter.
    - Suggestion chips in a single horizontally scrollable row; tapping inserts a section header and focuses the description field.
      - Chips: Gender, Setting, Bio, Family & Friends, Opinions, Hopes & Goals, Species, Appearance, Background & Love, Ability & Power, Interests.
    - “Upgrade” text link to settings; “Default for all chats” checkbox.
    - Save button disabled until valid; shows progress while saving.
  - On save:
    - Optional upload of avatar to `user_avatars/{uid}/{personaId}.jpg` (Firebase Storage) and use its download URL.
    - Persist persona to RTDB via `PersonaViewModel.savePersona` (which calls repository).
    - Navigate to messages with a Channel created from the persona; category set to `Mine`.

- Storage Rules Required (add alongside existing rules)
  - Allow users to write/read only their own avatars under `user_avatars/{uid}/...`:
    rules_version = '2';
    service firebase.storage {
      match /b/{bucket}/o {
        match /user_avatars/{uid}/{allPaths=**} {
          allow read, write: if request.auth != null && request.auth.uid == uid;
    }
    }

2025-10-02 — UX polish and login-state tab fix

- Create tab visibility
  - `AIChatNavHost` now observes `FirebaseAuth` via `AuthStateListener` to recompute `isLoggedIn`. This ensures the Create tab appears immediately after sign-in.

- PersonaCard
  - Shows a small Edit badge on cards with `category == "Mine"`.

- Delete confirmation
  - `CreatePersonaScreen` adds a confirmation dialog before deleting a persona.
    }
  - Guarded `AsyncImage` to prevent crashes on null models (PersonaCard, ChannelItem).
  - Consumed host insets and corrected bottom bar insets to prevent content underlap.
  - Compact search bar in gallery; kept bottom bar default height to respect system insets.
- Messages header visibility
  - `AIChatNavHost` switches to `TopAppBarDefaults.pinnedScrollBehavior()` and restores `contentWindowInsets = WindowInsets.safeDrawing` so the top app bar is always visible on Messages and other screens (no hide-on-scroll).

- Greeting for new personas
  - `CreatePersonaScreen` now navigates to Messages with a formatted greeting: "Hi! I'm <name>.\n\n<description>". `MessagesViewModel` auto-sends this as the first AI message when opening a new chat.
2025-10-02 — Prompt tuning

- `feature/messages/.../PersonaPromptBuilder.kt`
  - Tightened directives to reduce verbosity and improve human-like tone:
    - Default to 1–3 sentence replies; lists only when asked.
    - Answer the user's last message first; avoid restating persona bio.
    - Use one clarifying question at most when ambiguous.
    - Prefer contractions and everyday wording; stay in character.
