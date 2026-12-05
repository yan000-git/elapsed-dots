# Changelog

All notable changes to this project are documented here.
The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [1.0.0] - 2026-12-02

### Added
- Dot-grid lock screen wallpaper for a 365/366-day period from a chosen start date
- Live preview, 6 color presets and custom colors (background, dots, dot shadows)
- Top offset and a horizontal position slider (−100% … 0% … +100%)
- Dots-per-row slider with a "Square" shortcut
- Caption options: days / percent left or elapsed, and the words `left` / `passed`
- Automatic or manual wallpaper size
- Daily auto-update through WorkManager, plus date / time zone / boot events
- Adaptive app icon with a themed (monochrome) variant for Android 13+

### Performance
- The preview is drawn straight to the screen, with no bitmap in memory
- Dots are drawn in two batched calls instead of one call per dot
- Settings are saved after a short pause, not on every slider movement
- WorkManager starts on demand; the daily job is created only if it does not exist
- The window background matches the app theme, so there is no white flash on launch

### Security
- No `INTERNET` permission; backups disabled; the receiver is not exported
- Saved values are clamped on load; the wallpaper size is capped at 12 megapixels
