# Codex Reference — TinyTalk (kids-only)

This doc captures what I know about the project and the changes I’m prepared to make next. I’ll keep this up to date as we work.

## Overview
- Android app built with Kotlin + Jetpack Compose.
- Multi-module structure: `app`, `core/*` (data, network, model, designsystem, navigation), and `feature/*` (kids).
- Firebase used for Auth (anonymous supported), Realtime Database (channels/messages), Remote Config (limits, toggles, image base URL), Analytics, Crashlytics, Storage (images), and Firebase AI (Google Gemini backend).
- Ads removed.

## Tech Stack
- Kotlin, Jetpack Compose, Hilt, Coroutines/Flow
- Firebase (Auth, Database, Remote Config, Analytics, Crashlytics, Storage, AI)
- Kotlinx Serialization
- OkHttp (logging), Sandwich, Landscapist (image loading)

## Modules
- app: Compose UI shell, kids talk route, splash/login routes; applies `google-services` plugin only if `google-services.json` exists.
- core:model: Data models (Channel, Message, Persona, GeminiModel, etc.).
- core:data: Repository layer, Firebase wiring, RemoteConfig manager, auth utilities.
- core:network: DI for `DatabaseReference` (uses `REALTIME_DATABASE_URL`), `Json` config.
- core:designsystem: Theme + reusable UI.
- core:navigation: Navigation abstraction wrappers.
- feature:kids: Kids voice-first talk experience (STT/TTS + policy + curated content).

## Key Flows
- Kids Talk → STT → policy/curated KB → Gemini fallback → TTS.
- Messages are stored in Realtime DB at `messages/{uid}/kids_default/{messageId}`.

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
- Navigation host: `app/src/main/java/com/tinytalk/world/navigation/AIChatNavHost.kt`
- Kids talk UI: `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/ui/KidsTalkScreen.kt`
- Kids engine: `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/engine/KidsConversationEngine.kt`
- Messages Repo: `core/data/.../MessagesRepositoryImpl.kt`
- Remote Config manager: `core/data/.../RemoteConfigManager.kt`

## Assumptions
- Firebase project is configured for: Auth (Anonymous), Realtime Database, Remote Config, Analytics, Crashlytics, Storage, and Firebase AI access to `gemini-2.5-flash`.
- Realtime DB rules allow read/write under authenticated (including anonymous) users.
- Images are stored in Firebase Storage, referenced by raw storage paths; final URL is constructed at display time using `image_base_url` Remote Config if needed.

## Known Gaps / Observations
- Anonymous chat limits exist; login prompt flow is present but may need UX polishing.
- `google-services.json` is optional at build but required at runtime for most Firebase features.

## Proposed Change Backlog (when you say go)
- DX/Docs
  - Add a minimal “Getting Started” in README (Firebase setup, secrets, how to build/run).
  - Document Remote Config keys and expected values per environment.
- Code Quality
  - Guard rails around null Firebase user in more entry points (some already handled).
- Features/UX
  - Enforce daily message cap using `RemoteConfigManager.getDailyMessageLimit()` with per-day reset; surface clear UX on limit reached.
- Ops/Perf
  - CI checks (lint, assemble) and basic unit tests.
  - Validate baseline profiles generation and integration in release builds.

## TinyTalk — Kids Voice Buddy (in progress)
Goal: introduce a voice-first kids experience (Islamic, ages 2–10) as the only in-app experience.

### Architecture plan (new feature module)
- `feature/kids` module
  - UI: `KidsTalkScreen`, `KidsSettingsScreen`, `KidsDuaCard`
  - VM: `KidsTalkViewModel`, `KidsSettingsViewModel`
  - Engine: `KidsConversationEngine` (policy → curated KB → Gemini fallback)
  - Policy: `KidsIslamicPolicy` (allowed/blocked topics, personal info rules)
  - STT/TTS: `SpeechToText` + `AndroidSpeechRecognizerSTT`, `TextToSpeechEngine` + `AndroidTtsEngine`
  - Content: `KidsContentRepository` reads assets `duas.json`, `stories_short.json`, `qa_basics.json`
- Navigation:
  - New routes: `kids_talk`, `kids_settings` in `AIChatNavHost`
  - Kids-only navigation (no persona/chat routes)
- Data:
  - Persist messages under existing RTDB schema `messages/{uid}/kids_default`
- Settings stored via DataStore/SharedPrefs in `core/data`

### Stepwise plan (small, maintainable changes)
1) Scan navigation/messages/data/ad gating touchpoints for reuse.
2) Add `feature/kids` module and minimal APIs (no cross-module refactor).
3) Add assets and `KidsContentRepository` with small curated lookup.
4) Implement `KidsConversationEngine` (policy + prompt + Gemini fallback).
5) Add STT/TTS pipeline + hold-to-talk UI state machine.
6) Add parent gate + settings storage + basic tests.

### Code quality cleanup to remove (safe, optional)
- Remove legacy modules from the repo if no longer needed (`feature/persona`, `feature/channels`, `feature/messages`).

2025-10-02 — Kids Voice Buddy MVP (WIP)
- Added `feature/kids` module with STT/TTS interfaces, `KidsConversationEngine`, and curated assets.
- New navigation tab + route: `kids_talk` in `AIChatNavHost`.
- Kids talk UI uses hold-to-talk with basic state machine (idle/listening/transcribing/thinking/speaking/error).

2025-10-02 — TinyTalk (kids-only) rename + ads removal + cleanup
Step-by-step changes completed:
1) App rename + package update
  - Renamed app to TinyTalk and package to `com.tinytalk.world`.
  - Updated namespaces/applicationId, package declarations/imports, and moved source paths:
    - `app/src/main/java/com/tinytalk/world/*`
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/*`
    - `feature/channels/src/main/kotlin/com/tinytalk/world/channels/ChannelScreen.kt` (now unused)
    - `feature/persona/src/main/java/com/tinytalk/world/persona/*` (now unused)
    - `feature/auth/src/main/java/com/tinytalk/world/auth/*` (now unused)
    - Updated tests under `app/src/androidTest/java/com/tinytalk/world/*` and similar for feature tests.
  - Updated `settings.gradle.kts` and `app/src/main/res/values/strings.xml`.

2) Kids-only navigation and feature wiring
  - Replaced `AIChatNavHost` with a kids-only NavHost:
    - `app/src/main/java/com/tinytalk/world/navigation/AIChatNavHost.kt`
    - Single route `kids_talk` with `KidsTalkScreen`.
  - Removed navigation dependencies from `MainActivity`:
    - `app/src/main/java/com/tinytalk/world/MainActivity.kt`
  - Removed module dependencies for persona/messages/channels/auth from `app/build.gradle.kts`.
  - Reduced `settings.gradle.kts` to only include `:feature:kids`.

3) Ads removed entirely
  - Removed AdMob initialization from `AIChatApp`:
    - `app/src/main/java/com/tinytalk/world/AIChatApp.kt`
  - Removed AdMob manifest meta-data:
    - `app/src/main/AndroidManifest.xml`
  - Removed ad classes and ads UI wiring:
    - `app/src/main/java/com/tinytalk/world/ads/AdDebug.kt` (deleted)
    - `app/src/main/java/com/tinytalk/world/ads/InterstitialAdManager.kt` (deleted)
    - `core/designsystem/src/main/kotlin/com/sa/network/chat/core/designsystem/ads/AdBanner.kt` (deleted)
    - `core/designsystem/src/main/kotlin/com/sa/network/chat/core/designsystem/ads/InterstitialController.kt` (deleted)
  - Removed AdMob dependency from `core/designsystem/build.gradle.kts`.

4) Kids module (voice-first) + curated content
  - Added assets:
    - `feature/kids/src/main/assets/duas.json`
    - `feature/kids/src/main/assets/stories_short.json`
    - `feature/kids/src/main/assets/qa_basics.json`
  - Added models and state:
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/model/KidsModels.kt`
  - Added policy + prompt + engine:
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/policy/KidsIslamicPolicy.kt`
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/engine/KidsPromptBuilder.kt`
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/engine/KidsConversationEngine.kt`
  - Added STT/TTS abstractions and Android impls:
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/stt/SpeechToText.kt`
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/stt/AndroidSpeechRecognizerSTT.kt`
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/tts/TextToSpeechEngine.kt`
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/tts/AndroidTtsEngine.kt`
  - Added content repository with JSON lookup:
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/data/KidsContentRepository.kt`
  - Added DI bindings:
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/di/KidsModule.kt`
  - Added view model and UI:
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/ui/KidsTalkViewModel.kt`
    - `feature/kids/src/main/kotlin/com/tinytalk/world/feature/kids/ui/KidsTalkScreen.kt`
  - Permissions:
    - `app/src/main/AndroidManifest.xml` adds `RECORD_AUDIO`.

5) Build fixes and dependencies
  - Added Kotlin serialization plugin to kids module:
    - `feature/kids/build.gradle.kts`
  - Fixed TTS initialization recursion in `AndroidTtsEngine`.
  - Added Material Components for theme resolution:
    - `gradle/libs.versions.toml` (added `materialComponents` + `google-material`)
    - `app/build.gradle.kts` (added `implementation(libs.google.material)`)
  - Updated theme to Material3:
    - `app/src/main/res/values/themes.xml`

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
  - File: `app/src/main/java/com/tinytalk/world/navigation/AIChatNavHost.kt`
    - Extended `BottomTab` sealed class with `Create` and `Icons.Filled.Add`.
    - Included `Create` in `tabs` and `tabRoutes` only when a non-anonymous user is logged in.
    - Added route composable to show `CreatePersonaScreen` with an `onUpgradeClick` that navigates to `settings`.
    - Guarded route to redirect to `login` if somehow accessed while not logged in.

- ViewModel (shim)
  - File: `feature/persona/src/main/java/com/tinytalk/world/persona/CreatePersonaViewModel.kt`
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
