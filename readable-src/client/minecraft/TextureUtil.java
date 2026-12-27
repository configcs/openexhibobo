package client.minecraft;

import client.minecraft.optifine.CustomTextureManager;
import java.awt.Dimension;
import java.nio.IntBuffer;
import java.util.ArrayList;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.src.Config;
import org.lwjgl.opengl.GL11;

public class TextureUtil {
   public final String textureName;
   public final int width;
   public final int height;
   public final int[] valueArray;
   public final boolean useMipmaps;
   public final int[][] valueMatrix;
   public IntBuffer[] intBufferArray;
   public final Dimension[] dimensionArray;

   public TextureUtil(String var1, int var2, int var3, int[] var4, boolean var5) {
      this.textureName = var1;
      this.width = var2;
      this.height = var3;
      this.valueArray = var4;
      this.useMipmaps = var5;
      this.dimensionArray = computeDimensionArray(var2, var3, var1);
      this.valueMatrix = computeValueMatrix(var4, var2, var3, this.dimensionArray);
      if (var5) {
         this.intBufferArray = computeIntBufferArray(this.dimensionArray, this.valueMatrix);
      }

   }

   public static Dimension[] computeDimensionArray(int var0, int var1, String var2) {
      int var4 = CustomTextureManager.nextPowerOfTwo(var0);
      int var5 = CustomTextureManager.nextPowerOfTwo(var1);
      if (var4 == var0 && var5 == var1) {
         ArrayList var6 = new ArrayList();
         int var7 = var4;
         int var8 = var5;

         while(true) {
            var7 /= 2;
            var8 /= 2;
            if (var7 <= 0 && var8 <= 0) {
               Dimension[] var14 = (Dimension[])var6.toArray(new Dimension[var6.size()]);
               return var14;
            }

            if (var7 <= 0) {
               var7 = 1;
            }

            if (var8 <= 0) {
               var8 = 1;
            }

            int var9 = var7 * var8 * 4;
            Dimension var10 = new Dimension(var7, var8);
            var6.add(var10);
         }
      } else {
         Config.warn("Mipmaps not possible (power of 2 dimensions needed), texture: " + var2 + ", dim: " + var0 + "x" + var1);
         return new Dimension[0];
      }
   }

   public static int[][] computeValueMatrix(int[] var0, int var1, int var2, Dimension[] var3) {
      int[] var5 = var0;
      int var6 = var1;
      boolean var7 = true;
      int[][] var8 = new int[var3.length][];

      for(int var9 = 0; var9 < var3.length; ++var9) {
         Dimension var10 = var3[var9];
         int var11 = var10.width;
         int var12 = var10.height;
         int[] var13 = new int[var11 * var12];
         var8[var9] = var13;
         int var14 = var9 + 1;
         if (var7) {
            for(int var15 = 0; var15 < var11; ++var15) {
               for(int var16 = 0; var16 < var12; ++var16) {
                  int var17 = var5[var15 * 2 + var16 * 2 * var6];
                  int var18 = var5[var15 * 2 + 1 + var16 * 2 * var6];
                  int var19 = var5[var15 * 2 + 1 + (var16 * 2 + 1) * var6];
                  int var20 = var5[var15 * 2 + (var16 * 2 + 1) * var6];
                  int var21 = blendColors(var17, var18, var19, var20);
                  var13[var15 + var16 * var11] = var21;
               }
            }
         }

         var5 = var13;
         var6 = var11;
         if (var11 <= 1 || var12 <= 1) {
            var7 = false;
         }
      }

      return var8;
   }

   public static int blendColors(int var0, int var1, int var2, int var3) {
      int var4 = blendColors(var0, var1);
      int var5 = blendColors(var2, var3);
      int var6 = blendColors(var4, var5);
      return var6;
   }

   public static int blendColors(int var0, int var1) {
      int var3 = (var0 & -16777216) >> 24 & 255;
      int var4 = (var1 & -16777216) >> 24 & 255;
      int var5 = (var3 + var4) / 2;
      if (var3 == 0 && var4 == 0) {
         var3 = 1;
         var4 = 1;
      }

      if (var3 == 0) {
         var0 = var1;
         var5 /= 2;
      }

      if (var4 == 0) {
         var1 = var0;
         var5 /= 2;
      }

      int var6 = (var0 >> 16 & 255) * var3;
      int var7 = (var0 >> 8 & 255) * var3;
      int var8 = (var0 & 255) * var3;
      int var9 = (var1 >> 16 & 255) * var4;
      int var10 = (var1 >> 8 & 255) * var4;
      int var11 = (var1 & 255) * var4;
      int var12 = (var6 + var9) / (var3 + var4);
      int var13 = (var7 + var10) / (var3 + var4);
      int var14 = (var8 + var11) / (var3 + var4);
      return var5 << 24 | var12 << 16 | var13 << 8 | var14;
   }

   public int averageColors(int var1, int var2) {
      int var3 = (var1 & -16777216) >> 24 & 255;
      int var4 = (var2 & -16777216) >> 24 & 255;
      return (var3 + var2 >> 1 << 24) + ((var3 & 16711422) + (var4 & 16711422) >> 1);
   }

   public static IntBuffer[] computeIntBufferArray(Dimension[] var0, int[][] var1) {
      if (var0 == null) {
         return null;
      } else {
         IntBuffer[] var3 = new IntBuffer[var0.length];

         for(int var4 = 0; var4 < var0.length; ++var4) {
            Dimension var5 = var0[var4];
            int var6 = var5.width * var5.height;
            IntBuffer var7 = GLAllocation.createDirectIntBuffer(var6);
            int[] var8 = var1[var4];
            var7.clear();
            var7.put(var8);
            var7.clear();
            var3[var4] = var7;
         }

         return var3;
      }
   }

   public static void allocateMipmaps(int var0, int var1, String var2) {
      Dimension[] var4 = computeDimensionArray(var0, var1, var2);
      int var5 = 0;
      if (var5 < var4.length) {
         Dimension var6 = var4[var5];
         int var7 = var6.width;
         int var8 = var6.height;
         int var9 = var5 + 1;
         GL11.glTexImage2D(3553, var9, 6408, var7, var8, 0, 32993, 33639, (IntBuffer)null);
         ++var5;
      }

   }
}
