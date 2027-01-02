# DotSlot — Architecture

`data/schedule.json` is the single source of truth. Gradle copies it into generated APK assets at build time (`copyRootSchedule`) and passes its path to unit tests (`scheduleJsonPath`).

```mermaid
flowchart LR
    S["data/schedule.json"] -->|Gradle copyRootSchedule| A["APK assets/schedule.json"]
    A --> R["data/ScheduleRepository + ScheduleParser"]
    P["data/ProfilePrefs (SharedPreferences)"] --> R
    R --> D["domain/WidgetStateResolver (pure state logic)"]
    D --> UI["Compose UI (TodayTab / WeekTab / SettingsTab)"]
    D --> W["A8WidgetProvider (RemoteViews)"]
    D --> AL["widget/WidgetAlarmScheduler (AlarmManager)"]
    W --> TB["widget/WidgetTextBitmap (Doto & Instrument Serif)"]
    R --> EX["export/TimetableExporter (MediaStore PNG)"]
    AL -->|ACTION_ALARM_TICK| W
```

## Key Compatibility Notes

- **`applicationId`**: `com.sarthak.a8widget` (unchanged so updates install over existing builds).
- **Launcher component**: `<activity-alias android:name="com.sarthak.a8widget.MainActivity">` targets `com.sarthak.dotslot.MainActivity` so existing home-screen icons survive updates.
- **Widget provider component**: `com.sarthak.a8widget.A8WidgetProvider` stays in its original package and class name so already-placed home-screen widgets stay bound.
- **Preferences**: `ProfilePrefs` keeps `a8_grid_prefs` / `selected_profile_id` so saved user choices survive updates.
