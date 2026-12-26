# PrismLite — Android UI clone of PRISM Live Studio (Phase 1: UI + camera preview)

Kotlin + Jetpack Compose (Material 3) app. Dark theme, PRISM-style home screen with
LIVE / VIDEO / PHOTO / CONNECT / My Studio, a Live screen with a real CameraX preview,
stream settings bottom sheet (RTMP URL, stream key, resolution, fps, bitrate, overlay text).

## What works in this build (v2.0.2)

- Home screen (LIVE, VIDEO, PHOTO, CONNECT, My Studio, Settings)
- LIVE screen: live camera preview + **real RTMP streaming** via RootEncoder (RtmpCamera2)
  - press LIVE → connects to RTMP URL + stream key, shows connection status
  - camera switch (front/back), camera + mic permission request
  - H.264 video + AAC audio, resolution/fps/bitrate from settings
- Stream settings sheet: RTMP URL, stream key, overlay text, resolution, fps, bitrate slider
- My Studio: text overlay toggle + text
- Placeholder screens for VIDEO / PHOTO / CONNECT
- Settings / About screen
- Torch (flash) toggle, zoom, echo canceler, noise suppressor, H.264 / H.265 codec
- MP4 recording to app storage (record button), live timer
- 3 second countdown before going live, auto-reconnect (up to 3 tries)
- Quality presets (Low 720p / Medium 1080p / High 1080p60)
- Live bitrate slider (applies while streaming), settings are saved between launches
- Screen stays on while streaming or recording
- Video filters (beauty / greyscale / negative), mirror, mute video
- Screenshot button (PNG saved to app storage), stream stats (sent MB, dropped frames)
- Pause / resume recording, auto-stop after 5/15/30 min, recordings list in My Studio (with delete)
- Overlay text size / position / color, stream key masking + copy endpoint
- Network congestion indicator, beep + vibrate on start / stop, retry button on failure
- Countdown 3 / 5 / 10 s, auto-record with live, save to gallery (Movies / Pictures/PrismLite)
- Stream history (last 10 sessions), device info, recordings path, reset settings
- Screen cast mode (MediaProjection + foreground service) — Screen chip on the LIVE screen
- Screen cast audio: mic / internal (device audio) / mix, rotation portrait/landscape
- Mute microphone toggle, custom resolution (width x height), pinch to zoom
- Stop recording automatically when the stream stops
- Saved RTMP profiles (save / load / delete), share recording, delete all recordings
- Overlay clock, reconnect delay (2/5/10 s), live fps in the stats line
- Auto focus / video stabilization / optical stabilization toggles
- Live kbps + on-screen stats overlay, last stream card on the home screen
- Stop action in the screen cast notification
- More filters (sepia, saturation, brightness, contrast, temperature, cartoon) + intensity slider
- History entries include data sent (MB), total stream count, copy history
- Protocol selection for camera mode: RTMP / RTSP / SRT (URL scheme auto-detected)
- Zoom resets when the camera is switched, copy device info in Settings
- Network type + battery in the stats line, mobile data warning
- Photos list in My Studio (share / delete), auto-cleanup of old recordings (last N)
- Exposure compensation slider, countdown beep ticks, launcher shortcuts (Go live / My Studio)
- Reset settings also clears stream history and saved profiles
- Auto stop on low battery (15 / 20 / 30 %), LIVE timer overlay, home profile chips
- Copy settings summary in Settings
- Free storage in Settings, low storage guard before recording, target/actual kbps in stats
- 15 fps option, 15 s countdown option, screen cast notification shows live status
- **Multistream: send the same camera stream to a second RTMP destination at the same time**
  (RootEncoder MultiCamera2, per-destination status, both streams stop together)
- Screen cast now uses the real display aspect ratio and an orientation setting
  (auto / portrait / landscape) so a landscape game fills the whole stream
- Screen cast restarts the capture automatically when the phone rotates
  (DisplayManager listener, portrait <-> landscape)
- Screen cast keeps running when you leave the LIVE screen or open the app
  (state is kept in ScreenCastService; stats visible again on return)
- Floating control pill (SYSTEM_ALERT_WINDOW): tap = open PrismLite, long press = stop casting

## What is NOT wired yet

- Screen capture (MediaProjection), VTuber, beauty filters, recording, multistream, chat
- YouTube/Twitch OAuth login (paste your RTMP URL + stream key manually)

## Build it

### Option A — Android Studio
1. Open this folder in Android Studio (Ladybug or newer).
2. Let it sync (it downloads Gradle 8.9 and the dependencies).
3. Build → Build App Bundle(s) / APK(s) → Build APK(s).

### Option B — GitHub Actions (no local setup)
1. Push this folder to a GitHub repo (or upload the zip contents).
2. Actions tab → "Build APK" → Run workflow.
3. Download the `prismlite-debug-apk` artifact.

### Option C — command line with Gradle installed
```
gradle :app:assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

## Versions

- AGP 8.7.3, Gradle 8.9, Kotlin 2.0.21, Compose BOM 2025.01.00
- RootEncoder 2.8.2 (JitPack) for RTMP streaming
- compileSdk 35, minSdk 26, targetSdk 35
- CameraX 1.4.1

## Package

`com.prismlite.app` — app name "PrismLite". Not affiliated with NAVER Corp.
