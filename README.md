# DirectCast

Mirror an Android phone to a Mi Android TV over the **phone's own Wi-Fi hotspot**. The phone hosts a private streaming server and the TV connects to it. No second phone, external router, internet connection, account, advertising or cloud relay is part of the design.

**Status as of 18 December 2026** • Two locally signed Android test builds are available. Physical hotspot mirroring has not been confirmed. Start with the [installation guide](INSTALLATION.md) and [acceptance checklist](docs/DEVICE_TEST.md).

| App | Installation file | Package | Minimum |
| --- | --- | --- | --- |
| Phone | releases/DirectCast-Mobile-v1.0.apk | com.directcast.mobile | Android 8.0 |
| Android TV | releases/DirectCast-TV-v1.0.apk | com.directcast.tv | Android TV 8.0 with Leanback |

## First connection

1. Enable the phone's password-protected hotspot. Connect the TV and turn off mobile data.
2. On the TV check the gateway. In Mobile choose that local IP, keep Balanced and audio Off, then tap Start casting and approve Android capture.
3. On the TV press Connect. Confirm the same three code groups on both screens. Press OK during playback for controls. Stop from the phone notification.
4. If automatic detection fails, enter the exact phone IP and matching port on the TV. Collect the Connection report from each device if pairing still fails.

## How it works

MediaProjection feeds a hardware AVC encoder through a virtual display. A bounded queue feeds encrypted TCP. The TV receives H.264, decodes it with MediaCodec and fits the SurfaceView to the screen. Optional AAC playback and microphone modes start only after permission. Only one TV at a time. Secure content may appear blank.

## Build and test

From the repository root on Windows run these commands in order. No emulator is required.

~~~powershell
.\scripts\build.bat
.\scripts\video-test.bat
~~~

The first command runs the Java tests, builds both apps using the installed Android SDK and verifies the APKs. The second requires FFmpeg with libx264. The installer files are generated locally and ignored by Git. The optional Gradle route is described in [SETUP.md](SETUP.md).

## Project notes

- [Test results](TEST_REPORT.md), [artifact evidence](releases/BUILD.md), [performance](PERFORMANCE.md), [limitations](KNOWN_LIMITATIONS.md)
- [Research](RESEARCH.md), [architecture](ARCHITECTURE.md), [wire protocol](PROTOCOL.md), [troubleshooting](TROUBLESHOOTING.md)
- [Development](DEVELOPMENT.md), [change log](CHANGELOG.md), [progress and handoff](PROGRESS.md), [maintenance instructions](AGENTS.md), [engineering guides](skills/)
