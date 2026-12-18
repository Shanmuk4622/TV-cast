# DirectCast architecture

## End-to-end path

1. The owner enables the standard hotspot. TV connects as a Wi-Fi station. Internet validation is optional.
2. Mobile lists private IPv4 addresses. The user chooses the one matching the TV gateway. A foreground service owns one listening socket on that address and rejects clients outside the prefix. Initial wait is about three minutes.
3. TV obtains Wi-Fi routes from ConnectivityManager, checks on-link prefixes and opens a Network-bound socket. Manual input uses the same checks. Timeouts, explicit packet version and matching codes distinguish DirectCast from other services.
4. Mobile requests capture consent in a visible Activity. The service enters foreground before consuming that grant, registers a projection callback, and creates the display only after mutual authorization. One VirtualDisplay feeds a hardware AVC input Surface. Rotation and profile switches detach, resize and reattach. The display is released at session end.
5. Encoded units travel through bounded queues over TLS. A reader handles control traffic independently of writes. Decoder backlog invalidates the dependent chain. Recovery replays configuration and waits for a keyframe.
6. TV feeds a hardware-preferred MediaCodec and fits the SurfaceView in the available frame. The receiver uses a short presentation offset and drops late display buffers. Leaving the TV Activity ends the connection. On interrupted connections the phone keeps the projection available for about one minute. Both screens must pair again for a fresh session.
7. Optional sound uses 48 kHz mono PCM, AAC-LC and AudioTrack. Playback capture is limited to eligible media, game and unknown usage. Microphone is a separate explicit option. No microphone substitution on a playback failure.

## Ownership and tradeoffs

| Path | Responsibility |
| --- | --- |
| common | Pure Java LAN rules, framing, TLS verification, queue and profiles. Shared by desktop tests and APKs. |
| platform | Native controls, certificate generation, session state, route and codec inspection. Compiled into both apps. |
| mobile | MainActivity, CastService, Video and Sound. Capture, authorization, encoding and control. |
| tv | MainActivity, Receiver and Playback. D-pad, reconnect, decode and audio. |
| scripts and tests | SDK-only and Gradle paths, artifact inspection, deterministic transport tests. |

Java 17 and native Android views allow a complete offline command-line build with no external runtime dependencies. TCP preserves access units on noisy links but retransmissions can still stall video. Investigate RTP only after device measurements. No framebuffer screenshots, cloud process, discovery server, public relay, Cast SDK or root access.

## Lifecycle checks

Stop via phone button, Android notification, system projection controls or TV disconnect. Revocation releases the display and codecs. An interrupted TCP link initiates bounded reconnect, which can keep the system capture indicator visible until timeout. Stop from the phone for immediate revocation. Before changing the bind IP, port or audio source, end the current session.
