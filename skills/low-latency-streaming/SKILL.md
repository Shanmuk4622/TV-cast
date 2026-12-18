---
name: low-latency-streaming
description: Handle stream backlog or frame corruption.
---

# Bounded transport

## Pattern

Preserve packet framing, TLS confirmation and TCP_NODELAY. Bound the queue by count and bytes. A lost prediction chain must wait for an IDR. Do not enqueue dependent frames after a drop.

## Debug and validate

Saturate Frames in tests and verify CONFIG then KEY. Run scripts/video-test.bat. Compare timestamps and visible delay after a link interruption on older TVs. Separate radio loss from codec stalls before considering RTP.

[Official reference](https://developer.android.com/reference/android/media/MediaCodec.BufferInfo)
