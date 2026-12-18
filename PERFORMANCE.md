# Performance observations

## Measured on the development laptop

Windows, i5-11320H, eight logical CPUs, about 7.8 GiB usable RAM, JDK 21.0.11. No emulator or mobile profiling. FFmpeg test inputs used two encoding threads.

| Measurement | Result |
| --- | --- |
| Signed Mobile APK | 45,539 bytes |
| Signed TV APK | 49,714 bytes |
| H.264 loopback sample | 120 frames, 1,625,729 encoded payload bytes, 101.6 ms for the unpaced receive and local file write in one run |
| Decode comparison | 60/60 matches at 720 × 1280 and 60/60 at 1280 × 720 |

The loopback number excludes capture, network radio, real-time pacing, hardware decode and display. It cannot estimate glass-to-glass latency. CPU, battery, thermal behavior, heap use and real Wi-Fi throughput remain unmeasured. The user target is 50–150 ms in favorable conditions.

## Profile ceilings

| Profile | Nominal resolution | Frames/s | Mbps |
| --- | --- | --- | --- |
| Low | 480p | 24 | 1.1 |
| Balanced • default | 720p | 30 | 3 |
| High | 1080p | 30 | 6 |
| Smooth | 720p | 60 | 6 |
| Maximum | 1080p | 60 | 10 |

Fit within both axes, round down for hardware alignment and avoid upscaling. On a tall 20:9 phone the short edge can be below the nominal resolution. Vendor encoders can ignore hints. FPS shown in diagnostics counts transport frames, not completed display updates.

## Bottlenecks to measure

The phone avoids raw bitmap reads. Both sides bound queues to 10 items and 3 MiB of queued data, with separate configuration copies and platform codec buffers. TCP stalls, encoder reconfiguration, copies of compressed units and decoder buffering can still dominate. Compare Low and Balanced first. Use the checklist's timed capture and battery procedure. Consider pooled buffers or rate adaptation only after collecting traces.
