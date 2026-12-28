# Little Red's Big Studio (Android)

Native Kotlin & Jetpack Compose rewrite of **Little Red's Big Studio — Free/Open Edition**.

## Features Ported
- **Home & Buddy Live Chat**: Animated crimson obsidian moon backdrop, Buddy presence banner with floating portrait, 6 quick-action task cards, **Buddy Voice Lab** (Red + 9 preset voices, languages, moods, local reference sample loader for cloning), on-device `SpeechRecognizer` voice input, `TextToSpeech` voice preview/playback, camera frame capture, file attachments, persistent chat history, Free Engine Deck, and guided Next Moves checklist.
- **Create Studio**: Creative brief with live explicit duration detection, local lyrics editor & structured verse/chorus drafter, SAF source audio & reference voice pickers, Red Cover pipeline card, 6 free/open engine launchers (Seed-VC, Applio RVC/SVC, Z-Image Turbo, Wan 2.2 Fast Preview, Demucs, Qwen3 Chat), saved local artifacts with Share export, and full searchable Free Runner catalog.
- **Mix Studio**: SAF audio upload & Android Photo Picker image upload (zero broad storage permissions), built-in `MediaPlayer` audio player with scrub bar, persisted **Red's QRange** sliders (`Q range`, `Harmonic warmth`, `Bus glue`, `True-peak ceiling`), and **Red'sLab Stem Studio** faders + Demucs launcher.
- **Video Studio**: Local **Automated Storyboarding** generator (3–24 scenes) with Share export, Full Music Video status panel with Wan 2.2 & Z-Image launchers, and YouTube SEO workspace prompt trigger.
- **Artists, Official Station & Auth**: Local-first Creator Profile editor, Official Station publishing manager with URL validation, dedicated **Public Station** preview screen (`/station/:handle`), and optional Supabase Auth (Sign Up, Sign In, Password Reset) configured via `SUPABASE_URL` and `SUPABASE_PUBLISHABLE_KEY` in AI Studio Secrets / `.env`.

## Optional Cloud Configuration
The app runs out of the box in local-first mode with no API keys required. To enable optional cross-device Supabase Auth and public station fetching, copy `.env.example` to `.env` (or add secrets in AI Studio):
```
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_PUBLISHABLE_KEY=your-publishable-anon-key
```

## Live Buddy Chat
Live Gemini replies use a Supabase Edge Function so the Gemini API key is never packaged in the Android app. Set `GEMINI_API_KEY` in your Supabase project's Edge Function secrets, then deploy `supabase/functions/buddy-chat` with the Supabase CLI:

```sh
supabase login
supabase link --project-ref your-project-ref
supabase functions deploy buddy-chat
```

The app must be built with the Supabase URL and publishable key above, and the user must sign in to the Studio account before live chat is enabled. GitHub Actions secrets are not automatically available to the installed app or Supabase functions. Do not place the Gemini key in `.env`, Android build configuration, or source files. Without a deployed function or signed-in account, Buddy clearly labels replies as offline; server/API failures appear in the chat status instead of being presented as AI responses. Gemini free-tier limits depend on Google's current quota and can be exhausted.

## Build
- Kotlin + Jetpack Compose + Material 3 (`Orbitron` and `Rajdhani` bundled fonts)
- Gradle Kotlin DSL (`compileSdk = 36`, `targetSdk = 36`, `minSdk = 24`)
- Adaptive navigation (`NavigationBar` on phones, `NavigationRail` on wide screens)
- Local persistence via Jetpack DataStore + `kotlinx.serialization`
