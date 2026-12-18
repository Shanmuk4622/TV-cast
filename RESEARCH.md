# Hotspot feasibility and implementation notes

A tethered Soft AP is different from an app-created local-only hotspot. The phone owner enables tethering. A DHCP lease on the TV often identifies the phone through the default route. That route is a candidate only. Neither Android nor the Mi brand guarantees inbound connectivity to an ordinary app on this interface. With mobile data off, some phones disable tethering or the TV leaves Wi-Fi. Check that the lease remains active.

Use ConnectivityManager and LinkProperties on the receiver, including unvalidated Wi-Fi, and bind the socket to that Network. Examine private IPv4 gateways and allow a literal address when routes are missing. On the sender, enumerate up interfaces and let the owner select the exact listening address. Do not infer the downstream IP from the phone's default network, which may be cellular. No fixed vendor subnet. A TCP connection plus a valid DirectCast handshake is the actual reachability test.

Multicast DNS, NSD and UDP broadcast can fail with multicast filtering or when the tethering interface is absent from an app's Network list. They add little for a single known gateway. A reverse listener on the TV could help with asymmetric filtering, but requires knowing the TV address and adds another listening service. It cannot guarantee passage through an isolation policy. Version 1 uses TV-initiated connections only. Do not bypass OS filtering. Test each phone ROM and TV firmware separately.

Target 35 uses INTERNET for normal LAN access. Revisit ACCESS_LOCAL_NETWORK before targeting 37. Android 14+ requires per-session consent and a single virtual display per projection. Register the callback first, resize the existing display on rotation and end on revocation. Use AVC surface paths, query actual capabilities, and test vendor codecs. Playback capture requires Android 10+, RECORD_AUDIO and source permission. Older TVs need D-pad focus, a home launcher banner and a decoder that supports the selected geometry.

## Primary references

- [Soft AP](https://source.android.com/docs/core/connect/wifi-softap), [tethering](https://source.android.com/docs/core/ota/modular-system/tethering), [local-only hotspot](https://developer.android.com/develop/connectivity/wifi/localonlyhotspot)
- [Routes](https://developer.android.com/reference/android/net/LinkProperties), [socket binding](https://developer.android.com/reference/android/net/Network), [LAN access](https://developer.android.com/privacy-and-security/local-network-permission)
- [Projection](https://developer.android.com/media/grow/media-projection), [codec buffers](https://developer.android.com/reference/android/media/MediaCodec), [audio capture](https://developer.android.com/media/platform/av-capture)
- [TV quality](https://developer.android.com/develop/adaptive-apps/quality-guidelines/tv-app-quality), [Android Keystore](https://developer.android.com/privacy-and-security/keystore)
- [AGP compatibility](https://developer.android.com/build/releases/agp-8-9-0-release-notes), [Gradle checksums](https://gradle.org/release-checksums/)
