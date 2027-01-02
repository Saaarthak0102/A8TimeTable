<p align="center">
  <img src="docs/icon.png" width="112" alt="DotSlot icon" />
</p>

<h1 align="center">DotSlot</h1>

<p align="center">
  A minimal Android timetable app and home-screen widget, inspired by Nothing OS.
</p>

> Unofficial project — not affiliated with or endorsed by Nothing Technology Limited. No Nothing logos or fonts are used.

---

## Screenshots

Screenshots will be added to [`docs/screenshots/`](docs/screenshots/) once captured from a device:

- `onboarding.png` — first-launch profile picker and widget setup
- `today.png` — live class status, dotted day strip, and today's schedule
- `week.png` — swipeable day view and full weekly grid
- `widget-live.png` — 4×2 home-screen widget during an active class
- `widget-upcoming.png` — 4×2 home-screen widget before the next class

---

## Features

**App (Jetpack Compose)**
- **First-launch onboarding** — choose a profile, pin the 4×2 widget, and open Battery settings.
- **Today tab** — live/upcoming status card with ticking countdown, dotted 8 AM–5 PM progress strip, free-gap dividers, and tap-to-expand course codes.
- **Week tab** — swipeable `MON`–`SAT` day tabs, a full weekly grid view (multi-hour blocks span rows, current slot highlighted), and PNG export to `Pictures/DotSlot`.
- **Settings tab** — switch profile (updates app, widget, and alarms immediately), pin widget, open Battery settings, or manually refresh the widget.

**Home-Screen Widget (4×2 `RemoteViews`)**
- No internet permission — reads bundled [`data/schedule.json`](data/schedule.json) locally.
- Two clear states: `LIVE` (with red dot indicator) and `UPCOMING` (`UPCOMING · TODAY` / `UPCOMING · <WEEKDAY>`).
- Live `Chronometer` countdown (hidden on future days).
- Prompts **"Open DotSlot to set up"** before a profile is selected.

---

## Nothing OS-Inspired Design Notes

- **Dot-matrix accents** — dotted daily progress strip, dotted free-gap dividers, dot-matrix `A8` adaptive launcher icon (with Android themed `monochrome` layer), and static **Doto** headers.
- **Fonts (OFL, bundled locally)** — **Doto** (static round-dot instance), **Instrument Serif**, and **Space Grotesk**.
- **Palette** — `#000000` background, `#1B1C20` surface cards, `#F2F2F2` primary text, `#A0A0A8` muted text, `#E10600` accent red.

---

## Install

1. Download the latest APK from **GitHub Releases** (or the `dotslot-apk` artifact in **Actions**).
2. Install it on your Android device (Android 12 / API 31+), allowing *Install unknown apps*.
3. Open **DotSlot**, choose a profile, pin the 4×2 widget, and set Battery usage to **Unrestricted**.

See [`docs/SETUP.md`](docs/SETUP.md) for signing, building from source, updating the timetable, and adding a profile.

---

## Tech Stack

- **Kotlin** & **Jetpack Compose** (Material 3)
- **Android AppWidgets (`RemoteViews`)** & **`AlarmManager`**
- **`MediaStore`** for weekly grid PNG export
- **JUnit 4** + `org.json` for state-logic and schedule validation tests
- **Gradle Kotlin DSL** & **GitHub Actions**

---

## How the Widget Updates

- **Exact alarms** — `WidgetStateResolver` computes the exact `nextTransition` timestamp (class start, class end, or 10 minutes before the next class after a free gap). `WidgetAlarmScheduler` schedules an `AlarmManager.setExactAndAllowWhileIdle` alarm (with a safe inexact fallback if exact-alarm permission is revoked) and refreshes on boot, time/timezone changes, and app updates (`MY_PACKAGE_REPLACED`).
- **`RemoteViews` & bitmap text** — launchers such as Nothing Launcher ignore custom `@font/...` resources inside `RemoteViews` `TextView`s. `WidgetTextBitmap` renders the **Doto** header and **Instrument Serif** subject into density-aware `Bitmap`s, while the countdown uses a native `Chronometer` ticking directly in the launcher process.

See [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) for the data-flow diagram.

---

## License & Font Credits

Licensed under **[GPL-3.0](LICENSE)**.

Bundled open-source fonts (SIL Open Font License 1.1, licenses in [`app/src/main/assets/licenses/`](app/src/main/assets/licenses/)):
- **Doto** — [`OFL_Doto.txt`](app/src/main/assets/licenses/OFL_Doto.txt)
- **Instrument Serif** — [`OFL_InstrumentSerif.txt`](app/src/main/assets/licenses/OFL_InstrumentSerif.txt)
- **Space Grotesk** — [`OFL_SpaceGrotesk.txt`](app/src/main/assets/licenses/OFL_SpaceGrotesk.txt)

---

## Credits

Designed and built by **Sarthak Sabharwal** — [saaarthak.tech](https://saaarthak.tech) · [github.com/Saaarthak0102](https://github.com/Saaarthak0102)
