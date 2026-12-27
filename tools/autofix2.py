#!/usr/bin/env python3
"""Second-pass compile fixer: method refs (captured==0) + targeted decompiler quirk repairs."""
import os, re, sys, collections
ROOT = os.path.join(os.environ["USERPROFILE"], "Documents", "Default Project", "via-release-crack")
TMP = os.path.join(os.environ["TEMP"], "opencode", "via-crack")
SRC = os.path.join(ROOT, "readable-src")
ERR = os.path.join(TMP, "compile_run", "err.txt")
sys.path.insert(0, os.path.join(ROOT, "tools"))
import autofix as af

def find_file(name):
    for dp, dn, fn in os.walk(SRC):
        if name in fn: return os.path.join(dp, name)
    return None

def edit(path, fn):
    if not path or not os.path.isfile(path): return False
    s = open(path, encoding="utf-8", errors="replace").read()
    s2 = fn(s)
    if s2 != s: open(path, "w", encoding="utf-8").write(s2); return True
    return False

def main():
    recs = af.read_errors()
    print("errors before pass2:", len(recs), flush=True)
    # rerun method refs with captured==0 allowed
    print("method refs fixed:", af.fix_method_refs(recs), flush=True)
    # rerun for-each for remaining
    print("for-each fixed:", af.fix_for_each(recs), flush=True)

    # Array.newInstance return type
    byfile = collections.defaultdict(set)
    for r in recs:
        if r["msg"] == "incompatible types: Object cannot be converted to Object[]" and "Array.newInstance(" in r["src"]:
            byfile[r["path"]].add(r["line"])
        if r["msg"].startswith("incompatible types: Object[] cannot be converted to ") and ".toArray(" in r["src"]:
            byfile[r["path"]].add(r["line"])
    fixed_cast = 0
    for path, lns in byfile.items():
        lines = open(path, encoding="utf-8", errors="replace").read().splitlines(keepends=True)
        for ln in lns:
            if ln-1 >= len(lines): continue
            body = lines[ln-1]; ob = body
            m = re.match(r'^(\s*)(.*?)(Array\.newInstance\()(.*)$', body)
            if m and "Object[]" in body and "(Object[])" not in body:
                body = m.group(1) + m.group(2) + "(Object[])" + m.group(3) + m.group(4)
            m2 = re.match(r'^(\s*)(.*= )(.*?)(\.toArray\(.*)$', body)
            if m2 and ".toArray(" in body:
                # target type from javac error not tracked here; look for new Type[
                tm = re.search(r'new ([A-Za-z0-9_$]+)\[', body)
                if tm:
                    body = m2.group(1) + m2.group(2) + "(" + tm.group(1) + "[]) (" + m2.group(3) + m2.group(4) + ")"
            if body != ob:
                lines[ln-1] = body; fixed_cast += 1
        open(path, "w", encoding="utf-8", errors="writelines") if False else open(path, "w", encoding="utf-8").writelines(lines)
    print("array casts fixed:", fixed_cast, flush=True)

    # Team$EnumVisible / EnumParticleTypes / BlockFlower EnumFlowerType toArray explicit
    for name, repls in [
        ("Team$EnumVisible.java", [("return R.keySet().toArray(new String[R.size()]);", "return (String[]) R.keySet().toArray(new String[R.size()]);")]),
        ("EnumParticleTypes.java", [("PARTICLE_NAMES = var6.toArray(new String[var6.size()]);", "PARTICLE_NAMES = (String[]) var6.toArray(new String[var6.size()]);")]),
        ("BlockFlower$EnumFlowerType.java", [("TYPES_FOR_BLOCK[var9.ordinal()] = var10.toArray(new BlockFlower$EnumFlowerType[var10.size()]);", "TYPES_FOR_BLOCK[var9.ordinal()] = (BlockFlower$EnumFlowerType[]) var10.toArray(new BlockFlower$EnumFlowerType[var10.size()]);")]),
    ]:
        p = find_file(name)
        for a, b in repls: edit(p, lambda s, a=a, b=b: s.replace(a, b))

    # PathContext
    p = find_file("PathContext.java")
    def fix_pc(s):
        s = s.replace("String var3 = new Object[var10001];", "Object[] var3 = new Object[var10001];")
        s = s.replace("Object var2;", "RuntimeException var2;")
        return s
    edit(p, fix_pc)

    # EnumConnectionState BiMap
    p = find_file("EnumConnectionState.java")
    edit(p, lambda s: s.replace("Object var3 = (BiMap)this.directionMaps.get(var1);", "BiMap var3 = (BiMap)this.directionMaps.get(var1);"))

    # EnumFacing$Axis, EnumFacing$Plane, BlockFlower$EnumFlowerType$1 bridge param fix
    for p in [find_file("EnumFacing$Axis.java"), find_file("EnumFacing$Plane.java"), find_file("BlockFlower$EnumFlowerType$1.java")]:
        edit(p, lambda s: re.sub(r'(return this\.apply\(\((?:EnumFacing|BlockFlower\$EnumFlowerType)\))var1(\);)', r'\1param1\2', s))

    # SpotifyManager missing var declaration
    p = find_file("SpotifyManager.java")
    edit(p, lambda s: s.replace("         var3 = this.spotifyApi.setRepeatModeOnUsersPlayback(var2).build().execute();", "         Object var3 = this.spotifyApi.setRepeatModeOnUsersPlayback(var2).build().execute();"))

    # ViaLoadingBasePlatform
    p = find_file("ViaLoadingBasePlatform.java")
    edit(p, lambda s: s.replace("return super.getUnsupportedSoftwareClasses();", "return java.util.Collections.emptyList();"))

    # clickGuiTheme in component/Panel
    p = find_file("Panel.java")
    # find correct Panel containing clickGuiTheme
    for dp, dn, fn in os.walk(SRC):
        if "Panel.java" in fn:
            pp = os.path.join(dp, "Panel.java"); ss = open(pp, encoding="utf-8", errors="replace").read()
            if "clickGuiTheme;" in ss:
                ss2 = re.sub(r'(?m)^(\s*)(?!public\b)([A-Za-z0-9_$.<>]+\s+clickGuiTheme;)', r'\1public \2', ss)
                if ss2 != ss: open(pp, "w", encoding="utf-8").write(ss2)
    # also all files that declare other not-public members from errors e.g. any residual
    af.fix_not_public(recs)

    # ViaPacketTranslator record accessor
    p = find_file("ViaPacketTranslator.java")
    edit(p, lambda s: s.replace("var1.protocolVersion == null || var0.olderThan(var1.protocolVersion)", "var1.protocolVersion() == null || var0.olderThan(var1.protocolVersion())"))

    # PacketMapping canonical ctor public
    p = find_file("PacketMapping.java")
    edit(p, lambda s: s.replace("\n   PacketMapping(ProtocolVersion var1", "\n   public PacketMapping(ProtocolVersion var1"))

    # SpectatorMenu duplicate s(): rename int s() -> getSelectedSlot, update GuiSpectator callers
    p = find_file("SpectatorMenu.java")
    edit(p, lambda s: s.replace("   public int s() {\n      return this.B;\n   }", "   public int getSelectedSlot() {\n      return this.B;\n   }"))
    p = find_file("GuiSpectator.java")
    edit(p, lambda s: s.replace("this.n.s()", "this.n.getSelectedSlot()"))

    # World (boolean)null
    p = find_file("World.java")
    edit(p, lambda s: s.replace("(boolean)null", "false"))

    # override conflicts: rename subclass method declarations
    p = find_file("EntityPlayerSP.java"); edit(p, lambda s: s.replace("public void W() {", "public void W_void() {"))
    p = find_file("EntityGuardian.java"); edit(p, lambda s: s.replace("public int U() {", "public int U_int() {"))
    p = find_file("PacketSendThread.java"); edit(p, lambda s: s.replace("public void stop() {", "public void stopThread() {"))
    p = find_file("SessionHeartbeat.java"); edit(p, lambda s: s.replace("public void stop() {", "public void stopThread() {"))
    p = find_file("GuiShaders.java")
    edit(p, lambda s: s.replace("public boolean isShiftKeyDown() {", "public boolean isShiftKeyDownInstance() {"))
    p = find_file("ShaderOptionTooltipProvider.java")
    edit(p, lambda s: s.replace("public String[] computeTextArray(String var1) {", "public String[] computeTextArrayForLine(String var1) {"))
    # bridge method removals
    p = find_file("PacketBuffer.java")
    edit(p, lambda s: s.replace("\n   public int compareTo(Object var1) {\n      return this.compareTo((ByteBuf)var1);\n   }\n", "\n"))
    p = find_file("NetHandlerLoginServer$1.java")
    edit(p, lambda s: s.replace("\n   public void operationComplete(Future var1) throws Exception {\n      this.operationComplete((ChannelFuture)var1);\n   }\n", "\n"))

    # ViaPacketDirection enum super call
    p = find_file("ViaPacketDirection.java")
    edit(p, lambda s: s.replace("      super(name, ordinal);\n", ""))

    # EnchantmentHelper short cast
    p = find_file("EnchantmentHelper.java")
    edit(p, lambda s: s.replace("(short)(Integer)var0.get(var5)", "(short)(int)(Integer)var0.get(var5)"))

    # FolderResourcePack ambiguous listFiles
    p = find_file("FolderResourcePack.java")
    edit(p, lambda s: s.replace("var3.listFiles(DirectoryFileFilter.DIRECTORY)", "var3.listFiles((java.io.FileFilter)DirectoryFileFilter.DIRECTORY)"))

    # BlockFluidRenderer var68/var6 fix
    p = find_file("BlockFluidRenderer.java")
    def fix_bfr(s):
        s = s.replace("   public boolean renderFluid(IBlockAccess var1, IBlockState var2, BlockPos var3, WorldRenderer var4) {\n      int var68;\n      try {",
                      "   public boolean renderFluid(IBlockAccess var1, IBlockState var2, BlockPos var3, WorldRenderer var4) {\n      int var68;\n      boolean varResult = false;\n      try {")
        s = s.replace("         var68 = var6;\n      } finally {", "         varResult = var6;\n      } finally {")
        s = s.replace("      return (boolean)var68;", "      return varResult;")
        return s
    edit(p, fix_bfr)

    # Aimbot autoWall.getValue()
    p = find_file("Aimbot.java")
    edit(p, lambda s: s.replace("return this.autoWall.getValue()\n", "return ((Boolean)this.autoWall.getValue()).booleanValue()\n"))

    # EntityWither boolean/int var21
    p = find_file("EntityWither.java")
    def fix_ew(s):
        s = s.replace("      var21 = this.isArmored();\n", "      boolean var21flag = this.isArmored();\n")
        s = s.replace("      if (var21 && this.worldObj.rand.nextInt(4) == 0) {", "      if (var21flag && this.worldObj.rand.nextInt(4) == 0) {")
        return s
    edit(p, fix_ew)

    # BCrypt var10 boolean? inspect: replace (boolean)3 with 1 (byte/int)
    p = find_file("BCrypt.java")
    edit(p, lambda s: s.replace("var10 = (boolean)3;", "var10 = 3;"))

    print("pass2 done", flush=True)

if __name__ == "__main__":
    main()
