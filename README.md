<div align="center">

<img src="docs/banner.svg" alt="OffScroll – your own videos in a reels-style feed" width="100%"/>

<br/>

[![Download APK](https://img.shields.io/badge/⬇_Download-OffScroll.apk-8b5cf6?style=for-the-badge&logo=android&logoColor=white)](https://github.com/yourfriendy/video-player/releases/latest/download/OffScroll.apk)

[![Build](https://img.shields.io/github/actions/workflow/status/yourfriendy/video-player/build-apk.yml?branch=main&style=flat-square&logo=githubactions&logoColor=white&label=build&color=5eead4)](https://github.com/yourfriendy/video-player/actions/workflows/build-apk.yml)
[![Release](https://img.shields.io/github/v/release/yourfriendy/video-player?style=flat-square&logo=github&label=latest&color=60a5fa)](https://github.com/yourfriendy/video-player/releases/latest)
![Android 7.0+](https://img.shields.io/badge/Android-7.0%2B-3ddc84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-a78bfa?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material_3-4285f4?style=flat-square&logo=jetpackcompose&logoColor=white)

**Swipe through the videos already on your phone, the way you would on a short-video app,<br/>without the account, the ads, the algorithm or the internet connection.**

</div>

---

## ✨ Why OffScroll?

Your gallery is full of videos you never rewatch because a grid of thumbnails is a chore to browse.
OffScroll turns that folder into a **full-screen vertical feed**: swipe, tap the heart to like, keep what you love, and move on.

|  |  |
|---|---|
| 📴 **Plays offline** | Plays files straight from your device. Your videos never leave your phone, and the app only goes online when you ask it to save an Instagram reel. |
| 🔒 **Minimal permission** | Only asks to read your videos (`READ_MEDIA_VIDEO`). |
| 🚫 **No accounts, no ads** | Install it and start watching. |
| ⚡ **Buttery swiping** | A shared pool of Media3 players, the next video preloaded, and an R8-optimised release build. |

## 🎬 Features

<table>
<tr>
<td width="50%" valign="top">

### Watch
- 📱 Full-screen **vertical swipe feed**
- ❤️ **Like with the heart button**
- ⏯️ Tap to show controls, tap again for full screen; **double-tap to pause / play**
- 🎚️ **Scrub bar** and horizontal-drag seeking
- 🔆 **Brightness** (left edge) and 🔊 **volume** (right edge) swipes with a live level indicator
- ⏭️ Auto-advance to the next video when loop is off
- ⏱️ **Resume** long videos where you left off
- 🔁 Loop, mute and **playback speed**
- 🖼️ Display modes: **Crop / Fit / Stretch**
- 🪟 **Picture-in-picture**
- 📂 **Open with OffScroll**: pick OffScroll from "Open with" / "Play with" in Files, Gallery, WhatsApp or a browser link and the video plays right away in its own player (seek bar, audio and subtitle choices), even if it is not in your library. Your feed is left untouched
- 🎵 **Music player** (the note icon in the top bar): the music files on your phone as Songs, Albums, Artists and Liked, with search, a mini player and a full Now playing screen (seek, shuffle, repeat, play queue, sleep timer). It keeps playing in the background with a notification and lock-screen controls. It plays local files only; nothing is streamed or uploaded. Needs the audio permission, asked only when you open it. If a song is playing when you leave the music tab, a pop-up asks whether to *Stay in music* or *Switch to videos* (which pauses the music), so the videos never start by surprise
- 🎬 **Movie mode**: wide (horizontal) videos open in a landscape player with ±10 s skip, speed, fit / stretch / zoom, audio and subtitle choices and a controls lock. It starts by itself for horizontal videos of 5 minutes or more (change it in Settings: every wide video, or only when you tap the Movie mode chip)

</td>
<td width="50%" valign="top">

### Find
- 🔎 A dedicated **search page**: instant results with thumbnails, highlighted matches and a favorite badge
- 🧠 Smart matching: ignores case, punctuation and extensions (`neon cyber` finds `Neon_Cyber_Loop.mp4`)
- 🎛️ Narrow by **length**, **favorites**, **folder** and **sort order**
- 🕘 **Recent searches**, quick picks, *Recently added* and *Continue watching*
- ▶️ Tap a result to play that exact video; the feed becomes your results, and **✕ on the search chip returns to the full feed on the same video**
- 🗂️ Feed filters: folder, recently added / played, favorites, duration
- ↕️ Sort by date, duration, size or name, plus **shuffle** that keeps your place

</td>
</tr>
<tr>
<td valign="top">

### Save
- 📥 **Instagram reel downloader**: paste a public reel link, or use Instagram's **Share → OffScroll** and it saves automatically
- 👥 **Downloader page**: a full page with saved **people** (type `@x_user` once, tap them forever), **Stories** and **Reposts (beta)** you can **watch first** in a full-screen viewer. Saving is optional
- 🔔 **Story alerts**: switch alerts on for a person and get a notification (about every 30 minutes at most) when they post a new story. Looking never tells them
- 📸 **Instagram stories**: type a **username or link** and save one story, all of them, or a highlight (videos *and* photos)
- 🎬 Saved reels land in `Movies/OffScroll` and show up in your feed instantly, with a *Play now* button

### Keep
- ⭐ **Favorites**
- ⏰ **Watch Later**
- 📚 **Playlists** with emoji
- 🕘 **Watch history**

</td>
<td valign="top">

### Manage
- ℹ️ **Metadata inspector** for any video
- 📤 **Share** a video
- 🧹 **Cleanup mode**: full-screen swipe to clear unused photos and videos (folder or all, undo, videos auto-play); deleted after 12 hours unless you cancel
- 🗑️ **Delete** with the system's confirmation dialog (your favorites and playlists are only cleaned up once the file is really gone)

</td>
</tr>
</table>

## 📲 Install

1. Open the **[latest release](https://github.com/yourfriendy/video-player/releases/latest)** on your Android phone.
2. Download **`OffScroll.apk`**.
3. Open it and allow *"Install from this source"* if Android asks.
4. Launch OffScroll and grant access to your videos.

### 🛡️ "Play Protect wants to scan this app" or "can't install"

OffScroll isn't on the Play Store, so Android treats it as an app from an unknown developer. Tap **More details > Install anyway** (or **Scan app**, then install). Every build is signed with the same key (its SHA-256 is in each release's notes). On some phones, mainly in Brazil, Indonesia, Singapore and Thailand since September 2026, installs from unregistered developers can be blocked: see [docs/VERIFY-WITH-GOOGLE.md](docs/VERIFY-WITH-GOOGLE.md) for how the developer registers the app with Google so that stops.

### 🧩 Optional: OffScroll Engine (YouTube, TikTok, Facebook… about 50 MB)

OffScroll itself is small (about 10 MB) and handles Instagram reels, stories and your own videos. Saving from **YouTube, Facebook, Snapchat, TikTok, X, Reddit, Vimeo and 1000+ more sites** needs yt-dlp, Python and ffmpeg, which live in a separate, optional app so everyone else doesn't have to carry them:

1. Open the **Any link** tab in OffScroll and tap **Download and install engine** (or download **`OffScroll-Engine.apk`** from the same release yourself).
2. Tap **Install** in Android's installer, then come back to OffScroll. Nothing else to set up.

The two apps are always released together and signed with the same key, which is what lets them talk to each other (and nobody else can use the engine). Videos still end up in `Movies/OffScroll` and in your feed. If a site stops working, tap **Update engine** in the Any link tab; that fetches the newest yt-dlp without a new app version.

> [!NOTE]
> The APK is **debug-signed**, so Android may show an "unknown app" warning. That's expected for apps installed outside the Play Store.

## 📥 Saving Instagram reels

1. In Instagram, open a reel and tap **Share → Copy link**, then open OffScroll, tap the **download icon** and paste. 
2. Or tap **Share → OffScroll** right inside Instagram and the download starts by itself.

### Stories

Stories are never public, so this tab needs **your own Instagram login**:

1. Open the download sheet and switch to **Stories**.
2. Tap **Sign in with Instagram**. You sign in on Instagram's own page, so OffScroll never sees your password. *Sign out* is one tap away.
3. Type a **username** (`@name`) to see every current story, or paste a **story link** for just that one, then save them one by one or **Download all**.

Videos are saved to `Movies/OffScroll` (and appear in the feed); photos go to `Pictures/OffScroll`. You can only see stories your own account could already see in the Instagram app, and stories disappear after 24 hours.

> [!WARNING]
> Instagram doesn't officially allow third-party tools and may limit accounts that use them. A spare account is the safer choice. The sign-in session is kept in the app's private storage only and is excluded from backups.

> [!IMPORTANT]
> Reels: only **public** reels can be saved, and some creators turn downloads off. Please only keep videos you have permission to save, and respect the creator's rights. Instagram has no official download API, so this reads the public page and may need an update if Instagram changes how it works.

## 🕹️ Gestures at a glance

| Gesture | What it does |
|---|---|
| **Swipe up / down** | Next / previous video |
| **Tap** | Show controls (tap again to hide them for full screen) |
| **Double-tap** | Pause / play ⏯️ |
| **Double-tap left / right side** (movie mode) | Back / forward 10 seconds; the middle pauses or plays |
| **Slide along the left edge** | Brightness 🔆 |
| **Slide along the right edge** | Volume 🔊 |
| **Drag along the progress bar** | Scrub through the video |
| **Search icon** | Find a video, then tap a result to play it |
| **Download icon** | Save a public Instagram reel from its link |
| **Gear icon** | Settings and guide |

## 🛠️ Tech stack

| | |
|---|---|
| **Language / UI** | Kotlin · Jetpack Compose · Material 3 |
| **Playback** | AndroidX Media3 (ExoPlayer) |
| **Storage** | Room (favorites, playlists, history, Watch Later) |
| **Images** | Coil (with video-frame thumbnails) |
| **Architecture** | MVVM with a single `ViewModel` and `StateFlow` UI state; search runs off the main thread |
| **CI** | GitHub Actions builds the APK and publishes it to Releases |

## 🧱 Build from source

You need **Android Studio** (latest stable) and **JDK 17+**.

```bash
git clone https://github.com/yourfriendy/video-player.git
cd video-player/"video player"
```

Open the `video player` folder in Android Studio, let Gradle sync, then press **Run ▶**.

Or from the command line, with Gradle 9.3.1 installed:

```bash
gradle :app:assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk
```

> The debug build expects a `debug.keystore` in the project folder (it's git-ignored). Android Studio creates one for you, or run:
> `keytool -genkeypair -keystore debug.keystore -storepass android -keypass android -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US"`

### 🤖 Automatic APK builds

Every push runs [`build-apk.yml`](.github/workflows/build-apk.yml): the unit tests, the **R8-optimised, release-signed** `OffScroll.apk` and the optional `OffScroll-Engine.apk` build **in parallel**, then one publish step puts both (plus `SHA256SUMS.txt` and a signed build-provenance attestation) into GitHub Releases. **Every push to `main` becomes its own new release** (`v1.1.114`, `v1.1.115`, …), automatically marked *Latest*. Older releases are never overwritten, and the download button above and the in-app updater always follow the newest one. A pushed `v*` tag gets its own release too, and other branches publish a `build-<branch>` pre-release for testing. A nightly run keeps the build caches warm and never publishes.

## 📁 Project layout

```text
video player/app/src/main/java/com/example/
├── data/            Room database, DAOs, MediaStore repository, settings
├── ui/
│   ├── components/  Feed, player pool, search page, side gestures, settings, sheets
│   ├── navigation/  Feed ⇄ Settings
│   ├── viewmodel/   VideoFeedViewModel (feed state, filters, search engine, playback)
│   └── model/       Filters, sort options, display modes
└── MainActivity.kt  Permission flow, PiP, app entry point

video player/engine/src/main/java/com/example/engine/   (the optional OffScroll Engine app)
├── EngineCore.kt      yt-dlp + ffmpeg: look a link up, download it, update yt-dlp
├── EngineService.kt   Bound service the main app talks to (signature-protected)
├── EngineProtocol.kt  The messages exchanged (a twin copy lives in the main app)
└── EngineActivity.kt  A tiny info / "update yt-dlp" page
```

## 🗺️ Ideas for later

- Subtitle support
- Backup and restore of favorites and playlists
- Home-screen shortcuts for playlists

## 🤝 Contributing

Issues and pull requests are welcome. If you found a bug, tell us your Android version, your device, and what you were doing when it happened.

---

<div align="center">

Made by **Madhu Yadav** ❤️‍🔥 for people who just want to watch their own videos.

</div>
