# HealthTrack – Health Tracker App (Android, Kotlin)

Implements the features in the HealthTrack proposal:
water / exercise / sleep tracking, reminders, mark-as-completed,
daily progress summary, and edit / delete of records.

Stack: Kotlin, AndroidX, Material 3, SQLite (local storage), AlarmManager notifications.
Min Android 8.0 (API 26). Daily goals (editable in `Db.kt` > `Type.goal`): water 2000 ml, exercise 30 min, sleep 8 h.

## Build the APK (Android Studio)
1. Install Android Studio (Koala or newer) – it includes JDK 17+ and the Android SDK.
2. File > Open > select this `HealthTrack` folder. Wait for Gradle sync (needs internet the first time).
3. Build > Build Bundle(s) / APK(s) > **Build APK(s)**.
4. Click "locate" in the popup, or find it at:
   `app/build/outputs/apk/debug/app-debug.apk`
5. Copy the APK to your phone and install it (allow "install unknown apps"),
   or press Run with a phone / emulator connected.

## Build from command line (optional)
If you have Gradle 8.7 installed: `gradle assembleDebug`
(Android Studio can also generate the Gradle wrapper for you.)

## Project layout
- `app/src/main/java/com/healthtrack/app/` – Kotlin source
  - `MainActivity` – daily progress + today's records
  - `RemindersActivity`, `Reminders`, `ReminderReceiver`, `BootReceiver` – reminders
  - `Db` – SQLite storage and data model
- `app/src/main/res/` – layouts, colors, theme, icons
- `docs/` – the original proposal documentation and presentation
