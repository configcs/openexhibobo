#!/usr/bin/env python3
"""Run javac on a source tree against libs.jar and summarize errors; writes err.txt."""
import os, sys, subprocess, re, collections, time, shutil

JDK = r"C:\Program Files\Java\jdk-25.0.5.1"
LIBS = r"C:\Users\bocchi\AppData\Local\Programs\Exhibobo Launcher\Client\packs\via-release\libs.jar"
TMP = os.path.join(os.environ["TEMP"], "opencode", "via-crack")

def compile_tree(src, out_dir=None, max_errs=100000, extra_cp=None):
    out_dir = out_dir or os.path.join(TMP, "compile_run")
    shutil.rmtree(os.path.join(out_dir, "out"), ignore_errors=True)
    os.makedirs(os.path.join(out_dir, "out"), exist_ok=True)
    files = []
    for dp, dn, fn in os.walk(src):
        for f in fn:
            if f.endswith(".java"):
                files.append(os.path.join(dp, f).replace("\\", "/"))
    sources_txt = os.path.join(out_dir, "sources.txt")
    open(sources_txt, "w", encoding="ascii").write("\n".join('"' + f + '"' for f in files))
    cp = LIBS + ((";" + extra_cp) if extra_cp else "")
    t = time.time()
    p = subprocess.run([os.path.join(JDK, "bin", "javac.exe"), "-J-Xmx8g", "-Xmaxerrs", str(max_errs), "-nowarn",
                        "-Xlint:none", "-proc:none", "-encoding", "UTF-8", "-d", os.path.join(out_dir, "out"),
                        "-cp", cp, "@" + sources_txt], capture_output=True, text=True, encoding="utf-8", errors="replace")
    open(os.path.join(out_dir, "err.txt"), "w", encoding="utf-8").write(p.stderr)
    errs = re.findall(r'(?m)^(.+?\.java):(\d+): error: (.+)$', p.stderr)
    return p.returncode, errs, p.stderr, len(files), time.time() - t

def summarize(errs, stderr):
    lines = stderr.splitlines()
    cnt = collections.Counter(); samples = {}
    for i, l in enumerate(lines):
        m = re.match(r'(.+?\.java):(\d+): error: (.+)$', l)
        if not m: continue
        msg = m.group(3).strip()
        if "already defined" in msg: k = "already defined"
        elif msg.startswith("reference to "): k = "ambiguous ref"
        elif "cannot be dereferenced" in msg: k = "cannot be dereferenced"
        elif "incomparable" in msg or "bad operand" in msg: k = "operand error"
        elif "'void' type" in msg: k = "void type"
        elif msg.startswith("incompatible types"): k = "incompatible types"
        elif "cannot find symbol" in msg: k = "cannot find symbol"
        elif "has private access" in msg: k = "private access"
        elif "not public" in msg: k = "not public"
        elif "missing a default value" in msg: k = "annotation default"
        elif "cannot override" in msg or "cannot implement" in msg or "is not abstract" in msg: k = "override error"
        else: k = "OTHER: " + msg[:70]
        cnt[k] += 1
        samples.setdefault(k, []).append((os.path.basename(m.group(1)), m.group(2), lines[i+1].strip()[:130] if i+1 < len(lines) else "", msg))
    return cnt, samples

if __name__ == "__main__":
    src = sys.argv[1]
    rc, errs, stderr, nfiles, secs = compile_tree(src)
    print("files", nfiles, "rc", rc, "secs %.1f" % secs, "errors", len(errs), "files", len(set(e[0] for e in errs)))
    cnt, samples = summarize(errs, stderr)
    for k, v in cnt.most_common(30):
        print(v, k, "|", samples[k][0][0], samples[k][0][1], "|", samples[k][0][2][:90])
