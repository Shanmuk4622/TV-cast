---
name: apk-build-release
description: Package a personal Android test build.
---

# Build and signing

## Pattern

Use scripts/build.bat with SDK 35 and JDK 17 or 21. Keep the project-local debug identity private. Use javac, D8, AAPT2, jar, zipalign then apksigner. Limit D8 to two threads. Align before signing.

## Debug and validate

If installation fails compare package, minSdk, version and signer digest against the installed build. Check releases/BUILD.md and rerun Verify.java. Confirm both APKs and the TV launcher entry before handing off.

[Official reference](https://developer.android.com/tools/apksigner)
