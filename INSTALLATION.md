# Install and test DirectCast

Use a phone running Android 8 or newer and a Mi TV with Android TV and APK installation support. A TV running a different OS cannot install this receiver. The two debug APKs are in releases. Start with video only.

## Install once

1. Copy DirectCast-Mobile-v1.0.apk to your phone. Tap it in Files. If prompted, open Settings and temporarily allow this file manager to install unknown apps. Install DirectCast Mobile. Turn that permission back off.
2. Copy DirectCast-TV-v1.0.apk to a USB drive. Plug it into the TV and open it in the TV file manager. If there is no file manager, use one you trust or the ADB option below. A trusted local file-transfer app also works.
3. On the TV allow installation from that file manager under Settings → Apps → Special app access → Install unknown apps or Device Preferences → Security & restrictions. Labels depend on firmware. Install DirectCast TV and turn this permission back off. Find it under Apps.

## First cast

1. Enable a password-protected hotspot on the **same phone you want to mirror**. Connect the TV to it. Choose to stay connected if the TV warns that internet is unavailable. Switch off phone mobile data for the offline test. Confirm the TV still has a Wi-Fi address.
2. Open DirectCast TV. Note its gateway. Leave the IP blank for automatic connection. Default port is **48484**.
3. Open DirectCast Mobile. Choose the local IP matching the gateway. Leave quality on Balanced and audio Off. Tap **Start casting**. Allow notifications so Stop is easy to reach. Approve Android screen capture. For full mirroring choose the entire screen. Keep DirectCast visible for pairing.
4. On TV choose **Connect**. If automatic mode fails, cancel, type the phone's hotspot IP and matching port, then connect again.
5. Compare all three groups of the code displayed on both devices. Select **Codes match** on both only if identical. Reject any unexpected request. The app sends no video before both approvals.
6. Open a non-sensitive app on the phone. Turn the phone sideways. The TV should show the same content with black margins where needed. Press OK on the TV remote for quality, mute, statistics and disconnect. Back closes the overlay or disconnects when playing.
7. Stop using **Stop casting** on the phone or **Stop** in its notification. Confirm the sharing indicator disappears. If the link drops, the phone may keep the capture session open for around a minute for reconnection. Stop explicitly when done.

To try audio, stop casting first. Select Device playback on Android 10+ or Microphone for room sound. Grant recording permission only for the mode you chose. Restart and approve again. Protected or excluded content can be silent or black.

## Optional installation by USB debugging

Use a trusted PC and enable developer options and USB debugging temporarily. Accept the device prompt only for your own PC. With Android platform-tools on PATH, run from the project folder and replace the serials with the actual values from the first command.

~~~bat
adb devices -l
adb -s PHONE_SERIAL install -r releases\DirectCast-Mobile-v1.0.apk
adb -s TV_SERIAL install -r releases\DirectCast-TV-v1.0.apk
~~~

For wireless ADB use only the TV's official pairing option if provided. Disable debugging after installation. Disconnect the PC for the acceptance test. See [Troubleshooting](TROUBLESHOOTING.md) and [device checklist](docs/DEVICE_TEST.md).
