#!/usr/bin/env python3
"""Fix remaining JDK17/25 compile blockers."""
import os, re
ROOT = os.path.join(os.environ["USERPROFILE"], "Documents", "Default Project", "via-release-crack")
SRC = os.path.join(ROOT, "readable-src")

def edit(rel, fn):
    p = os.path.join(SRC, rel)
    s = open(p, encoding="utf-8", errors="replace").read(); s2 = fn(s)
    if s2 == s: print("NO CHANGE", rel)
    else: open(p, "w", encoding="utf-8").write(s2)

def main():
    # GuiAltLogin lambda$ method name conflict
    edit("exhibition/gui/altmanager/GuiAltLogin.java", lambda s: s.replace("lambda$", "handler$"))
    # ViaMCP line 66 method ref
    edit("client/minecraft/ViaMCP.java", lambda s: s.replace("ViaMCP::lambda$new$6", "(com.viaversion.viaversion.api.protocol.packet.PacketWrapper p0) -> lambda$new$6(var6, p0)"))
    # PathContext super() position
    edit("client/misc/PathContext.java", lambda s: s.replace("""   public PathContext(@NotNull Set var1, @NotNull PacketGateCondition var2) {
      if (var1 == null) {
         throwNullCheck(0);
      }

      if (var2 == null) {
         throwNullCheck(1);
      }

      super();
      this.directions = var1;""", """   public PathContext(@NotNull Set var1, @NotNull PacketGateCondition var2) {
      super();
      if (var1 == null) {
         throwNullCheck(0);
      }

      if (var2 == null) {
         throwNullCheck(1);
      }

      this.directions = var1;"""))
    # ModuleCondition super()/this() position
    edit("client/util/ModuleCondition.java", lambda s: s.replace("""   public ModuleCondition(@NotNull Module var1, @Nullable PacketGateCondition var2) {
      if (var1 == null) {
         checkModuleNotNull(0);
      }

      super();
      this.conditionMet = false;""", """   public ModuleCondition(@NotNull Module var1, @Nullable PacketGateCondition var2) {
      super();
      if (var1 == null) {
         checkModuleNotNull(0);
      }

      this.conditionMet = false;""").replace("""   public ModuleCondition(@NotNull Module var1) {
      if (var1 == null) {
         checkModuleNotNull(1);
      }

      this(var1, (PacketGateCondition)null);
   }""", """   public ModuleCondition(@NotNull Module var1) {
      this(var1, (PacketGateCondition)null);
      if (var1 == null) {
         checkModuleNotNull(1);
      }
   }"""))
    # BlockChest pattern
    edit("net/minecraft/block/BlockChest.java", lambda s: s.replace("""      if (!(var4 instanceof Object var5)) {
         return null;
      } else if (this.isBlocked(var1, var2)) {
         return null;
      } else {""", """      if (!(var4 instanceof ILockableContainer)) {
         return null;
      }

      ILockableContainer var5 = (ILockableContainer)var4;
      if (this.isBlocked(var1, var2)) {
         return null;
      } else {"""))
    print("fix5 applied")

if __name__ == "__main__":
    main()
