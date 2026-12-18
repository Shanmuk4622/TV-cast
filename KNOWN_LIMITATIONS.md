# Known limitations

- Android 8.0 (API 26) is the declared floor. API 35 is the target. No physical Android version, phone model or Mi TV firmware has passed acceptance yet.
- Requires direct IPv4 communication on the same RFC 1918 subnet. No IPv6-only operation, multicast discovery, reverse connection or network isolation workaround. Some devices hide tethering addresses or disable a hotspot without data.
- Only one receiver. An active or stalled handshake can delay another connection. Reconnect works only with the same keys while the session is alive. A new phone listener or TV process requires restarting pairing on both ends.
- Video requires a hardware AVC encoder. Decoder support and hardware classification on older Android releases vary. Some decoders reject tall portrait frames. Try Low. Rates, latency and smoothness are targets.
- Playback audio requires API 29+, recording permission, matching user profile and eligible source apps. It can be silent. Microphone uses separate explicit selection. Audio sync is approximate and may drift. TV mute affects playback only. Restart with Off to stop audio capture.
- Secure surfaces and DRM can appear blank. There is no bypass. Notifications and sensitive content may be mirrored with full-screen sharing.
- Debug signing is for personal testing. Key files stay under ignored .local. A different signing key requires uninstalling the previous package. No production keystore or public distribution.
- Standalone Android SDK builds are verified. Gradle bootstrap requires access to GitHub, Gradle and dependency repositories. The wrapper JAR could not be fetched here. The pinned launcher verifies it on a connected first run.
- Device behavior of Android Keystore TLS, authorization dialogs, capture callbacks, foreground service, codecs, remote, audio, idle timeouts, reconnect and thermal stability is still unverified.
