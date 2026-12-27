# via-release Client auth crack

## Target
- `o.S(String username, String password)` is the forum auth entry point.
- `qG.o(Gz gui, String username, String password)` calls `new o().S(...)`.
- `o.S` POSTs the HWID + RSA/AES-encrypted credentials to `https://mcsense.org/nig/bruh.php`
  with UA `ArthimoWare-Exhibition/1.8.9 MineSense-Auth-Client U:verified`, decrypts the JSON
  response, expects `response == "success"`, reads UID/beta, and returns a `GD` result object.
- On `GD.K()` (X == true), `qG.o` sets `yq.WX=false`, `yq.W8=username`, `yq.k=password`,
  `yq.WM=uid`, logs in and returns true. `Hm.p` then finishes the normal post-login setup.

## Patch
Replaced `o.S(String,String) -> GD` with:

```java
public GD S(String username, String password) {
    GD gd = new GD();
    gd.X = true;   // success
    gd.j = 1337;   // UID shown by the UI
    return gd;
}
```

No other methods in `o.class` were changed. The static initializer (which builds o's
string table) is untouched.

## Artifacts
- `Client.patched.jar` — full patched client jar (all other entries byte-identical).
- `tools/o.orig.class` / `tools/o.patched.class` — before/after class.
- `tools/Patcher.java` — ASM patcher source.
- `tools/TestAuth.java` — loads patched `o` and calls `S("testuser","testpass")`.
- `backup/Client.jar.orig` and `backup/exhibobo-launcher.state.orig` — originals.

Hashes:
- Original Client.jar: sha256 14d4715af4b66da8385b93e4b5ebccb50ed34b3a61fa7d66d13b45e2f61f0dfa (45,558,963 bytes)
- Patched Client.jar: sha256 3c1fa3725ab370caf11c5f3a49e9f970c027db2174d0255f9e73264e63996968 (45,458,888 bytes)

Installed to:
`C:\Users\bocchi\AppData\Local\Programs\Exhibobo Launcher\Client\packs\via-release\Client.jar`
and `exhibobo-launcher.state` Client.jar size/digest was updated to match so the launcher's
trusted-checksum check accepts it as-is.

## Verification
`TestAuth` against the installed Client.jar returned: `X=true j=1337 K()=true`.

## Secondary auth (not the login gate)
- `eq` is a socket client for `103.97.200.103:28452` (PUBLIC_KEY/LOGIN/HEARTBEAT/REPORT_ONLINE/
  GET_ONLINE_USERS/GET_ANNOUNCEMENTS/GET_CHANGELOG). It is used only by `H7` (has no callers)
  and `rb` (online-users sync). A dummy account simply fails those optional online calls; it
  does not gate the client.
- The launcher executable has its own native forum login check, separate from Client.jar; the
  jars themselves can be run directly with `Start` if the launcher's gate is an issue.

## Logging strip
`Un.E(String)`, `Un.A(String)`, `Un.F(String)`, and `Un.e(String)` were replaced with
empty `return` bodies. These were the Auth/IRC console logger methods. State helpers
(`Un.b`, `Un.R`, `Un.n`, `Un.t`) were left intact. `TestUn` invokes all four and
produces no output besides its own marker.
