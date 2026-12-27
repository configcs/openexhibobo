#!/usr/bin/env python3
"""Build FF-primary decompiled base tree: Fernflower output (normal classes) + Vineflower (enums + unstructured special files) + postprocess + access widening."""
import os, re, shutil, sys, json

ROOT = os.path.join(os.environ["USERPROFILE"], "Documents", "Default Project", "via-release-crack")
TMP = os.path.join(os.environ["TEMP"], "opencode", "via-crack")
TOOLS = os.path.join(ROOT, "tools")
REN = os.path.join(ROOT, "renames")
SPECIAL = ["client/module/combat/KillAura", "client/util/ShaderPreprocessor", "exhibition/module/impl/combat/AutoSoup",
    "exhibition/util/security/SSLConnector", "net/minecraft/client/audio/SoundHandler", "net/minecraft/nbt/JsonToNBT",
    "net/minecraft/util/HttpUtil", "client/minecraft/optifine/CustomTextureManager", "client/module/hud/TabGUI",
    "net/minecraft/block/BlockStairs", "client/module/player/Eagle", "exhibition/module/impl/gta/Aimbot",
    "exhibition/module/impl/gta/ZombieAim", "net/minecraft/block/BlockPortal", "net/minecraft/item/ItemFireworkCharge"]

def main():
    base = os.path.join(TMP, "ff_base")
    shutil.rmtree(base, ignore_errors=True); os.makedirs(base)
    ff = os.path.join(TMP, "final_ff"); vf = os.path.join(TMP, "final_vf")
    for dp, dn, fn in os.walk(ff):
        for f in fn:
            if not f.endswith(".java"): continue
            rel = os.path.relpath(os.path.join(dp, f), ff)
            s = open(os.path.join(dp, f), encoding="utf-8", errors="replace").read()
            s = re.sub(r' permits [^{]+', ' ', s)
            p = os.path.join(base, rel); os.makedirs(os.path.dirname(p), exist_ok=True); open(p, "w", encoding="utf-8").write(s)
    vf_files = {}
    for dp, dn, fn in os.walk(vf):
        for f in fn:
            if f.endswith(".java"):
                rel = os.path.relpath(os.path.join(dp, f), vf).replace("\\", "/")
                vf_files[rel[:-5]] = os.path.join(dp, f)
    enums = set()
    for line in open(os.path.join(TMP, "hierarchy_full.tsv"), encoding="utf-8"):
        p = line.rstrip("\n").split("\t")
        if p[0] == "C" and p[2] == "I" and int(p[5]) & 0x4000: enums.add(p[1])
    cm = json.load(open(os.path.join(REN, "class_map.json"), encoding="utf-8"))
    mcm = json.load(open(os.path.join(REN, "mcp_class_map.json"), encoding="utf-8"))
    def mapped(n):
        if n in cm: return cm[n].replace(".", "/")
        if n in mcm: return mcm[n]
        return n
    enum_bases = {mapped(e) for e in enums}
    copied = 0
    for b in enum_bases:
        for name, src in vf_files.items():
            if name == b or name.startswith(b + "$"):
                p = os.path.join(base, name + ".java"); os.makedirs(os.path.dirname(p), exist_ok=True); shutil.copy2(src, p); copied += 1
    for sp in SPECIAL:
        for name, src in vf_files.items():
            if name == sp or name.startswith(sp + "$"):
                p = os.path.join(base, name + ".java"); os.makedirs(os.path.dirname(p), exist_ok=True); shutil.copy2(src, p); copied += 1
    sys.path.insert(0, TOOLS)
    import postprocess_vf as pv
    print("java:", sum(len(fn) for _,_,fn in os.walk(base)), "vf swaps:", copied)
    print("postprocess:", len(pv.fix_records(base)), len(pv.fix_hud_bug(base)), pv.fix_ff_new_init(base), len(pv.fix_annotation_refs(base)), pv.add_stubs(base), len(pv.fix_enum_anon(base)))
    # widen access to public
    for dp, dn, fn in os.walk(base):
        for f in fn:
            if not f.endswith(".java"): continue
            p = os.path.join(dp, f); s = open(p, encoding="utf-8", errors="replace").read(); o = s
            s = re.sub(r'(?m)^(\s+)private\s+', r'\1public ', s)
            s = re.sub(r'(?m)^(\s+)protected\s+', r'\1public ', s)
            s = re.sub(r'(?m)^(?!public\b)(?:(?:final|abstract|strictfp)\s+)*(?:class|enum|interface|@interface|record)\s+', lambda m: "public " + m.group(0), s)
            if s != o: open(p, "w", encoding="utf-8").write(s)
    dst = os.path.join(ROOT, "readable-src")
    shutil.rmtree(dst, ignore_errors=True); shutil.copytree(base, dst)
    print("ff_base ready ->", dst)

if __name__ == "__main__":
    main()
