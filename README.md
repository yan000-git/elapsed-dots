<div align="center">

# Elapsed Dots

**Watch time pass, one dot at a time, right on your Android lock screen.**

A tiny, offline app that draws a minimalist dot-grid wallpaper for any 365-day period and refreshes it once a day. No live wallpaper, no background service, no internet.

![License: GPL v3](https://img.shields.io/badge/license-GPLv3-blue.svg)
![Android 8.0+](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)
![Kotlin + Jetpack Compose](https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF?logo=kotlin&logoColor=white)
![No internet permission](https://img.shields.io/badge/internet%20permission-none-success)

</div>

---

## Screenshots

<p align="center">
  <img src="screenshot/lockscreens.jpg" width="260" alt="Wallpaper on the lock screen">
  <img src="screenshot/main.jpg" width="260" alt="Main screen with live preview">
  &nbsp;&nbsp;
  <img src="screenshot/colors.jpg" width="260" alt="Colors tab of Main screen">
  <img src="screenshot/more.jpg" width="260" alt="More tab of Main screen">
  <img src="screenshot/res.jpg" width="260" alt="Resource consumption">
</p>

## Why

Seeing how much of the year is behind you, every time you pick up your phone, is a quiet and effective reminder. Most apps that do this are iOS-only, ad-supported, or run as battery-hungry live wallpapers. Elapsed Dots takes the opposite approach: it draws **one static image per day**, hands it to the system, and gets out of the way.

## Features

- **Any start date.** Choose when your period begins. The grid always covers 365 days from that date (366 if the period includes 29 February).
- **Live preview.** The main screen shows exactly what the wallpaper will look like and updates as you change settings.
- **Colors.** Ready-made presets, plus fully custom colors for the background, the active dots and the dimmed dots. The caption color is derived automatically so it stays readable.
- **Dots per row.** A slider from 7 to 30. Leftover dots sit in the last, partial row. A one-tap shortcut gives a near-square grid.
- **Layout.** Top and right padding sliders let you keep the grid clear of the lock screen clock and widgets.
- **Flexible caption.** Under the grid you get a short line such as `277d left • 76%`. Three independent switches let you show days *left* or *passed*, percent *left* or *passed*, and the word *left* or *passed*. For example: `88d passed • 24%`.
- **Resolution.** Automatic (your screen's real resolution) or manual width × height. Manual sizes are capped at 12 megapixels to prevent out-of-memory crashes.
- **Daily auto-update.** Runs shortly after midnight, and also reacts to date changes, time zone changes and reboots. It can be switched off.
- **Lock screen only.** Your home screen wallpaper is never touched.

## Install

1. Open the [**Releases**](../../releases) page and download the latest `.apk`.
2. Open the file on your phone. Android will ask you to allow installs from your browser or file manager. Allow it.
3. If Google Play Protect warns that the app is unverified, choose **More details → Install anyway**. This is normal for any app installed outside of Google Play.
4. Open the app, pick a start date and colors, then tap **Set**.

Requires **Android 8.0 (API 26) or newer**.

## Keeping the daily update reliable

Android (and especially some manufacturers) can delay or block background work. If your wallpaper updates late or not at all:

- Open the app at least once and tap **Set**, so the system treats it as active.
- Go to **Settings → Apps → Elapsed Dots → Battery** and choose **Unrestricted** (on Samsung: **Not optimized / Unrestricted**).
- **Samsung:** turn off *Put unused apps to sleep* for this app and remove it from the *Sleeping apps* list.
- **Xiaomi / Redmi / POCO:** enable *Autostart* for the app and set battery saver to *No restrictions*. Pin the app in Recents (lock icon) so cleaning does not kill it.
- Do not **Force stop** the app. Android cancels all scheduled work for force-stopped apps until you open them again. On the next launch, the app catches up on a missed day automatically.
- After a reboot, the wallpaper may stay one day behind until you first unlock the phone. This is expected.

## How it works

The whole app is built around doing as little as possible.

- **No live wallpaper, no foreground service, no always-on process.** The app only runs when you open it, or briefly when the system wakes it.
- **One bitmap at a time.** The wallpaper is drawn with the native Android `Canvas` into a single `Bitmap`, passed to `WallpaperManager` with `FLAG_LOCK`, and released immediately with `recycle()`. Nothing is cached on disk.
- **Daily refresh** is scheduled with `WorkManager`. Broadcasts for date change, time zone change and boot only enqueue a short job, so the receiver does no heavy work. If the wallpaper was already updated today, the job exits without drawing anything.
- **The preview uses the same drawing code** as the real wallpaper, so what you see is what you get.
- **Settings** live in `SharedPreferences` and are clamped to safe ranges when loaded.
- No dependency injection, no database, no heavy libraries.

## Privacy

- The app has **no `INTERNET` permission**. It is technically unable to send anything off your device.
- Permissions requested: `SET_WALLPAPER` and `RECEIVE_BOOT_COMPLETED`. Neither shows a dialog.
- No accounts, no analytics, no ads, no tracking.
- Android backup is disabled, so settings are not copied to the cloud.
- The only stored data are your start date and display preferences.

## Build from source

You need [Android Studio](https://developer.android.com/studio) (current stable release) with JDK 17 or newer.

```bash
git clone https://github.com/yan000-git/elapsed-dots.git
cd elapsed-dots
```

Open the folder in Android Studio, wait for Gradle to sync, then press **Run ▶** with a phone connected over USB (USB debugging enabled) or an emulator.

From the command line:

```bash
./gradlew assembleDebug      # debug APK in app/build/outputs/apk/debug/
./gradlew assembleRelease    # release APK (requires signing configuration)
```

Technology: Kotlin, Jetpack Compose (Material 3), WorkManager. `minSdk` 26, `targetSdk` 35.

## Known limitations

- Some manufacturer skins (for example MIUI/HyperOS "wallpaper carousel" or custom lock screen themes) override the lock screen wallpaper set by apps. Turn those features off if the wallpaper does not change.
- The grid shows whole days only. It does not move at midnight in real time, it is redrawn once per day.
- After the 365-day period ends, the wallpaper shows `0d left • 100%`. Choose a new start date and tap **Set** to begin again.

## Similar apps

If this is not quite what you need, these are worth a look (not affiliated with this project):

- **YearGrid** by LogicBase Systems, a static daily wallpaper for the calendar year.
- **OneDot**, live wallpapers and widgets.
- [**LifeDots**](https://github.com/humonious17/LifeDots), an open-source live wallpaper.

What Elapsed Dots focuses on: a custom start date, no live wallpaper, no ads, no internet, and fully open source.

## Contributing

Bug reports are welcome. Please open an [issue](../../issues) and include your phone model, Android version and, if possible, a screenshot. Feature ideas are welcome too. Because of the dual-licensing arrangement below, please open an issue to discuss a change **before** sending a pull request.

## License

This project is licensed under the **GNU General Public License v3.0**. See [`LICENSE`](LICENSE) for the full text. In short: you can use, study, modify and share it, but any distributed derivative must stay open source under the same license.

### Commercial licensing

If you want to use this code in a closed-source or proprietary product without the obligations of the GPL, a separate commercial license may be available. Contact: `<open an issue>`.

## Acknowledgements

- The idea of a year-in-dots lock screen has been popular on iOS for a while. This project brings a lightweight, offline take on it to Android.
- Written with the help of AI ([Claude](https://claude.ai) by Anthropic) and then reviewed, tested and maintained by a human.
- Built on [AndroidX](https://developer.android.com/jetpack/androidx), [Jetpack Compose](https://developer.android.com/jetpack/compose) and [WorkManager](https://developer.android.com/jetpack/androidx/releases/work), all licensed under Apache 2.0.
