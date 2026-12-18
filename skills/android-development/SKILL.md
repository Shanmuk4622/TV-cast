---
name: android-development
description: Maintain native Android behavior from API 26 through target 35.
---

# Android lifecycle and permissions

## Pattern

Use visible Activity consent, non-exported CastService and foreground types matching the mode. Guard microphone and notification APIs by level. Keep capture off the main thread.

## Debug and validate

If startup fails, inspect the service declaration and permission order before changing SDK levels. Deny audio, revoke projection and start again. Confirm video-only behavior and one notification.

[Official reference](https://developer.android.com/develop/background-work/services/fgs/service-types)
