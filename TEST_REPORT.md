# DirectCast v1.0 test report • 18 December 2026

## Verified locally

| Test | Actual result |
| --- | --- |
| JDK 21 running Java 17 common code | 280 checks passed using scripts/test.bat. Includes assertions for 240 synthetic frames. |
| Packet and queue | Invalid magic, version, type, length, timestamp, SPS length, truncation and oversized outgoing frames rejected. Queue overflow cleared dependent frames and recovered on a keyframe. |
| Routing helpers | Private IPv4, prefix checks, invalid literals, candidate selection, empty gateway, port limit, backoff and profile calculations passed on desktop inputs. |
| Encrypted sockets | Two real loopback peers used EC test identities, matched codes, rejected declined pairing and a changed peer, reconnected with the same peer, exchanged sync and quality requests, heartbeats, disconnect and EOF. |
| H.264 | scripts/video-test.bat sent SPS/PPS and 60 portrait plus 60 landscape frames over TLS. FFmpeg decoded both received streams. Binary comparison of source and received framemd5 files found zero differences for both sizes. |
| Android build | Both apps compiled with javac, Android 35 android.jar and D8. AAPT2 packaged resources. zipalign and apksigner verified both final files. Some deprecated Android APIs remain for compatibility. |
| Manifest | Package IDs, API 26 minimum, target 35, expected permissions and TV Leanback category and banner verified in the built APKs. Both carry v2 and v3 signatures from the same local debug certificate. See [build receipt](releases/BUILD.md). |
| Targeted lint | Standalone SDK lint 8.9.0-rc01 returned No issues found for both staged modules after compatible route lookup and adding compiled classes to the lint view. See scripts/lint.ps1 for the selected checks. This is not a full Gradle lint run. |

## Failed attempts and recovery

- Environment variables hid the installed SDK. An online setup attempt failed DNS for dl.google.com. Searching the actual Windows profile found Android SDK 35. Script now checks this location. The initial javac attempt without android.jar had missing Android symbols. The actual SDK resolved them.
- Gradle wrapper download failed with UnknownHostException for raw.githubusercontent.com. No wrapper JAR or Gradle build was verified. The SDK-only route successfully produced both APKs. Local ZIP filesystem was read-only for the first packaging attempt. JDK jar update plus zipalign fixed packaging.
- ADB 35.0.2 could not create the user-profile .android directory in this workspace. Retrying with project-local environment settings and a separate port had the same error. No device list, install, screenshot, physical capture, playback or live device measurement was obtained. No emulator was launched.
- git ls-remote failed with unresolved github.com. Local branch and origin are configured. No remote synchronization confirmed.

## Still required

Use [the device checklist](docs/DEVICE_TEST.md) on the actual phone and Mi TV. The desktop test uses JDK keys and FFmpeg. It does not exercise Android Keystore, MediaProjection, MediaCodec, AudioRecord, AudioTrack, Wi-Fi Network selection or physical remote controls. Session approval, decoder restarts, long sessions, Android rotation, audio privacy and stopping on system revocation remain physical tests. No end-to-end compatibility claim.

## Transfer follow-up

Both apksigner verifications passed again. The binary manifests contain neither android:testOnly nor android:debuggable. ADB still failed to create the user profile .android directory. Signing was left unchanged.

The Java importer restored the complete source history into a separate empty repository with spaces in its path, verified both APKs and pushed to a temporary Git HTTP server on loopback. Remote main matched the source. A second run was up to date and the importer rejected an untracked local file without overwriting it. The local HTTP server replaced test transports that failed to spawn a Git shell or timed out during pack transfer. The actual D-drive write and external GitHub push remain pending. The personal launcher has not been executed here.
