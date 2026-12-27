# ReflectionNameResolver (o2) call-site decode report

Resolver class: `client/obf/ReflectionNameResolver` (original `o2`), mapped source `full_src_cur/client/obf/ReflectionNameResolver.java`.

## How the resolver works (decoded from bytecode/source)

- `ReflectionNameResolver` embeds an encrypted lookup table parsed in its static initializer:
  237 table-chunk string constants (187 distinct large CP strings) -> **28,344 entries** `BigInteger(SHA-512(key), signed) -> XOR-encrypted target name`.
- The table maps **already-readable Minecraft/MCP names -> pre-rename obfuscated names** in `Client.deobf7` (e.g. key `net/minecraft/client/Minecraft\x08` resolves to `net/minecraft/client/i`, matching `mcp_class_map`; 1,942 of the 2,484 `mcp_class_map` readable class names have table hits).
- Separator used in keys is `\x08` (`f = "\b"`).
- Class lookup (`a(String)`, proposed name `resolveClassName`): key `<class>\x08`; misses return the input string unchanged.
- Method lookup (`b(String, Class, Class[])`, proposed name `resolveMethodName`): key `<class>\x08<method>\x08<paramType>\x08...`; tries the given class then superclasses/interfaces; misses return the input method name unchanged.
- Field lookup (`c(Class, String)`, proposed name `resolveFieldName`): key `<class>\x08<field>`; tries class then hierarchy; misses return the input field name unchanged.
- **Decoded table check for every call site below: all lookup keys miss** (the table only contains Minecraft class/member names, not Forge/JDK/authlib/ViaVersion/plugin names). Therefore every call in these 7 files returns its input argument unchanged; all literal arguments are **already-readable names**, not pre-rename obfuscated names.

## Call counts (actual)

| Caller file (mapped path) | `a` calls | `b` calls | `c` calls |
|---|---:|---:|---:|
| `client/minecraft/ReflectorClass.java` | 1 | 0 | 0 |
| `client/minecraft/ViaLoadingBase.java` | 1 | 0 | 0 |
| `client/util/DirectMemoryAccess.java` | 1 | 2 | 0 |
| `client/util/FieldAccessUtil.java` | 1 | 0 | 1 |
| `exhibition/management/ModuleManager.java` | 1 | 0 | 0 |
| `exhibition/util/security/RuntimeVerification.java` | 0 | 1 | 0 |
| `exhibition/util/security/SSLConnector.java` | 0 | 17 | 0 |
| **Total** | **5** | **20** | **1** |

Total = **26 calls** (5 `a(String)`, 20 `b(String, Class, Class[])`, 1 `c(Class, String)`).

Why the expected "~247 a + ~29 b" differs: grepping `readable-src` for `ReflectionNameResolver.a(`/`.b(` counts **242 `a` + 9 `b` internal self-calls inside `ReflectionNameResolver.java` itself** (the 237 table-chunk loads, static-init `a(c)..k(c)` calls and internal helper calls). 5 + 242 = 247 and 20 + 9 = 29. The 7 real caller files contain only the 5 `a`, 20 `b`, and 1 `c` calls listed here (verified against bytecode invokes in `Client.deobf7.jar` as well).

## Detailed calls

Legend: original method name -> proposed rename from `custom_unmapped_and_o2.json`.

### `client/minecraft/ReflectorClass.java` (1 call)

| Line | Call (orig -> new) | Argument(s) | Resolves to | Literal kind / result |
|---:|---|---|---|---|
| 37 | `ReflectionNameResolver.a(this.text)` -> `resolveClassName` | `this.text`: class name set by `ReflectorClass(String)`. Static callers (`Reflector.java`): 44 literals, all Forge/ForgeMod/OptiFine classes, e.g. `net.minecraftforge.fml.common.FMLCommonHandler`, `net.minecraftforge.client.ForgeHooksClient`, `mods.betterfoliage.client.BetterFoliageClient`, `optifine.OptiFineClassTransformer`. The `ReflectorClass(Class)` path skips resolver (`flag=true`). | `Class.forName(...)` for the named Forge/ForgeMod/OptiFine class (loads it if present). | Already-readable class names (not obfuscated); all 44 literals miss the encoded table -> returned unchanged. |

### `client/minecraft/ViaLoadingBase.java` (1 call)

| Line | Call (orig -> new) | Argument(s) | Resolves to | Literal kind / result |
|---:|---|---|---|---|
| 127 | `ReflectionNameResolver.a(string)` -> `resolveClassName` | `string` parameter of `isString(String)`; only callers in `ViaLoadingBase` lines 171/179 pass `"com.viaversion.viarewind.api.ViaRewindPlatform"` and `"com.viaversion.viabackwards.api.ViaBackwardsPlatform"`. | `Class.forName(...)` existence check for the ViaRewind / ViaBackwards platform class. | Already-readable Java class names; table miss -> unchanged. |

### `client/util/DirectMemoryAccess.java` (3 calls)

| Line | Call (orig -> new) | Argument(s) | Resolves to | Literal kind / result |
|---:|---|---|---|---|
| 50 | `ReflectionNameResolver.a(stringArray[0])` -> `resolveClassName` | From static arrays: `"sun.misc.SharedSecrets"`, `"jdk.internal.misc.SharedSecrets"`, `"sun.misc.VM"`, `"jdk.internal.misc.VM"`. | `Class.forName(...)` of the JDK access class. | Already-readable JDK class names; table miss -> unchanged. |
| 53 | `ReflectionNameResolver.b(stringArray[1], clazz2, classArray)` -> `resolveMethodName` | `clazz2` is the class loaded at line 50; `classArray` empty. `stringArray[1]` is `"getJavaNioAccess"` (SharedSecrets) or `"maxDirectMemory"` (VM). | Method `SharedSecrets.getJavaNioAccess()` / `VM.maxDirectMemory()`. | Already-readable JDK method names; table miss (built key and hierarchy) -> unchanged. |
| 61 | `ReflectionNameResolver.b(string, clazz3, classArray2)` -> `resolveMethodName` | Loop over remaining array elements, i.e. `"getDirectBufferPool"`, then `"getMemoryUsed"`; `clazz3 = object.getClass()` (JDK JavaNioAccess impl, then BufferPool impl); empty params. | Methods `getDirectBufferPool()` and `getMemoryUsed()`. | Already-readable JDK method names; table miss -> unchanged. |

### `client/util/FieldAccessUtil.java` (2 calls)

| Line | Call (orig -> new) | Argument(s) | Resolves to | Literal kind / result |
|---:|---|---|---|---|
| 17 | `ReflectionNameResolver.a(string)` -> `resolveClassName` | Constructor arg; only callers `AltService.java:14,15`: `"com.mojang.authlib.yggdrasil.YggdrasilUserAuthentication"`, `"com.mojang.authlib.yggdrasil.YggdrasilMinecraftSessionService"`. | `Class.forName(...)` of the authlib class. | Already-readable authlib class names; table miss -> unchanged. |
| 26 | `ReflectionNameResolver.c(clazz, string)` -> `resolveFieldName` | `string` parameter of `update(String,Object)`; callers in `AltService.java:50-54,80`: `"BASE_URL"`, `"JOIN_URL"`, `"CHECK_URL"`, `"WHITELISTED_DOMAINS"`, plus lambda map keys `"ROUTE_AUTHENTICATE"`, `"ROUTE_INVALIDATE"`, `"ROUTE_REFRESH"`, `"ROUTE_VALIDATE"`, `"ROUTE_SIGNOUT"`. | Reflective declared field lookup on `YggdrasilUserAuthentication`/`YggdrasilMinecraftSessionService` (authlib URL/domain fields). | Already-readable authlib field names; table miss -> unchanged. |

### `exhibition/management/ModuleManager.java` (1 call)

| Line | Call (orig -> new) | Argument(s) | Resolves to | Literal kind / result |
|---:|---|---|---|---|
| 659 | `ReflectionNameResolver.a(string)` -> `resolveClassName` | `string` is computed at line 657 from `jarEntry.getName()` (plugin jar class name, dots); not statically decodable. | `URLClassLoader.loadClass(...)` for each non-inner class in a plugin jar. | Runtime-derived already-readable plugin class name; resolver table has no custom/plugin class names -> normally returned unchanged. |

### `exhibition/util/security/RuntimeVerification.java` (1 call)

| Line | Call (orig -> new) | Argument(s) | Resolves to | Literal kind / result |
|---:|---|---|---|---|
| 89 | `ReflectionNameResolver.b("getInputArguments", clazz2, classArray)` -> `resolveMethodName` | Literal `"getInputArguments"`; `clazz2 = object7.getClass()` where `object7 = ManagementFactory.getRuntimeMXBean()`; `classArray` empty. | Method `getInputArguments()` on the runtime MXBean implementation (hierarchy includes `java.lang.management.RuntimeMXBean`). | Already-readable JDK method name; table miss -> unchanged. |

### `exhibition/util/security/SSLConnector.java` (17 calls)

All 17 calls are `ReflectionNameResolver.b(String, Class, Class[])` -> `resolveMethodName` with already-readable JDK method-name literals. The class argument is `java.lang.Class` for `java.lang.StringBuilder`, `javax.net.ssl.HttpsURLConnection`, `java.io.DataOutputStream`, and the `Class[]` holds the parameter types; table lookup misses (including hierarchy walk) and returns the literal unchanged.

| Line | Literal method name | Class arg + param types | Resolves to (declaring JDK class) | Literal kind / result |
|---:|---|---|---|---|
| 49 | `"connect"` | `HttpsURLConnection`, no params | `URLConnection.connect()` (invoked on HttpsURLConnection obj `var0`) | readable; unchanged |
| 53 | `"getURL"` | `HttpsURLConnection`, no params | `URLConnection.getURL()` | readable; unchanged |
| 66 | `"getResponseCode"` | `HttpsURLConnection`, no params | `HttpURLConnection.getResponseCode()` | readable; unchanged |
| 69 | `"getInputStream"` | `HttpsURLConnection`, no params | `URLConnection.getInputStream()` | readable; unchanged |
| 73 | `"getErrorStream"` | `HttpsURLConnection`, no params | `HttpURLConnection.getErrorStream()` | readable; unchanged |
| 83 | `"append"` | `StringBuilder`, `[String.class]` | `StringBuilder.append(String)` | readable; unchanged |
| 100 | `"getResponseCode"` | `HttpsURLConnection`, no params | `HttpURLConnection.getResponseCode()` (fallback block) | readable; unchanged |
| 103 | `"getInputStream"` | `HttpsURLConnection`, no params | `URLConnection.getInputStream()` (fallback) | readable; unchanged |
| 107 | `"getErrorStream"` | `HttpsURLConnection`, no params | `HttpURLConnection.getErrorStream()` (fallback) | readable; unchanged |
| 117 | `"append"` | `StringBuilder`, `[String.class]` | `StringBuilder.append(String)` (fallback) | readable; unchanged |
| 222 | `"setRequestMethod"` | `HttpsURLConnection`, `[String.class]` | `HttpURLConnection.setRequestMethod(String)` | readable; unchanged |
| 228 | `"setRequestProperty"` | `HttpsURLConnection`, `[String.class, String.class]` | `URLConnection.setRequestProperty(String,String)` | readable; unchanged |
| 235 | `"setDoInput"` | `HttpsURLConnection`, `[Boolean.TYPE]` | `URLConnection.setDoInput(boolean)` | readable; unchanged |
| 238 | `"setDoOutput"` | `HttpsURLConnection`, `[Boolean.TYPE]` | `URLConnection.setDoOutput(boolean)` | readable; unchanged |
| 244 | `"getOutputStream"` | `HttpsURLConnection`, no params | `URLConnection.getOutputStream()` | readable; unchanged |
| 251 | `"close"` | `DataOutputStream`, no params | `FilterOutputStream/OutputStream.close()` | readable; unchanged |
| 261 | `"getResponseCode"` | `HttpsURLConnection`, no params | `HttpURLConnection.getResponseCode()` | readable; unchanged |

Note: other `Class.forName` literals in these files (e.g. `"rF"`, `"t3"`, `"java.net.URL"`) are direct reflection/string calls that do **not** go through `ReflectionNameResolver` and are outside this report's scope.
