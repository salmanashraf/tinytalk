# EchoPersona (persona-ai-chat)

A Kotlin + Jetpack Compose Android app for chatting with persona-based characters. Uses Firebase for auth, Realtime Database, Remote Config, Analytics, Crashlytics, Storage, and Firebase AI (Gemini backend).

## Quickstart

- Requirements
  - Android Studio (latest), Android SDK 24+
  - JDK 17 (Gradle wrapper uses Java 17)

- Clone and open in Android Studio, or build via CLI:
  - Build: `./gradlew assembleDebug`
  - Install: `./gradlew installDebug`

## Firebase Setup

1) Create a Firebase project. Enable:
   - Authentication (Anonymous sign-in)
   - Realtime Database
   - Remote Config
   - Analytics + Crashlytics (optional for dev)
   - Storage
   - Firebase AI access to model `gemini-2.5-flash`

2) Download your `google-services.json` and place it in `app/google-services.json`.
   - The project applies the Google Services plugin only if this file exists.

3) Realtime Database URL
   - Put your database URL in `secrets.properties` at repo root:

```
REALTIME_DATABASE_URL=https://<your-db>.asia-southeast1.firebasedatabase.app
GEMINI_API_KEY=<if used by Remote Config or client>
IMAGE_EXTENSION=?alt=media
SUB_MONTHLY_ID=sub_monthly
SUB_6MONTH_ID=sub_6months
SUB_YEARLY_ID=sub_yearly
ADMOB_BANNER_UNIT_ID=ca-app-pub-xxx/yyy
ADMOB_INTERSTITIAL_UNIT_ID=ca-app-pub-xxx/zzz
ADMOB_APP_ID=ca-app-pub-xxx~aaa
ADS_ENABLED=true
ADMOB_TEST_DEVICE_ID=33BE2250B43518CCDA7DE426D04EE231
```

- A fallback `secrets.defaults.properties` is included for local runs, but real values should go in `secrets.properties` and not be committed.

4) Remote Config keys (with defaults in `core/data/src/main/res/xml/remote_config_defaults.xml`):
   - `ai_chat_api_key` – API key if retrieved via RC (optional)
   - `max_free_messages` – integer, default 5
   - `enable_ads` – boolean, default false
   - `image_base_url` – used for image URL construction if needed

## Running

- Assemble & install debug: `./gradlew installDebug`
- First run will sign in anonymously and create user data under `channels/{uid}` and `messages/{uid}` paths.

## Modules

- `app` – Nav host, shell
- `core/*` – data, network, model, designsystem, navigation
- `feature/*` – persona, channels, messages, auth

See `codex.md` for deeper architecture notes and planned changes.

## Notes

- Without `google-services.json`, the app will build but Firebase features won’t function at runtime.
- Ads are controlled by both secrets and Remote Config flags.

