# OpenExhibobo

Private repository for the readable **Exhibition 1.8.9** Minecraft client (with OptiFine + ViaVersion) deobfuscation and IntelliJ-ready Java project.

## Contents

- `Client.readable.jar` — fully remapped readable jar (3,648 classes, 4,064 resources)
  - SHA-256: `6ad395297fcc865d045874703609f2b94b9545e89061ec9dbe082c932f65dbcb`
  - Preserves the auth bypass and no-op logger patches.
- `readable-src/` — 3,645 compiling decompiled Java source files.
- `intellij-project/` — open directly in IntelliJ IDEA (JDK 25, bundled `libs/libs.jar`, assets/resources, run configuration `Run Client`).
- `renames/` — class/member maps (`class_map.json`, `mcp_class_map.json`, `member_map.json`, `mcp_member_map.json`, `map_final.tsv`) and subagent patches/reports under `renames/patches/`.
- `tools/` — rebuild scripts (`merge_patches.py`, `build_readable.py`, `make_ff_base.py`, `autofix*.py`, `VerifyReport.java`, `build_intellij_project.py`).
- `HUMAN_READABLE_REPORT.md` — full metrics, verification audit, and known remaining gaps.
- `NOTES.md`, `LAUNCHER_INSTALL.md`, `SEMIDEOBF_REPORT.md` — earlier stage notes.

## Quick build (IntelliJ project)

From `intellij-project/`:

```powershell
& 'C:\Program Files\Java\jdk-25.0.5.1\bin\javac.exe' -J-Xmx8g -nowarn -proc:none -encoding UTF-8 -d out\production\Client -cp libs\libs.jar @sources.txt
```

Verified result: **0 errors**, 3,662 class files.

## Verification summary

- 3,648 / 3,648 classes mapped; 0 collisions; 0 short class names.
- `LoadAll -Xverify:all`: loaded 3,648, errors 0.
- `dupF=0 dupM=0 brokenFieldRefs=0 brokenMethodRefs=0 brokenTypeRefs=0`.
- Auth bypass: `MineSenseAuthClient.authenticate` returns single `AuthResult` with `success=true`, `uid=1337`.
- `AuthLogger.{debugAuth,errorAuth,debugIrc,errorIrc}` are single `RETURN` no-op stubs.
- Remaining gaps are documented in `HUMAN_READABLE_REPORT.md` (notably short `net/minecraft`/OptiFine members, a few residual custom names, and decompiler source repair caveats).
