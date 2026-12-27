#!/usr/bin/env python3
"""Readable rebuild pipeline: strip dead array stubs -> ApplyReadableMaps -> decompile (Fernflower normal + Vineflower enums/specials) -> assemble readable-src."""
import os, sys, json, shutil, subprocess, time, re, collections, zipfile

ROOT = os.path.join(os.environ["USERPROFILE"], "Documents", "Default Project", "via-release-crack")
TMP = os.path.join(os.environ["TEMP"], "opencode", "via-crack")
TOOLS = os.path.join(ROOT, "tools")
REN = os.path.join(ROOT, "renames")
ASM = ";".join(os.path.join(r"C:\Users\bocchi\Downloads\cool\bundler\libraries", x) for x in ["asm-9.11.1.jar", "asm-commons-9.11.1.jar", "asm-tree-9.11.1.jar"])
JAVA = r"C:\Program Files\Java\jdk-17\bin\java.exe"
JBR = r"C:\Program Files\JetBrains\IntelliJ IDEA 2026.3.0.1\jbr\bin\java.exe"
FF_CP = r"C:\Program Files\JetBrains\IntelliJ IDEA 2026.3.0.1\plugins\java-decompiler\lib\*"
VF = os.path.normpath(os.path.join(TMP, "..", "re-tools", "vineflower-1.12.0.jar"))
FIXED_JAR = os.path.join(TMP, "Client.deobf7.stripped.jar")
ENUMFIX_JAR = os.path.join(TMP, "Client.readable.enumfix.jar")

SPECIAL_VF = [
    "client/module/combat/KillAura", "client/util/ShaderPreprocessor", "exhibition/module/impl/combat/AutoSoup",
    "exhibition/util/security/SSLConnector", "net/minecraft/client/audio/SoundHandler",
    "net/minecraft/nbt/JsonToNBT", "net/minecraft/util/HttpUtil",
    "client/minecraft/optifine/CustomTextureManager", "client/module/hud/TabGUI", "net/minecraft/block/BlockStairs",
    "client/module/player/Eagle", "exhibition/module/impl/gta/Aimbot", "exhibition/module/impl/gta/ZombieAim",
    "net/minecraft/block/BlockPortal", "net/minecraft/item/ItemFireworkCharge",
]

def run(cmd, **kw):
    p = subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace", **kw)
    if p.returncode != 0:
        print("CMD FAILED", cmd[:4], p.returncode, (p.stderr or p.stdout)[:1200], flush=True)
    return p

def main():
    do_build = "--build-jar" in sys.argv
    do_decomp = "--decompile" in sys.argv
    do_assemble = "--assemble" in sys.argv
    if do_build:
        p = run([JAVA, "-cp", TOOLS + ";" + ASM, "FindDeadStubs", os.path.join(ROOT, "Client.deobf7.jar"), os.path.join(TMP, "dead_all.tsv")])
        print("FindDeadStubs:", p.stdout.strip())
        p = run([JAVA, "-cp", TOOLS + ";" + ASM, "StripDeadStubs", os.path.join(ROOT, "Client.deobf7.jar"), FIXED_JAR, os.path.join(TMP, "dead_all.tsv")])
        print("StripDeadStubs:", p.stdout.strip()[-400:])
        out_tmp = os.path.join(TMP, "Client.readable.new.jar")
        p = run([JAVA, "-Xmx4g", "-cp", TOOLS + ";" + ASM, "ApplyReadableMaps", FIXED_JAR, out_tmp,
                 os.path.join(REN, "class_map.json"), os.path.join(REN, "mcp_class_map.json"),
                 os.path.join(REN, "member_map.json"), os.path.join(REN, "mcp_member_map.json"),
                 os.path.join(REN, "map_final.tsv")])
        print("ApplyReadableMaps:", p.stdout.strip()[-500:])
        if p.returncode != 0: sys.exit(1)
        dst = os.path.join(ROOT, "Client.readable.jar")
        prev_dir = os.path.join(REN, "prev"); os.makedirs(prev_dir, exist_ok=True)
        if os.path.exists(dst): shutil.copy2(dst, os.path.join(prev_dir, "Client.readable.pre_rebuild.jar"))
        shutil.copy2(out_tmp, dst)
        print("wrote", dst, os.path.getsize(dst), flush=True)
    if do_decomp:
        p = run([JAVA, "-cp", TOOLS + ";" + ASM, "FixEnumMetadata", os.path.join(ROOT, "Client.readable.jar"), ENUMFIX_JAR])
        print(p.stdout.strip(), flush=True)
        # Fernflower full
        ffjar_dir = os.path.join(TMP, "final_ff_jar"); shutil.rmtree(ffjar_dir, ignore_errors=True); os.makedirs(ffjar_dir)
        ff_dir = os.path.join(TMP, "final_ff"); shutil.rmtree(ff_dir, ignore_errors=True); os.makedirs(ff_dir)
        t = time.time()
        p = run([JBR, "-Xmx6g", "-cp", FF_CP, "org.jetbrains.java.decompiler.main.decompiler.ConsoleDecompiler", ENUMFIX_JAR, ffjar_dir], timeout=1200)
        for f in os.listdir(ffjar_dir):
            if f.endswith(".jar"):
                zf2 = zipfile.ZipFile(os.path.join(ffjar_dir, f))
                for nm in zf2.namelist():
                    if nm.endswith(".java"):
                        zf2.extract(nm, ff_dir)
        print("FF rc", p.returncode, "secs %.1f" % (time.time() - t), "files", sum(len(fn) for _, _, fn in os.walk(ff_dir)), flush=True)
        # Vineflower full
        vf_dir = os.path.join(TMP, "final_vf"); shutil.rmtree(vf_dir, ignore_errors=True); os.makedirs(vf_dir)
        t = time.time()
        p = run([JAVA, "-Xmx6g", "-jar", VF, "--silent=true", ENUMFIX_JAR, vf_dir], timeout=1200)
        print("VF rc", p.returncode, "secs %.1f" % (time.time() - t), "files", sum(len(fn) for _, _, fn in os.walk(vf_dir)), flush=True)
        open(os.path.join(TMP, "vf_final_stdout.log"), "w", encoding="utf-8").write((p.stdout or "") + "\n" + (p.stderr or ""))
    if do_assemble:
        ff_dir = os.path.join(TMP, "final_ff"); vf_dir = os.path.join(TMP, "final_vf")
        out_dir = os.path.join(TMP, "readable_src_new"); shutil.rmtree(out_dir, ignore_errors=True)
        shutil.copytree(ff_dir, out_dir)
        # strip 'permits' clauses from FF output
        permits_fixed = 0
        for dp, dn, fn in os.walk(out_dir):
            for f in fn:
                if f.endswith(".java"):
                    pth = os.path.join(dp, f)
                    s = open(pth, encoding="utf-8", errors="replace").read()
                    if " permits " in s:
                        s2 = re.sub(r' permits [^{]+', ' ', s)
                        open(pth, "w", encoding="utf-8").write(s2); permits_fixed += 1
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
        vf_files = {}
        for dp, dn, fn in os.walk(vf_dir):
            for f in fn:
                if f.endswith(".java"):
                    rel = os.path.relpath(os.path.join(dp, f), vf_dir).replace("\\", "/")
                    vf_files[rel[:-5]] = os.path.join(dp, f)
        copied = 0
        for name, src in vf_files.items():
            is_enum = name in enum_bases or any(name.startswith(b + "$") for b in enum_bases)
            is_special = any(name == sp or name.startswith(sp + "$") for sp in SPECIAL_VF)
            if is_enum or is_special:
                dstp = os.path.join(out_dir, name + ".java"); os.makedirs(os.path.dirname(dstp), exist_ok=True)
                shutil.copy2(src, dstp); copied += 1
        print("permits fixed:", permits_fixed, "VF copies (enum+special):", copied, flush=True)
        sys.path.insert(0, TOOLS)
        import postprocess_vf as pv
        rec = pv.fix_records(out_dir)
        hud = pv.fix_hud_bug(out_dir)
        extrec = pv.fix_extends_record(out_dir)
        newinit = pv.fix_ff_new_init(out_dir)
        ann = pv.fix_annotation_refs(out_dir)
        merged = pv.fix_enum_anon(out_dir)
        stubs = pv.add_stubs(out_dir)
        print("postprocess records:", len(rec), "hud:", len(hud), "extendsRecord:", len(extrec), "newinit:", newinit, "ann:", len(ann), "enum-merged:", len(merged), "stubs:", stubs, flush=True)
        # remove summary.txt from FF? keep only .java tree
        dst_src = os.path.join(ROOT, "readable-src")
        if os.path.exists(dst_src): shutil.rmtree(dst_src)
        shutil.move(out_dir, dst_src)
        print("readable-src files:", sum(len(fn) for _, _, fn in os.walk(dst_src)), flush=True)
        p = run([JAVA, "-Xmx4g", "-cp", TOOLS + ";" + ASM, "VerifyReport", os.path.join(ROOT, "Client.readable.jar"), os.path.join(TMP, "verify_jar.json")])
        print(p.stdout.strip()[:700], flush=True)
if __name__ == "__main__":
    main()
