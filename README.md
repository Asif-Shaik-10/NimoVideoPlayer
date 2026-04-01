# 🐟 Nemo Video Player

A production-ready Android video player inspired by MX Player, built with modern Android development best practices.

## 🏗️ Tech Stack

| Technology | Purpose |
|---|---|
| **Kotlin** | Primary language |
| **Jetpack Compose** | UI framework (Material Design 3) |
| **Media3 ExoPlayer** | Video playback engine |
| **Hilt** | Dependency injection |
| **Room** | Local database (history, favorites) |
| **DataStore** | Preferences storage |
| **Navigation Compose** | Screen navigation |
| **Coil** | Image/thumbnail loading |
| **Google AdMob** | Ad monetization |
| **Google Play Billing** | In-app purchases |

## 📂 Project Structure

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

## 🚀 Getting Started

### Prerequisites
- **Android Studio** Ladybug (2024.2.1) or later
- **JDK 17**
- **Android SDK 35**
- **Min SDK 26** (Android 8.0+)

### Setup Steps

1. **Clone/Open the project** in Android Studio
2. **Sync Gradle** — Android Studio will download all dependencies
3. **Run on device/emulator** — `Run > Run 'app'`

### API Keys Configuration

#### AdMob (Required for ads)
The project uses **Google's test ad IDs** by default. For production:

1. Create an AdMob account at [admob.google.com](https://admob.google.com)
2. Create an app and get your App ID
3. Replace in `app/build.gradle.kts`:
   ```kotlin
   manifestPlaceholders["admobAppId"] = "YOUR_REAL_APP_ID"
   ```
4. Replace ad unit IDs in `AdManager.kt`:
   ```kotlin
   const val BANNER_AD_ID = "your-banner-id"
   const val INTERSTITIAL_AD_ID = "your-interstitial-id"
   const val REWARDED_AD_ID = "your-rewarded-id"
   ```

#### Google Play Billing (Required for IAP)

1. Configure products in [Google Play Console](https://play.google.com/console):
   - In-app product: `nemo_premium_lifetime`
   - Subscriptions: `nemo_premium_monthly`, `nemo_premium_yearly`
2. Set prices and descriptions in Play Console
3. Product IDs are already configured in `BillingManager.kt`

#### Firebase Analytics (Optional)

1. Create a project at [Firebase Console](https://console.firebase.google.com)
2. Download `google-services.json` and place in `app/` directory
3. Uncomment in `app/build.gradle.kts`:
   ```kotlin
   alias(libs.plugins.google.services)
   // and
   implementation(platform(libs.firebase.bom))
   implementation(libs.firebase.analytics)
   ```

## 🎬 Features

### Video Playback
- ✅ Multi-format: MP4, MKV, AVI, MOV, FLV, WMV
- ✅ Hardware + software decoding
- ✅ Speed control (0.25x – 2.0x)
- ✅ Audio track selection
- ✅ Resume from last position
- ✅ URL streaming

### Gesture Controls
- ✅ Left swipe ↕ → Brightness
- ✅ Right swipe ↕ → Volume
- ✅ Horizontal swipe → Seek
- ✅ Double tap → Forward/Rewind 10s
- ✅ Lock screen mode

### Subtitles
- ✅ SRT, SUB, TXT formats
- ✅ Sync adjustment
- ✅ Customizable font, size, color

### File Management
- ✅ Auto scan device videos
- ✅ Folder-wise browsing
- ✅ Search videos
- ✅ Recently played
- ✅ Favorites system
- ✅ Sort by name/date/size/duration

### UI/UX
- ✅ Material Design 3
- ✅ Dark + Light mode
- ✅ Ocean blue + black theme
- ✅ Onboarding screens
- ✅ Bottom navigation
- ✅ Thumbnail previews

### Monetization
- ✅ AdMob (banner, interstitial, rewarded)
- ✅ Google Play Billing (lifetime + subscriptions)
- ✅ Premium feature gating
- ✅ Ads skip for premium users

### Bonus
- ✅ Background audio playback
- ✅ Sleep timer
- ✅ Rate Us (In-App Review API)
- ✅ Share App
- ✅ Feature flags system

## 💰 Revenue Optimization Strategies

1. **Interstitial frequency**: Show every 3rd video open (not during playback)
2. **Rewarded ads**: Offer temporary premium features for watching ads
3. **Premium CTA**: Premium card on settings + lock-screen premium badge
4. **Tiered pricing**: Lifetime ($9.99), Monthly ($1.99), Yearly ($14.99)
5. **Trial period**: Consider 7-day free trial for subscriptions

## 🎨 UI Improvement Suggestions

1. **Video collections/playlists** — Let users create custom playlists
2. **Mini-player** — Floating mini-player when browsing while something plays
3. **Cloud backup** — Sync favorites and history across devices
4. **Cast support** — Chromecast/DLNA streaming
5. **Equalizer** — Audio equalizer with presets
6. **Video info** — Detailed metadata (codec, bitrate, FPS)

## 📄 License

Copyright © 2024 Nemo Video Player. All rights reserved.
