package client.minecraft;

import net.minecraft.world.World;

public class LightmapBlender {
   public final CustomLightmap customLightmap;
   public final CustomLightmap customLightmap_2;
   public final CustomLightmap customLightmap_3;
   public int[] valueArray = new int[0];
   public int[] valueArray_2 = new int[0];

   public LightmapBlender(CustomLightmap var1, CustomLightmap var2, CustomLightmap var3) {
      if (var2 != null || var3 != null) {
         if (var2 == null) {
            var2 = var1;
         }

         if (var3 == null) {
            var3 = var2;
         }
      }

      this.customLightmap = var1;
      this.customLightmap_2 = var2;
      this.customLightmap_3 = var3;
   }

   public boolean isWorld(World var1, float var2, int[] var3, boolean var4, float var5) {
      if (this.customLightmap_2 == null && this.customLightmap_3 == null) {
         return this.customLightmap.isWorld(var1, var2, var3, var4);
      } else {
         int var6 = var1.provider.getDimensionId();
         if (var6 != 1 && var6 != -1) {
            float var7 = var1.getRainStrength(var5);
            float var8 = var1.getThunderStrength(var5);
            float var9 = 1.0E-4F;
            boolean var10 = var7 > var9;
            boolean var11 = var8 > var9;
            if (!var10 && !var11) {
               return this.customLightmap.isWorld(var1, var2, var3, var4);
            } else {
               if (var7 > 0.0F) {
                  var8 /= var7;
               }

               float var12 = 1.0F - var7;
               float var13 = var7 - var8;
               if (this.valueArray.length != var3.length) {
                  this.valueArray = new int[var3.length];
                  this.valueArray_2 = new int[var3.length];
               }

               int var14 = 0;
               int[][] var15 = new int[][]{var3, this.valueArray, this.valueArray_2};
               float[] var16 = new float[3];
               if (var12 > var9 && this.customLightmap.isWorld(var1, var2, var15[var14], var4)) {
                  var16[var14] = var12;
                  ++var14;
               }

               if (var13 > var9 && this.customLightmap_2 != null && this.customLightmap_2.isWorld(var1, var2, var15[var14], var4)) {
                  var16[var14] = var13;
                  ++var14;
               }

               if (var8 > var9 && this.customLightmap_3 != null && this.customLightmap_3.isWorld(var1, var2, var15[var14], var4)) {
                  var16[var14] = var8;
                  ++var14;
               }

               return var14 == 2 ? this.matches(var15[0], var16[0], var15[1], var16[1]) : var14 != 3 || this.matches(var15[0], var16[0], var15[1], var16[1], var15[2], var16[2]);
            }
         } else {
            return this.customLightmap.isWorld(var1, var2, var3, var4);
         }
      }
   }

   public boolean matches(int[] var1, float var2, int[] var3, float var4) {
      if (var3.length != var1.length) {
         return false;
      } else {
         for(int var6 = 0; var6 < var1.length; ++var6) {
            int var7 = var1[var6];
            int var8 = var7 >> 16 & 255;
            int var9 = var7 >> 8 & 255;
            int var10 = var7 & 255;
            int var11 = var3[var6];
            int var12 = var11 >> 16 & 255;
            int var13 = var11 >> 8 & 255;
            int var14 = var11 & 255;
            int var15 = (int)((float)var8 * var2 + (float)var12 * var4);
            int var16 = (int)((float)var9 * var2 + (float)var13 * var4);
            int var17 = (int)((float)var10 * var2 + (float)var14 * var4);
            var1[var6] = -16777216 | var15 << 16 | var16 << 8 | var17;
         }

         return true;
      }
   }

   public boolean matches(int[] var1, float var2, int[] var3, float var4, int[] var5, float var6) {
      if (var3.length == var1.length && var5.length == var1.length) {
         for(int var8 = 0; var8 < var1.length; ++var8) {
            int var9 = var1[var8];
            int var10 = var9 >> 16 & 255;
            int var11 = var9 >> 8 & 255;
            int var12 = var9 & 255;
            int var13 = var3[var8];
            int var14 = var13 >> 16 & 255;
            int var15 = var13 >> 8 & 255;
            int var16 = var13 & 255;
            int var17 = var5[var8];
            int var18 = var17 >> 16 & 255;
            int var19 = var17 >> 8 & 255;
            int var20 = var17 & 255;
            int var21 = (int)((float)var10 * var2 + (float)var14 * var4 + (float)var18 * var6);
            int var22 = (int)((float)var11 * var2 + (float)var15 * var4 + (float)var19 * var6);
            int var23 = (int)((float)var12 * var2 + (float)var16 * var4 + (float)var20 * var6);
            var1[var8] = -16777216 | var21 << 16 | var22 << 8 | var23;
         }

         return true;
      } else {
         return false;
      }
   }
}
