# KahaaniChat (Android)

Interactive Hinglish AI chat-fiction app built with Kotlin, Jetpack Compose, Material 3, Firebase Firestore, Google Sign-In (Credential Manager), and Firebase AI Logic.

## Features

- **Discover & Story Details**: Browse starter Hinglish originals and community-created branching stories with genre filtering, likes, ratings, bookmarks, and creator follows.
- **Interactive Chat Player**: Real-time AI roleplay powered by Firebase AI Logic (`gemini-4-hydrogen` with `gemini-3.5-flash-lite` failover), dynamic NPC moods, relationship stats (trust, affection, tension, respect, fear), episodic/semantic memories, voice playback, and organic endings.
- **Creator Studio**: Draft, AI-generate NPCs, audit story consistency/safety, and publish your own branching Hinglish stories.
- **Cloud Sync & Privacy**: Google Sign-In via Jetpack Credential Manager, Firestore persistence (`users`, `stories`, `sessions`, `messages`, `memories`, `reports`), and full account data deletion.

## Setup

- Firebase Auth (Google Sign-In), Cloud Firestore, App Check, and Firebase AI Logic are configured via `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml`.
- No client-side `GEMINI_API_KEY` is required; Gemini calls are authenticated via Firebase App Check.
