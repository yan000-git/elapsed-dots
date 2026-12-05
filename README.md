# Elapsed Dots

A minimalist Android app that turns the progress of a 365/366-day period into a dot-grid
**lock screen wallpaper** and refreshes it once a day. One dot is one day: elapsed days are bright,
upcoming days are dim, and a short caption such as `277d left • 76%` sits under the grid.

Built to be as light as possible: no live wallpaper, no foreground service, no network.

## Features

- Pick the start date; the period is the next 365 days (366 if it contains 29 February)
- Live preview that updates as you change any setting
- 6 color presets, or your own colors for the background, the dots and the dot shadows
- Adjustable top offset and a single horizontal slider (−100% left … 0% center … +100% right)
- Dots per row (7–30), with a one-tap "Square" layout; leftover dots go on the last row
- Caption options: days left / elapsed, percent left / elapsed, word `left` / `passed`
- Automatic size (real screen resolution) or a manual width × height
- Daily auto-update right after midnight; also reacts to date / time zone changes and reboots

## Resource usage

- No `WallpaperService`, no foreground service, nothing stays in memory
- One image is drawn on a `Canvas` into a `Bitmap`, set with `WallpaperManager.FLAG_LOCK`, then recycled
- Updates run through WorkManager (one job a day) plus system date / time zone / boot broadcasts
- The app is skipped entirely if the wallpaper was already updated today
- WorkManager starts on demand, not at every app launch
- No `INTERNET` permission; only `SET_WALLPAPER` and `RECEIVE_BOOT_COMPLETED`

## Install

Download the latest APK from the [Releases](../../releases) page and open it on your phone.
Android 8.0 (API 26) or newer is required. You may need to allow installs from your browser or
file manager, and tap "Install anyway" if Play Protect warns about an app from outside Google Play.

Open the app, choose a start date and colors, then tap **Set**.

### If the nightly update is late

- Settings → Apps → Elapsed Dots → Battery → **Unrestricted**
- Disable "Pause app activity if unused" for the app
- Samsung: remove the app from "Sleeping apps"; Xiaomi / Oppo / Vivo: enable autostart
- A force stop pauses all updates until you open the app again; opening it catches up automatically

## Build from source

1. Install Android Studio and open the project folder.
2. Let Gradle sync, then run the `app` configuration on a device or emulator.
3. For a fast, small build, switch the build variant to **release**.

Requirements: `minSdk 26`, `targetSdk 35`, Kotlin, Jetpack Compose (Material 3), WorkManager.

## Project structure

All sources are in `app/src/main/java/io/github/yan000_git/elapseddots/`. Each file does one thing:

| File | Purpose |
|---|---|
| `MainActivity.kt` | Entry point and theme |
| `ElapsedDotsApp.kt` | Application class, on-demand WorkManager setup |
| `MainScreen.kt` | Main screen: live preview, bottom bar, date picker |
| `ColorsSheet.kt` | Color presets and the custom color picker |
| `MoreSheet.kt` | Additional settings |
| `AppSettings.kt` | Settings model, limits, color presets |
| `SettingsStore.kt` | Saving and loading settings (SharedPreferences) |
| `PeriodInfo.kt` | Day, percent and caption calculation |
| `WallpaperGenerator.kt` | Drawing the grid; wallpaper size |
| `WallpaperApplier.kt` | Setting the lock screen wallpaper |
| `WallpaperScheduler.kt` | WorkManager scheduling |
| `DailyWallpaperWorker.kt` | The daily background job |
| `DateChangeReceiver.kt` | Date / time zone / boot events |

## License

Copyright (C) 2026 yan000-git. Licensed under the [GNU GPL v3.0 only](LICENSE).

## Acknowledgements

The idea of a "year in dots" wallpaper is inspired by the concept popularized by
thelifecalendar.com. This project is an independent implementation and uses none of its assets.
