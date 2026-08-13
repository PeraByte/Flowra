# Flowra

*Flow through your day.*

A calm, offline-only task manager for Android. Built with Kotlin and
Jetpack Compose. Zero permissions, zero tracking, zero noise.

![Logo](brand/flowra_logo.png)

## What's inside

- **`app/`** — the full Android Studio project (Kotlin + Jetpack Compose,
  MVVM, Room, DataStore, Navigation Compose).
- **`brand/`** — PNG logo assets and a reproducible Pillow script that
  regenerates them.
- **`docs/`** — privacy policy (in-app + decorated Google Sites version),
  long-form About content, and setup instructions.

## Quick start

```bash
# Open in Android Studio
File → Open → select this folder → Run ▶
```

See **[docs/SETUP.md](docs/SETUP.md)** for the full setup guide.

## Tech

- Kotlin 2.0.21
- Jetpack Compose (BOM 2024.10.01) · Material 3
- Room 2.6.1 · DataStore 1.1.1 · Navigation Compose 2.8.4
- Min SDK 24 · Target SDK 35

## Privacy

Flowra requests **zero** Android permissions and never connects to the
internet. All data lives in a private Room database on your device. See
**[docs/privacy_policy_inapp.md](docs/privacy_policy_inapp.md)**.

---

© 2025 Koasac.
