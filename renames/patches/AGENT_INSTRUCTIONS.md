# Subagent instructions — reviewer/renamer patches

Read this whole file before starting.

## Workspace
- Root: `C:\Users\bocchi\Documents\Default Project\via-release-crack`
- Complete decompiled sources (read-only reference): `C:\Users\bocchi\AppData\Local\Temp\opencode\via-crack\full_src_cur`
  - For a mapped class `a/b/C`, the source file is `...\full_src_cur\a\b\C.java`.
  - Inner classes are separate files `...\C$Inner.java`.
- Current maps (read-only reference):
  - `renames\class_map.json`: original internal name -> new dot class name (custom classes)
  - `renames\mcp_class_map.json`: original internal name -> new slash class name (net/minecraft classes)
  - `renames\member_map.json`, `renames\mcp_member_map.json`: current member names, schema:
    `{"<origOwner>": {"fields": {"<origName>:<origDesc>": "<currentName>"}, "methods": {"<origName><origDesc>": "<currentName>"}}}`
  - `renames\map_final.tsv`: `orig<TAB>new<TAB>source` for all 3,648 classes.
- Your shard JSON (read-only): path given in your prompt.
  - `subagent_a_mc_render.json`, `subagent_b_mc_core.json`: dict `{orig_owner: {mapped, unmapped_fields:[key,...], unmapped_methods:[key,...]}}`
  - `subagent_c_custom_short.json`: same schema (unmapped fields/methods)
  - `chunks/*.json`: dict `{orig_owner: {mapped, generic_fields:{key: currentName}, generic_methods:{key: currentName}}}`
  - Keys are original `Client.deobf7.jar` member keys: field = `<name>:<desc>`, method = `<name><desc>`.
- NEVER edit `renames/*.json`, `renames/maps`, `Client.readable.jar`, `readable-src/`, `backup/`, or any source file. Write ONLY your designated output patch file (and any scratch file under `%TEMP%` if needed).

## Output patch format (schema identical to member_map.json / mcp_member_map.json)
Write a single JSON file (UTF-8) to the path given in your prompt:

```json
{
  "<orig_owner_from_shard>": {
    "fields":  { "<origName>:<origDesc>": "newFieldName" },
    "methods": { "<origName><origDesc>": "newMethodName" }
  }
}
```

- Top-level keys MUST be the exact `orig_owner` strings from your shard (e.g. `"net/minecraft/src/O"` or `"Wl"`).
- Member keys MUST be copied byte-for-byte from the shard's field/method lists. Do not invent keys, do not change descriptors.
- Include only entries you are renaming; ideally include EVERY entry in your shard. If any entry cannot reasonably be named, omit it and mention it in your final summary.
- Do NOT include a `"classes"` key (skip class renames).
- JSON must parse with Python `json.load`; use double quotes; no comments.

## Naming rules
1. Read the mapped source file(s) (in `full_src_cur`) for every class in your shard. Understand what each field/method actually does (read callers/usages within the file and, when needed, grep other source files for references). Name from behavior/purpose, not type alone.
2. Replace generic/placeholder names such as `value`, `flag`, `text`, `amount`, `update`, `update_2`, `update_3`, `render_2`, `getInt`, `computeInt`, `computeString`, `checkFlag`, `*_2` ... with specific semantic names. A name like `color`, `targetYaw`, `lastPacketTime`, `isEnabled`, `buildShaderSource`, `resetAnimation` is what we want. For event/data classes, name by the actual concept (e.g. `StrafeEvent.forward`/`strafe` if the code indicates it; if a field is genuinely a generic penalty amount look at how it is used).
3. Valid Java identifiers only: `[A-Za-z_$][A-Za-z0-9_$]*`; prefer no `$`; never a Java keyword or restricted word (`abstract assert boolean break byte case catch char class const continue default do double else enum extends final finally float for goto if implements import instanceof int interface long native new package private protected public return short static strictfp super switch synchronized this throw throws transient try void volatile while true false null _ var record sealed permits yield non-sealed`).
4. Style: fields/methods `camelCase` (start lowercase), `static final` constants `UPPER_SNAKE_CASE`, boolean fields `isX`/`hasX`/`showX` where natural, getters `getX`/`isX`, setters `setX`. Avoid trailing digits unless genuinely meaningful (no `foo_2`).
5. NO COLLISIONS within a class:
   - Fields: chosen new field names must be unique among ALL field names of that class in the final result (current mapped names of other fields + your new names). Do not reuse the name of another field in the same class.
   - Methods: no two methods in the same class may end up with the same (name, descriptor). Also avoid choosing a name that already exists on another method of the class with the same parameter types unless you intentionally merge overloads; safest is to make every renamed method name unique among the class's methods unless their descriptors differ in parameter count/types AND overloading is natural (e.g. setters). If unsure, pick a distinct name.
   - Do not rename constructors (`<init>`) or `<clinit>` (they should not be in shards).
6. INHERITANCE / OVERRIDES:
   - If a method overrides/overloaded-implements a superclass or interface method, the final name MUST match the base method's final name so Java override semantics remain valid. Check the superclass/interfaces in `full_src_cur` (grep for `extends`/`implements` and the same method descriptor).
   - If the base method is already named descriptively (or belongs to one of the protected manual classes), use that exact name.
   - If the base method is generic and also in your shard, align both names.
   - If the base method is generic and in another shard, pick the most natural name; the coordinator will propagate/align overrides across classes.
   - Remember Java allows a subclass method to override a superclass method that is in a different package only if `public`/`protected` (or same package). Still keep names aligned for public/protected methods.
7. Protected manual classes — NEVER rename members declared in these 14 classes (they should mostly not appear in your shard anyway):
   `MineSenseAuthClient, AuthResult, LoginController, LoginThread, SocketAuthClient, HWIDGenerator, SessionHeartbeat, OnlineUsersManager, AuthenticatedUser, LoginUtil, NotificationManager, ChatOutput, AuthLogger, SnitchReporter`.
8. Do not rename methods/fields that are referenced by string reflection or serialization annotations if the code shows `@SerializedName` / `@Expose` on the field: keep the field name (or name it only if no JSON/serialization significance). Preserve `@SerializedName` annotations in source semantics (they are keyed by literal strings in bytecode; the remapper does not touch string literals anyway, but keep names sensible). Note this in your summary if skipped.
9. Enums / constants / interface fields: constants in interfaces are `public static final`; use UPPER_SNAKE_CASE.
10. Prefer descriptive, idiomatic Java names over overly long ones. Keep names under ~40 chars.

## Validation before finishing (run with Python from the shell)
```python
import json, re
shard = json.load(open(SHARD_PATH, encoding="utf-8"))
patch = json.load(open(OUT_PATH, encoding="utf-8"))
# 1. keys subset of shard
for owner, sec in patch.items():
    assert owner in shard, ("bad owner", owner)
    s = shard[owner]
    fkeys = set(s.get("unmapped_fields", list(s.get("generic_fields", {}).keys())))
    mkeys = set(s.get("unmapped_methods", list(s.get("generic_methods", {}).keys())))
    assert set(sec.get("fields", {})) <= fkeys, ("bad field keys", owner, set(sec.get("fields", {})) - fkeys)
    assert set(sec.get("methods", {})) <= mkeys, ("bad method keys", owner, set(sec.get("methods", {})) - mkeys)
    for n in list(sec.get("fields", {}).values()) + list(sec.get("methods", {}).values()):
        assert re.fullmatch(r"[A-Za-z_][A-Za-z0-9_]*", n), ("bad identifier", n)
        assert n not in {"abstract","assert","boolean","break","byte","case","catch","char","class","const","continue","default","do","double","else","enum","extends","final","finally","float","for","goto","if","implements","import","instanceof","int","interface","long","native","new","package","private","protected","public","return","short","static","strictfp","super","switch","synchronized","this","throw","throws","transient","try","void","volatile","while","true","false","null","_","var","record","sealed","permits","yield"}, ("keyword", n)
print("patch OK:", sum(len(v.get("fields", {})) for v in patch.values()), "fields,", sum(len(v.get("methods", {})) for v in patch.values()), "methods")
```

Also verify no collisions: for each owner, load current member_map/mcp_member_map entries for that owner, remove the keys you are renaming, add your new names, and check field names are unique and no duplicate (methodName, descriptor) pairs exist.

## Final reply
Report: output path, number of classes/fields/methods written, any skipped keys, any override alignment you noticed, any classes that look misnamed. Keep it brief.
