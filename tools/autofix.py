#!/usr/bin/env python3
import os, re, sys, subprocess, json, collections, zipfile

ROOT = os.path.join(os.environ["USERPROFILE"], "Documents", "Default Project", "via-release-crack")
TMP = os.path.join(os.environ["TEMP"], "opencode", "via-crack")
SRC = os.path.join(ROOT, "readable-src")
ERR = os.path.join(TMP, "compile_run", "err.txt")
JAVAP = r"C:\Program Files\Java\jdk-17\bin\javap.exe"
JAR = os.path.join(ROOT, "Client.readable.jar")

RUNTIME = r'''package client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Helper inserted by the decompilation cleanup pass to make raw/array loops compile. */
public final class DecompilerRuntime {
    private DecompilerRuntime() {}

    private static List<Boolean> list(boolean[] a) { List<Boolean> l = new ArrayList<>(a.length); for (boolean v : a) l.add(v); return l; }
    private static List<Byte> list(byte[] a) { List<Byte> l = new ArrayList<>(a.length); for (byte v : a) l.add(v); return l; }
    private static List<Character> list(char[] a) { List<Character> l = new ArrayList<>(a.length); for (char v : a) l.add(v); return l; }
    private static List<Short> list(short[] a) { List<Short> l = new ArrayList<>(a.length); for (short v : a) l.add(v); return l; }
    private static List<Integer> list(int[] a) { List<Integer> l = new ArrayList<>(a.length); for (int v : a) l.add(v); return l; }
    private static List<Long> list(long[] a) { List<Long> l = new ArrayList<>(a.length); for (long v : a) l.add(v); return l; }
    private static List<Float> list(float[] a) { List<Float> l = new ArrayList<>(a.length); for (float v : a) l.add(v); return l; }
    private static List<Double> list(double[] a) { List<Double> l = new ArrayList<>(a.length); for (double v : a) l.add(v); return l; }

    public static Iterable<Boolean> asIterable(boolean[] a) { return list(a); }
    public static Iterable<Byte> asIterable(byte[] a) { return list(a); }
    public static Iterable<Character> asIterable(char[] a) { return list(a); }
    public static Iterable<Short> asIterable(short[] a) { return list(a); }
    public static Iterable<Integer> asIterable(int[] a) { return list(a); }
    public static Iterable<Long> asIterable(long[] a) { return list(a); }
    public static Iterable<Float> asIterable(float[] a) { return list(a); }
    public static Iterable<Double> asIterable(double[] a) { return list(a); }

    @SuppressWarnings("unchecked")
    public static <T> Iterable<T> asIterable(Object o) {
        if (o instanceof Iterable) return (Iterable<T>) o;
        if (o instanceof Object[]) return (Iterable<T>) Arrays.asList((Object[]) o);
        if (o == null) return Collections.emptyList();
        if (o.getClass().isArray()) {
            int n = Array.getLength(o);
            List<T> l = new ArrayList<>(n);
            for (int i = 0; i < n; i++) l.add((T) Array.get(o, i));
            return l;
        }
        return Collections.singletonList((T) o);
    }
}
'''

def read_errors():
    # collect error records with context
    lines = open(ERR, encoding="utf-8", errors="replace").read().splitlines()
    recs = []
    for i, l in enumerate(lines):
        m = re.match(r'^(.+?\.java):(\d+): error: (.+)$', l)
        if not m: continue
        ctx = lines[i+1:i+10]
        pp = m.group(1)
        if not os.path.isabs(pp): pp = os.path.join(ROOT, pp)
        recs.append({"path": pp, "line": int(m.group(2)), "msg": m.group(3).strip(), "src": ctx[0].strip() if ctx else "", "ctx": ctx})
    return recs

def ensure_runtime():
    p = os.path.join(SRC, "client", "util", "DecompilerRuntime.java")
    os.makedirs(os.path.dirname(p), exist_ok=True)
    open(p, "w", encoding="utf-8").write(RUNTIME)

PRIMS_BOX = {"boolean":"Boolean","byte":"Byte","char":"Character","short":"Short","int":"Integer","long":"Long","float":"Float","double":"Double"}

def fix_for_each(recs):
    byfile = collections.defaultdict(set)
    for r in recs:
        if not (r["msg"].startswith("incompatible types:") or r["msg"].startswith("for-each not applicable")):
            continue
        if not re.match(r'^(?:[\w$]+:\s*)?for\s*\(', r["src"]): continue
        byfile[r["path"]].add(r["line"])
    fixed = 0
    pat = re.compile(r'^(\s*(?:[\w$]+:\s*)?for\s*\()(.+?)\s+(\w+)\s*:\s*(.+?)(\)\s*\{?\s*)$')
    for path, lns in byfile.items():
        lines = open(path, encoding="utf-8", errors="replace").read().splitlines(keepends=True)
        for ln in sorted(lns):
            if ln-1 >= len(lines): continue
            body = lines[ln-1]
            eol = "\n" if body.endswith("\n") else ""
            s = body.rstrip("\n")
            m = pat.match(s)
            if not m: continue
            prefix, dtype, var, expr, suffix = m.groups()
            dtype = dtype.strip(); expr = expr.strip()
            if "DecompilerRuntime" in expr: continue
            if dtype in PRIMS_BOX:
                repl = f"client.util.DecompilerRuntime.<{PRIMS_BOX[dtype]}>asIterable({expr})"
            else:
                # strip generics for explicit type argument
                targ = re.sub(r'<.*>', '', dtype).strip()
                if not re.match(r'^[A-Za-z_$][\w.$]*(?:\[\])*$', targ):
                    continue
                repl = f"client.util.DecompilerRuntime.<{targ}>asIterable({expr})"
            lines[ln-1] = prefix + dtype + " " + var + " : " + repl + suffix + eol
            fixed += 1
        open(path, "w", encoding="utf-8").writelines(lines)
    return fixed

def fix_not_public(recs):
    # map class simple name -> file path
    index = {}
    for dp, dn, fn in os.walk(SRC):
        for f in fn:
            if f.endswith(".java"):
                index.setdefault(f[:-5], os.path.join(dp, f))
    todo = collections.defaultdict(set)
    for r in recs:
        m = re.match(r'^(\S+) is not public in (\S+); cannot be accessed from outside package', r["msg"])
        if m:
            member, owner = m.group(1), m.group(2)
            # owner may have generic or array suffix
            owner = re.sub(r'<.*>', '', owner).split(".")[-1]
            p = index.get(owner)
            if p: todo[p].add(member)
    fixed = 0
    for p, members in todo.items():
        s = open(p, encoding="utf-8", errors="replace").read(); o = s
        for member in members:
            base = member.split("(")[0]
            if "(" in member:
                # method or constructor
                pat = re.compile(r'(?m)^(   )(?=\S)(?!public\b)(?:(?:static|final|abstract|synchronized|native|strictfp)\s+)*(?:[\w.$<>\[\], ?]+\s+)?' + re.escape(base) + r'\s*\(')
            else:
                pat = re.compile(r'(?m)^(   )(?=\S)(?!public\b)(?:(?:static|final|volatile|transient)\s+)*(?:[\w.$<>\[\], ?]+\s+)' + re.escape(base) + r'\s*(?:=[^;]*)?;')
            def repl(m):
                return m.group(1) + "public " + m.group(0)[len(m.group(1)):]
            s2, n = pat.subn(repl, s, count=0)
            if n: s = s2; fixed += n
        if s != o: open(p, "w", encoding="utf-8").write(s)
    return fixed

def java_type_from_desc(desc, pos=0):
    def parse(pos):
        c = desc[pos]
        if c == '[':
            t, p = parse(pos+1); return t + "[]", p
        if c == 'L':
            e = desc.index(';', pos); return desc[pos+1:e].replace('/', '.'), e+1
        if c == 'Z': return "boolean", pos+1
        if c == 'B': return "byte", pos+1
        if c == 'C': return "char", pos+1
        if c == 'S': return "short", pos+1
        if c == 'I': return "int", pos+1
        if c == 'J': return "long", pos+1
        if c == 'F': return "float", pos+1
        if c == 'D': return "double", pos+1
        raise ValueError(desc)
    out = []
    while pos < len(desc) and desc[pos] != ')':
        t, pos = parse(pos); out.append(t)
    return out

def parse_method_desc(desc):
    assert desc.startswith("(")
    i = desc.index(")")
    return java_type_from_desc(desc[1:i]), desc[i+1:]

_bs_cache = {}
def bootstrap_map(class_internal):
    if class_internal in _bs_cache: return _bs_cache[class_internal]
    out = subprocess.run([JAVAP, "-v", "-p", "-cp", JAR, class_internal.replace("/", ".")], capture_output=True, text=True, encoding="utf-8", errors="replace").stdout.splitlines()
    entries = {}
    try:
        start = next(i for i,l in enumerate(out) if l.strip().startswith("BootstrapMethods:"))
    except StopIteration:
        _bs_cache[class_internal] = entries; return entries
    i = start + 1
    cur_args = None
    while i < len(out):
        l = out[i]
        if re.match(r'^\s*\d+:\s+#', l):
            cur_args = []; entries[len(entries)] = cur_args; i += 1; continue
        if "Method arguments:" in l:
            i += 1
            while i < len(out) and not re.match(r'^\s*\d+:\s+#', out[i]) and out[i].strip():
                cur_args.append(out[i].strip()); i += 1
            continue
        if not l.strip() or re.match(r'^[A-Z][A-Za-z]+:$', l.strip()):
            if cur_args is not None and len(entries) > 0 and entries: pass
        i += 1
    # Build name map
    res = []
    for idx, args in entries.items():
        if len(args) < 3: continue
        # args[0]=sam type, args[1]=impl handle, args[2]=instantiated type
        sam = re.search(r'\([^)]*\)\S+', args[0])
        impl = re.search(r'REF_(invoke\w+)\s+(\S+?)\.([\w$]+):(\([^)]*\)\S+)', args[1])
        if not impl: continue
        kind, owner, name, idesc = impl.groups()
        res.append({"sam": sam.group(0) if sam else None, "kind": kind, "owner": owner, "name": name, "idesc": idesc})
    _bs_cache[class_internal] = res
    return res

def default_val(t):
    if t == "boolean": return "false"
    if t in ("byte","short","int","long","float","double"): return "0"
    if t == "char": return "'\\0'"
    return f"({t})null"

def fix_method_refs(recs):
    # lines with errors where source contains :: and either invalid method reference or no suitable ctor/method
    byfile = collections.defaultdict(set)
    for r in recs:
        if "::" in r["src"] and (("method reference" in r["msg"]) or ("no suitable" in r["msg"]) or ("cannot be applied" in r["msg"])):
            byfile[r["path"]].add(r["line"])
    if not byfile: return 0
    fixed = 0
    _bs_cache.clear()
    for path, lns in byfile.items():
        rel = os.path.relpath(path, SRC).replace("\\", "/")[:-5]
        bsm = bootstrap_map(rel)
        if not bsm: continue
        lines = open(path, encoding="utf-8", errors="replace").read().splitlines(keepends=True)
        for ln in sorted(lns):
            if ln-1 >= len(lines): continue
            body = lines[ln-1]
            changed = False
            for ent in bsm:
                token_pat = re.compile(r'((?:this|[A-Za-z_$][\w$]*)(?:\.[\w$]+)*)::' + re.escape(ent["name"]) + r'\b')
                m = token_pat.search(body)
                if not m: continue
                prefix = m.group(1)
                sam_params, _ = parse_method_desc(ent["sam"])
                impl_params, _ = parse_method_desc(ent["idesc"])
                captured = len(impl_params) - len(sam_params)
                if captured < -1: continue
                params = ", ".join(f"{t} p{k}" for k, t in enumerate(sam_params))
                if captured == -1:
                    # unbound instance method reference: SAM first arg is receiver
                    owner_java = ent["owner"].replace("/", ".")
                    if ent["owner"].startswith("java/"): owner_java = owner_java.replace("$", ".")
                    recv = f"(({owner_java}) p0)"
                    cargs = []
                    for k in range(1, len(sam_params)):
                        st = sam_params[k]; it = impl_params[k - 1]
                        if st == it: cargs.append(f"p{k}")
                        else: cargs.append(f"(({it}) p{k})")
                    lam = f"({params}) -> {recv}.{ent['name']}({', '.join(cargs)})" if params else f"() -> {recv}.{ent['name']}()"
                else:
                    defaults = [default_val(t) for t in impl_params[:captured]]
                    if ent["kind"] == "invokeStatic":
                        recv = prefix + "." + ent["name"]
                    elif prefix == "this":
                        recv = "this." + ent["name"]
                    else:
                        recv = prefix + "." + ent["name"]
                    cargs = []
                    for k in range(len(sam_params)):
                        st = sam_params[k]; it = impl_params[captured + k]
                        if st == it: cargs.append(f"p{k}")
                        elif it in PRIMS_BOX: cargs.append(f"(({PRIMS_BOX[it]}) p{k})")
                        else: cargs.append(f"(({it}) p{k})")
                    args = defaults + cargs
                    lam = f"({params}) -> {recv}({', '.join(args)})" if params else f"() -> {recv}({', '.join(args)})"
                body = body[:m.start()] + lam + body[m.end():]
                changed = True
            if changed:
                lines[ln-1] = body; fixed += 1
        open(path, "w", encoding="utf-8").writelines(lines)
    return fixed

def fix_final_fields(recs):
    todo = collections.defaultdict(set)
    for r in recs:
        m = re.match(r'^cannot assign a value to (?:static )?final variable (\w+)', r["msg"])
        if m: todo[r["path"]].add(m.group(1))
    fixed = 0
    for p, names in todo.items():
        s = open(p, encoding="utf-8", errors="replace").read(); o = s
        for n in names:
            pat = re.compile(r'(?m)^(   )(?=\S)(public\s+)(?:(?:static|final|volatile|transient)\s+)*([\w.$<>\[\], ?]+\s+)' + re.escape(n) + r'\s*(=[^;]*)?;')
            def repl(m):
                mods = m.group(0)[len(m.group(1)):]
                mods = re.sub(r'\bfinal\s+', '', mods)
                return m.group(1) + mods
            s2, c = pat.subn(repl, s)
            if c: s = s2; fixed += c
        if s != o: open(p, "w", encoding="utf-8").write(s)
    return fixed

def main():
    ensure_runtime()
    recs = read_errors()
    print("errors before:", len(recs))
    print("not public fixed:", fix_not_public(recs))
    print("for-each fixed:", fix_for_each(recs))
    print("method refs fixed:", fix_method_refs(recs))
    print("final fields fixed:", fix_final_fields(recs))

if __name__ == "__main__":
    main()
