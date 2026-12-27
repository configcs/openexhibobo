package net.minecraft.network.play.server;

import java.util.EnumSet;
import java.util.Iterator;
import java.util.Set;

public enum S08PacketPlayerPosLook$EnumFlags {
   X(0),
   Y(1),
   Z(2),
   Y_ROT(3),
   X_ROT(4);

   public final int q;
   public static final S08PacketPlayerPosLook$EnumFlags[] $VALUES = V();

   S08PacketPlayerPosLook$EnumFlags(int arg2) {
      this.q = arg2;
   }

   public int l() {
      return 1 << this.q;
   }

   public boolean g(int var1) {
      return (var1 & this.l()) == this.l();
   }

   public static Set A(int var0) {
      EnumSet var2 = EnumSet.noneOf(S08PacketPlayerPosLook$EnumFlags.class);
      S08PacketPlayerPosLook$EnumFlags[] var3 = values();
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         S08PacketPlayerPosLook$EnumFlags var6 = var3[var5];
         if (var6.g(var0)) {
            var2.add(var6);
         }

         var5++;
      }

      return var2;
   }

   public static int t(Set var0) {
      int var2 = 0;
      Iterator var3 = var0.iterator();
      if (var3.hasNext()) {
         S08PacketPlayerPosLook$EnumFlags var4 = (S08PacketPlayerPosLook$EnumFlags)var3.next();
         var2 |= var4.l();
      }

      return var2;
   }

   public static S08PacketPlayerPosLook$EnumFlags[] V() {
      return new S08PacketPlayerPosLook$EnumFlags[]{X, Y, Z, Y_ROT, X_ROT};
   }
}
