# Nemo Video Player

An Android video player app built with Kotlin and Jetpack Compose. Think of it as an MX Player alternative — supports most common video formats, gesture controls, subtitles, and has a built-in monetization system.

## Tech Stack

- **Kotlin** + **Jetpack Compose** (Material Design 3)
- **Media3 ExoPlayer** for video playback
- **Hilt** for dependency injection
- **Room** for local database (watch history, favorites)
- **DataStore** for preferences
- **Navigation Compose** for routing
- **Coil** for thumbnails
- **Google AdMob** + **Play Billing** for monetization

## Project Structure

```
com.nemo.videoplayer/
├── NemoApp.kt                    # Application class (Hilt entry)
├── MainActivity.kt               # Single activity host
├── data/
│   ├── local/db/                 # Room DB, DAOs, Entities
│   ├── local/preferences/        # DataStore preferences
│   ├── repository/               # Repository implementations
│   └── scanner/                  # Media file scanner
├── domain/
│   ├── model/                    # Domain models
│   └── repository/               # Repository interfaces
├── di/                           # Hilt modules
├── player/
│   ├── NemoPlayer.kt             # ExoPlayer wrapper
│   ├── AudioPlaybackService.kt   # Background audio
│   ├── gesture/                  # Brightness/Volume controllers
│   └── subtitle/                 # SRT/SUB/TXT parser
├── billing/                      # Play Billing manager
├── ads/                          # AdMob manager
├── ui/
│   ├── theme/                    # Colors, Typography, Theme
│   ├── navigation/               # Routes
│   ├── onboarding/               # Onboarding screens
│   ├── home/                     # Home screen
│   ├── videos/                   # Video list
│   ├── folders/                  # Folder browser
│   ├── player/                   # Video player
│   ├── search/                   # Search screen
│   ├── settings/                 # Settings screen
│   └── components/               # Shared composables
└── util/                         # Feature flags, permissions
```

## Getting Started

### Prerequisites

- Android Studio Ladybug (2024.2.1) or later
- JDK 17
- Android SDK 35 (min SDK 26, so Android 8.0+)

### Setup

1. Clone or open the project in Android Studio
2. Let Gradle sync and pull dependencies
3. Hit Run on a device or emulator

### API Keys

**AdMob** — The project ships with Google's test ad IDs so it works out of the box. For production, swap them out:

- Get an App ID from [admob.google.com](https://admob.google.com)
- Update `app/build.gradle.kts`:
  ```kotlin
  manifestPlaceholders["admobAppId"] = "YOUR_REAL_APP_ID"
  ```
- Update the ad unit IDs in `AdManager.kt`:
  ```kotlin
  const val BANNER_AD_ID = "your-banner-id"
  const val INTERSTITIAL_AD_ID = "your-interstitial-id"
  const val REWARDED_AD_ID = "your-rewarded-id"
  ```

**Google Play Billing** — Set up products in [Google Play Console](https://play.google.com/console):
- In-app product: `nemo_premium_lifetime`
- Subscriptions: `nemo_premium_monthly`, `nemo_premium_yearly`
- Product IDs are already wired up in `BillingManager.kt`

**Firebase Analytics (optional)** — If you want analytics, create a project at [Firebase Console](https://console.firebase.google.com), drop `google-services.json` into `app/`, and uncomment the Firebase dependencies in `app/build.gradle.kts`.

## Features

**Video Playback** — Supports MP4, MKV, AVI, MOV, FLV, WMV with both hardware and software decoding. Playback speed from 0.25x to 2.0x, audio track selection, resume from last position, and URL streaming.

**Gesture Controls** — Swipe left side of screen for brightness, right side for volume, horizontal swipe to seek. Double tap to skip forward/back 10 seconds. There's also a lock screen mode to prevent accidental touches.

**Subtitles** — Supports SRT, SUB, and TXT formats. You can adjust sync timing and customize font, size, and color.

**File Management** — Auto-scans the device for videos, lets you browse by folder, search, view recently played, mark favorites, and sort by name/date/size/duration.

**UI** — Material Design 3 with dark and light modes. Ships with an ocean blue and a black theme. Has onboarding screens, bottom navigation, and video thumbnail previews.

**Monetization** — AdMob integration (banner, interstitial, rewarded ads) plus Google Play Billing for premium upgrades (lifetime purchase + monthly/yearly subscriptions). Premium users get an ad-free experience.

**Other stuff** — Background audio playback, sleep timer, in-app review prompts, share functionality, and a feature flags system for toggling things on/off.

## Revenue Notes

A few things I've baked in for monetization:

- Interstitial ads show every 3rd video open (never during playback — that would be annoying)
- Rewarded ads let users unlock temporary premium features
- There's a premium CTA on the settings screen and a badge on the lock screen
- Pricing is tiered: lifetime ($9.99), monthly ($1.99), yearly ($14.99)
- Could add a 7-day free trial for subscriptions down the line

## Ideas for Later

- Video playlists / collections
- Floating mini-player while browsing
- Cloud backup for favorites and history
- Chromecast / DLNA support
- Audio equalizer with presets
- Detailed video metadata (codec, bitrate, FPS)

## License

Copyright 2024 Nemo Video Player. All rights reserved.
