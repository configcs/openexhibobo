package client.util;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;

public class NaturalProperties {
   public int rotation = 1;
   public boolean flip = false;
   public final Map[] mapArray = new Map[8];

   public NaturalProperties(String var1) {
      if (var1.equals("4")) {
         this.rotation = 4;
      } else if (var1.equals("2")) {
         this.rotation = 2;
      } else if (var1.equals("F")) {
         this.flip = true;
      } else if (var1.equals("4F")) {
         this.rotation = 4;
         this.flip = true;
      } else if (var1.equals("2F")) {
         this.rotation = 2;
         this.flip = true;
      } else {
         Config.warn("NaturalTextures: Unknown type: " + var1);
      }

   }

   public boolean isActive() {
      return this.rotation == 2 || this.rotation == 4 || this.flip;
   }

   public synchronized BakedQuad computeBakedQuad(BakedQuad var1, int var2, boolean var3) {
      int var4 = var2;
      if (var3) {
         var4 = var2 | 4;
      }

      if (var4 > 0 && var4 < this.mapArray.length) {
         Object var5 = this.mapArray[var4];
         if (var5 == null) {
            var5 = new IdentityHashMap(1);
            this.mapArray[var4] = (Map)var5;
         }

         BakedQuad var6 = (BakedQuad)((Map)var5).get(var1);
         if (var6 == null) {
            var6 = this.computeBakedQuad_2(var1, var2, var3);
            ((Map)var5).put(var1, var6);
         }

         return var6;
      } else {
         return var1;
      }
   }

   public BakedQuad computeBakedQuad_2(BakedQuad var1, int var2, boolean var3) {
      int[] var4 = var1.getVertexData();
      int var5 = var1.getTintIndex();
      EnumFacing var6 = var1.v();
      TextureAtlasSprite var7 = var1.e();
      if (!this.isBakedQuad(var1)) {
         var2 = 0;
      }

      var4 = this.computeValueArray(var4, var2, var3);
      BakedQuad var8 = new BakedQuad(var4, var5, var6, var7);
      return var8;
   }

   public int[] computeValueArray(int[] var1, int var2, boolean var3) {
      int[] var5 = (int[])var1.clone();
      int var6 = 4 - var2;
      if (var3) {
         var6 += 3;
      }

      var6 %= 4;
      int var7 = var5.length / 4;

      for(int var8 = 0; var8 < 4; ++var8) {
         int var9 = var8 * var7;
         int var10 = var6 * var7;
         var5[var10 + 4] = var1[var9 + 4];
         var5[var10 + 4 + 1] = var1[var9 + 4 + 1];
         if (var3) {
            --var6;
            if (var6 < 0) {
               var6 = 3;
            }
         } else {
            ++var6;
            if (var6 > 3) {
               var6 = 0;
            }
         }
      }

      return var5;
   }

   public boolean isBakedQuad(BakedQuad var1) {
      TextureAtlasSprite var3 = var1.e();
      float var4 = var3.getMinU();
      float var5 = var3.getMaxU();
      float var6 = var5 - var4;
      float var7 = var6 / 256.0F;
      float var8 = var3.getMinV();
      float var9 = var3.getMaxV();
      float var10 = var9 - var8;
      float var11 = var10 / 256.0F;
      int[] var12 = var1.getVertexData();
      int var13 = var12.length / 4;
      int var14 = 0;
      if (var14 < 4) {
         int var15 = var14 * var13;
         float var16 = Float.intBitsToFloat(var12[var15 + 4]);
         float var17 = Float.intBitsToFloat(var12[var15 + 4 + 1]);
         if (!this.matches(var16, var4, var7) && !this.matches(var16, var5, var7)) {
            return false;
         }

         if (!this.matches(var17, var8, var11) && !this.matches(var17, var9, var11)) {
            return false;
         }

         ++var14;
      }

      return true;
   }

   public boolean matches(float var1, float var2, float var3) {
      float var4 = net.minecraft.util.MathHelper.abs(var1 - var2);
      return var4 < var3;
   }
}
