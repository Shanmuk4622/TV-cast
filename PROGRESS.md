# DirectCast work log

## 2026-12-18 • Foundation

Inspected the empty workspace and initialized main with the requested GitHub origin. The development machine has an i5-11320H, eight logical CPUs, about 7.8 GiB usable RAM, Iris Xe and GTX 1650. Java 21.0.11 is on PATH. JAVA_HOME points to a missing installation. Use the PATH fallback in the launcher. No emulator required. Limit Gradle to two workers and a 1280 MiB heap.

The SDK, Gradle and adb were absent from standard locations. DNS failed for GitHub, dl.google.com and services.gradle.org. Keep the JDK tests independent of Android. Native Java 17 lets the same network code run here and on Android without another compiler or runtime dependency.

## Implementation and local evidence

- Built separate Mobile, TV and shared modules. Added matched-code TLS, gateway and manual connection, consent, hardware AVC, optional AAC, remote controls and diagnostics.
- Corrected the initial tool inventory. LOCALAPPDATA was redirected by the workspace. Found the SDK at the Windows user profile under AppData/Local/Android/Sdk, including platform 35, build tools, ADB and lint.
- Packaging initially failed when Java ZIP filesystem treated the new APK as read-only. Updated the container using jar and verified alignment and signatures after assembly.
- Completed the selected API lint checks and corrected use of a route helper introduced in API 29. Offline builds, 280 JVM checks and 120 real AVC frame comparisons passed. See TEST_REPORT.md and releases/BUILD.md.
- ADB cannot initialize its user-profile directory here. The emulator was not run. Android Studio and Gradle were not needed to produce the APKs. GitHub DNS and wrapper download remain blocked.

## Resume here

Install both existing packages and complete docs/DEVICE_TEST.md with the phone hosting the hotspot and mobile data disabled. Verify real receiver pairing, orientation, audio, interruption, stop and 30-minute temperature behavior. Once GitHub is reachable reconcile main with origin and push the local commits. Complete the optional Gradle and wrapper verification per SETUP.md.

## Project transfer follow-up

The requested D-drive checkout is separate from the editor workspace and has the matching origin. Its FETCH_HEAD was not writable. The GitHub push failed at name resolution. Prepared a local handoff, including a personal launcher kept outside Git, scripts/Transfer.java, the complete bundle and the signed APKs. See docs/HANDOFF.md. ADB still failed before device enumeration. The installed packages do not require ADB for manual testing.
