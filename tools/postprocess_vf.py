#!/usr/bin/env python3
"""Post-process decompiled source tree so it compiles (records, enum anon classes, FF/VF quirks, missing-lib stubs)."""
import os, re, sys

def split_comps(txt):
    parts = []; cur = ""; depth = 0
    for ch in txt:
        if ch in "<([": depth += 1
        elif ch in ">)]": depth -= 1
        if ch == "," and depth == 0:
            parts.append(cur.strip()); cur = ""
        else:
            cur += ch
    if cur.strip(): parts.append(cur.strip())
    return parts

def fix_records(tree):
    fixed = []
    for dp, dn, fn in os.walk(tree):
        for f in fn:
            if not f.endswith(".java"): continue
            p = os.path.join(dp, f)
            s = open(p, encoding="utf-8", errors="replace").read()
            m = re.search(r'(?m)^((?:public |private |protected )?)(?:final )?record\s+(\w+)\s*\((.*?)\)\s*\{', s, re.S)
            if not m: continue
            body_start = m.end()
            fields = re.findall(r'(?m)^   private final ([^;=]+?) (\w+);\s*$', s[body_start:body_start+4000])
            if not fields: continue
            comps = split_comps(m.group(3))
            if len(comps) != len(fields): continue
            new_comps = []
            for (ctype, cname), comp in zip(fields, comps):
                mm = re.match(r'(.+?)\s+(\w+)$', comp.strip())
                ctype_hdr = mm.group(1) if mm else comp
                new_comps.append(ctype_hdr + " " + cname)
            header = m.group(1) + "record " + m.group(2) + "(\n   " + ",\n   ".join(new_comps) + "\n) {"
            body = s[body_start:]
            for ctype, cname in fields:
                body = re.sub(r'(?m)^   private final ' + re.escape(ctype.strip()) + r' ' + re.escape(cname) + r';\s*\n', '', body, count=1)
            open(p, "w", encoding="utf-8").write(s[:m.start()] + header + body)
            fixed.append(os.path.relpath(p, tree))
    return fixed

def fix_hud_bug(tree):
    pat = re.compile(r'(?m)^(\s*)if \((.+?)\) \{\n\s*("[^"]*7" \+ .+?);\n\s*\} else \{\n\s*(?:String )?var10000 = "";\n\s*\}\n')
    fixed = []
    for dp, dn, fn in os.walk(tree):
        for f in fn:
            if not f.endswith(".java"): continue
            p = os.path.join(dp, f)
            s = open(p, encoding="utf-8", errors="replace").read()
            if "var10000 =" not in s: continue
            s2, n = pat.subn(lambda m: m.group(1) + 'var10000 = (' + m.group(2) + ') ? ' + m.group(3) + ' : "";\n', s)
            if n:
                open(p, "w", encoding="utf-8").write(s2); fixed.append((os.path.relpath(p, tree), n))
    return fixed

def fix_extends_record(tree):
    fixed = []
    for dp, dn, fn in os.walk(tree):
        for f in fn:
            if not f.endswith(".java"): continue
            p = os.path.join(dp, f)
            s = open(p, encoding="utf-8", errors="replace").read()
            if "extends Record" in s:
                s2 = re.sub(r'\s+extends\s+(?:java\.lang\.)?Record\b', '', s)
                open(p, "w", encoding="utf-8").write(s2); fixed.append(os.path.relpath(p, tree))
    return fixed

def fix_ff_new_init(tree):
    # FF emits: Type var6 = new Type;\n var3 = x;\n var2 = var6;\n var6.<init>(var3);
    pat = re.compile(r'(?m)^(\s*)([\w.$]+) (\w+) = new \2;\n\s*(\w+) = (.+);\n\s*(\w+) = \3;\n\s*\3\.<init>\((.+)\);\n')
    fixed = 0
    for dp, dn, fn in os.walk(tree):
        for f in fn:
            if not f.endswith(".java"): continue
            p = os.path.join(dp, f)
            s = open(p, encoding="utf-8", errors="replace").read()
            if " = new " not in s or ".<init>(" not in s: continue
            s2, n = pat.subn(lambda m: m.group(1) + m.group(2) + " " + m.group(3) + " = new " + m.group(2) + "(" + m.group(5) + ");\n" + m.group(1) + m.group(6) + " = " + m.group(3) + ";\n", s)
            if n:
                open(p, "w", encoding="utf-8").write(s2); fixed += n
    return fixed

def fix_annotation_refs(tree):
    fixed = []
    for rel, repls in [("client/event/EventSubscribe.java", [("getClazzArray()", "x()")]),
                       ("client/event/EventBus.java", [("getClazzArray()", "x()")])]:
        p = os.path.join(tree, rel)
        if not os.path.isfile(p): continue
        s = open(p, encoding="utf-8", errors="replace").read(); o = s
        for a, b in repls: s = s.replace(a, b)
        if s != o: open(p, "w", encoding="utf-8").write(s); fixed.append(rel)
    return fixed

STUBS = {
 "lombok/Generated.java": "package lombok;\n\npublic @interface Generated {\n}\n",
 "org/jetbrains/annotations/NotNull.java": "package org.jetbrains.annotations;\n\npublic @interface NotNull {\n}\n",
 "org/jetbrains/annotations/Nullable.java": "package org.jetbrains.annotations;\n\npublic @interface Nullable {\n}\n",
 "com/github/junrar/rarfile/FileHeader.java": "package com.github.junrar.rarfile;\n\npublic class FileHeader {\n   public boolean isDirectory() { return false; }\n   public String getFileNameString() { return \"\"; }\n}\n",
 "com/github/junrar/Archive.java": "package com.github.junrar;\n\nimport com.github.junrar.rarfile.FileHeader;\nimport java.io.File;\nimport java.io.OutputStream;\nimport java.util.ArrayList;\nimport java.util.List;\n\npublic class Archive {\n   public Archive(File file) throws Exception {\n   }\n   public List<FileHeader> getFileHeaders() { return new ArrayList<FileHeader>(); }\n   public void extractFile(FileHeader header, OutputStream out) throws Exception {\n   }\n   public void close() throws java.io.IOException {\n   }\n}\n",
 "dsj/smtc/SmtcLoader.java": "package dsj.smtc;\n\npublic class SmtcLoader {\n   public static String getSmtcInfo() { return null; }\n}\n",
}
def add_stubs(tree):
    n = 0
    for rel, content in STUBS.items():
        p = os.path.join(tree, rel)
        if not os.path.isfile(p):
            os.makedirs(os.path.dirname(p), exist_ok=True); open(p, "w", encoding="utf-8").write(content); n += 1
    return n

def fix_enum_anon(tree):
    files = {}
    for dp, dn, fn in os.walk(tree):
        for f in fn:
            if f.endswith(".java"):
                files[f[:-5]] = os.path.join(dp, f)
    merged = []
    for name, path in list(files.items()):
        m = re.match(r'^(.+?)\$(\d+)$', name)
        if not m: continue
        parent = m.group(1); idx = int(m.group(2))
        if parent not in files: continue
        child_s = open(path, encoding="utf-8", errors="replace").read()
        if not re.search(r'(?m)^(?:public |final )?enum\s+' + re.escape(name) + r'\b', child_s):
            continue
        parent_s = open(files[parent], encoding="utf-8", errors="replace").read()
        pm = re.search(r'(?m)^((?:public |private |protected )?enum\s+' + re.escape(parent) + r'\b[^{]*\{)', parent_s)
        if not pm: continue
        after = parent_s[pm.end():]
        cm = re.match(r'\n((?:   [^\n]*\n)+?)(?=\n)', after)
        if not cm: cm = re.match(r'\n((?:   [^\n]*\n)+)', after)
        if not cm: continue
        cb = child_s
        imports = [im.group(1).strip() for im in re.finditer(r'(?m)^import\s+([^;]+);\s*$', cb)]
        cb = re.sub(r'(?m)^package\s+[^;]+;\s*$', '', cb)
        cb = re.sub(r'(?m)^import\s+[^;]+;\s*$', '', cb)
        em = re.search(r'(?m)^(?:public |final )?enum\s+' + re.escape(name) + r'\b[^{]*\{', cb)
        if not em: continue
        body = cb[em.end():].rstrip()
        if body.endswith("}"): body = body[:-1]
        ctor_pat = re.compile(r'(?m)^   (?:public |private |protected )?' + re.escape(name) + r'\(([^)]*)\)[^{]*\{')
        inits = []
        while True:
            cm2 = ctor_pat.search(body)
            if not cm2: break
            i = cm2.end(); depth = 1
            while i < len(body) and depth > 0:
                if body[i] == '{': depth += 1
                elif body[i] == '}': depth -= 1
                i += 1
            inits.append(body[cm2.end():i-1].strip())
            body = body[:cm2.start()] + body[i:]
        rest = body.strip()
        parts = []
        for ib in inits:
            if ib:
                parts.append("      {\n" + "\n".join("   " + l if l.strip() else l for l in ib.splitlines()) + "\n      }")
        if rest:
            parts.append("\n".join("   " + l if l.strip() else l for l in rest.splitlines()))
        merged.append((parent, idx, "\n".join(parts), imports, path, files[parent]))
    by_parent = {}
    for parent, idx, cb, imps, cpath, ppath in merged:
        by_parent.setdefault(parent, []).append((idx, cb, imps, cpath, ppath))
    done = []
    for parent, items in by_parent.items():
        ppath = items[0][4]
        parent_s = open(ppath, encoding="utf-8", errors="replace").read()
        pm = re.search(r'(?m)^((?:public |private |protected )?enum\s+' + re.escape(parent) + r'\b[^{]*\{)', parent_s)
        if not pm: continue
        after = parent_s[pm.end():]
        cm = re.match(r'\n((?:   [^\n]*\n)+?)(?=\n)', after)
        if not cm: cm = re.match(r'\n((?:   [^\n]*\n)+)', after)
        if not cm: continue
        const_lines = [l for l in cm.group(1).splitlines() if l.strip()]
        items = sorted(items, key=lambda x: x[0])
        if len(const_lines) != len(items):
            print("WARN enum anon count mismatch", parent, len(const_lines), len(items)); continue
        new_lines = []
        for line, (idx, cb, imps, cpath, _) in zip(const_lines, items):
            stripped = line.rstrip()
            last = stripped[-1] if stripped else ''
            if last not in ',;':
                new_lines.append(line); continue
            head = stripped[:-1].rstrip()
            new_lines.append(head + " {\n" + ("   " + cb if cb else "") + "\n   }" + last)
            for imp in imps:
                if imp.startswith("java.lang."): continue
                if re.search(r'(?m)^import\s+' + re.escape(imp) + r';', parent_s): continue
                ims = list(re.finditer(r'(?m)^import [^\n]+\n', parent_s))
                if ims:
                    parent_s = parent_s[:ims[-1].end()] + "import " + imp + ";\n" + parent_s[ims[-1].end():]
                else:
                    pk = re.search(r'(?m)^package [^\n]+\n', parent_s)
                    if pk: parent_s = parent_s[:pk.end()] + "\nimport " + imp + ";\n" + parent_s[pk.end():]
        pm = re.search(r'(?m)^((?:public |private |protected )?enum\s+' + re.escape(parent) + r'\b[^{]*\{)', parent_s)
        after = parent_s[pm.end():]
        cm = re.match(r'\n((?:   [^\n]*\n)+?)(?=\n)', after)
        if not cm: cm = re.match(r'\n((?:   [^\n]*\n)+)', after)
        parent_s = parent_s[:pm.end()] + "\n" + "\n".join(new_lines) + "\n" + after[cm.end():]
        open(ppath, "w", encoding="utf-8").write(parent_s)
        for idx, cb, imps, cpath, _ in items:
            os.remove(cpath); done.append(os.path.relpath(cpath, tree))
    return done

if __name__ == "__main__":
    tree = sys.argv[1]
    print("records fixed:", len(fix_records(tree)))
    print("hud fixed:", len(fix_hud_bug(tree)))
    print("extends Record fixed:", len(fix_extends_record(tree)))
    print("ff new-init fixed:", fix_ff_new_init(tree))
    print("annotation refs fixed:", fix_annotation_refs(tree))
    print("stubs added:", add_stubs(tree))
    print("enum anon merged:", len(fix_enum_anon(tree)))
