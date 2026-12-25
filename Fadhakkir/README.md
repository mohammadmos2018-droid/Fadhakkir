# فَذَكِّر (Fadhakkir) — Android App

Inspired by Surah Al-Kahf (18:24):
> ﴿إِلَّا أَن يَشَاءَ اللَّهُ ۚ وَاذْكُر رَّبَّكَ إِذَا نَسِيتَ وَقُلْ عَسَىٰ أَن يَهْدِيَنِ رَبِّي لِأَقْرَبَ مِنْ هَٰذَا رَشَدًا﴾

## Features Included
- **Authentic Sunnah Adhkar (Offline Room DB)**: Pre-populated periodic, morning, and evening adhkar with counts and sources, plus custom user adhkar.
- **Single-Dhikr-for-Today Mode**: Pin one dhikr for the current day; automatically resets the next day.
- **Distinct Notifications**: Separate Notification Channels, bundled gentle chime `.wav` sounds, and custom vibration patterns.
- **Exact Scheduling**: `AlarmManager.setExactAndAllowWhileIdle` with `SCHEDULE_EXACT_ALARM` support + `BootReceiver` + `WorkManager` daily rollover.
- **Hijri Calendar (Umm al-Qura)**: Configurable `-3` to `+3` day offset with automatic Friday (Salawat) and Day of Arafah (9 Dhul-Hijjah) detection.
- **Dynamic Prayer Times**: Powered by `Adhan` with per-prayer manual minute offsets that update automatically across seasons.
- **32-bit & 64-bit ARM Ready**: Configured with `abiFilters += listOf("armeabi-v7a", "arm64-v8a")` (and pure DEX bytecode by default).

## Build an APK Without Android Studio (GitHub Actions)
1. Create a new GitHub repository and push this folder's contents to `main`.
2. Open the **Actions** tab in GitHub and select **Build Fadhakkir APK**.
3. Download the `Fadhakkir-debug-apk` artifact and install `app-debug.apk` on your Android phone.

## Build Locally
```bash
gradle assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk
```
