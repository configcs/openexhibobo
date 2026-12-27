#!/usr/bin/env python3
"""Third-pass compile fixes after method-ref cascades."""
import os, re, sys, collections
ROOT = os.path.join(os.environ["USERPROFILE"], "Documents", "Default Project", "via-release-crack")
TMP = os.path.join(os.environ["TEMP"], "opencode", "via-crack")
SRC = os.path.join(ROOT, "readable-src")
sys.path.insert(0, os.path.join(ROOT, "tools"))
import autofix as af

def find_file(name):
    for dp, dn, fn in os.walk(SRC):
        if name in fn: return os.path.join(dp, name)
    return None

def edit(p, fn):
    if not p or not os.path.isfile(p): return False
    s = open(p, encoding="utf-8", errors="replace").read(); s2 = fn(s)
    if s2 != s: open(p, "w", encoding="utf-8").write(s2); return True
    return False

def main():
    recs = af.read_errors()
    print("errors before pass3:", len(recs), flush=True)
    print("method refs fixed:", af.fix_method_refs(recs), flush=True)
    print("not public fixed:", af.fix_not_public(recs), flush=True)
    # Array.newInstance remaining casts
    for name, old, new in [
        ("AbstractManager.java", "this.objArray = Array.newInstance(this.clazz, var1);", "this.objArray = (Object[]) Array.newInstance(this.clazz, var1);"),
        ("ThreadSafeBoundList.java", "this.h = Array.newInstance(var1, var2);", "this.h = (Object[]) Array.newInstance(var1, var2);"),
        ("Cartesian.java", "return Array.newInstance(var0, var1);", "return (Object[]) Array.newInstance(var0, var1);"),
    ]:
        p = find_file(name)
        edit(p, lambda s, old=old, new=new: s.replace(old, new))
    # GuiSpectator line 103 restore interface method s()
    p = find_file("GuiSpectator.java")
    edit(p, lambda s: s.replace("this.n.getSelectedSlot().b().getFormattedText()", "this.n.s().b().getFormattedText()"))
    # MicrosoftAccount Map$Entry -> Map.Entry
    p = find_file("MicrosoftAccount.java")
    edit(p, lambda s: s.replace("java.util.Map$Entry", "java.util.Map.Entry"))
    # PacketMapping canonical ctor -> remove explicit ctor
    p = find_file("PacketMapping.java")
    edit(p, lambda s: re.sub(r'\n   public PacketMapping\(ProtocolVersion var1.*?\n   \}\n', '\n', s, count=1, flags=re.S))
    # Protocol1203Fix cast type
    p = find_file("Protocol1203Fix.java")
    edit(p, lambda s: s.replace("(ClientboundPacketType)null", "(com.viaversion.viaversion.protocols.v1_20to1_20_2.packet.ClientboundPacket1_20_2)null"))
    # EntityGuardian U_int usages
    p = find_file("EntityGuardian.java")
    edit(p, lambda s: s.replace("this.U()", "this.U_int()"))
    p = find_file("EntityGuardian$AIGuardianAttack.java")
    if p: edit(p, lambda s: s.replace("this.theEntity.U()", "this.theEntity.U_int()"))
    # ImGuiModulePanel render public (in case fix_not_public missed due overloaded)
    p = find_file("ImGuiModulePanel.java")
    edit(p, lambda s: s.replace("\n   void render() {", "\n   public void render() {"))
    # EntityGuardian U_int maybe calls in other files? search next compile
    print("pass3 done", flush=True)

if __name__ == "__main__":
    main()
