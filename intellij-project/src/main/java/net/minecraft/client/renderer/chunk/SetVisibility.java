package net.minecraft.client.renderer.chunk;

import java.util.Set;
import net.minecraft.util.EnumFacing;

public class SetVisibility {
   public static int COUNT_FACES = 6;
   public long R;
   public static final String a = "  ";
   public static final long b = -1L;

   public void setManyVisible(Set var1) {
      for(EnumFacing var4 : client.util.DecompilerRuntime.<EnumFacing>asIterable(var1)) {
         for(EnumFacing var6 : client.util.DecompilerRuntime.<EnumFacing>asIterable(var1)) {
            this.setVisible(var4, var6, true);
         }
      }

   }

   public void setVisible(EnumFacing var1, EnumFacing var2, boolean var3) {
      this.n(var1.ordinal() + var2.ordinal() * COUNT_FACES, var3);
      this.n(var2.ordinal() + var1.ordinal() * COUNT_FACES, var3);
   }

   public void setAllVisible(boolean var1) {
      if (var1) {
         this.R = b;
      }

      this.R = 0L;
   }

   public boolean isVisible(EnumFacing var1, EnumFacing var2) {
      return this.E(var1.ordinal() + var2.ordinal() * COUNT_FACES);
   }

   public String toString() {
      StringBuilder var2 = new StringBuilder();
      var2.append(' ');
      EnumFacing[] var3 = EnumFacing.values();
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         EnumFacing var6 = var3[var5];
         var2.append(' ').append(var6.toString().toUpperCase().charAt(0));
         ++var5;
      }

      var2.append('\n');
      var3 = EnumFacing.values();
      var4 = var3.length;
      var5 = 0;
      if (var5 < var4) {
         EnumFacing var17 = var3[var5];
         var2.append(var17.toString().toUpperCase().charAt(0));
         EnumFacing[] var7 = EnumFacing.values();
         int var8 = var7.length;
         int var9 = 0;
         if (var9 < var8) {
            EnumFacing var10 = var7[var9];
            if (var17 == var10) {
               var2.append("  ");
            }

            boolean var11 = this.isVisible(var17, var10);
            var2.append(' ').append((char)(var11 ? 'Y' : 'n'));
            ++var9;
         }

         var2.append('\n');
         ++var5;
      }

      return var2.toString();
   }

   public boolean E(int var1) {
      return (this.R & (long)(1 << var1)) != 0L;
   }

   public void n(int var1, boolean var2) {
      if (var2) {
         this.u(var1);
      }

      this.D(var1);
   }

   public void u(int var1) {
      this.R |= (long)(1 << var1);
   }

   public void D(int var1) {
      this.R &= (long)(~(1 << var1));
   }

   static {
      COUNT_FACES = EnumFacing.values().length;
   }
}
