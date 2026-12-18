---
name: android-tv-development
description: Maintain remote-only interaction and Leanback launch.
---

# Android TV remote navigation

## Pattern

Keep touch optional, use the xhdpi banner, leave the SurfaceView attached and use focusable controls with clear outlines. Fit the frame from negotiated dimensions. Do not busy-poll the D-pad.

## Debug and validate

Inspect aapt badging for leanback-launchable-activity. Test OK, Back, numeric entry, reconnect and orientation with no touch. If focus vanishes restore it to Connect. Test on a slow TV at Low.

[Official reference](https://developer.android.com/develop/adaptive-apps/quality-guidelines/tv-app-quality)
