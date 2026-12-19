<div align="center">

<br/>

<img src="docs/assets/logo.svg" alt="ZenMusic app icon" width="160" />

# ZenMusic

### An open-source Android music player with Material You colors

<br/>

[![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue?style=for-the-badge&labelColor=1b1b1f)](LICENSE)
[![Android 8+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=1b1b1f)](#download)
[![Build](https://img.shields.io/github/actions/workflow/status/nottadammxx/ZenMusic/zenmusic.yml?style=for-the-badge&label=build&labelColor=1b1b1f)](https://github.com/nottadammxx/ZenMusic/actions)
[![Fork of BitChord](https://img.shields.io/badge/fork%20of-BitChord-555?style=for-the-badge&labelColor=1b1b1f)](https://github.com/kushagrasinghx/BitChord)

<br/>

[**Download**](#download) · [**Features**](#features) · [**Screenshots**](#screenshots) · [**Build**](#build-from-source) · [**Credits**](#credits) · [**Disclaimer**](#disclaimer)

</div>

> [!IMPORTANT]
> ZenMusic is an independent project. It is not affiliated with, endorsed by, or connected to YouTube, Google, SoundCloud, Spotify, Discord, Last.fm, Apple or Nothing Technology in any way. Use it at your own discretion.

---

<div align="center">
<img src="docs/assets/banner.png" alt="ZenMusic banner" width="100%" />
</div>

## What is ZenMusic?

ZenMusic is a fork of [**BitChord**](https://github.com/kushagrasinghx/BitChord) by Kushagra Singh, a YouTube Music client for Android with synced lyrics, lossless sources and a polished player. ZenMusic keeps all of that and adds:

- **SoundCloud** as an optional stream source.
- A new name, icon and package id (`app.zenmusic`), so it installs next to the original app.
- A **design refresh** that mixes Material You, liquid glass and a minimal dot-matrix look.

<a id="features"></a>

## Features

### What ZenMusic adds

| | |
|---|---|
| **SoundCloud source** | Search and stream tracks from SoundCloud as 128 kbps MP3. It is **off by default** and tried after the sources you added yourself, before YouTube Music. It relies on SoundCloud's unofficial web API, so it can stop working at any time. |
| **ZenMusic identity** | App name, icon and package id (`app.zenmusic`). |
| **Debug builds in CI** | A GitHub Actions workflow builds a debug APK with no secret keys. |

### Design refresh (in progress)

The restyling lives on the `design` branch and only touches theme, colors, typography, shapes and animation. Playback, sources and lyrics logic are not changed.

- **Material You / Material 3 Expressive**: dynamic colors from your wallpaper on Android 12+, with a fallback palette on Android 8–11, expressive shapes and spring animations.
- **Liquid glass**: translucent blurred surfaces for the mini-player, the full-screen player and the navigation bar, built on the [Haze](https://github.com/chrisbanes/haze) library the project already uses.
- **Dot-matrix details**: dot-matrix titles and numbers in an open-source font ([Doto](https://fonts.google.com/specimen/Doto), SIL OFL), a mostly monochrome palette and a single red accent.

### Inherited from BitChord

<table>
  <tr>
    <td width="50%" valign="top">

#### Playback
- **Search, browse and play** anything available on YouTube Music.
- **Lossless audio** from a configured addon or module source, with YouTube Music as fallback.
- **Gapless playback with crossfade**, adjustable 0–12 s.
- **Automix (beta)**: DJ-style transitions with beat-matching.
- **Offline downloads** with embedded metadata, and a local music library.
- **Background playback** through a foreground media session.
- **Playback speed** (0.5×–2.0×), **skip silence**, **sleep timer**.
- **Per-network audio quality** for Wi-Fi and mobile data.

#### Accounts & connectivity
- **Sign in with Google** for personalized content.
- **Spotify** playlist import and playback through YouTube Music.
- **Discord Rich Presence** and **scrobbling** to Last.fm and ListenBrainz.
- **Listen Together** parties, Google Cast and a Wear OS companion.
- **Proxy support**: HTTP and SOCKS5, with per-source overrides.

    </td>
    <td width="50%" valign="top">

#### Lyrics
- **Word-synced lyrics** with an Apple Music-style animation.
- Multiple providers: [lrc.red](https://lrc.red), [BiniLyrics](https://github.com/binimum), [BetterLyrics](https://github.com/better-lyrics/better-lyrics), [LyricsPlus](https://github.com/ibratabian17/YouLyPlus), [SimpMusic](https://github.com/maxrave-dev/SimpMusic), [Unison](https://unison.boidu.dev), [Megalobiz](https://www.megalobiz.com), [KuGou](https://www.kugou.com), [LRCLIB](https://lrclib.net) and [Genius](https://genius.com).
- Translation and lyrics sharing cards.

#### Experience
- **Animated album canvas** on the now-playing screen.
- **Artwork-driven theming** from the album cover.
- **Frosted-glass bars** via Haze.
- **Stats for nerds**: codec, bit depth, sample rate and more.
- **Bit-perfect USB output** to a DAC, at each track's own rate and bit depth.
- **System equalizer** integration and a built-in equalizer.

    </td>
  </tr>
</table>

<a id="screenshots"></a>

## Screenshots

<div align="center">
<img src="docs/screenshots/lyrics.png" alt="Synced lyrics" width="30%" />
<img src="docs/screenshots/player.png" alt="Now playing" width="30%" />
<img src="docs/screenshots/home.png" alt="Home" width="30%" />
</div>

<a id="download"></a>

## Download

ZenMusic has no signed release yet. You can get a **debug APK** built by GitHub Actions:

1. Open the [**Actions**](https://github.com/nottadammxx/ZenMusic/actions) tab and pick the latest green **ZenMusic APK** run.
2. Download the artifact **ZenMusic-debug-apk** and unzip it.
3. Install the APK. Android will ask you to allow "Install unknown apps" for the app you opened it with.

Requires **Android 8.0 (API 26)** or newer. Real-time blur needs Android 12+; older versions get a translucent fallback.

<a id="build-from-source"></a>

## Build from source

You need JDK 17 and the Android SDK.

```bash
git clone https://github.com/nottadammxx/ZenMusic.git
cd ZenMusic

# Optional keys: empty values are fine, Last.fm and Listen Together stay off.
printf "LASTFM_API_KEY=\nLASTFM_SECRET=\nLISTEN_TOGETHER_SERVER=\n" > local.properties

./gradlew :app:assembleProdDebug
# APK: app/build/outputs/apk/prod/debug/
```

`local.properties` and any signing keys are never committed. For a release build, copy `keystore.properties.example` to `keystore.properties` and fill in your own keystore.

## Contributing

Issues and pull requests are welcome. Please read the [Contributing Guide](CONTRIBUTING.md) and the [Code of Conduct](CODE_OF_CONDUCT.md) first. Changes to playback, sources or lyrics are best sent to the upstream project, [BitChord](https://github.com/kushagrasinghx/BitChord), so everyone benefits.

<a id="credits"></a>

## Credits

- **[BitChord](https://github.com/kushagrasinghx/BitChord)** by [Kushagra Singh](https://github.com/kushagrasinghx) and its contributors: ZenMusic is built on their work. If you like this app, please support the original project too.
- Lyrics animation by [binimum](https://github.com/binimum/am-lyrics), lyrics providers listed above, and [Mornye](https://github.com/mornyeapp/Mornye) for the bit-perfect USB reference.
- [Haze](https://github.com/chrisbanes/haze) by Chris Banes for the glass blur.
- ZenMusic's look is inspired by Material You and Nothing OS. It uses no assets, logos or fonts from Google's proprietary apps, Apple or Nothing, only original artwork and open-source fonts.

<a id="disclaimer"></a>

## Disclaimer & legal notice

ZenMusic is an independent, community-driven audio player and client.

- **No media hosting.** ZenMusic does not host, upload or store copyrighted music. It scans local storage or streams from services you choose.
- **Unofficial APIs.** The YouTube Music and SoundCloud sources use unofficial, undocumented interfaces. This may go against those services' terms. You are responsible for your use and for following your local copyright law and each service's terms.
- **Personal and educational use.** The software is provided for personal research and educational purposes, with no warranty.
- **Copyleft.** ZenMusic is free software under the GPLv3. Any distribution must include the Corresponding Source under the same license.

## License

Licensed under the **GNU General Public License v3.0**. See [LICENSE](LICENSE). The original copyright of BitChord's authors is preserved.
