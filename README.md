# Apex Habits (Offline-First Native Android App)

Apex Habits is a complete, privacy-first, offline native Android habit tracker built with **Kotlin**, **Jetpack Compose**, **Material Design 3**, **Room SQLite**, **DataStore**, **Navigation Compose**, and **Android Home Screen Widgets**.

## Key Features
- **100% Offline & Private**: Zero Firebase, zero cloud servers, zero ads, zero mandatory logins.
- **5 Habit Types**: Yes/No, Numeric Target, Duration (with built-in Timer), Quit Bad Habit (with money saved & setback logging), and Limit-Based.
- **Flexible Scheduling**: Daily, Selected Weekdays, Weekdays/Weekends, Alternate Days, Every X Days, X Times/Week, X Times/Month, Specific Month Dates, Custom Ranges — with versioned historical schedule preservation.
- **105+ Habit Templates** across 17 categories, searchable and instant to add.
- **Smart Streak Engine**: Accurate leap-year, DST-safe, timezone-aware calculations with skip, pause, and rollover-hour support.
- **Advanced Analytics**: Date-range filters, daily line chart, day-of-week bar chart, category donut chart, contribution heatmaps, morning vs evening comparison, and local rule-based insights.
- **Built-in Focus Timer**: Countdown, Stopwatch, and Pomodoro modes with timestamp persistence and auto-logging to duration habits.
- **Goals, Challenges & Gamification**: Linked goals with milestones, 10 predefined + custom challenges, XP, 10 levels, and 15 achievement badges.
- **Daily Journal & Mood Tracking**: Mood, energy, stress, sleep, gratitude, reflection prompts, search, and mood-vs-habit correlation.
- **Motivation Library**: 200+ original offline motivational quotes, favorites, sharing, custom affirmations, and personal vision.
- **6 Home Screen Widgets**: Today's Habits, Daily Progress, Streak Counter, Daily Quote, Water Tracker (`+1 Glass`), and Single Habit quick-toggle.
- **Local Reminders & Security**: `AlarmManager` reminders with exact-alarm fallback, quiet hours, notification actions (Mark Done / Snooze 10m / Skip), PBKDF2-hashed PIN lock, and screenshot protection (`FLAG_SECURE`).
- **Backup, Restore & Export**: SAF JSON backup, optional AES-256-GCM password encryption, merge/replace restore, CSV export, and monthly/yearly vector PDF reports.
- **Bilingual Support**: English and Hindi (`values-hi/strings.xml`).

## Build & Run
1. Open the project in **Android Studio**.
2. Sync Gradle and build with `./gradlew :app:assembleDebug`.
3. Run unit tests with `./gradlew :app:testDebugUnitTest`.

## Permissions Used (Least Privilege)
- `POST_NOTIFICATIONS` — Habit reminders and focus timer notification (requested only when enabled).
- `RECEIVE_BOOT_COMPLETED` — Reschedule local reminders after device reboot.
- `VIBRATE` — Subtle haptic feedback and notification vibration.
- `SCHEDULE_EXACT_ALARM` — Precise reminder timing with automatic inexact fallback.
- `USE_BIOMETRIC` — Optional device security integration.
