---
name: debugging
description: Investigate failures without collecting private screen data.
---

# Connection triage

## Pattern

Copy the in-app diagnostic report and identify the last successful stage. Use the current gateway, listener status, connection cause and codec names. Never log pairing secrets, media packets or personal screens.

## Debug and validate

Start with audio Off and Low. Test wrong port, declined verification and revocation on each affected version. Collect redacted adb logcat only on an authorized device. Keep logging off the hot path and verify normal recovery after each fix.

[Official reference](https://developer.android.com/tools/adb)
