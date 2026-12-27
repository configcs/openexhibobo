#!/usr/bin/env python3
"""Assemble readable-src: CFR primary + Vineflower for enums & unstructured special files."""
import os, sys, shutil, re, json

ROOT = os.path.join(os.environ["USERPROFILE"], "Documents", "Default Project", "via-release-crack")
TMP = os.path.join(os.environ["TEMP"], "opencode", "via-crack")
TOOLS = os.path.join(ROOT, "tools")
REN = os.path.join(ROOT, "renames")

SPECIAL_VF = [
    "client/module/combat/KillAura", "client/util/ShaderPreprocessor", "exhibition/module/impl/combat/AutoSoup",
    "exhibition/util/security/SSLConnector", "net/minecraft/client/audio/SoundHandler",
    "net/minecraft/nbt/JsonToNBT", "net/minecraft/util/HttpUtil",
    "client/minecraft/optifine/CustomTextureManager", "client/module/hud/TabGUI", "net/minecraft/block/BlockStairs",
    "client/module/player/Eagle", "exhibition/module/impl/gta/Aimbot", "exhibition/module/impl/gta/ZombieAim",
    "net/minecraft/block/BlockPortal", "net/minecraft/item/ItemFireworkCharge",
]

def main():
    cfr_dir = os.path.join(TMP, "final_cfr")
    vf_dir = os.path.join(TMP, "final_vf")
    out_dir = os.path.join(TMP, "readable_src_hyb")
    shutil.rmtree(out_dir, ignore_errors=True); os.makedirs(out_dir)
    # copy .java from CFR
    cfr_names = set()
    for dp, dn, fn in os.walk(cfr_dir):
        for f in fn:
            if f.endswith(".java"):
                rel = os.path.relpath(os.path.join(dp, f), cfr_dir).replace("\\", "/")
                dst = os.path.join(out_dir, rel); os.makedirs(os.path.dirname(dst), exist_ok=True)
                shutil.copy2(os.path.join(dp, f), dst); cfr_names.add(rel[:-5])
    # VF java names
    vf_files = {}
    for dp, dn, fn in os.walk(vf_dir):
        for f in fn:
            if f.endswith(".java"):
                rel = os.path.relpath(os.path.join(dp, f), vf_dir).replace("\\", "/")
                vf_files[rel[:-5]] = os.path.join(dp, f)
    # enum classes from hierarchy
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
                dst = os.path.join(out_dir, name + ".java"); os.makedirs(os.path.dirname(dst), exist_ok=True)
                shutil.copy2(src, dst); copied += 1
    for sp in SPECIAL_VF:
        for name, src in vf_files.items():
            if name == sp or name.startswith(sp + "$"):
                dst = os.path.join(out_dir, name + ".java"); os.makedirs(os.path.dirname(dst), exist_ok=True)
                shutil.copy2(src, dst); copied += 1
    # copy VF for a few remaining CFR-problem files later as needed
    sys.path.insert(0, TOOLS)
    import postprocess_vf as pv
    print("cfr files:", len(cfr_names), "vf copies:", copied, "vf total:", len(vf_files))
    print("records:", len(pv.fix_records(out_dir)), "hud:", len(pv.fix_hud_bug(out_dir)), "newinit:", pv.fix_ff_new_init(out_dir),
          "ann:", len(pv.fix_annotation_refs(out_dir)), "stubs:", pv.add_stubs(out_dir))
    merged = pv.fix_enum_anon(out_dir)
    print("enum-anon merged:", len(merged))
    dst_src = os.path.join(ROOT, "readable-src")
    if os.path.exists(dst_src): shutil.rmtree(dst_src)
    shutil.move(out_dir, dst_src)
    print("readable-src files:", sum(len(fn) for _, _, fn in os.walk(dst_src)))

if __name__ == "__main__":
    main()
