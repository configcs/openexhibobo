#!/usr/bin/env python3
"""Replace Outer.Inner dot references with Outer$Inner for top-level decompiled inner classes (single-pass regex)."""
import os, re, sys

def build_replacer(src_dir):
    names = set()
    for dp, dn, fn in os.walk(src_dir):
        for f in fn:
            if f.endswith(".java"):
                names.add(f[:-5])
    mapping = {}
    for n in names:
        if "$" in n:
            parts = n.split("$")
            for k in range(len(parts), 1, -1):
                sub = parts[:k]
                dotted = ".".join(sub)
                if "$".join(sub) in names and dotted not in mapping:
                    mapping[dotted] = "$".join(sub)
    alts = sorted(mapping.keys(), key=len, reverse=True)
    rx = re.compile(r'(?<![\w$])(?:' + "|".join(re.escape(a) for a in alts) + r')(?![\w$])') if alts else None
    return rx, mapping

def fix_inner_refs(src_dir):
    rx, mapping = build_replacer(src_dir)
    if rx is None: return 0, 0, 0
    total = 0; files = 0
    for dp, dn, fn in os.walk(src_dir):
        for f in fn:
            if not f.endswith(".java"): continue
            p = os.path.join(dp, f)
            s = open(p, encoding="utf-8", errors="replace").read()
            if "." not in s: continue
            s2, n = rx.subn(lambda m: mapping[m.group(0)], s)
            if n:
                open(p, "w", encoding="utf-8").write(s2); total += n; files += 1
    return total, files, len(mapping)

if __name__ == "__main__":
    print(fix_inner_refs(sys.argv[1]))
