---
name: android-testing
description: Separate protocol tests from device performance and compatibility evidence.
---

# Acceptance testing

## Pattern

Run the pure JDK suite before the SDK build. Use two FFmpeg threads and deterministic patterns. Follow docs/DEVICE_TEST.md for the same-phone hotspot test and API-specific features.

## Debug and validate

If the JDK test passes while a TV fails, isolate address selection, handshake, SPS/PPS, decoder output and then audio. Record exact Android versions and observed results. Never infer physical acceptance from a desktop decode.

[Official reference](https://developer.android.com/training/testing)
