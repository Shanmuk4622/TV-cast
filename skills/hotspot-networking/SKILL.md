---
name: hotspot-networking
description: Diagnose a phone serving its own TV client.
---

# Hotspot reachability

## Pattern

Use ConnectivityManager, LinkProperties and Network.getSocketFactory for unvalidated Wi-Fi. Iterate default route candidates and reject off-subnet endpoints. On API 26 inspect getGateway directly. Avoid repeated scans and multicast dependency.

## Debug and validate

Check both IPv4 prefixes and port, then attempt automatic and manual connection with mobile data off. If one works, compare route selection. If both time out verify listening state and record possible OEM isolation. Never override isolation.

[Official reference](https://developer.android.com/reference/android/net/LinkProperties)
