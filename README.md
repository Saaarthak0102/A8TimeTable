# A8 // Grid — Timetable App & Native Widget

Personal timetable for **Batch A8 · ECE · Sem VI · Even 2027** (profiles: **Sarthak** and **Pratyaksh**), powered by a single source of truth ([`schedule.json`](schedule.json)):

1. **Web Timetable (PWA)** — Shows Sarthak's timetable offline with live tracking and PNG export.
2. **Android App + Home-Screen Widget (`android/`)** — Full Jetpack Compose Nothing OS-style app + 4×2 `RemoteViews` widget for CMF Phone 2 Pro.

---

## Single Source of Truth: `schedule.json`

- `SUBJECTS` — all subjects (`short`, `full`, `code`).
- `SCHEDULE` — base weekly timetable (Sarthak's schedule), 50-minute classes ending at `:50`.
- `PROFILES` — per-person overrides (`remove` subjects + `add` entries, sorted by start time):
  - `sarthak`: base schedule unchanged.
  - `pratyaksh`: removes `SCE`, `PV`, `GENAI`; adds `NWS`, `CYBER`, `AGENTIC`.

Edit `schedule.json` once and push:
- **Web app:** `sw.js` uses **network-first** for `schedule.json` and filters the Subject Key & PNG export to Sarthak's subjects only.
- **Android app & widget:** `.github/workflows/android.yml` copies `schedule.json` into the APK assets, tests both profiles for valid subjects and zero overlaps, and builds a signed release APK.

---

## Android App & Widget (`android/`)

- **App screens (Jetpack Compose, dark `#000000` / `#1B1C20` / `#F2F2F2` / `#A0A0A8` / `#E10600`):**
  - **First launch:** Pick **Sarthak** or **Pratyaksh** → **Add widget** (with Skip & Battery settings shortcut) → Home. Saved in `SharedPreferences`.
  - **Today tab:** Live/Upcoming card, ticking countdown, dotted 8 AM–5 PM progress strip, and today's class cards with free-gap dividers and tap-to-show course code.
  - **Week tab:** Swipeable `MON`–`SAT` day tabs (today selected) + **Full Week Grid** toggle (2-hour blocks span 2 rows, current slot highlighted) + **Save as image** (`Pictures/A8 Grid` via `MediaStore`).
  - **Settings tab:** Switch profile (updates app, widget & alarms immediately), Add widget, Battery settings, Refresh widget.
- **Widget (`RemoteViews`, 4×2, no internet permission):**
  - Header (**Doto**) and subject (**Instrument Serif**) are rendered to crisp density-aware bitmaps so they display correctly on Nothing Launcher.
  - Live `Chronometer` countdown (hidden on future days), red dot only beside `LIVE`.
  - Only two states: `LIVE` and `UPCOMING` (`UPCOMING · TODAY` / `UPCOMING · <WEEKDAY>`), with `NEXT  End of day` when no class follows that day.
  - Before a user is chosen, shows **"Open A8 Grid to set up"** and opens the app on tap.
- **Fonts (OFL):** **Doto** (static round-dot instance), **Instrument Serif**, and **Space Grotesk**.

See **[SETUP.md](SETUP.md)** for keystore setup, installing on your phone, sending the APK to Pratyaksh, and editing profiles.

---

## Web Timetable (PWA)

Serve over HTTP (e.g., `python -m http.server 8000`) or host on GitHub Pages — browsers block `fetch('./schedule.json')` on `file://`.

---

## Project Structure

```text
├── schedule.json                 # Single source of truth (web + Android + profiles)
├── index.html                    # Web timetable PWA (Sarthak)
├── sw.js                         # Service Worker (network-first for schedule.json)
├── manifest.json                 # PWA manifest
├── android/
│   ├── app/build.gradle.kts      # Compose + copies schedule.json + font checks
│   ├── app/src/main/             # Compose UI, WidgetProvider, resolver, bitmap renderer
│   └── app/src/test/             # JUnit tests for both profiles & overlap validation
├── .github/workflows/android.yml # CI: OFL fonts, tests, signed APK, apksigner check
└── SETUP.md                      # Setup guide (including sharing with Pratyaksh)
```
