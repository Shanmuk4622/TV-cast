# DirectCast wire protocol v1

## Trust boundary

The phone accepts one local TCP connection at a time, normally port 48484. TCP_NODELAY, a requested 128 KiB media-side socket buffer and 32 KiB stream buffers limit avoidable delays. TLS 1.2 requires client and server EC certificates and TLS_ECDHE_ECDSA_WITH_AES_128_GCM_SHA256. Each app replaces its Android Keystore identity at the start of a new session. The most recent key may remain in Keystore until replaced. No cloud CA or account is involved.

Self-signature and validity checks are provisional. The certificate alone does not identify a trusted device. Both devices display the first 48 bits of SHA-256 over the phone certificate DER followed by the TV certificate DER, in three groups of four hexadecimal characters. Compare the entire code on both physical displays. Model text is untrusted. Both users must approve within 60 seconds. No media before both ACCEPT packets. A full digest held in memory pins reconnects. Reject unfamiliar prompts even on your own hotspot. An attacker can still occupy the socket, observe traffic volume or trick a user who skips the comparison. This protocol has no independent security audit.

## Framing

Each packet starts with an 18-byte big-endian header. Offsets 0–3 are ASCII DCAS, 4 is version 1, 5 is type, 6–9 contain payload byte count, 10–17 contain a nonnegative presentation timestamp in microseconds. Control packets use zero time. Reject unknown types, sizes outside the table, wrong magic or version, negative timestamps and truncated reads. No JSON or Base64. Payload length excludes the header.

| ID | Payload | Meaning |
| --- | --- | --- |
| 1 | 1–256 UTF-8 bytes | HELLO, model |
| 2 | empty | ACCEPT |
| 3 | 25–65536 bytes | CONFIG, six signed int32 fields for width, height, fps, bitrate in bits/s, rotation degrees and SPS byte count, followed by SPS and remaining PPS. Combined CSD can occupy the first field alone. |
| 4, 5 | 1–2097152 bytes | VIDEO, KEY, one encoded AVC unit each |
| 6, 7 | empty | PING, PONG |
| 8 | empty | SYNC, request fresh IDR |
| 9 | byte 0–4 | QUALITY, Low through Maximum in selector order |
| 10, 11 | empty or 1–256 UTF-8 bytes respectively | BYE or ERROR |
| 12, 13 | 1–128 or 1–8192 bytes respectively | AAC AudioSpecificConfig or raw AAC-LC access unit |

Rotation describes the display. Pixels are already oriented. CONFIG validates edges 64–1920, area up to 2073600 pixels, fps 1–60, 0.1–16 Mbps, right angles and SPS bounds. On overflow at 10 queued packets or 3 MiB, clear dependent media, request sync, then replay the latest configuration before a keyframe. A compressed frame is copied to a bounded byte array. Decoder input is not zero-copy.

Connection timeout is 3.5 seconds, TLS and greeting read timeout 6 seconds, peer approval read timeout 65 seconds, streaming read timeout 8 seconds. Idle sender pings after 1.2 seconds. Receiver also emits PONG during continuous traffic. Retry backoff grows from 0.5 to 8 seconds. EOF may replace BYE during abrupt shutdown.
