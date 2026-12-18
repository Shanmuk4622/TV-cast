---
name: screen-capture
description: Maintain one MediaProjection grant and one virtual display.
---

# Projection recovery

## Pattern

Request consent for each new session. Enter foreground before getMediaProjection. Register the callback before creating the display. On API 34+ use onCapturedContentResize. On earlier systems use display metrics. Replace the encoder surface without creating a second display.

## Debug and validate

After rotation check dimensions, keyframes and callback order. Revoke via the system UI and confirm release. Use a clock for validation because secure windows can be black. Avoid repeated CPU pixel reads.

[Official reference](https://developer.android.com/media/grow/media-projection)
