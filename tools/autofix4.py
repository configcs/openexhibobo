#!/usr/bin/env python3
"""Fourth-pass: VF-swapped file compile fixes."""
import os, re, sys
ROOT = os.path.join(os.environ["USERPROFILE"], "Documents", "Default Project", "via-release-crack")
TMP = os.path.join(os.environ["TEMP"], "opencode", "via-crack")
SRC = os.path.join(ROOT, "readable-src")
sys.path.insert(0, os.path.join(ROOT, "tools"))
import autofix as af

def find_file(name):
    for dp, dn, fn in os.walk(SRC):
        if name in fn: return os.path.join(dp, name)
    return None

def edit(name, fn):
    p = find_file(name) if not os.path.isabs(name) else name
    if not p or not os.path.isfile(p): print("MISSING", name); return False
    s = open(p, encoding="utf-8", errors="replace").read(); s2 = fn(s)
    if s2 != s: open(p, "w", encoding="utf-8").write(s2); return True
    return False

def main():
    recs = af.read_errors()
    print("before", len(recs), flush=True)
    print("methodrefs", af.fix_method_refs(recs), "foreach", af.fix_for_each(recs), "notpublic", af.fix_not_public(recs), flush=True)
    # RendererLivingEntity / TileEntitySkullRenderer bridge param names
    edit("RendererLivingEntity.java", lambda s: s.replace("(EntityLivingBase)var1", "(EntityLivingBase)param1"))
    edit("TileEntitySkullRenderer.java", lambda s: s.replace("(TileEntitySkull)var1", "(TileEntitySkull)param1"))
    edit("ChatController$ChatChannelListener.java", lambda s: s.replace("public ChatController$ChatChannelListener(final ChatController param1, String nullx) {\n      this.C = var1;", "public ChatController$ChatChannelListener(final ChatController var1, String nullx) {\n      this.C = var1;"))
    # GuiShaders
    edit("GuiShaders.java", lambda s: s.replace("   public boolean isShiftKeyDown() {\n      return isShiftKeyDown();\n   }", "   public boolean isShiftKeyDownInstance() {\n      return GuiScreen.isShiftKeyDown();\n   }"))
    # GuiOverlayDebug
    edit("GuiOverlayDebug.java", lambda s: s.replace("EnumChatFormatting.GREEN + var20", "\"\" + EnumChatFormatting.GREEN + var20").replace("EnumChatFormatting.RED + var20", "\"\" + EnumChatFormatting.RED + var20"))
    # HUD / NetHandlerPlayServer / BlockModelRenderer / Shaders / ExpressionParser toArray casts
    edit("HUD.java", lambda s: s.replace("Setting[] var4 = var3.toArray(", "Setting[] var4 = (Setting[]) var3.toArray("))
    edit("NetHandlerPlayServer.java", lambda s: s.replace("new S3APacketTabComplete(var3.toArray(", "new S3APacketTabComplete((String[]) var3.toArray("))
    edit("BlockModelRenderer.java", lambda s: s.replace("ConnectedProperties[] var8 = var1.toArray(", "ConnectedProperties[] var8 = (ConnectedProperties[]) var1.toArray(").replace("ConnectedProperties[] var5 = var4.toArray(", "ConnectedProperties[] var5 = (ConnectedProperties[]) var4.toArray(").replace("return var1.toArray(new String[var1.size()]);", "return (String[]) var1.toArray(new String[var1.size()]);"))
    def fix_shaders(s):
        s = s.replace("Integer[] var3 = shaderPackDimensions.toArray(", "Integer[] var3 = (Integer[]) shaderPackDimensions.toArray(")
        s = s.replace("return var5.size() <= 0 ? null : var5.toArray(", "return var5.size() <= 0 ? null : (TextureUnit[]) var5.toArray(")
        s = s.replace("return var6.toArray(new ShaderOption[var6.size()]);", "return (ShaderOption[]) var6.toArray(new ShaderOption[var6.size()]);")
        s = s.replace("return var10.toArray(new ShaderOption[var10.size()]);", "return (ShaderOption[]) var10.toArray(new ShaderOption[var10.size()]);")
        s = s.replace("return var2.toArray(new ShaderOption[var2.size()]);", "return (ShaderOption[]) var2.toArray(new ShaderOption[var2.size()]);")
        return s
    edit("Shaders.java", fix_shaders)
    edit("ExpressionParser.java", lambda s: s.replace("return var2.toArray(new ShaderExpressionValue[var2.size()]);", "return (ShaderExpressionValue[]) var2.toArray(new ShaderExpressionValue[var2.size()]);"))
    # GuiAltManager stream collect casts
    def fix_gam(s):
        out = []
        for line in s.splitlines(keepends=True):
            m = re.match(r'^(\s*)List (var\d+) = (var\d+)\.stream\(\)(.*)(;\s*)$', line)
            if m and "(List)" not in line:
                line = m.group(1) + "List " + m.group(2) + " = (List) (" + m.group(3) + ".stream()" + m.group(4) + ")" + m.group(5)
            out.append(line)
        return "".join(out)
    edit("GuiAltManager.java", fix_gam)
    # TileEntityChest multi-line for-each
    def fix_chest(s):
        pat = re.compile(r'for \(EntityPlayer var7 : this\.worldObj\s*\.getEntitiesWithinAABB\(\s*EntityPlayer\.class, new AxisAlignedBB\(([^\n]+)\)\s*\)\) \{', re.S)
        return pat.sub(lambda m: "for (EntityPlayer var7 : client.util.DecompilerRuntime.<EntityPlayer>asIterable(this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, new AxisAlignedBB(" + m.group(1).strip() + ")))) {", s)
    edit("TileEntityChest.java", fix_chest)
    # ViaPacketTranslator
    def fix_vpt(s):
        s = s.replace("var27.biConsumer.accept", "var27.getBiConsumer().accept")
        s = s.replace("var27.biConsumer_2.accept", "var27.getBiConsumer_2().accept")
        s = s.replace("var1.protocolVersion == null || var0.olderThan(var1.protocolVersion)", "var1.getProtocolVersion() == null || var0.olderThan(var1.getProtocolVersion())")
        s = s.replace("Class<Protocol1_20_5To1_20_3> var30 = null;", "Class var30 = null;")
        return s
    edit("ViaPacketTranslator.java", fix_vpt)
    # Boolean getValue property casts
    for name in ["BlockButton.java", "BlockLever.java", "BlockRailPowered.java", "BlockTrapDoor.java", "BlockTripWireHook.java"]:
        def fix_prop(s):
            s = re.sub(r'((?<!Boolean\))\b(?:var\d+))\.getValue\((POWERED|OPEN)\)', r'((Boolean)\1.getValue(\2))', s)
            return s
        edit(name, fix_prop)
    print("pass4 done", flush=True)

if __name__ == "__main__":
    main()
