# Transfer and device checks

The current editor workspace contains the working repository. The requested D-drive project is a separate Git checkout. It was empty on inspection and had the expected GitHub origin. This editor could read it, but the local Git fetch into that checkout failed because .git/FETCH_HEAD was read-only. The direct GitHub push failed because github.com could not resolve.

## Windows handoff

Extract the entire handoff ZIP to a new temporary folder. Run Finish-DirectCast.cmd in that folder on the development laptop. No administrator rights are required. Keep Transfer.java, the Git bundle and both APKs beside it. Git and Java 17+ must be on PATH. The launcher uses the existing named D-drive folder, so the temporary folder must be separate.

The importer checks the configured origin, checks for existing work, verifies the bundle, imports main, verifies both APKs against the committed receipt and tries a normal Git push. It leaves the original copy in place. If the push fails, the local import can still succeed. Sign into GitHub through Git's normal prompt when needed. Re-running with the same bundle is safe if the destination is unchanged. A divergent main or an edited checkout needs review. No force push is used.

Only Git history is pushed. The APKs stay under releases on the computer. The transfer excludes local keys, passwords, caches and logs. Preserve the original workspace's private .local/debug.p12 and .local/debug.password together for future updates signed with the same identity. Rebuilding in a fresh checkout generates a different key.

## What ADB does

The final command lists attached devices using the Windows user's installed platform-tools. It does not install anything or request screen capture. The editor's ADB server failed when it tried to create the user profile's .android directory. Overriding the Android user directory and changing the server port did not fix that. No device status was obtained in this workspace.

Manual testing needs no ADB. Install each package through its file manager and follow INSTALLATION.md. The signing identity is a local test certificate. Both APK signatures verified and neither packaged manifest explicitly enables debugging or test-only installation. A production signing key would change future update compatibility. It cannot resolve an ADB permission error.
