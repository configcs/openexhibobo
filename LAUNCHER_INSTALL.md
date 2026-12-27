# Launcher offline patch applied

Installed:
- Exhibobo Launcher.exe -> patched (SHA-256 030A01F48BB74639333B3592C0EBA436F8D6025A3F421B5509BE9A501987D00B)
- via-release/libs.jar -> added missing club/minnced/discord/rpc/* classes and discord native libs
  copied from novia-release/libs.jar (15 entries). New size 60,166,689,
  SHA-256 a41d765958884fc24020bffc87491b096b0f4fc1c4a6868ff9814fcc33099ebe.
- exhibobo-launcher.state libs.jar digest updated to match.
- Client.jar remains the auth-bypassed/log-stripped build (SHA-256 3c1fa3725ab370caf11c5f3a49e9f970c027db2174d0255f9e73264e63996968).

Launcher behavior:
- Native forum/Beta gate is bypassed.
- Version-check HTTPS thread and mandatory legacy launch network/manifest/jar checks are skipped.
- Snitch URL blanked; no custom anti-debug/tamper checks exist in the original exe.
- Main window opens directly; select the third row ("Exhibition 1.8-1.21 w/ ViaVersion")
  then Load. Keep Beta unchecked. Default row 1 is novia-release (not the patched Client.jar).
- Fabric row is unsupported offline (no fabric-release pack).

Originals:
- launcher/Exhibobo Launcher.exe.orig
- launcher/PATCH_NOTES.md, launcher/Exhibobo Launcher.patched.exe, launcher/apply_patches.py
- backup/via-release-libs.jar.orig
- backup/Exhibobo Launcher.exe.orig
