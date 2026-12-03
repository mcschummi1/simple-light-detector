# Changelog

All notable changes to DaylightLogger. Newer versions install **over** the old
app without uninstalling (versionCode always increases). Going back to an
older version needs a quick uninstall first. APKs live on the
[Releases page](https://github.com/mcschummi1/simple-light-detector/releases);
they can also be opened in-app via **⚙ Settings → Update log / older versions**.

## v0.3.2 — recovery mode: the app can now show you WHY it crashed

- The v0.3.1 crash-report dialog ran too late in startup to help with an
  instant crash. Now the saved report is shown **before anything else**, on
  a screen built in pure code (no layout inflation, no camera, no resources
  that could crash), with **Share report** / **Try the app anyway** /
  **Dismiss** buttons.
- The uncaught-exception handler is now installed in
  `Application.attachBaseContext` - the earliest possible moment - so even a
  crash in the first milliseconds is captured.
- Startup (`onCreate`) and resume (`onResume`) are fully guarded: if the
  normal screen cannot be built, the error is saved AND displayed live
  instead of the app just disappearing.

## v0.3.1 — crash fixes + startup hardening (works on more devices)

- **FIX: startup crash on Android 7/8 (API 24/25)** — the app used `java.time`
  (API 26+) for CSV timestamps; on those devices it crashed instantly with
  `NoClassDefFoundError`. Replaced with `SimpleDateFormat` (same ISO 8601 output).
- **Built-in crash reporter** — if the app ever crashes (e.g. on the Galaxy
  S24 that was reported), the full error report is saved in app storage and
  shown at the next launch with a **Share report** button, so a bug can be
  diagnosed from the user's side without adb.
- **Camera hardening for modern HALs** (Galaxy S24 and other new phones):
  - session capability is checked with `isSessionConfigurationSupported`
    before building a session;
  - if the preview+reader combination is refused, the engine automatically
    falls back to a **reader-only** session (measurements keep working,
    only the small aiming preview is dropped);
  - every HAL callback (open, frame, image) is guarded — a camera quirk can
    no longer kill the process.
- Foreground service now calls `startForeground` first and unconditionally
  (avoids `ForegroundServiceDidNotStartInTimeException` kills on Android 12+).

## v0.3.0 — highly precise predictive loop + weather context (2026-11)

- **Open-Meteo weather integration** (free, no API key): hourly cloud cover
  (%), UV index and temperature for Timișoara (45.7489, 21.2087), matched to
  each sample's hour.
- **Resilient fetching** on Kotlin Coroutines (`Dispatchers.IO` — the camera
  loop is never blocked): exponential backoff 30 s → 1 m → 2 m → 4 m → 8 m
  (max 5 attempts), then it waits for the network; a connectivity callback
  triggers an **immediate fetch** when Wi-Fi returns.
- **CSV fallback**: while offline the weather columns hold the last known
  values, or `Pending` before the first successful fetch.
- **Exact CSV schema**:
  `timestamp, exposure_time_s, iso, aperture, ev100, lux, ppfd, calibration_k, cloud_cover_pct, uv_index, weather_temp_c, capture_status`
  with `capture_status` = `Normal` | `Auto-Mode` | `Forced-Save`.
- **In-app update log** with notes and download buttons for every older
  release (⚙ Settings → Update log / older versions).
- Camera reopen-on-disconnect, partial wake lock, screen stays off: unchanged.

## v0.2.0 — predictive 10-second state machine

- Capture cycles aligned to **exact round clock times** (12:00:00, 12:00:10…).
- **Hybrid auto-manual exposure**: tries `CONTROL_AE_MODE_OFF` with manual
  `SENSOR_EXPOSURE_TIME` + `SENSOR_SENSITIVITY`; per-frame verification of the
  reported values against the requested ones; if the driver silently ignores
  manual control, falls back to reading AE and flags the row `Auto-Mode`.
- **Histogram dialer**: 64-bin luma histogram checks blown highlights /
  crushed shadows and dials the exposure in half-EV steps (prefers moving
  exposure time, then ISO); dials once per 2 s max.
- **Predictive headstart**: dialing runs during the idle part of the cycle, so
  at the exact mark the save lands and the next capture starts with the
  pre-calculated settings, zero delay.
- **Overtime safety net**: up to +20 s when the camera struggles, then a
  force-save flagged `Forced-Save` and a re-sync to the next round clock time.

## v0.1.0 — first release

- EV100 / lux / PPFD / DLI camera-based daylight logging for the Galaxy J3
  (2017), pure auto-exposure read-back (Camera2, no manual sensor control).
- Live camera display, view check (open-sky % vs. dark wall), center AE
  metering when supported, foreground service + partial wake lock, camera
  auto-reopen on disconnect, per-day CSV, share-sheet export, clear data,
  calibration points (average k), canvas lux chart, dedicated J3 profile with
  optional generic-device compatibility mode.
