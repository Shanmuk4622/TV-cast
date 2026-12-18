# DirectCast work log

## 2026-12-18 • Foundation

Inspected the empty workspace and initialized main with the requested GitHub origin. The development machine has an i5-11320H, eight logical CPUs, about 7.8 GiB usable RAM, Iris Xe and GTX 1650. Java 21.0.11 is on PATH. JAVA_HOME points to a missing installation. Use the PATH fallback in the launcher. No emulator required. Limit Gradle to two workers and a 1280 MiB heap.

The SDK, Gradle and adb were absent from standard locations. DNS failed for GitHub, dl.google.com and services.gradle.org. Keep the JDK tests independent of Android. Native Java 17 lets the same network code run here and on Android without another compiler or runtime dependency.
