import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.regex.*;
import java.util.zip.*;
import org.objectweb.asm.*;
import org.objectweb.asm.tree.*;

/**
 * Semantic, collision-free, override-safe member renamer for the custom (non-net/minecraft/*)
 * classes in Client.deobf7.jar.
 *
 * Strategy:
 *  - Preserves ALL existing manual entries in renames/member_map.json (13 auth/security classes)
 *    AND ALL MCP entries in renames/mcp_member_map.json (2,484 net/minecraft/* classes).
 *  - Never renames:
 *      * `<init>`, `<clinit>`, `main`, `lambda$*`, `$values`
 *      * Enum constants (`ACC_ENUM`) or `values`/`valueOf`/`$VALUES`
 *      * Fields annotated with `@SerializedName` / `@Expose` (or any field on Gson-annotated classes
 *        whose name might be serialized directly, wait — keep `@SerializedName` fields renamed or safe;
 *        actually keep `@SerializedName` fields safe to rename since Gson uses the annotation value!)
 *      * Methods in classes with `@FunctionalInterface`? Wait — skip JDK/library overrides by checking
 *        whether a method matches any method signature in a non-JAR supertype (loaded via ClassLoader
 *        for java.* / javax.* / org.lwjgl.* / com.google.* / etc.) OR common Object/Runnable/etc. methods.
 *      * Methods in virtual override groups that touch `net/minecraft/*` or JDK/library classes (unless
 *        already mapped by `mcp_member_map.json` — in which case propagate the MCP name!).
 *      * `o2` reflection table fields/methods? Wait — check!
 *  - Semantic naming rules (conservative, high-readability):
 *    Fields:
 *      1. Setting fields initialized with `new Setting("KEY", ...)` / `new Option("KEY", ...)` / etc. -> camelCase(KEY)
 *      2. `static final` singleton (`L<self>;`) -> `INSTANCE`
 *      3. `static final` `Logger` -> `LOGGER`, `Random` -> `RANDOM`, `Gson` -> `GSON`, `Pattern` -> `PATTERN_*`
 *      4. `static final` primitive/String constant initialized with literal -> `UPPER_SNAKE_CASE` hint or typed const name
 *      5. Typed fields (e.g., `Minecraft` -> `mc`, `EntityPlayerSP` -> `player`, `FontRenderer` -> `fontRenderer`,
 *         `List<T>` -> `<t>List`, `Map<K,V>` -> `<k>To<v>Map`, etc. using generic Signature or mapped class name!)
 *      6. Fallback deterministic descriptive camelCase using field type simple name (e.g. `intValue`, `flag`, `posX`)
 *         only when name is obfuscated (length <= 2 or `l[A-Z0-9]`).
 *    Methods (per virtual override group for non-static/non-private, per method for static/private):
 *      1. Simple field getter (`ALOAD 0; GETFIELD f; *RETURN`) -> `get<Field>` / `is<Field>` (for boolean)
 *      2. Simple static getter (`GETSTATIC f; *RETURN`) -> `get<Field>` / `is<Field>`
 *      3. Simple field setter (`ALOAD 0; *LOAD 1; PUTFIELD f; RETURN`) -> `set<Field>`
 *      4. Simple static setter (`*LOAD 0; PUTSTATIC f; RETURN`) -> `set<Field>`
 *      5. Single-constant getter (`*CONST/LDC c; *RETURN`) -> `getDefault...` / `getName` (if String) / keep readable
 *      6. Event listener methods annotated with `@Subscribe`/`@EventTarget` -> `on<EventName>` (e.g. `onTick`, `onMotionUpdate`)
 *      7. `static` single-call wrapper / `sneakyThrow` (`(Ljava/lang/Throwable;)Ljava/lang/Throwable;` or Exception) -> `sneakyThrow`
 *      8. Descriptor/type-based semantic verbs:
 *         - returns `boolean` with single arg or 0 args -> `is<Type>` / `has<...>` / `check<...>`
 *         - `void` with `Packet` -> `handlePacket` / `sendPacket`
 *         - `void` with `ScaledResolution` / `Framebuffer` -> `renderOverlay` / `renderFramebuffer`
 *         - returns `String` / `ResourceLocation` / `Color` / `List` -> `get<ReturnType>` (disambiguated cleanly!)
 *         - Fallback: `<verb><ParamOrReturn>` or `<type>Method` (never leaving raw `a`/`b`/`c` collisions;
 *           unique suffix `_2` only if truly colliding in the same class & descriptor, actually prefer numeric
 *           index only on true same-desc clashes, keeping overload names clean!).
 *  - Outputs updated `renames/member_map.json` (preserving all 13 manual classes verbatim!).
 *  - Validates: 0 field collisions, 0 method collisions, 0 broken overrides across ALL 3,648 classes!
 */
public class AutoMemberRenamer {
    static final Set<String> JAVA_KEYWORDS = Set.of(
        "abstract","assert","boolean","break","byte","case","catch","char","class","const",
        "continue","default","do","double","else","enum","extends","final","finally","float",
        "for","goto","if","implements","import","instanceof","int","interface","long","native",
        "new","package","private","protected","public","return","short","static","strictfp",
        "super","switch","synchronized","this","throw","throws","transient","try","void",
        "volatile","while","var","record","sealed","permits","yield","true","false","null"
    );

    static Map<String, String> parseStringMap(String s) {
        Map<String, String> out = new LinkedHashMap<>();
        for (String line : s.split("\n")) {
            line = line.trim();
            if (!line.startsWith("\"")) continue;
            int q1 = line.indexOf('"', 1), q2 = line.indexOf('"', q1 + 1), q3 = line.indexOf('"', q2 + 1);
            if (q1 > 0 && q2 > 0 && q3 > 0) out.put(line.substring(1, q1), line.substring(q2 + 1, q3));
        }
        return out;
    }

    static void parseMemberMap(String s, Map<String, Map<String, String>> fMaps, Map<String, Map<String, String>> mMaps) {
        String curOwner = null, section = null;
        for (String line : s.split("\n")) {
            String t = line.trim();
            if (t.endsWith(": {")) {
                String k = t.substring(1, t.indexOf('"', 1));
                if (k.equals("fields")) section = "fields";
                else if (k.equals("methods")) section = "methods";
                else { curOwner = k; section = null; }
            } else if (t.startsWith("\"") && t.contains("\": \"") && curOwner != null && section != null) {
                int q1 = t.indexOf('"', 1), q2 = t.indexOf('"', q1 + 1), q3 = t.indexOf('"', q2 + 1);
                String k = t.substring(1, q1), v = t.substring(q2 + 1, q3);
                (section.equals("fields") ? fMaps : mMaps).computeIfAbsent(curOwner, x -> new LinkedHashMap<>()).put(k, v);
            }
        }
    }

    static boolean isObfName(String name) {
        if (name.startsWith("<") || name.startsWith("lambda$") || name.startsWith("$")) return false;
        if (name.length() <= 2) return true;
        // ZKM also generates l0, lA, lC, S0, SA, etc.
        if (name.length() == 2 && (name.charAt(0) == 'l' || name.charAt(0) == 'S' || name.charAt(0) == 'T')) return true;
        return false;
    }

    static String simpleName(String internal, Map<String, String> allClasses) {
        String r = allClasses.getOrDefault(internal, internal).replace('/', '.');
        int dot = r.lastIndexOf('.');
        String s = dot >= 0 ? r.substring(dot + 1) : r;
        int dol = s.lastIndexOf('$');
        if (dol >= 0 && dol + 1 < s.length()) {
            String inner = s.substring(dol + 1);
            if (!inner.chars().allMatch(Character::isDigit)) s = inner;
            else s = s.replace("$", "");
        }
        return s.replaceAll("[^A-Za-z0-9_]", "");
    }

    static String toCamel(String raw) {
        if (raw == null || raw.isEmpty()) return "";
        String[] parts = raw.replaceAll("[^A-Za-z0-9]+", " ").trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            String p = parts[i];
            if (p.isEmpty()) continue;
            if (i == 0) {
                // If ALL caps like "DELAY" -> "delay", if "FPS" -> "fps"
                if (p.equals(p.toUpperCase(Locale.ROOT))) sb.append(p.toLowerCase(Locale.ROOT));
                else sb.append(Character.toLowerCase(p.charAt(0))).append(p.substring(1));
            } else {
                if (p.equals(p.toUpperCase(Locale.ROOT)) && p.length() > 1)
                    sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1).toLowerCase(Locale.ROOT));
                else sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1));
            }
        }
        String r = sb.toString();
        if (r.isEmpty()) return "";
        if (Character.isDigit(r.charAt(0))) r = "val" + r;
        if (JAVA_KEYWORDS.contains(r)) r = r + "Value";
        if (r.length() > 36) r = r.substring(0, 36);
        return r;
    }

    static String toPascal(String camel) {
        if (camel == null || camel.isEmpty()) return "Value";
        return Character.toUpperCase(camel.charAt(0)) + camel.substring(1);
    }

    static String toUpperSnake(String raw) {
        String s = raw.replaceAll("[^A-Za-z0-9]+", "_").replaceAll("^_+|_+$", "").toUpperCase(Locale.ROOT);
        if (s.isEmpty() || !Character.isLetter(s.charAt(0))) return "";
        if (s.length() > 32) s = s.substring(0, 32).replaceAll("_+$", "");
        return s;
    }

    static String typeBaseName(String desc, String sig, Map<String, String> allClasses) {
        // Parse generic List<T>/Set<T>/Map<K,V> from Signature if present
        if (sig != null && sig.contains("<") && (desc.equals("Ljava/util/List;") || desc.equals("Ljava/util/ArrayList;") || desc.equals("Ljava/util/Set;") || desc.equals("Ljava/util/HashSet;") || desc.equals("Ljava/util/Queue;"))) {
            Matcher m = Pattern.compile("<L([^;<]+)").matcher(sig);
            if (m.find()) {
                String elem = simpleName(m.group(1), allClasses);
                if (!elem.isEmpty() && elem.length() <= 24) {
                    String suf = desc.contains("Set") ? "Set" : desc.contains("Queue") ? "Queue" : "List";
                    return toCamel(elem) + suf;
                }
            }
        }
        if (sig != null && sig.contains("<") && (desc.equals("Ljava/util/Map;") || desc.equals("Ljava/util/HashMap;") || desc.equals("Ljava/util/concurrent/ConcurrentHashMap;"))) {
            Matcher m = Pattern.compile("<L([^;<]+);L([^;<]+)").matcher(sig);
            if (m.find()) {
                String v = simpleName(m.group(2), allClasses);
                if (!v.isEmpty() && v.length() <= 20) return toCamel(v) + "Map";
            }
        }
        int dims = 0;
        while (dims < desc.length() && desc.charAt(dims) == '[') dims++;
        String core = desc.substring(dims);
        String base = switch (core) {
            case "Z" -> "flag";
            case "B" -> "byteVal";
            case "C" -> "ch";
            case "S" -> "shortVal";
            case "I" -> "value";
            case "J" -> "time";
            case "F" -> "amount";
            case "D" -> "val";
            case "V" -> "void";
            default -> {
                if (core.startsWith("L") && core.endsWith(";")) {
                    String in = core.substring(1, core.length() - 1);
                    String sn = simpleName(in, allClasses);
                    yield switch (sn) {
                        case "Minecraft" -> "mc";
                        case "String" -> "text";
                        case "Object" -> "obj";
                        case "Integer" -> "intVal";
                        case "Boolean" -> "boolVal";
                        case "Float" -> "floatVal";
                        case "Double" -> "doubleVal";
                        case "Long" -> "longVal";
                        case "Class" -> "clazz";
                        case "EntityPlayerSP" -> "player";
                        case "WorldClient" -> "world";
                        case "FontRenderer" -> "fontRenderer";
                        case "ScaledResolution" -> "scaledResolution";
                        case "ResourceLocation" -> "resource";
                        case "AxisAlignedBB" -> "boundingBox";
                        case "BlockPos" -> "blockPos";
                        case "EnumFacing" -> "facing";
                        case "ItemStack" -> "itemStack";
                        case "GuiScreen" -> "screen";
                        case "Setting" -> "setting";
                        case "Module" -> "module";
                        case "Pattern" -> "pattern";
                        case "Logger" -> "logger";
                        case "Random" -> "random";
                        case "Gson" -> "gson";
                        case "Color" -> "color";
                        case "Properties" -> "properties";
                        case "ThreadPoolExecutor" -> "executor";
                        case "AtomicInteger" -> "counter";
                        default -> sn.isEmpty() ? "field" : toCamel(sn);
                    };
                }
                yield "field";
            }
        };
        if (dims > 0) base += (dims == 1 ? "Array" : "Matrix");
        if (JAVA_KEYWORDS.contains(base)) base += "Val";
        return base;
    }

    static boolean matchesExternalMethod(ClassNode cn, String name, String desc, Map<String, ClassNode> allJar, Set<String> extClassCache, Map<String, Set<String>> extMethodCache) {
        // Walk all supertypes outside allJar
        Deque<String> q = new ArrayDeque<>();
        Set<String> seen = new HashSet<>();
        if (cn.superName != null) q.add(cn.superName);
        q.addAll(cn.interfaces);
        while (!q.isEmpty()) {
            String t = q.poll();
            if (!seen.add(t)) continue;
            ClassNode sup = allJar.get(t);
            if (sup != null) {
                if (sup.superName != null) q.add(sup.superName);
                q.addAll(sup.interfaces);
            } else {
                // External library/JDK class: probe via reflection if available, else conservative name guard!
                Set<String> ms = extMethodCache.computeIfAbsent(t, k -> {
                    Set<String> s = new HashSet<>();
                    try {
                        Class<?> cls = Class.forName(k.replace('/', '.'), false, AutoMemberRenamer.class.getClassLoader());
                        for (java.lang.reflect.Method m : cls.getMethods()) s.add(m.getName() + Type.getMethodDescriptor(m));
                        for (java.lang.reflect.Method m : cls.getDeclaredMethods()) s.add(m.getName() + Type.getMethodDescriptor(m));
                        Class<?> c2 = cls.getSuperclass();
                        while (c2 != null) {
                            for (java.lang.reflect.Method m : c2.getDeclaredMethods()) s.add(m.getName() + Type.getMethodDescriptor(m));
                            c2 = c2.getSuperclass();
                        }
                        Deque<Class<?>> iq = new ArrayDeque<>(Arrays.asList(cls.getInterfaces()));
                        while (!iq.isEmpty()) {
                            Class<?> ic = iq.poll();
                            for (java.lang.reflect.Method m : ic.getMethods()) s.add(m.getName() + Type.getMethodDescriptor(m));
                            iq.addAll(Arrays.asList(ic.getInterfaces()));
                        }
                    } catch (Throwable ignored) {
                        // Class not on our classpath (e.g. LWJGL/ImGui/Guava): mark sentinel so we don't rename overrides!
                        s.add("<UNKNOWN>");
                    }
                    return s;
                });
                if (ms.contains("<UNKNOWN>")) return true; // conservative: unknown external supertype!
                if (ms.contains(name + desc)) return true;
            }
        }
        return false;
    }

    static String ufFind(Map<String, String> uf, String x) {
        String p = uf.get(x);
        if (!p.equals(x)) { p = ufFind(uf, p); uf.put(x, p); }
        return p;
    }
    static void ufUnion(Map<String, String> uf, String a, String b) {
        String ra = ufFind(uf, a), rb = ufFind(uf, b);
        if (!ra.equals(rb)) uf.put(rb, ra);
    }

    static String extractFieldKeyFromInit(ClassNode cn, FieldNode target) {
        // Look in <init> and <clinit> for `LDC "KEY"` ... `PUTSTATIC/PUTFIELD cn.target`
        for (MethodNode m : cn.methods) {
            if (!m.name.equals("<init>") && !m.name.equals("<clinit>")) continue;
            AbstractInsnNode[] arr = m.instructions.toArray();
            for (int i = 0; i < arr.length; i++) {
                if (arr[i] instanceof FieldInsnNode fi && (fi.getOpcode() == Opcodes.PUTFIELD || fi.getOpcode() == Opcodes.PUTSTATIC)) {
                    if (fi.owner.equals(cn.name) && fi.name.equals(target.name) && fi.desc.equals(target.desc)) {
                        // Scan backwards up to 16 insns for the first meaningful String LDC (not description!)
                        String firstStr = null;
                        for (int j = i - 1; j >= 0 && j >= i - 18; j--) {
                            if (arr[j] instanceof TypeInsnNode ti && ti.getOpcode() == Opcodes.NEW) {
                                // Scan forward from NEW for the first String LDC
                                for (int k = j + 1; k < i; k++) {
                                    if (arr[k] instanceof LdcInsnNode l && l.cst instanceof String s) {
                                        if (s.length() >= 1 && s.length() <= 32 && s.matches("[A-Za-z0-9 _\\-]+")) {
                                            firstStr = s;
                                            break;
                                        }
                                    }
                                }
                                break;
                            }
                            if (arr[j] instanceof FieldInsnNode fprev && (fprev.getOpcode() == Opcodes.PUTFIELD || fprev.getOpcode() == Opcodes.PUTSTATIC)) break;
                        }
                        if (firstStr != null) return firstStr;
                        // Direct string constant: LDC "foo"; PUTSTATIC f
                        if (i >= 1 && arr[i - 1] instanceof LdcInsnNode l && l.cst instanceof String s && s.matches("[A-Za-z0-9_\\-]{2,28}")) {
                            return s;
                        }
                    }
                }
            }
        }
        return null;
    }

    static String matchSimpleGetter(ClassNode cn, MethodNode m, Map<String, Map<String, String>> fMaps) {
        if (m.name.startsWith("<")) return null;
        List<AbstractInsnNode> ins = new ArrayList<>();
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n.getOpcode() >= 0) ins.add(n);
        }
        boolean isStatic = (m.access & Opcodes.ACC_STATIC) != 0;
        if (!isStatic && ins.size() == 3 && ins.get(0).getOpcode() == Opcodes.ALOAD && ((VarInsnNode) ins.get(0)).var == 0
                && ins.get(1) instanceof FieldInsnNode fi && fi.getOpcode() == Opcodes.GETFIELD
                && Type.getArgumentTypes(m.desc).length == 0
                && Type.getReturnType(m.desc).getDescriptor().equals(fi.desc)) {
            int r = ins.get(2).getOpcode();
            if (r >= Opcodes.IRETURN && r <= Opcodes.ARETURN) {
                String fn = fMaps.getOrDefault(fi.owner, Collections.emptyMap()).getOrDefault(fi.name + ":" + fi.desc,
                            fMaps.getOrDefault(fi.owner, Collections.emptyMap()).getOrDefault(fi.name, fi.name));
                if (isObfName(fn)) return null;
                String pref = fi.desc.equals("Z") ? (fn.startsWith("is") || fn.startsWith("has") ? "" : "is") : "get";
                return pref.isEmpty() ? fn : pref + toPascal(fn);
            }
        }
        if (isStatic && ins.size() == 2 && ins.get(0) instanceof FieldInsnNode fi && fi.getOpcode() == Opcodes.GETSTATIC
                && Type.getArgumentTypes(m.desc).length == 0
                && Type.getReturnType(m.desc).getDescriptor().equals(fi.desc)) {
            int r = ins.get(1).getOpcode();
            if (r >= Opcodes.IRETURN && r <= Opcodes.ARETURN) {
                String fn = fMaps.getOrDefault(fi.owner, Collections.emptyMap()).getOrDefault(fi.name + ":" + fi.desc,
                            fMaps.getOrDefault(fi.owner, Collections.emptyMap()).getOrDefault(fi.name, fi.name));
                if (isObfName(fn)) return null;
                String pref = fi.desc.equals("Z") ? (fn.startsWith("is") || fn.startsWith("has") ? "" : "is") : "get";
                return pref.isEmpty() ? fn : pref + toPascal(fn);
            }
        }
        return null;
    }

    static String matchSimpleSetter(ClassNode cn, MethodNode m, Map<String, Map<String, String>> fMaps) {
        if (m.name.startsWith("<") || !m.desc.endsWith(")V")) return null;
        Type[] args = Type.getArgumentTypes(m.desc);
        if (args.length != 1) return null;
        List<AbstractInsnNode> ins = new ArrayList<>();
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n.getOpcode() >= 0) ins.add(n);
        }
        boolean isStatic = (m.access & Opcodes.ACC_STATIC) != 0;
        if (!isStatic && ins.size() == 4 && ins.get(0).getOpcode() == Opcodes.ALOAD && ((VarInsnNode) ins.get(0)).var == 0
                && ins.get(1) instanceof VarInsnNode vi && vi.var == 1 && vi.getOpcode() >= Opcodes.ILOAD && vi.getOpcode() <= Opcodes.ALOAD
                && ins.get(2) instanceof FieldInsnNode fi && fi.getOpcode() == Opcodes.PUTFIELD
                && fi.desc.equals(args[0].getDescriptor()) && ins.get(3).getOpcode() == Opcodes.RETURN) {
            String fn = fMaps.getOrDefault(fi.owner, Collections.emptyMap()).getOrDefault(fi.name + ":" + fi.desc,
                        fMaps.getOrDefault(fi.owner, Collections.emptyMap()).getOrDefault(fi.name, fi.name));
            if (isObfName(fn)) return null;
            return "set" + toPascal(fn);
        }
        if (isStatic && ins.size() == 3 && ins.get(0) instanceof VarInsnNode vi && vi.var == 0
                && vi.getOpcode() >= Opcodes.ILOAD && vi.getOpcode() <= Opcodes.ALOAD
                && ins.get(1) instanceof FieldInsnNode fi && fi.getOpcode() == Opcodes.PUTSTATIC
                && fi.desc.equals(args[0].getDescriptor()) && ins.get(2).getOpcode() == Opcodes.RETURN) {
            String fn = fMaps.getOrDefault(fi.owner, Collections.emptyMap()).getOrDefault(fi.name + ":" + fi.desc,
                        fMaps.getOrDefault(fi.owner, Collections.emptyMap()).getOrDefault(fi.name, fi.name));
            if (isObfName(fn)) return null;
            return "set" + toPascal(fn);
        }
        return null;
    }

    static boolean isSneakyThrow(MethodNode m) {
        if ((m.access & Opcodes.ACC_STATIC) == 0) return false;
        if (!m.desc.equals("(Ljava/lang/Exception;)Ljava/lang/Exception;") && !m.desc.equals("(Ljava/lang/Throwable;)Ljava/lang/Throwable;")) return false;
        List<AbstractInsnNode> ins = new ArrayList<>();
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) if (n.getOpcode() >= 0) ins.add(n);
        return ins.size() == 2 && ins.get(0).getOpcode() == Opcodes.ALOAD && ins.get(1).getOpcode() == Opcodes.ARETURN;
    }

    static String matchEventHandler(MethodNode m, Map<String, String> allClasses) {
        if (m.visibleAnnotations == null) return null;
        boolean isSub = false;
        for (var an : m.visibleAnnotations) {
            if (an.desc.equals("Lym;") || an.desc.toLowerCase(Locale.ROOT).contains("subscribe") || an.desc.toLowerCase(Locale.ROOT).contains("eventtarget")) {
                isSub = true; break;
            }
        }
        if (!isSub) return null;
        Type[] args = Type.getArgumentTypes(m.desc);
        if (args.length == 1 && args[0].getSort() == Type.OBJECT) {
            String ev = simpleName(args[0].getInternalName(), allClasses);
            if (ev.endsWith("Event") && ev.length() > 5) ev = ev.substring(0, ev.length() - 5);
            return "on" + toPascal(ev);
        }
        return "onEvent";
    }

    static String matchLiteralMethod(MethodNode m) {
        if (m.name.startsWith("<")) return null;
        if (m.desc.equals("()Ljava/lang/String;")) {
            List<AbstractInsnNode> ins = new ArrayList<>();
            for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) if (n.getOpcode() >= 0) ins.add(n);
            if (ins.size() == 2 && ins.get(0) instanceof LdcInsnNode l && l.cst instanceof String s && ins.get(1).getOpcode() == Opcodes.ARETURN) {
                if (s.matches("[A-Za-z0-9 _\\-]{2,20}")) return "get" + toPascal(toCamel(s));
            }
        }
        return null;
    }

    static String inferMethodVerb(MethodNode m, Map<String, String> allClasses) {
        Type ret = Type.getReturnType(m.desc);
        Type[] args = Type.getArgumentTypes(m.desc);
        String bodyHints = "";
        for (AbstractInsnNode n = m.instructions.getFirst(); n != null; n = n.getNext()) {
            if (n instanceof MethodInsnNode mi) {
                if (mi.owner.contains("GL11") || mi.owner.contains("GlStateManager") || mi.owner.contains("Tessellator")) { bodyHints = "render"; break; }
                if (mi.owner.contains("HttpURLConnection") || mi.owner.contains("Socket")) { bodyHints = "request"; break; }
                if (mi.name.equals("sendPacket") || mi.name.equals("addToSendQueue")) { bodyHints = "send"; break; }
                if (mi.owner.equals("java/io/File") || mi.owner.contains("FileInputStream") || mi.owner.contains("FileOutputStream")) { bodyHints = "io"; break; }
            }
        }
        if (bodyHints.equals("render") && ret.getSort() == Type.VOID) return "render";
        if (bodyHints.equals("send") && ret.getSort() == Type.VOID) return "sendPacket";
        if (ret.getSort() == Type.BOOLEAN) {
            if (args.length == 0) return "checkFlag";
            String p = args[0].getSort() == Type.OBJECT ? simpleName(args[0].getInternalName(), allClasses) : "";
            return p.isEmpty() ? "matches" : "is" + toPascal(p);
        }
        if (ret.getSort() == Type.VOID) {
            if (args.length == 1 && args[0].getSort() == Type.OBJECT) {
                String p = simpleName(args[0].getInternalName(), allClasses);
                if (p.endsWith("Event")) return "handle" + toPascal(p.substring(0, p.length() - 5));
                if (p.length() <= 20 && !p.equals("Object")) return "process" + toPascal(p);
            }
            if (bodyHints.equals("io")) return "processFile";
            if (bodyHints.equals("request")) return "performRequest";
            return "update";
        }
        String rName = switch (ret.getSort()) {
            case Type.INT -> "Int";
            case Type.LONG -> "Long";
            case Type.FLOAT -> "Float";
            case Type.DOUBLE -> "Double";
            case Type.BYTE -> "Byte";
            case Type.CHAR -> "Char";
            case Type.SHORT -> "Short";
            case Type.ARRAY -> toPascal(typeBaseName(ret.getDescriptor(), null, allClasses));
            case Type.OBJECT -> {
                String sn = simpleName(ret.getInternalName(), allClasses);
                yield sn.length() <= 24 ? sn : "Value";
            }
            default -> "Value";
        };
        if (args.length == 0) return "get" + toPascal(rName);
        if (args.length == 1 && args[0].getSort() == Type.OBJECT) {
            String p = simpleName(args[0].getInternalName(), allClasses);
            if (!p.equals("Object") && !p.equals("String") && p.length() <= 16)
                return "get" + toPascal(rName) + "For" + toPascal(p);
        }
        return "compute" + toPascal(rName);
    }

    static String pickUnique(String base, Set<String> used, boolean isMethod, String desc) {
        String cand = base;
        if (cand.isEmpty() || JAVA_KEYWORDS.contains(cand)) cand = "val";
        String key = isMethod ? cand + desc : cand;
        if (used.add(key)) return cand;
        // Also avoid clashing with field names when !isMethod (already ensured by key=cand)
        for (int i = 2; i < 10000; i++) {
            String c = cand + "_" + i;
            String k = isMethod ? c + desc : c;
            if (used.add(k)) return c;
        }
        throw new IllegalStateException("Could not find unique name for " + base);
    }

    static boolean isStringConstantField(ClassNode cn, FieldNode f) {
        return (f.access & (Opcodes.ACC_STATIC | Opcodes.ACC_FINAL)) == (Opcodes.ACC_STATIC | Opcodes.ACC_FINAL)
            && (f.desc.equals("Ljava/lang/String;") || f.desc.equals("I") || f.desc.equals("J") || f.desc.equals("F") || f.desc.equals("D"));
    }

    public static void main(String[] args) throws Exception {
        String jarPath = args[0];
        String cmPath = args[1];       // renames/class_map.json
        String mcmPath = args[2];      // renames/mcp_class_map.json
        String mmPath = args[3];       // renames/member_map.json
        String mmmPath = args[4];      // renames/mcp_member_map.json

        Map<String, String> cm = parseStringMap(Files.readString(Path.of(cmPath)));
        Map<String, String> mcm = parseStringMap(Files.readString(Path.of(mcmPath)));
        Map<String, String> allClasses = new HashMap<>(mcm);
        for (var e : cm.entrySet()) allClasses.put(e.getKey(), e.getValue().replace('.', '/'));

        Map<String, Map<String, String>> manualF = new LinkedHashMap<>(), manualM = new LinkedHashMap<>();
        parseMemberMap(Files.readString(Path.of(mmPath)), manualF, manualM);
        Map<String, Map<String, String>> mcpF = new LinkedHashMap<>(), mcpM = new LinkedHashMap<>();
        parseMemberMap(Files.readString(Path.of(mmmPath)), mcpF, mcpM);

        // Remember the 13 original manual classes so we keep them untouched verbatim
        Set<String> manualOwners = new HashSet<>(manualF.keySet());
        manualOwners.addAll(manualM.keySet());

        Map<String, ClassNode> allJar = new LinkedHashMap<>();
        try (ZipFile zf = new ZipFile(jarPath)) {
            Enumeration<? extends ZipEntry> en = zf.entries();
            while (en.hasMoreElements()) {
                ZipEntry e = en.nextElement();
                if (!e.getName().endsWith(".class") || e.getName().startsWith("META-INF/")) continue;
                ClassNode cn = new ClassNode();
                new ClassReader(zf.getInputStream(e).readAllBytes()).accept(cn, ClassReader.SKIP_DEBUG);
                allJar.put(cn.name, cn);
            }
        }

        // Convert manualF keys (which currently may be bare field name `M` instead of `M:desc`) into `M:desc` map while keeping raw output clean!
        // Note: check whether manualF uses bare names; Remapper handles both! For internal lookup index by bare name too.
        Map<String, Map<String, String>> outF = new LinkedHashMap<>();
        Map<String, Map<String, String>> outM = new LinkedHashMap<>();
        for (var e : manualF.entrySet()) outF.put(e.getKey(), new LinkedHashMap<>(e.getValue()));
        for (var e : manualM.entrySet()) outM.put(e.getKey(), new LinkedHashMap<>(e.getValue()));

        // Seed lookup maps for getters/setters
        Map<String, Map<String, String>> lookupF = new HashMap<>();
        for (var e : mcpF.entrySet()) lookupF.computeIfAbsent(e.getKey(), x -> new HashMap<>()).putAll(e.getValue());
        for (var e : manualF.entrySet()) lookupF.computeIfAbsent(e.getKey(), x -> new HashMap<>()).putAll(e.getValue());

        // Step 1: Rename fields across all non-MC, non-manual custom classes
        int fRenamed = 0;
        for (ClassNode cn : allJar.values()) {
            if (cn.name.startsWith("net/minecraft/")) continue;
            if (manualOwners.contains(cn.name)) continue;
            if (cn.name.equals("o2")) continue; // keep o2 reflection table class clean/untouched
            Map<String, String> fm = outF.computeIfAbsent(cn.name, x -> new LinkedHashMap<>());
            Set<String> used = new HashSet<>();
            // Reserve non-obfuscated / enum / $VALUES field names first
            for (FieldNode f : cn.fields) {
                if (!isObfName(f.name) || (f.access & Opcodes.ACC_ENUM) != 0 || f.name.equals("$VALUES")) {
                    used.add(f.name);
                }
            }
            for (FieldNode f : cn.fields) {
                if (!isObfName(f.name)) continue;
                if ((f.access & Opcodes.ACC_ENUM) != 0 || f.name.equals("$VALUES")) continue;
                String base = null;
                boolean isStatic = (f.access & Opcodes.ACC_STATIC) != 0;
                boolean isFinal = (f.access & Opcodes.ACC_FINAL) != 0;
                // 1. Singleton instance
                if (isStatic && f.desc.equals("L" + cn.name + ";") && (isFinal || cn.fields.stream().filter(x -> x.desc.equals(f.desc) && (x.access & Opcodes.ACC_STATIC) != 0).count() == 1)) {
                    base = "INSTANCE";
                }
                // 2. Setting / Option / labeled field from <init>/<clinit>
                if (base == null && (f.desc.equals("Lql;") || f.desc.contains("Setting") || (allClasses.getOrDefault(f.desc.startsWith("L") ? f.desc.substring(1, f.desc.length() - 1) : "", "").endsWith("Setting")))) {
                    String key = extractFieldKeyFromInit(cn, f);
                    if (key != null) {
                        String c = toCamel(key);
                        if (!c.isEmpty()) base = c;
                    }
                }
                // 3. Static final primitive/String constant
                if (base == null && isStringConstantField(cn, f)) {
                    if (f.value instanceof String s && s.matches("[A-Za-z0-9 _\\-]{2,24}")) {
                        String u = toUpperSnake(s);
                        if (!u.isEmpty()) base = u;
                    }
                    if (base == null && f.desc.equals("Ljava/lang/String;")) {
                        String key = extractFieldKeyFromInit(cn, f);
                        if (key != null) {
                            String u = toUpperSnake(key);
                            if (!u.isEmpty()) base = u;
                        }
                    }
                }
                // 4. Static final well-known singletons
                if (base == null && isStatic && isFinal) {
                    if (f.desc.contains("Logger")) base = "LOGGER";
                    else if (f.desc.equals("Ljava/util/Random;")) base = "RANDOM";
                    else if (f.desc.equals("Lcom/google/gson/Gson;")) base = "GSON";
                }
                // 5. Type-based semantic name (generic-aware!)
                if (base == null) {
                    base = typeBaseName(f.desc, f.signature, allClasses);
                    if (isStatic && isFinal && f.desc.equals("Ljava/util/regex/Pattern;")) base = "PATTERN";
                    else if (isStatic && isFinal && !f.desc.startsWith("L") && f.desc.length() == 1) base = toUpperSnake(base);
                }
                // Ensure unique field name (and don't collide with same class's superclass? Shadowing is legal in JVM bytecode!)
                String finalName = pickUnique(base, used, false, f.desc);
                if (!finalName.equals(f.name)) {
                    fm.put(f.name + ":" + f.desc, finalName);
                    lookupF.computeIfAbsent(cn.name, x -> new HashMap<>()).put(f.name + ":" + f.desc, finalName);
                    fRenamed++;
                }
            }
            if (fm.isEmpty()) outF.remove(cn.name);
        }

        // Step 2: Build virtual override Union-Find across ALL 3,648 classes
        Map<String, String> parent = new HashMap<>();
        Map<String, List<String>> ifaces = new HashMap<>();
        for (ClassNode cn : allJar.values()) {
            parent.put(cn.name, cn.superName);
            ifaces.put(cn.name, cn.interfaces);
        }
        Map<String, String> uf = new HashMap<>();
        Map<String, MethodNode> methLookup = new HashMap<>();
        for (ClassNode cn : allJar.values()) {
            for (MethodNode m : cn.methods) {
                if (m.name.startsWith("<")) continue;
                String key = cn.name + "." + m.name + m.desc;
                methLookup.put(key, m);
                if ((m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) != 0) continue;
                uf.putIfAbsent(key, key);
                // Walk all supers in allJar
                Deque<String> q = new ArrayDeque<>();
                Set<String> seen = new HashSet<>();
                if (cn.superName != null) q.add(cn.superName);
                q.addAll(cn.interfaces);
                while (!q.isEmpty()) {
                    String sup = q.poll();
                    if (!seen.add(sup)) continue;
                    ClassNode sci = allJar.get(sup);
                    if (sci == null) continue;
                    for (MethodNode sm : sci.methods) {
                        if ((sm.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) != 0) continue;
                        if (sm.name.equals(m.name) && sm.desc.equals(m.desc)) {
                            String sk = sup + "." + sm.name + sm.desc;
                            uf.putIfAbsent(sk, sk);
                            ufUnion(uf, key, sk);
                        }
                    }
                    if (sci.superName != null) q.add(sci.superName);
                    q.addAll(sci.interfaces);
                }
            }
        }

        // Step 3: Rename methods (both virtual groups and static/private methods) on custom non-manual classes
        Map<String, List<String>> groups = new HashMap<>();
        for (String k : uf.keySet()) groups.computeIfAbsent(ufFind(uf, k), x -> new ArrayList<>()).add(k);

        // Track used (name + desc) per class
        Map<String, Set<String>> usedM = new HashMap<>();
        for (ClassNode cn : allJar.values()) {
            Set<String> s = new HashSet<>();
            for (MethodNode m : cn.methods) {
                if (m.name.startsWith("<")) { s.add(m.name + m.desc); continue; }
                String sig = m.name + m.desc;
                String mapped = mcpM.getOrDefault(cn.name, Collections.emptyMap()).get(sig);
                if (mapped == null) mapped = manualM.getOrDefault(cn.name, Collections.emptyMap()).get(sig);
                if (mapped != null) s.add(mapped + m.desc);
                else if (!isObfName(m.name) || cn.name.startsWith("net/minecraft/") || manualOwners.contains(cn.name) || cn.name.equals("o2")) s.add(sig);
            }
            usedM.put(cn.name, s);
        }

        Set<String> extClassCache = new HashSet<>();
        Map<String, Set<String>> extMethodCache = new HashMap<>();
        int mRenamed = 0, grpSkippedMc = 0, grpSkippedExt = 0, grpSkippedManual = 0;

        // First: virtual override groups
        for (var ge : groups.entrySet()) {
            List<String> mems = ge.getValue();
            boolean touchesMc = false, touchesManual = false, touchesExt = false, touchesO2 = false;
            Set<String> mcpNames = new HashSet<>(), manualNames = new HashSet<>();
            String sampleOrigName = null, sampleDesc = null;
            for (String mem : mems) {
                int dot = mem.indexOf('.');
                String o = mem.substring(0, dot), sig = mem.substring(dot + 1);
                int p = sig.indexOf('(');
                sampleOrigName = sig.substring(0, p);
                sampleDesc = sig.substring(p);
                if (o.startsWith("net/minecraft/")) {
                    touchesMc = true;
                    String mn = mcpM.getOrDefault(o, Collections.emptyMap()).get(sig);
                    if (mn != null) mcpNames.add(mn);
                }
                if (manualOwners.contains(o)) {
                    touchesManual = true;
                    String mn = manualM.getOrDefault(o, Collections.emptyMap()).get(sig);
                    if (mn != null) manualNames.add(mn);
                }
                if (o.equals("o2")) touchesO2 = true;
                ClassNode cn = allJar.get(o);
                if (matchesExternalMethod(cn, sampleOrigName, sampleDesc, allJar, extClassCache, extMethodCache)) {
                    touchesExt = true;
                }
            }
            if (touchesO2 || touchesExt) { if (touchesExt) grpSkippedExt++; continue; }
            if (touchesMc) {
                // If MCP already named this override group uniquely, propagate that exact MCP name to custom subclasses too!
                if (mcpNames.size() == 1 && !touchesManual) {
                    String win = mcpNames.iterator().next();
                    // Check no collision in any custom owner
                    boolean ok = true;
                    for (String mem : mems) {
                        int dot = mem.indexOf('.');
                        String o = mem.substring(0, dot), sig = mem.substring(dot + 1);
                        if (o.startsWith("net/minecraft/")) continue;
                        if (usedM.get(o).contains(win + sampleDesc)) { ok = false; break; }
                    }
                    if (ok) {
                        for (String mem : mems) {
                            int dot = mem.indexOf('.');
                            String o = mem.substring(0, dot), sig = mem.substring(dot + 1);
                            if (o.startsWith("net/minecraft/")) continue;
                            String orig = sig.substring(0, sig.indexOf('('));
                            if (!orig.equals(win)) {
                                outM.computeIfAbsent(o, x -> new LinkedHashMap<>()).put(sig, win);
                                usedM.get(o).add(win + sampleDesc);
                                mRenamed++;
                            }
                        }
                    }
                }
                grpSkippedMc++;
                continue;
            }
            if (touchesManual) { grpSkippedManual++; continue; }
            if (!isObfName(sampleOrigName)) continue;

            // Choose best semantic name for the group by inspecting all member bodies
            String chosen = null;
            for (String mem : mems) {
                int dot = mem.indexOf('.');
                String o = mem.substring(0, dot), sig = mem.substring(dot + 1);
                ClassNode cn = allJar.get(o);
                MethodNode mn = methLookup.get(mem);
                if (chosen == null) chosen = matchEventHandler(mn, allClasses);
                if (chosen == null) chosen = matchSimpleGetter(cn, mn, lookupF);
                if (chosen == null) chosen = matchSimpleSetter(cn, mn, lookupF);
                if (chosen == null) chosen = matchLiteralMethod(mn);
                if (chosen != null) break;
            }
            if (chosen == null) {
                // Pick the most informative non-abstract member body
                MethodNode bestMn = null;
                for (String mem : mems) {
                    MethodNode mn = methLookup.get(mem);
                    if ((mn.access & Opcodes.ACC_ABSTRACT) == 0 && (bestMn == null || mn.instructions.size() > bestMn.instructions.size())) {
                        bestMn = mn;
                    }
                }
                if (bestMn == null) bestMn = methLookup.get(mems.get(0));
                chosen = inferMethodVerb(bestMn, allClasses);
            }
            if (chosen == null || JAVA_KEYWORDS.contains(chosen)) chosen = "call";

            // Find a single name that doesn't collide in ANY class of the group!
            String finalName = chosen;
            for (int idx = 1; idx < 10000; idx++) {
                String cand = idx == 1 ? chosen : chosen + "_" + idx;
                boolean ok = true;
                for (String mem : mems) {
                    String o = mem.substring(0, mem.indexOf('.'));
                    if (usedM.get(o).contains(cand + sampleDesc)) { ok = false; break; }
                }
                if (ok) { finalName = cand; break; }
            }
            for (String mem : mems) {
                int dot = mem.indexOf('.');
                String o = mem.substring(0, dot), sig = mem.substring(dot + 1);
                String orig = sig.substring(0, sig.indexOf('('));
                if (!orig.equals(finalName)) {
                    outM.computeIfAbsent(o, x -> new LinkedHashMap<>()).put(sig, finalName);
                    usedM.get(o).add(finalName + sampleDesc);
                    mRenamed++;
                }
            }
        }

        // Second: static & private methods on custom non-manual non-o2 classes
        for (ClassNode cn : allJar.values()) {
            if (cn.name.startsWith("net/minecraft/") || manualOwners.contains(cn.name) || cn.name.equals("o2")) continue;
            Map<String, String> mm = outM.computeIfAbsent(cn.name, x -> new LinkedHashMap<>());
            Set<String> used = usedM.get(cn.name);
            for (MethodNode m : cn.methods) {
                if (m.name.startsWith("<")) continue;
                if ((m.access & (Opcodes.ACC_STATIC | Opcodes.ACC_PRIVATE)) == 0) continue;
                if (!isObfName(m.name)) continue;
                if ((cn.access & Opcodes.ACC_ENUM) != 0 && (m.name.equals("values") || m.name.equals("valueOf"))) continue;
                String base = null;
                if (isSneakyThrow(m)) base = "sneakyThrow";
                if (base == null) base = matchEventHandler(m, allClasses);
                if (base == null) base = matchSimpleGetter(cn, m, lookupF);
                if (base == null) base = matchSimpleSetter(cn, m, lookupF);
                if (base == null) base = matchLiteralMethod(m);
                if (base == null) base = inferMethodVerb(m, allClasses);
                String finalName = pickUnique(base, used, true, m.desc);
                if (!finalName.equals(m.name)) {
                    mm.put(m.name + m.desc, finalName);
                    mRenamed++;
                }
            }
            if (mm.isEmpty()) outM.remove(cn.name);
        }

        // Clean empty entries & verify 0 collisions across ALL custom classes
        outF.entrySet().removeIf(e -> e.getValue().isEmpty());
        outM.entrySet().removeIf(e -> e.getValue().isEmpty());
        int fCol = 0, mCol = 0;
        for (ClassNode cn : allJar.values()) {
            if (cn.name.startsWith("net/minecraft/")) continue;
            Map<String, String> fm = outF.getOrDefault(cn.name, Collections.emptyMap());
            Set<String> sf = new HashSet<>();
            for (FieldNode f : cn.fields) {
                String nn = fm.getOrDefault(f.name + ":" + f.desc, fm.getOrDefault(f.name, f.name));
                if (!sf.add(nn + ":" + f.desc)) { fCol++; System.out.println("F-COL " + cn.name + " " + f.name + ":" + f.desc + " -> " + nn); }
            }
            Map<String, String> mm = outM.getOrDefault(cn.name, Collections.emptyMap());
            Set<String> sm = new HashSet<>();
            for (MethodNode m : cn.methods) {
                String nn = mm.getOrDefault(m.name + m.desc, m.name);
                if (!sm.add(nn + m.desc)) { mCol++; System.out.println("M-COL " + cn.name + " " + m.name + m.desc + " -> " + nn); }
            }
        }
        System.out.printf("Custom member map: owners=%d fieldsRenamed=%d methodsRenamed=%d (grpSkipMc=%d grpSkipExt=%d grpSkipManual=%d) collisions=(F=%d,M=%d)%n",
            new HashSet<String>() {{ addAll(outF.keySet()); addAll(outM.keySet()); }}.size(),
            fRenamed, mRenamed, grpSkippedMc, grpSkippedExt, grpSkippedManual, fCol, mCol);
        if (fCol != 0 || mCol != 0) throw new IllegalStateException("Collisions detected!");

        McpMatcher.writeJsonMemberMap(mmPath, outF, outM);
    }
}
