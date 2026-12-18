# Physical acceptance record

Date ______  Phone and Android ______  TV and firmware ______  Tester ______

All boxes start unverified. Record actual results and timing in TEST_REPORT.md.

- [ ] Install the signed pair. Verify the TV launcher banner, remote focus and no touchscreen requirement.
- [ ] Enable the phone hotspot, connect the TV, turn off mobile data, remove any wired TV network and disconnect the development PC. Check that both devices remain on the hotspot.
- [ ] Start Mobile in Balanced with audio Off. Connect automatically. Decline the first prompt. Verify no frames reach the TV.
- [ ] Reconnect and confirm identical codes. Show a live clock or scroll a local document on the hotspot phone. Verify the TV follows this phone with no other device or internet source.
- [ ] Repeat using explicit IP and port. Try a wrong port and restore it. Record automatic and manual results separately.
- [ ] Test portrait, landscape, application switch, minimized sender, remote OK, Back, quality changes, motion and a still screen for at least 30 seconds.
- [ ] Briefly disconnect Wi-Fi, rejoin the same hotspot and observe recovery. Change hotspot address and verify that a new session is needed.
- [ ] Test notification Stop, phone Stop, TV Disconnect, OS revocation, screen lock, restart and permission denial. Check capture indicators disappear and old pairing is rejected.
- [ ] Test optional playback with eligible material, microphone with permission, refusal, TV mute and return to video only. Note drift after 10 minutes.
- [ ] Run at least 30 minutes on Balanced. Record thermal warnings, battery change, visible stalls, transmission fps and bitrate. Repeat on Low if needed.
- [ ] Measure latency by filming both screens together with a millisecond clock. Report median and p95 over at least 20 readings, phone, TV, profile and hotspot band. A camera is for measurement only.

Result ______  Failure stage ______  Last message ______  Notes ______
