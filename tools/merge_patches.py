#!/usr/bin/env python3
"""Merge subagent patch JSONs into renames/member_map.json + mcp_member_map.json.

Validates every patch key against Client.deobf7.jar declarations, preserves the
protected manual auth/security mappings, aligns virtual overrides across the
full hierarchy (including external superclasses/interfaces from libs.jar + JDK),
fixes the GuiButton f/o mapping, resolves collisions, and writes backups.
"""
import json, os, re, sys, copy, glob, shutil, time, collections, argparse

ROOT = os.path.join(os.environ["USERPROFILE"], "Documents", "Default Project", "via-release-crack")
TMP = os.path.join(os.environ["TEMP"], "opencode", "via-crack")
PATCH_DIR = os.path.join(ROOT, "renames", "patches")
REN_DIR = os.path.join(ROOT, "renames")
HIER = os.path.join(TMP, "hierarchy_full.tsv")

PROTECTED = {"o", "GD", "Hm", "eq", "U_", "H7", "rb", "yb", "eK", "l", "rD", "Un", "rS"}
KEYWORDS = {"abstract","assert","boolean","break","byte","case","catch","char","class","const","continue","default","do","double","else","enum","extends","final","finally","float","for","goto","if","implements","import","instanceof","int","interface","long","native","new","package","private","protected","public","return","short","static","strictfp","super","switch","synchronized","this","throw","throws","transient","try","void","volatile","while","true","false","null","_","var","record","sealed","permits","yield"}
IDENT = re.compile(r"^[A-Za-z_][A-Za-z0-9_]*$")
ACC_STATIC, ACC_PRIVATE, ACC_BRIDGE, ACC_SYNTH, ACC_ENUM = 0x0008, 0x0002, 0x0040, 0x1000, 0x4000

SKIP_JSON = {"dead_stubs.json", "gui_video_settings_check.json"}
EXPECTED_PATCHES = [
    "mcp_optifine_render.json", "mcp_core_world_b1.json", "mcp_core_world_b2.json",
    "custom_unmapped_and_o2.json",
    "custom_modules_1.json", "custom_modules_2.json", "custom_modules_3.json", "custom_modules_4.json",
    "custom_gui_hud_1.json", "custom_gui_hud_2.json", "custom_gui_hud_3.json",
    "custom_net_sec_evt_1.json", "custom_net_sec_evt_2.json", "custom_net_sec_evt_3.json",
    "custom_mc_mgmt_1.json", "custom_mc_mgmt_2.json", "custom_mc_mgmt_3.json",
    "custom_mc_mgmt_4.json", "custom_mc_mgmt_5.json", "custom_mc_mgmt_6.json",
    "custom_util_misc_1.json", "custom_util_misc_2.json", "custom_util_misc_3.json",
    "custom_util_misc_4.json", "custom_util_misc_5.json", "custom_util_misc_6.json",
    "custom_util_misc_7.json",
]


class UF:
    def __init__(self): self.p = {}
    def add(self, x):
        if x not in self.p: self.p[x] = x
    def find(self, x):
        p = self.p
        while p[x] != x:
            p[x] = p[p[x]]; x = p[x]
        return x
    def union(self, a, b):
        ra, rb = self.find(a), self.find(b)
        if ra != rb: self.p[rb] = ra


def load_hierarchy(path):
    classes = {}
    for line in open(path, encoding="utf-8"):
        p = line.rstrip("\n").split("\t")
        if p[0] == "C":
            classes[p[1]] = {"name": p[1], "origin": p[2], "sup": p[3] or None,
                             "ifaces": [x for x in p[4].split(",") if x], "access": int(p[5]),
                             "fields": {}, "methods": {}}
    for line in open(path, encoding="utf-8"):
        p = line.rstrip("\n").split("\t")
        if p[0] == "F":
            c = classes.get(p[1]);
            if c is not None: c["fields"][(p[2], p[3])] = int(p[4])
        elif p[0] == "M":
            c = classes.get(p[1])
            if c is not None: c["methods"][(p[2], p[3])] = int(p[4])
    return classes


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--apply", action="store_true")
    ap.add_argument("--patches", nargs="*", default=None, help="explicit patch file names")
    ap.add_argument("--report", default=os.path.join(TMP, "merge_report.json"))
    args = ap.parse_args()

    classes = load_hierarchy(HIER)
    internal = {n for n, c in classes.items() if c["origin"] == "I"}
    print(f"Loaded hierarchy: {len(classes)} classes, {len(internal)} internal")

    member_map = json.load(open(os.path.join(REN_DIR, "member_map.json"), encoding="utf-8"))
    mcp_map = json.load(open(os.path.join(REN_DIR, "mcp_member_map.json"), encoding="utf-8"))
    class_map = json.load(open(os.path.join(REN_DIR, "class_map.json"), encoding="utf-8"))
    mcp_class_map = json.load(open(os.path.join(REN_DIR, "mcp_class_map.json"), encoding="utf-8"))
    orig_custom = copy.deepcopy(member_map)
    orig_mcp = copy.deepcopy(mcp_map)

    cm = copy.deepcopy(member_map)
    mm = copy.deepcopy(mcp_map)

    def target_map(owner):
        return mm if owner.startswith("net/minecraft/") else cm

    def ensure_owner(mp, owner):
        if owner not in mp: mp[owner] = {"fields": {}, "methods": {}}
        mp[owner].setdefault("fields", {}); mp[owner].setdefault("methods", {})
        return mp[owner]

    def current_field(owner, fname, fdesc, mp=None):
        mp = mp if mp is not None else target_map(owner)
        om = mp.get(owner)
        if not om: return fname
        fs = om.get("fields", {})
        return fs.get(fname + ":" + fdesc, fs.get(fname, fname))

    def current_method(owner, mkey, mp=None):
        mp = mp if mp is not None else target_map(owner)
        om = mp.get(owner)
        if not om: return mkey[:mkey.index("(")]
        return om.get("methods", {}).get(mkey, mkey[:mkey.index("(")])

    # -------- load patches --------
    if args.patches is not None:
        patch_files = [os.path.join(PATCH_DIR, x) if not os.path.isabs(x) else x for x in args.patches]
    else:
        patch_files = [os.path.join(PATCH_DIR, x) for x in EXPECTED_PATCHES if os.path.exists(os.path.join(PATCH_DIR, x))]
        for f in sorted(glob.glob(os.path.join(PATCH_DIR, "*.json"))):
            if f not in patch_files and os.path.basename(f) not in SKIP_JSON:
                patch_files.append(f)

    report = {"patches": {}, "invalid": [], "skipped_protected": [], "normalized_keys": [],
              "forced_gui": 0, "external_locked": 0, "group_conflicts": [], "collision_fixes": [],
              "applied_fields": 0, "applied_methods": 0, "propagated_new_methods": 0, "propagated_changed": 0}

    all_patches = {}
    for pf in patch_files:
        if not os.path.isfile(pf): continue
        base = os.path.basename(pf)
        try:
            data = json.load(open(pf, encoding="utf-8"))
        except Exception as e:
            report["invalid"].append({"patch": base, "error": "JSON parse: " + str(e)}); continue
        if not isinstance(data, dict): continue
        # ignore non-patch JSON files
        vals = list(data.values())
        if not vals or not all(isinstance(v, dict) and ("fields" in v or "methods" in v) for v in vals):
            continue
        report["patches"][base] = {"owners": 0, "fields": 0, "methods": 0}
        for owner, sec in data.items():
            if owner == "classes":
                report["invalid"].append({"patch": base, "error": "unexpected 'classes' key ignored"}); continue
            if owner not in internal:
                report["invalid"].append({"patch": base, "owner": owner, "error": "owner not in Client.deobf7.jar"}); continue
            cls = classes[owner]
            report["patches"][base]["owners"] += 1
            tm = target_map(owner)
            om_existing = (orig_custom if tm is cm else orig_mcp).get(owner, {})
            prot_fields = {k.split(":", 1)[0] for k in om_existing.get("fields", {})} if owner in PROTECTED else set()
            prot_methods = set(om_existing.get("methods", {}).keys()) if owner in PROTECTED else set()
            for k, new in (sec.get("fields") or {}).items():
                key = k
                if ":" not in key:
                    cands = [d for (n, d) in cls["fields"] if n == key]
                    if len(cands) == 1:
                        key = f"{key}:{cands[0]}"
                        report["normalized_keys"].append({"patch": base, "owner": owner, "field": k, "to": key})
                    else:
                        report["invalid"].append({"patch": base, "owner": owner, "field": k, "error": "bad field key"}); continue
                fname, fdesc = key.split(":", 1)
                if (fname, fdesc) not in cls["fields"]:
                    # common agent typo: GuiButton descriptor Lnet/F; vs Lnet/kc;
                    alt = key.replace("Lnet/F;", "Lnet/kc;")
                    if alt != key and (fname, alt.split(":", 1)[1]) in cls["fields"]:
                        report["normalized_keys"].append({"patch": base, "owner": owner, "field": k, "to": alt})
                        key = alt; fdesc = alt.split(":", 1)[1]
                    else:
                        report["invalid"].append({"patch": base, "owner": owner, "field": k, "error": "field not declared"}); continue
                if not isinstance(new, str) or not IDENT.match(new) or new in KEYWORDS:
                    report["invalid"].append({"patch": base, "owner": owner, "field": k, "value": new, "error": "invalid identifier"}); continue
                if owner in PROTECTED and fname in prot_fields:
                    report["skipped_protected"].append({"patch": base, "owner": owner, "field": key, "proposed": new}); continue
                ensure_owner(tm, owner)["fields"][key] = new
                report["applied_fields"] += 1; report["patches"][base]["fields"] += 1
            for k, new in (sec.get("methods") or {}).items():
                if "(" not in k:
                    report["invalid"].append({"patch": base, "owner": owner, "method": k, "error": "bad method key"}); continue
                i = k.index("("); mname, mdesc = k[:i], k[i:]
                if (mname, mdesc) not in cls["methods"]:
                    alt = k.replace("Lnet/F;", "Lnet/kc;")
                    if alt != k and (mname, alt[i:]) in cls["methods"]:
                        report["normalized_keys"].append({"patch": base, "owner": owner, "method": k, "to": alt})
                        k = alt; mdesc = k[i:]
                    else:
                        report["invalid"].append({"patch": base, "owner": owner, "method": k, "error": "method not declared"}); continue
                if not isinstance(new, str) or not IDENT.match(new) or new in KEYWORDS:
                    report["invalid"].append({"patch": base, "owner": owner, "method": k, "value": new, "error": "invalid identifier"}); continue
                if owner in PROTECTED and k in prot_methods:
                    report["skipped_protected"].append({"patch": base, "owner": owner, "method": k, "proposed": new}); continue
                ensure_owner(tm, owner)["methods"][k] = new
                report["applied_methods"] += 1; report["patches"][base]["methods"] += 1
        all_patches[base] = data

    # -------- GuiButton systematic fix --------
    for owner in internal:
        cls = classes[owner]
        for (mname, mdesc) in cls["methods"]:
            if mdesc == "(Lnet/minecraft/client/gui/F;)V" and mname in ("f", "o"):
                desired = "actionPerformed" if mname == "f" else "actionPerformedRightClick"
                tm = target_map(owner)
                cur = current_method(owner, mname + mdesc)
                if cur != desired:
                    ensure_owner(tm, owner)["methods"][mname + mdesc] = desired
                    report["forced_gui"] += 1

    # -------- hierarchy helpers --------
    depth_memo = {}
    def depth(n):
        if n in depth_memo: return depth_memo[n]
        c = classes.get(n)
        if c is None: depth_memo[n] = 0; return 0
        ps = ([c["sup"]] if c["sup"] else []) + c["ifaces"]
        ps = [x for x in ps if x in classes and x != n]
        depth_memo[n] = 0 if not ps else 1 + max(depth(x) for x in ps)
        return depth_memo[n]

    # generic AutoMemberRenamer names (from shards) so base-existing generic names can be replaced
    generic_names = set()
    sd = os.path.join(PATCH_DIR, "shards")
    if os.path.isdir(sd):
        for fn in os.listdir(sd):
            if fn.startswith("d") and fn.endswith(".json"):
                try:
                    d = json.load(open(os.path.join(sd, fn), encoding="utf-8"))
                    for v in d.values():
                        generic_names.update(v.get("generic_fields", {}).values())
                        generic_names.update(v.get("generic_methods", {}).values())
                except Exception:
                    pass
    def is_generic(n):
        if n in generic_names: return True
        return bool(re.match(r"^(value|flag|text|amount|val|obj|update|render|process[A-Za-z]+|checkFlag|get(Int|String|Float|Boolean|Long|Obj|Double|Value)(_\d+)?|set(Int|String|Float|Boolean|Long|Obj|Double|Value)(_\d+)?)(_\d+)?$", n or ""))

    def ancestors(n):
        out = []; seen = {n}; q = collections.deque()
        c = classes.get(n)
        if not c: return out
        for p in ([c["sup"]] if c["sup"] else []) + c["ifaces"]:
            if p not in seen: seen.add(p); q.append(p)
        while q:
            x = q.popleft(); out.append(x)
            xc = classes.get(x)
            if not xc: continue
            for p in ([xc["sup"]] if xc["sup"] else []) + xc["ifaces"]:
                if p not in seen: seen.add(p); q.append(p)
        return out

    anc_cache = {n: ancestors(n) for n in internal}

    # -------- virtual override groups --------
    uf = UF()
    vnode = {}
    for owner in internal:
        cls = classes[owner]
        for (mname, mdesc), acc in cls["methods"].items():
            if mname.startswith("<"): continue
            if (acc & ACC_STATIC) or (acc & ACC_PRIVATE): continue
            node = (owner, mname + mdesc)
            vnode[node] = (mname, mdesc, acc)
            uf.add(node)
    # union with internal ancestors declaring same name+desc virtual
    for (owner, key), (mname, mdesc, acc) in list(vnode.items()):
        for a in anc_cache[owner]:
            if a not in internal: continue
            ac = classes[a]
            aacc = ac["methods"].get((mname, mdesc))
            if aacc is not None and not (aacc & ACC_STATIC) and not (aacc & ACC_PRIVATE):
                uf.union((owner, key), (a, key))

    # Unify ancestor declarations of the same (name, desc) that are inherited together by a descendant
    # class (even if that descendant does not declare the method itself) -- e.g. class extends A implements I.
    for owner in internal:
        bykey = collections.defaultdict(list)
        for a in anc_cache[owner]:
            if a not in internal: continue
            for (mn, md), aacc in classes[a]["methods"].items():
                if mn.startswith("<") or (aacc & (ACC_STATIC | ACC_PRIVATE)): continue
                node = (a, mn + md)
                if node in vnode: bykey[mn + md].append(node)
        for key, lst in bykey.items():
            if len(lst) > 1:
                first = lst[0]
                for x in lst[1:]: uf.union(first, x)

    groups = collections.defaultdict(list)
    for node in vnode: groups[uf.find(node)].append(node)

    # external override lock: any external ancestor declares same name+desc non-static non-private
    ext_lock_memo = {}
    def external_locked(owner, mname, mdesc):
        k = (owner, mname + mdesc)
        if k in ext_lock_memo: return ext_lock_memo[k]
        locked = False
        for a in anc_cache[owner]:
            if a in internal: continue
            ac = classes.get(a)
            if not ac: continue
            aacc = ac["methods"].get((mname, mdesc))
            if aacc is not None and not (aacc & ACC_STATIC) and not (aacc & ACC_PRIVATE):
                locked = True; break
        ext_lock_memo[k] = locked
        return locked

    # manual names from ORIGINAL maps for protected classes
    def manual_method(owner, key):
        if owner in PROTECTED:
            om = (orig_custom if not owner.startswith("net/minecraft/") else orig_mcp).get(owner)
            if om and key in om.get("methods", {}):
                return om["methods"][key]
        return None

    def existing_method(owner, key):
        tm = target_map(owner)
        om = tm.get(owner)
        if om and key in om.get("methods", {}):
            return om["methods"][key]
        return None

    def orig_mname(key): return key[:key.index("(")]

    # track names that came from patches (for reporting/vote preference)
    patched_methods = set()
    for base, data in all_patches.items():
        for owner, sec in data.items():
            if owner not in internal: continue
            for k in (sec.get("methods") or {}):
                patched_methods.add((owner, k))

    processed_virtual = set()
    def vote(cands):
        # cands: list of (owner, key, name)
        vals = collections.Counter(x[2] for x in cands)
        if len(vals) == 1: return cands[0][2]
        top = max(vals.values())
        tied = [x for x in cands if vals[x[2]] == top]
        return min(tied, key=lambda x: (depth(x[0]), x[0]))[2]

    for g, members in groups.items():
        members_sorted = sorted(members, key=lambda x: (depth(x[0]), x[0], x[1]))
        for m in members: processed_virtual.add(m)
        orig_name = orig_mname(members_sorted[0][1])
        # proposals
        props = {}
        for (o, k) in members_sorted:
            if manual_method(o, k) is not None:
                props[(o, k)] = ("manual", manual_method(o, k))
            elif (o, k) in patched_methods:
                props[(o, k)] = ("patch", current_method(o, k))
            else:
                ex = existing_method(o, k)
                props[(o, k)] = ("existing", ex) if ex is not None else ("none", None)
        chosen = None
        distinct_patch = {v for kd, v in props.items() if kd[0] == "patch"}
        if any(external_locked(o, orig_mname(k), k[k.index("("):]) for (o, k) in members_sorted):
            chosen = orig_name
            report["external_locked"] += sum(1 for (o, k) in members_sorted if props[(o, k)][1] not in (None, chosen))
        else:
            manual_c = [(o, k, props[(o, k)][1]) for (o, k) in members_sorted if props[(o, k)][0] == "manual"]
            min_d = min(depth(o) for (o, k) in members_sorted)
            roots = [(o, k) for (o, k) in members_sorted if depth(o) == min_d]
            root_patch = [(o, k, props[(o, k)][1]) for (o, k) in roots if props[(o, k)][0] == "patch"]
            root_exist_ng = [(o, k, props[(o, k)][1]) for (o, k) in roots if props[(o, k)][0] == "existing" and not is_generic(props[(o, k)][1])]
            all_patch = [(o, k, props[(o, k)][1]) for (o, k) in members_sorted if props[(o, k)][0] == "patch"]
            all_exist_ng = [(o, k, props[(o, k)][1]) for (o, k) in members_sorted if props[(o, k)][0] == "existing" and not is_generic(props[(o, k)][1])]
            root_exist = [(o, k, props[(o, k)][1]) for (o, k) in roots if props[(o, k)][0] == "existing"]
            all_exist = [(o, k, props[(o, k)][1]) for (o, k) in members_sorted if props[(o, k)][0] == "existing"]
            if manual_c:
                chosen = min(sorted(manual_c, key=lambda x: depth(x[0])), key=lambda x: x[0])[2]
            elif root_patch:
                chosen = vote(root_patch)
            elif root_exist_ng:
                chosen = vote(root_exist_ng)
            elif all_patch:
                chosen = vote(all_patch)
            elif all_exist_ng:
                chosen = vote(all_exist_ng)
            elif root_exist:
                chosen = vote(root_exist)
            elif all_exist:
                chosen = vote(all_exist)
        if chosen is None: continue
        # report conflicts whenever distinct candidate names existed
        distinct = {v for (kd, v) in props.items() if v is not None}
        if len(distinct) > 1:
            report["group_conflicts"].append({"key": orig_name,
                "chosen": chosen,
                "members": [[o, depth(o), props[(o, k)][0], props[(o, k)][1]] for (o, k) in members_sorted]})
        # apply to all members (skip protected manual entries)
        for (o, k) in members_sorted:
            tm = target_map(o)
            om = tm.get(o)
            prev = om.get("methods", {}).get(k) if om else None
            if o in PROTECTED and manual_method(o, k) is not None:
                continue
            if prev != chosen:
                ensure_owner(tm, o)["methods"][k] = chosen
                if prev is None: report["propagated_new_methods"] += 1
                else: report["propagated_changed"] += 1

    # -------- non-virtual patched methods already applied remain --------
    # (patches were applied directly before group selection; virtual members get overwritten with group decision)

    # -------- collision resolution --------
    def resolve(owner):
        cls = classes[owner]
        tm = target_map(owner)
        om = tm.get(owner)
        if not om: return
        # fields: unique final field names (by name only)
        seen = {}
        for (fname, fdesc) in cls["fields"]:
            final = current_field(owner, fname, fdesc)
            if final in seen:
                base = final; i = 2
                while f"{base}_{i}" in seen: i += 1
                new = f"{base}_{i}"
                # suffix with numeric (no underscore? use base2 style? use base_2? we prefer '2' suffix style used elsewhere)
                new = f"{base}{i}"
                om.setdefault("fields", {})[fname + ":" + fdesc] = new
                report["collision_fixes"].append({"owner": owner, "kind": "field", "key": fname + ":" + fdesc, "from": final, "to": new})
                final = new
            seen[final] = (fname, fdesc)
        # methods: unique (finalName, parameterTypes) -- Java forbids return-type-only overloads
        def psig(desc): return desc[:desc.index(")") + 1]
        all_ps = {(current_method(owner, n + d), psig(d)) for (n, d) in cls["methods"]}
        seenm = set()
        for (mname, mdesc) in cls["methods"]:
            key = mname + mdesc
            final = current_method(owner, key)
            ps = psig(mdesc)
            if (final, ps) in seenm:
                base = final; i = 2
                while (f"{base}{i}", ps) in seenm or (f"{base}{i}", ps) in all_ps: i += 1
                new = f"{base}{i}"
                ensure_owner(tm, owner)["methods"][key] = new
                report["collision_fixes"].append({"owner": owner, "kind": "method", "key": key, "from": final, "to": new})
                final = new
                all_ps.add((final, ps))
            seenm.add((final, ps))

    for owner in internal: resolve(owner)

    # -------- hierarchy conflicts: same (name, params) but incompatible return types / final Object methods --------
    def is_subtype(a, b):
        if a == b: return True
        # a/b are return descriptors/type names; use classes graph for reference types
        def tname(d):
            if d.startswith("L") and d.endswith(";"): return d[1:-1]
            return None
        an, bn = tname(a), tname(b)
        if an is None or bn is None: return False
        if bn == "java/lang/Object": return True
        q = [an]; seen = set()
        while q:
            x = q.pop()
            if x in seen: continue
            seen.add(x)
            if x == bn: return True
            c = classes.get(x)
            if c:
                if c["sup"]: q.append(c["sup"])
                q.extend(c["ifaces"])
        return False
    def return_desc(desc): return desc[desc.index(")") + 1:]
    def params_sig(desc): return desc[:desc.index(")") + 1]
    desc_to_subclasses = collections.defaultdict(list)
    for c in internal:
        for (mn, md), acc in classes[c]["methods"].items():
            if mn.startswith("<") or (acc & (ACC_STATIC | ACC_PRIVATE)): continue
            desc_to_subclasses[c].append((mn, md))
    hier_fixes = []
    for owner in sorted(internal, key=lambda x: depth(x)):
        cls = classes[owner]
        anc_list = [a for a in anc_cache[owner] if a in internal]
        for (mn, md), acc in list(cls["methods"].items()):
            if mn.startswith("<") or (acc & (ACC_STATIC | ACC_PRIVATE)): continue
            key = mn + md; ps = params_sig(md); ret = return_desc(md)
            old_fname = current_method(owner, key)
            fname = old_fname
            conflict = False
            # getClass/getNotify/getNotifyAll/getWait are final in Object
            if fname in ("getClass", "notify", "notifyAll", "wait") and ps in ("()", "(J)", "(JI)") and owner != "java/lang/Object":
                conflict = True
                if fname == "getClass": fname = "getTargetClass"
            if not conflict:
                for a in anc_list:
                    for (amn, amd), aacc in classes[a]["methods"].items():
                        if amn.startswith("<") or (aacc & (ACC_STATIC | ACC_PRIVATE)): continue
                        if amd == md: continue
                        if params_sig(amd) != ps: continue
                        afname = current_method(a, amn + amd)
                        if afname == fname:
                            aret = return_desc(amd)
                            if ret != aret and not is_subtype(ret, aret):
                                conflict = True; break
                    if conflict: break
            if not conflict: continue
            # choose a new unique name for this exact-desc group (owner + same desc descendants)
            def used_names():
                used = {(current_method(owner, n + d), params_sig(d)) for (n, d) in cls["methods"]}
                for a in anc_list:
                    for (n, d) in classes[a]["methods"]:
                        used.add((current_method(a, n + d), params_sig(d)))
                return used
            def unique_name(base):
                used = used_names()
                cand = base + "Alt"; i = 2
                while (cand, ps) in used:
                    cand = base + "Alt" + str(i); i += 1
                return cand
            def unique_name_noalt(base):
                used = used_names()
                cand = base; i = 2
                while (cand, ps) in used:
                    cand = base + str(i); i += 1
                return cand
            newname = unique_name(fname) if fname != "getTargetClass" else unique_name_noalt("getTargetClass")
            # rename owner + any exact-desc descendants sharing final name
            stack = [owner]; seen = set()
            while stack:
                c = stack.pop()
                if c in seen: continue
                seen.add(c)
                if (mn, md) in classes[c]["methods"]:
                    if current_method(c, key) == old_fname:
                        ensure_owner(target_map(c), c)["methods"][key] = newname
                for d in internal:
                    if d in seen or d == owner: continue
                    if classes[d]["declared_sup_chain"] if False else False: pass
                # children found via anc_cache check
                for d in internal:
                    if d == c or d in seen: continue
                    if c in anc_cache[d] and (mn, md) in classes[d]["methods"]:
                        stack.append(d)
            hier_fixes.append({"owner": owner, "key": key, "from": fname, "to": newname})
    report["hierarchy_name_conflicts"] = len(hier_fixes)
    report["hierarchy_fixes_sample"] = hier_fixes[:30]

    # verify class maps sanity
    all_class_names = {}
    for m in (class_map, mcp_class_map):
        for k, v in m.items():
            n = v.replace(".", "/") if m is class_map else v
            all_class_names.setdefault(n.lower(), []).append(k)
    ci_coll = {k: v for k, v in all_class_names.items() if len(v) > 1}
    report["class_ci_collisions"] = len(ci_coll)

    print("=== MERGE REPORT ===")
    print("patches used:", len(all_patches), "files;", sum(p["owners"] for p in report["patches"].values()), "owner sections")
    print("applied fields:", report["applied_fields"], "applied methods:", report["applied_methods"])
    print("invalid entries:", len(report["invalid"]))
    for x in report["invalid"][:40]: print("  INVALID", x)
    print("skipped protected:", len(report["skipped_protected"]))
    for x in report["skipped_protected"][:20]: print("  PROT", x)
    print("normalized field keys:", len(report["normalized_keys"]))
    print("forced GuiButton fixes:", report["forced_gui"])
    print("external locked groups/methods:", report["external_locked"])
    print("group conflicts:", len(report["group_conflicts"]))
    for x in report["group_conflicts"][:40]: print("  CONFLICT", json.dumps(x)[:300])
    print("propagated new methods:", report["propagated_new_methods"], "changed:", report["propagated_changed"])
    print("collision fixes:", len(report["collision_fixes"]))
    for x in report["collision_fixes"][:30]: print("  COLL", x)
    print("hierarchy name conflicts fixed:", report.get("hierarchy_name_conflicts", 0))
    for x in report.get("hierarchy_fixes_sample", [])[:20]: print("  HIER", x)
    print("class CI collisions:", report["class_ci_collisions"])

    json.dump(report, open(args.report, "w", encoding="utf-8"), indent=1)
    print("wrote report", args.report)

    if args.apply:
        prev = os.path.join(REN_DIR, "prev"); os.makedirs(prev, exist_ok=True)
        shutil.copy2(os.path.join(REN_DIR, "member_map.json"), os.path.join(prev, "member_map.pre_merge.json"))
        shutil.copy2(os.path.join(REN_DIR, "mcp_member_map.json"), os.path.join(prev, "mcp_member_map.pre_merge.json"))
        with open(os.path.join(REN_DIR, "member_map.json"), "w", encoding="utf-8") as f:
            json.dump(cm, f, ensure_ascii=False, indent=2)
        with open(os.path.join(REN_DIR, "mcp_member_map.json"), "w", encoding="utf-8") as f:
            json.dump(mm, f, ensure_ascii=False, indent=2)
        print("APPLIED -> member_map.json / mcp_member_map.json (backups in renames/prev/)")

if __name__ == "__main__":
    main()
