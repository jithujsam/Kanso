<p align="center">
  <img src="assets/PixelPlayerOSS.svg" alt="Kanso icon" height="180"/>
</p>

<h1 align="center">Kanso</h1>

<p align="center">
  A minimal, offline-first Android music player built for FLAC listeners who care about sound quality, EQ, and calm design.
</p>

<p align="center">
  <a href="https://github.com/jithujsam/Kanso/releases/latest">
    <img src="https://img.shields.io/github/v/release/jithujsam/Kanso?logo=github&style=for-the-badge&label=Latest%20Release" alt="Latest release">
  </a>
  <a href="https://github.com/jithujsam/Kanso/releases">
    <img src="https://img.shields.io/github/downloads/jithujsam/Kanso/total?logo=github&style=for-the-badge" alt="Total downloads">
  </a>
  <img src="https://img.shields.io/badge/Android-11%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white" alt="Android 11+">
  <img src="https://img.shields.io/badge/License-GPLv3-blue?style=for-the-badge" alt="GPLv3 license">
</p>

---

## What It Is

**Kanso** *(from the Japanese Zen principle **kansō** — simplicity and removing clutter)* is a streamlined, open-source fork of [PixelPlayer](https://github.com/PixelPlayerHQ/PixelPlayer).

It strips away cloud streaming accounts, social/scrobbling integrations, DJ decks, stats/recaps, and heavy bloat to focus on **local music playback, audiophile DSP/EQ, folder control, and a quiet 2-tab Zen interface**.

Android application ID: `com.pixel.player`

## Features

| Area | Highlights |
| --- | --- |
| **Playback** | Media3 / ExoPlayer + FFmpeg decoder (`MP3`, `FLAC`, `ALAC`, `WAV`, `AAC`, `OGG`, `M4A`), gapless playback, ReplayGain, audio output picker, sleep timer, external file playback |
| **Hi-Res & USB DAC** | Inline quality readout (e.g., `FLAC · 24-bit · 96 kHz`) and Android 14+ **bit-perfect USB DAC output** |
| **10-Band EQ & DSP** | Double-precision PCM software chain: 10-band peaking EQ, presets, bass low-shelf, mid/side virtualizer, loudness gain, automatic headroom, and peak limiter |
| **Listening Profiles** | Save custom EQ/DSP profiles for each pair of gear (`TWS`, `IEM`, `Headphones`, `USB DAC`, `Speaker`, or custom) and auto-switch by exact device name or output type with a subtle toast confirmation |
| **Selected Folders Only** | Toggle between **All folders** and **Selected only** (allowlist mode) so voice notes, WhatsApp audio, and call recordings never show up in Library, Folders, or Search |
| **Local-Only Lyrics** | Reads embedded lyrics and local `.lrc` sidecars with zero online lookups — plus a **Show lyrics** toggle in Settings to hide lyrics controls completely |
| **Minimal Zen UI** | 2-tab navigation (**Listen** + **Library**), top-bar shortcuts for **Search**, **EQ**, and **Settings**, 7 clean settings groups, Dark / AMOLED / Light themes, and one `4×1` home widget |

## Download & Install

Grab the latest release from [GitHub Releases](https://github.com/jithujsam/Kanso/releases/latest) *(or grab a fresh build from the **Build Nightly APK** workflow in [Actions](https://github.com/jithujsam/Kanso/actions/workflows/nightly-apk.yml))*.

### Which APK should I install?

| File | Device |
| --- | --- |
| `Kanso-<version>-arm64-v8a.apk` *(or `app-arm64-v8a-release.apk`)* | **Almost every modern Android phone (2017+)** — install this one |
| `Kanso-<version>-armeabi-v7a.apk` *(or `app-armeabi-v7a-release.apk`)* | Older 32-bit Android devices only |

> **Tip:** To make future updates from GitHub Actions install **in-place** without uninstalling first, add `CI_KEYSTORE_B64` and `CI_KEYSTORE_PASSWORD` under **Settings → Secrets and variables → Actions** using a keystore with alias `pixelplayeross-ci-key` and matching store/key password.

## Requirements

| Requirement | Version |
| --- | --- |
| Android | 11 or newer (`API 30+`) |
| JDK | 21 |
| Android SDK | `compileSdk` 37.1 / `targetSdk` 37 |

## Build From Source

```sh
git clone https://github.com/jithujsam/Kanso.git
cd Kanso
```

Build a universal debug APK:

```sh
./gradlew :app:assembleDebug -Ppixelplayer.enableAbiSplits=false
```

Build an unsigned universal release APK:

```sh
./gradlew :app:assembleRelease -Ppixelplayer.enableAbiSplits=false -Ppixelplayer.disableReleaseSigning=true
```

Run unit tests:

```sh
./gradlew :app:testDebugUnitTest
```

## Automated Builds & Releases

The [Build Nightly APK](.github/workflows/nightly-apk.yml) workflow handles:
- **Daily scheduled builds** against `main` when new commits land.
- **Tag releases (`v*`)**: builds verified `arm64-v8a` and `armeabi-v7a` APKs and attaches them automatically to the GitHub Release.
- **Manual runs (`workflow_dispatch`)**: optionally pass a `release_tag` (e.g., `v1.0.0`) to upload APKs directly to an existing release.

## Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Glance (`4×1` widget)
- **Audio & DSP:** AndroidX Media3 / ExoPlayer, Jellyfin FFmpeg decoder, custom double-precision PCM equalizer
- **Storage & Architecture:** Room (with FTS4 search), Hilt, DataStore, WorkManager, Coil

*(Unused heavy dependencies from upstream — `kuromoji-ipadic`, `pinyin4j-core`, `media3-transformer`, `media3-exoplayer-midi`, 3 extra widgets, 2 Quick Settings tiles, and the in-app updater service/receiver — have been removed to keep the build leaner.)*

## Attribution & License

Kanso is a simplified, open-source fork of [PixelPlayer](https://github.com/PixelPlayerHQ/PixelPlayer) (originally maintained by [@lostf1sh](https://github.com/lostf1sh)).

This project is licensed under the **GNU General Public License v3.0** (`SPDX-License-Identifier: GPL-3.0-or-later`). See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for full license and dependency notices (including the GPL-3.0 FFmpeg decoder `org.jellyfin.media3:media3-ffmpeg-decoder`).
