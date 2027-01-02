# A8 // Grid — Timetable & Native Android Widget

Personal class timetable for **Batch A8 · ECE · Sem VI · Even 2027**, built around a single source of truth ([`schedule.json`](schedule.json)):

1. **Web Timetable (PWA)** — F1-themed live daily tracker and full-week grid that works offline.
2. **Native Android Home-Screen Widget** — Minimal 4×2 Nothing OS-style widget for **CMF Phone 2 Pro** (`android/`).

---

## Single Source of Truth: `schedule.json`

Both the web app and the Android widget read from the root [`schedule.json`](schedule.json):

- `SUBJECTS` — abbreviation keys with `short`, `full`, and `code`.
- `SCHEDULE` — weekly entries (`Mon`–`Sat`) using 24-hour decimal times, `kind` (`class` / `break`), `type` (`L` / `T` / `P` / `B`), `subj`, `venue`, and `label`.
- **50-minute periods:** classes end 10 minutes before their slot end (`end - 10/60`, e.g., `1:00–1:50 PM`, 2-hour labs `3:00–4:50 PM`). Breaks end at their stated time.

Edit `schedule.json` once and push:
- **Web app:** `sw.js` fetches `schedule.json` **network-first**, so changes show up immediately online and remain cached offline.
- **Android widget:** `.github/workflows/android.yml` copies `schedule.json` into the APK assets at build time and automatically builds a new signed APK.

---

## Web Timetable (PWA)

- **Live status hero card** — `LIVE NOW`, `UP NEXT`, `PIT STOP`, and next-day preview after the last class or on Sunday.
- **Track progress strip** — Visual 8 AM–5 PM timeline with the current position marker.
- **Today's Laps** — Compact mobile list with free-gap dividers, past/live/next states, and tap-to-expand course codes.
- **Full Week Grid / Mobile Day-Tabs**
  - **Desktop (`>640px`):** 6-day × 9-slot table with 2-hour `rowspan` blocks, sticky headers/time column, and today/current-hour highlight.
  - **Phone (`≤640px`):** Zero horizontal scroll — swipeable `MON`–`SAT` Day-Tab switcher with full card details and swipe-down to close.
- **Offline PNG Export** — High-res (`2×`) HTML5 `<canvas>` export of the complete week grid and subject key, zero external dependencies.
- **Installable PWA** — Cached app shell via [`sw.js`](sw.js) and [`manifest.json`](manifest.json).

> **Running locally:** Because `index.html` loads `./schedule.json` with `fetch()`, serve the folder over HTTP (e.g., `python -m http.server 8000`) or host on GitHub Pages rather than opening it via `file://`.

---

## Native Android Home-Screen Widget (`android/`)

A sideloaded, zero-bloat Kotlin widget (`com.sarthak.a8widget`, app name **A8 Grid**) designed to match Nothing OS's stock **Upcoming** widget:

- **Pure native stack:** Kotlin, `AppWidgetProvider`, XML `RemoteViews` — no Compose, no AndroidX, no third-party runtime libraries, no internet permission.
- **Nothing OS visual style:** Flat `#1B1C20` card with system rounded corners, uppercase round-dot header (**Doto**, static OFL instance), condensed serif subject (**Instrument Serif**, OFL), muted `#A0A0A8` details, and a single `#E10600` dot beside `LIVE`.
- **Smart states:** `LIVE`, `UP NEXT` (≤ 10 min before start), `FREE` (> 10 min gap, including Pitstop), `TODAY`, `TOMORROW` / weekday name (skips empty days like Sunday). Breaks are never displayed as classes.
- **Battery-friendly updates:** Ticking `Chronometer` countdown (hidden on future days), exact alarms (`setExactAndAllowWhileIdle` with safe inexact fallback), boot/time/timezone/update receivers, and a 30-minute safety net.
- **Minimal launcher app:** Three buttons — **Add widget**, **Battery settings**, and **Refresh widget**.
- **Unit tests:** [`WidgetStateResolverTest.kt`](android/app/src/test/java/com/sarthak/a8widget/WidgetStateResolverTest.kt) validates `schedule.json` and 12 key boundary timestamps.

### Installing the Widget

No Android Studio is required — GitHub Actions builds and signs the APK automatically.

See **[SETUP.md](SETUP.md)** for step-by-step instructions on creating your signing keystore, adding the four GitHub Actions secrets, downloading the APK, installing on your phone, and configuring unrestricted battery usage.

---

## Project Structure

```text
├── schedule.json                 # Single source of truth (web + Android)
├── index.html                    # Web timetable PWA (HTML/CSS/JS + canvas export)
├── sw.js                         # Service Worker (network-first for schedule.json)
├── manifest.json                 # PWA manifest
├── android/                      # Native Kotlin Android widget project
│   ├── app/build.gradle.kts      # Copies root schedule.json into APK assets
│   ├── app/src/main/             # WidgetProvider, resolver, alarms, layouts, MainActivity
│   └── app/src/test/             # JUnit tests for state logic & schedule.json
├── .github/workflows/android.yml # CI: fetches OFL fonts, tests, signs & verifies APK
└── SETUP.md                      # Step-by-step Android widget setup guide
```
