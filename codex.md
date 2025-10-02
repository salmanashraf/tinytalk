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
