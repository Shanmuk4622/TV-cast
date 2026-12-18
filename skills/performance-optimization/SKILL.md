---
name: performance-optimization
description: Profile the phone and TV under repeatable conditions.
---

# Performance measurement

## Pattern

Begin at Balanced, use hardware surfaces and log profile, band, dimensions and duration. Keep frame payloads bounded. Report visible latency separately from loopback throughput. Test Low on constrained TVs.

## Debug and validate

Record a clock on both screens and compute median and p95 over 20 readings. Look for growing delay, heat and increasing memory. Compare a 30-minute run before and after a single change. Check Android Studio Profiler or dumpsys if authorized.

[Official reference](https://developer.android.com/studio/profile)
