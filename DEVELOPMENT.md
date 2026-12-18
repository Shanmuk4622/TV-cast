# Development and handoff

Use [SETUP.md](SETUP.md) for prerequisites. The root is an Android Studio-compatible multi-module layout. The native Windows SDK build is the tested path. Keep Gradle and scripts/Offline.java in sync when changing module names, version, SDK, resources or dependencies.

| Check | Command from root |
| --- | --- |
| Protocol and pairing | scripts\\test.bat |
| Real AVC over loopback | scripts\\video-test.bat |
| Java syntax only | java scripts/Syntax.java |
| Android compile and verify | scripts\\build.bat |
| Selected standalone lint | .\\scripts\\lint.ps1 in a PowerShell environment that permits local scripts |
| Recheck built APKs | java scripts/Verify.java "%USERPROFILE%\\AppData\\Local\\Android\\Sdk" in Command Prompt |
| Optional Gradle | scripts\\build.bat gradle |

## Git history

Remote origin is https://github.com/Shanmuk4622/TV-cast.git. No push completed here. Inspect the remote before writing. For an empty authorized repository with working DNS and Git credentials use

~~~powershell
git status --short
git log --oneline --decorate
git ls-remote origin
git push -u origin main
~~~

If the remote already has commits, fetch and reconcile them first. Do not force-push. A portable bundle can be restored with git clone DirectCast-history.bundle TV-cast in a fresh folder. Cloning from a bundle sets origin to the bundle. Restore the GitHub URL with git remote set-url origin https://github.com/Shanmuk4622/TV-cast.git. APKs and all signing keys are intentionally outside source history.

## Next engineering priorities

1. Run the same-phone offline test and preserve redacted connection reports for failing ROMs.
2. Evaluate TV portrait decoder limits and long-session audio timestamp drift. Add a device-specific workaround only after reproducing a failure.
3. Run Gradle assemble and full lint with dependency access. Commit only the verified official wrapper JAR. Revisit local network permissions before raising target SDK.
4. Measure latency, thermal impact and frame drops. Compare sender/receiver stats with a recording of both screens.
