---
name: hardware-video-codec
description: Inspect device-specific AVC encoder or decoder failures.
---

# AVC support and fallback

## Pattern

Use MediaCodecList and VideoCapabilities for alignment, size, rate and bitrate. Prefer a hardware Surface path. On pre-29 devices codec names only suggest acceleration. Send CSD before IDR, then decoder input in order.

## Debug and validate

On failure capture the codec name and size. Compare portrait and landscape, then Low. Check BufferInfo flags, release all outputs and avoid requesting unsupported low-latency flags. Verify a keyframe after each restart.

[Official reference](https://developer.android.com/reference/android/media/MediaCodec)
