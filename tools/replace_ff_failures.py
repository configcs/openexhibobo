#!/usr/bin/env python3
"""Replace FF-failed ('Couldn't be decompiled') files with Vineflower versions, then widen access."""
import os, re, shutil

ROOT = os.path.join(os.environ["USERPROFILE"], "Documents", "Default Project", "via-release-crack")
TMP = os.path.join(os.environ["TEMP"], "opencode", "via-crack")
SRC = os.path.join(ROOT, "readable-src")
VF = os.path.join(TMP, "final_vf")

def widen_file(p):
    s = open(p, encoding="utf-8", errors="replace").read(); o = s
    s = re.sub(r'(?m)^(\s+)private\s+', r'\1public ', s)
    s = re.sub(r'(?m)^(\s+)protected\s+', r'\1public ', s)
    s = re.sub(r'(?m)^(?!public\b)(?:(?:final|abstract|strictfp)\s+)*(?:class|enum|interface|@interface|record)\s+', lambda m: "public " + m.group(0), s)
    if s != o: open(p, "w", encoding="utf-8").write(s)

def main():
    replaced = []
    for dp, dn, fn in os.walk(SRC):
        for f in fn:
            if not f.endswith(".java"): continue
            p = os.path.join(dp, f)
            s = open(p, encoding="utf-8", errors="replace").read()
            if "Couldn't be decompiled" in s:
                rel = os.path.relpath(p, SRC)
                vf_p = os.path.join(VF, rel)
                if os.path.isfile(vf_p):
                    shutil.copy2(vf_p, p); widen_file(p); replaced.append(rel)
                else:
                    print("NO VF for", rel)
    print("replaced from VF:", len(replaced))
    for r in replaced[:12]: print("  ", r)

if __name__ == "__main__":
    main()
