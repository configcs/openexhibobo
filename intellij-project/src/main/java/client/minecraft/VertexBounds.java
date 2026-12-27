package client.minecraft;

import client.misc.FacingSwitchMap;
import net.minecraft.util.EnumFacing;

public class VertexBounds {
   public float minX = Float.MAX_VALUE;
   public float minY = Float.MAX_VALUE;
   public float minZ = Float.MAX_VALUE;
   public float maxX = -Float.MAX_VALUE;
   public float maxY = -Float.MAX_VALUE;
   public float maxZ = -Float.MAX_VALUE;

   public VertexBounds(int[] var1) {
      int var3 = var1.length / 4;

      for (int var4 = 0; var4 < 4; var4++) {
         int var5 = var4 * var3;
         float var6 = Float.intBitsToFloat(var1[var5]);
         float var7 = Float.intBitsToFloat(var1[var5 + 1]);
         float var8 = Float.intBitsToFloat(var1[var5 + 2]);
         if (this.minX > var6) {
            this.minX = var6;
         }

         if (this.minY > var7) {
            this.minY = var7;
         }

         if (this.minZ > var8) {
            this.minZ = var8;
         }

         if (this.maxX < var6) {
            this.maxX = var6;
         }

         if (this.maxY < var7) {
            this.maxY = var7;
         }

         if (this.maxZ < var8) {
            this.maxZ = var8;
         }
      }
   }

   public float getAmount() {
      return this.minX;
   }

   public float getAmount_2() {
      return this.minY;
   }

   public float getAmount_3() {
      return this.minZ;
   }

   public float getAmount_4() {
      return this.maxX;
   }

   public float getAmount_5() {
      return this.maxY;
   }

   public float getAmount_6() {
      return this.maxZ;
   }

   public boolean isEnumFacing(EnumFacing var1) {
      float var3;
      float var4;
      float var5;
      switch (FacingSwitchMap.valueArray[var1.ordinal()]) {
         case 1:
            var3 = this.getAmount_2();
            var4 = this.getAmount_5();
            var5 = 0.0F;
            break;
         case 2:
            var3 = this.getAmount_2();
            var4 = this.getAmount_5();
            var5 = 1.0F;
            break;
         case 3:
            var3 = this.getAmount_3();
            var4 = this.getAmount_6();
            var5 = 0.0F;
            break;
         case 4:
            var3 = this.getAmount_3();
            var4 = this.getAmount_6();
            var5 = 1.0F;
            break;
         case 5:
            var3 = this.getAmount();
            var4 = this.getAmount_4();
            var5 = 0.0F;
            break;
         case 6:
            var3 = this.getAmount();
            var4 = this.getAmount_4();
            var5 = 1.0F;
            break;
         default:
            return false;
      }

      return var3 == var5 && var4 == var5;
   }

   public boolean isEnumFacing_2(EnumFacing var1) {
      float var3;
      float var4;
      float var5;
      float var6;
      switch (FacingSwitchMap.valueArray[var1.ordinal()]) {
         case 1:
         case 2:
            var3 = this.getAmount();
            var4 = this.getAmount_4();
            var5 = this.getAmount_3();
            var6 = this.getAmount_6();
            break;
         case 3:
         case 4:
            var3 = this.getAmount();
            var4 = this.getAmount_4();
            var5 = this.getAmount_2();
            var6 = this.getAmount_5();
            break;
         case 5:
         case 6:
            var3 = this.getAmount_2();
            var4 = this.getAmount_5();
            var5 = this.getAmount_3();
            var6 = this.getAmount_6();
            break;
         default:
            return false;
      }

      return var3 == 0.0F && var4 == 1.0F && var5 == 0.0F && var6 == 1.0F;
   }
}
