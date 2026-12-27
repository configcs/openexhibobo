package client.minecraft;

import net.minecraft.src.Config;
import net.minecraft.world.World;

public class CustomLightmap {
   public CustomColormap customColormap = null;
   public final float[][] amountMatrix = new float[16][3];
   public final float[][] amountMatrix_2 = new float[16][3];
   public static final long LIGHTMAP_ALPHA_MASK = -5926087865200017408L;

   public CustomLightmap(CustomColormap var1) {
      this.customColormap = var1;
   }

   public CustomColormap getCustomColormap() {
      return this.customColormap;
   }

   public boolean isWorld(World var1, float var2, int[] var3, boolean var4) {
      if (this.customColormap == null) {
         return false;
      } else {
         int var6 = this.customColormap.getHeight();
         if (var4 && var6 < 64) {
            return false;
         } else {
            int var7 = this.customColormap.getWidth();
            if (var7 < 16) {
               logError("Invalid lightmap width: " + var7);
               this.customColormap = null;
               return false;
            } else {
               int var8 = 0;
               if (var4) {
                  var8 = var7 * 16 * 2;
               }

               float var9 = 1.1666666F * (var1.getSunBrightnessBody(1.0F) - 0.2F);
               if (var1.getLastLightningBolt() > 0) {
                  var9 = 1.0F;
               }

               var9 = Config.clamp01(var9);
               float var10 = var9 * (float)(var7 - 1);
               float var11 = Config.clamp01(var2 + 0.5F) * (float)(var7 - 1);
               float var12 = Config.clamp01(Config.getGameSettings().gammaSetting);
               boolean var13 = var12 > 1.0E-4F;
               float[][] var14 = this.customColormap.getAmountMatrix();
               this.interpolateRows(var14, var10, var8, var7, this.amountMatrix);
               this.interpolateRows(var14, var11, var8 + 16 * var7, var7, this.amountMatrix_2);
               float[] var15 = new float[3];

               for(int var16 = 0; var16 < 16; ++var16) {
                  for(int var17 = 0; var17 < 16; ++var17) {
                     for(int var18 = 0; var18 < 3; ++var18) {
                        float var19 = Config.clamp01(this.amountMatrix[var16][var18] + this.amountMatrix_2[var17][var18]);
                        if (var13) {
                           float var20 = 1.0F - var19;
                           var20 = 1.0F - var20 * var20 * var20 * var20;
                           var19 = var12 * var20 + (1.0F - var12) * var19;
                        }

                        var15[var18] = var19;
                     }

                     int var22 = (int)(var15[0] * 255.0F);
                     int var23 = (int)(var15[1] * 255.0F);
                     int var25 = (int)(var15[2] * 255.0F);
                     var3[var16 * 16 + var17] = (int)LIGHTMAP_ALPHA_MASK | var22 << 16 | var23 << 8 | var25;
                  }
               }

               return true;
            }
         }
      }
   }

   public void interpolateRows(float[][] var1, float var2, int var3, int var4, float[][] var5) {
      int var7 = (int)Math.floor((double)var2);
      int var8 = (int)Math.ceil((double)var2);
      if (var7 == var8) {
         for(int var9 = 0; var9 < 16; ++var9) {
            float[] var10 = var1[var3 + var9 * var4 + var7];
            float[] var11 = var5[var9];
            System.arraycopy(var10, 0, var11, 0, 3);
         }
      } else {
         float var16 = 1.0F - (var2 - (float)var7);
         float var17 = 1.0F - ((float)var8 - var2);

         for(int var18 = 0; var18 < 16; ++var18) {
            float[] var12 = var1[var3 + var18 * var4 + var7];
            float[] var13 = var1[var3 + var18 * var4 + var8];
            float[] var14 = var5[var18];

            for(int var15 = 0; var15 < 3; ++var15) {
               var14[var15] = var12[var15] * var16 + var13[var15] * var17;
            }
         }
      }

   }

   public static void logInfo(String var0) {
      Config.info("CustomColors: " + var0);
   }

   public static void logError(String var0) {
      Config.warn("CustomColors: " + var0);
   }
}
