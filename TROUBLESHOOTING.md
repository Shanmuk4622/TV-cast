# Troubleshooting by symptom

| Symptom | What to check |
| --- | --- |
| No gateway | Check that the TV actually joined the phone hotspot and stayed on the no-internet connection. Reopen DirectCast TV. Look in TV Wi-Fi details for Gateway. Enter the corresponding phone IP manually. |
| No phone address | Turn on hotspot first, join the TV, then tap Find hotspot address. Reopen Mobile after changing network. If the OS hides the downstream interface, this version cannot bind it. |
| Timeout | Confirm Mobile says Listening, IPs are on the same subnet, and ports match. Try another unused port above 1023 on both devices. Check if hotspot shut down when data was turned off. Check permitted hotspot devices. Avoid public Wi-Fi. Some OEMs block incoming connections to the host. |
| Incorrect code or changed peer | Reject both prompts. Stop on both devices and start a fresh session. Check both clocks for certificate errors. Never approve a mismatch. |
| Missing prompt | Keep Mobile in front during pairing. Cancel and reconnect after the listener is ready. Open the notification if minimized. |
| Blank video | Test the phone launcher or a clock. Select entire screen when consenting. A movie or banking app may enforce a secure surface. Do not disable its protection. |
| Frozen or delayed | Set Low, close heavy apps, bring the phone closer and remove other hotspot traffic. Try 5 GHz only if both devices support it. Reconnect to clear old TCP data. Let an overheating phone cool. |
| Wrong orientation | Enable phone rotation and reopen an ordinary rotating app. Try entire screen sharing. Restart after switching orientation and note reported width and height. Black bars on a wide TV are normal for portrait content. |
| AVC initialization fails | Check Connection report for AVC codecs. Choose Low before connecting. Test landscape. A TV may reject portrait heights, or the phone may lack a compatible hardware encoder. |
| No sound | Ensure the phone mode was selected before Start and permissions were granted. Check TV mute and volume. Try permitted local media on Android 10+. Switch back to Off to isolate video. Avoid microphone feedback near speakers. |
| Unexpected exit | Keep the phone unlocked. Check the system capture indicator and any battery restrictions. Restart with Off and Low. Note which action ended the stream. An Android revocation needs fresh permission. |
| Installation blocked | Confirm Android TV, API 26+, free space, correct APK and allowed installer. For a signature conflict, use the previous signing key or uninstall only the old DirectCast package, losing its settings, then install again. |
| Build cannot start | Use scripts\\build.bat from the project root. See [SETUP.md](SETUP.md) for the SDK and Gradle paths. |

## Collect diagnostics

Choose Connection report on each device, or OK → Stream report during playback. Use Copy if supported by the TV. Record whether the TV obtained a gateway, both status messages, Android versions, quality, audio selection, rotation and last error. These reports stay local. Review model names and addresses before sharing. Exclude passwords, pairing codes and personal screen content.
