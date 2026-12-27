package client.minecraft;

import client.misc.Direction8;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

public class ModelQuadBuilder {
   public static final int CORNER_TOP_LEFT = 0;
   public static final int CORNER_TOP_RIGHT = 1;
   public static final int CORNER_BOTTOM_RIGHT;
   public static final int CORNER_BOTTOM_LEFT;
   public static final int CORNER_COUNT;

   public static BakedQuad[] computeBakedQuadArray(int var0, ConnectedProperties var1, int var2, BakedQuad var3, BlockRenderContext var4) {
      if (var1.valueArray_2 != null && var0 >= 0 && var0 < var1.valueArray_2.length) {
         int var5 = var1.valueArray_2[var0];
         if (var5 >= 0 && var5 <= var1.textureAtlasSpriteArray_2.length) {
            return computeBakedQuadArray(var5, var1.textureAtlasSpriteArray_2, var3, var4);
         }
      }

      switch (var0) {
         case 1 -> {
            return computeBakedQuadArray(0, 3, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 2 -> {
            return computeBakedQuadArray(3, var1.textureAtlasSpriteArray_2, var3, var4);
         }
         case 3 -> {
            return computeBakedQuadArray(3, 0, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 4 -> {
            return computeBakedQuadArray(0, 3, 2, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 5 -> {
            return computeBakedQuadArray(3, 0, 4, 2, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 6 -> {
            return computeBakedQuadArray(2, 4, 2, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 7 -> {
            return computeBakedQuadArray(3, 3, 4, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 8 -> {
            return computeBakedQuadArray(4, 1, 4, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 9 -> {
            return computeBakedQuadArray(4, 4, 4, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 10 -> {
            return computeBakedQuadArray(1, 4, 1, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 11 -> {
            return computeBakedQuadArray(1, 1, 4, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 12 -> {
            return computeBakedQuadArray_2(0, 2, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 13 -> {
            return computeBakedQuadArray(0, 3, 2, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 14 -> {
            return computeBakedQuadArray_2(3, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 15 -> {
            return computeBakedQuadArray(3, 0, 1, 2, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 16 -> {
            return computeBakedQuadArray(2, 4, 0, 3, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 17 -> {
            return computeBakedQuadArray(4, 2, 3, 0, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 18 -> {
            return computeBakedQuadArray(4, 4, 3, 3, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 19 -> {
            return computeBakedQuadArray(4, 2, 4, 2, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 20 -> {
            return computeBakedQuadArray(1, 4, 4, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 21 -> {
            return computeBakedQuadArray(4, 4, 1, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 22 -> {
            return computeBakedQuadArray(4, 4, 1, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 23 -> {
            return computeBakedQuadArray(4, 1, 4, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 24 -> {
            return computeBakedQuadArray(2, var1.textureAtlasSpriteArray_2, var3, var4);
         }
         case 25 -> {
            return computeBakedQuadArray(2, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 26 -> {
            return computeBakedQuadArray(1, var1.textureAtlasSpriteArray_2, var3, var4);
         }
         case 27 -> {
            return computeBakedQuadArray(1, 2, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 28 -> {
            return computeBakedQuadArray(2, 4, 2, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 29 -> {
            return computeBakedQuadArray(3, 3, 1, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 30 -> {
            return computeBakedQuadArray(2, 1, 2, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 31 -> {
            return computeBakedQuadArray(3, 3, 4, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 32 -> {
            return computeBakedQuadArray(1, 1, 1, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 33 -> {
            return computeBakedQuadArray(1, 1, 4, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 34 -> {
            return computeBakedQuadArray(4, 1, 1, 4, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 35 -> {
            return computeBakedQuadArray(1, 4, 4, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 36 -> {
            return computeBakedQuadArray_2(2, 0, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 37 -> {
            return computeBakedQuadArray(2, 1, 0, 3, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 38 -> {
            return computeBakedQuadArray_2(1, 3, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 39 -> {
            return computeBakedQuadArray(1, 2, 3, 0, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 40 -> {
            return computeBakedQuadArray(4, 1, 3, 3, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 41 -> {
            return computeBakedQuadArray(1, 2, 4, 2, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 42 -> {
            return computeBakedQuadArray(1, 4, 3, 3, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 43 -> {
            return computeBakedQuadArray(4, 2, 1, 2, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 44 -> {
            return computeBakedQuadArray(1, 4, 1, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 45 -> {
            return computeBakedQuadArray(4, 1, 1, 1, var1.textureAtlasSpriteArray_2, var2, var3, var4);
         }
         case 46 -> {
            return computeBakedQuadArray(4, var1.textureAtlasSpriteArray_2, var3, var4);
         }
         default -> {
            return computeBakedQuadArray(0, var1.textureAtlasSpriteArray_2, var3, var4);
         }
      }
   }

   public static BakedQuad[] computeBakedQuadArray(int var0, int var1, TextureAtlasSprite[] var2, int var3, BakedQuad var4, BlockRenderContext var5) {
      return computeBakedQuadArray(Direction8.LEFT, var0, Direction8.RIGHT, var1, var2, var3, var4, var5);
   }

   public static BakedQuad[] computeBakedQuadArray_2(int var0, int var1, TextureAtlasSprite[] var2, int var3, BakedQuad var4, BlockRenderContext var5) {
      return computeBakedQuadArray(Direction8.INSTANCE, var0, Direction8.DOWN, var1, var2, var3, var4, var5);
   }

   public static BakedQuad[] computeBakedQuadArray(int var0, int var1, int var2, int var3, TextureAtlasSprite[] var4, int var5, BakedQuad var6, BlockRenderContext var7) {
      return var0 == var1 ? (var2 == var3 ? computeBakedQuadArray(Direction8.INSTANCE, var0, Direction8.DOWN, var2, var4, var5, var6, var7) : computeBakedQuadArray(Direction8.INSTANCE, var0, Direction8.DOWN_LEFT, var2, Direction8.DOWN_RIGHT, var3, var4, var5, var6, var7)) : (var2 == var3 ? computeBakedQuadArray(Direction8.UP_LEFT, var0, Direction8.UP_RIGHT, var1, Direction8.DOWN, var2, var4, var5, var6, var7) : (var0 == var2 ? (var1 == var3 ? computeBakedQuadArray(Direction8.LEFT, var0, Direction8.RIGHT, var1, var4, var5, var6, var7) : computeBakedQuadArray(Direction8.LEFT, var0, Direction8.UP_RIGHT, var1, Direction8.DOWN_RIGHT, var3, var4, var5, var6, var7)) : (var1 == var3 ? computeBakedQuadArray(Direction8.UP_LEFT, var0, Direction8.DOWN_LEFT, var2, Direction8.RIGHT, var1, var4, var5, var6, var7) : computeBakedQuadArray(Direction8.UP_LEFT, var0, Direction8.UP_RIGHT, var1, Direction8.DOWN_LEFT, var2, Direction8.DOWN_RIGHT, var3, var4, var5, var6, var7))));
   }

   public static BakedQuad[] computeBakedQuadArray(int var0, TextureAtlasSprite[] var1, BakedQuad var2, BlockRenderContext var3) {
      TextureAtlasSprite var4 = var1[var0];
      return BlockModelRenderer.computeBakedQuadArray(var4, var2, var3);
   }

   public static BakedQuad[] computeBakedQuadArray(Direction8 var0, int var1, Direction8 var2, int var3, TextureAtlasSprite[] var4, int var5, BakedQuad var6, BlockRenderContext var7) {
      BakedQuad var8 = computeBakedQuad(var4[var1], var0, var5, var6, var7);
      BakedQuad var9 = computeBakedQuad(var4[var3], var2, var5, var6, var7);
      return var7.computeBakedQuadArray(var8, var9);
   }

   public static BakedQuad[] computeBakedQuadArray(Direction8 var0, int var1, Direction8 var2, int var3, Direction8 var4, int var5, TextureAtlasSprite[] var6, int var7, BakedQuad var8, BlockRenderContext var9) {
      BakedQuad var10 = computeBakedQuad(var6[var1], var0, var7, var8, var9);
      BakedQuad var11 = computeBakedQuad(var6[var3], var2, var7, var8, var9);
      BakedQuad var12 = computeBakedQuad(var6[var5], var4, var7, var8, var9);
      return var9.computeBakedQuadArray(var10, var11, var12);
   }

   public static BakedQuad[] computeBakedQuadArray(Direction8 var0, int var1, Direction8 var2, int var3, Direction8 var4, int var5, Direction8 var6, int var7, TextureAtlasSprite[] var8, int var9, BakedQuad var10, BlockRenderContext var11) {
      BakedQuad var12 = computeBakedQuad(var8[var1], var0, var9, var10, var11);
      BakedQuad var13 = computeBakedQuad(var8[var3], var2, var9, var10, var11);
      BakedQuad var14 = computeBakedQuad(var8[var5], var4, var9, var10, var11);
      BakedQuad var15 = computeBakedQuad(var8[var7], var6, var9, var10, var11);
      return var11.computeBakedQuadArray(var12, var13, var14, var15);
   }

   public static BakedQuad computeBakedQuad(TextureAtlasSprite var0, Direction8 var1, int var2, BakedQuad var3, BlockRenderContext var4) {
      switch (var1.ordinal()) {
         case 0 -> {
            return computeBakedQuad(var0, var1, 0, 0, 16, 8, var2, var3, var4);
         }
         case 1 -> {
            return computeBakedQuad(var0, var1, 8, 0, 16, 8, var2, var3, var4);
         }
         case 2 -> {
            return computeBakedQuad(var0, var1, 8, 0, 16, 16, var2, var3, var4);
         }
         case 3 -> {
            return computeBakedQuad(var0, var1, 8, 8, 16, 16, var2, var3, var4);
         }
         case 4 -> {
            return computeBakedQuad(var0, var1, 0, 8, 16, 16, var2, var3, var4);
         }
         case 5 -> {
            return computeBakedQuad(var0, var1, 0, 8, 8, 16, var2, var3, var4);
         }
         case 6 -> {
            return computeBakedQuad(var0, var1, 0, 0, 8, 16, var2, var3, var4);
         }
         case 7 -> {
            return computeBakedQuad(var0, var1, 0, 0, 8, 8, var2, var3, var4);
         }
         default -> {
            return var3;
         }
      }
   }

   public static BakedQuad computeBakedQuad(TextureAtlasSprite var0, Direction8 var1, int var2, int var3, int var4, int var5, int var6, BakedQuad var7, BlockRenderContext var8) {
      Map[][] var9 = BlockModelRenderer.getMapMatrix();
      if (var9 == null) {
         return var7;
      } else {
         int var10 = var0.getIndexInMap();
         if (var10 >= 0 && var10 < var9.length) {
            Map[] var11 = var9[var10];
            if (var11 == null) {
               var11 = new Map[Direction8.VALUES.length];
               var9[var10] = var11;
            }

            Object var12 = var11[var1.ordinal()];
            if (var12 == null) {
               var12 = new IdentityHashMap(1);
               var11[var1.ordinal()] = (Map)var12;
            }

            BakedQuad var13 = (BakedQuad)((Map)var12).get(var7);
            if (var13 == null) {
               var13 = computeBakedQuad(var7, var0, var6, var2, var3, var4, var5);
               ((Map)var12).put(var7, var13);
            }

            return var13;
         } else {
            return var7;
         }
      }
   }

   public static BakedQuad computeBakedQuad(BakedQuad var0, TextureAtlasSprite var1, int var2, int var3, int var4, int var5, int var6) {
      int[] var8 = (int[])var0.getVertexData().clone();
      TextureAtlasSprite var9 = var0.e();

      for(int var10 = 0; var10 < 4; ++var10) {
         remapVertexUV(var8, var10, var9, var1, var2, var3, var4, var5, var6);
      }

      BakedQuad var11 = new BakedQuad(var8, var0.getTintIndex(), var0.v(), var1);
      return var11;
   }

   public static void remapVertexUV(int[] var0, int var1, TextureAtlasSprite var2, TextureAtlasSprite var3, int var4, int var5, int var6, int var7, int var8) {
      int var10 = var0.length / 4;
      int var11 = var10 * var1;
      float var12 = Float.intBitsToFloat(var0[var11 + 4]);
      float var13 = Float.intBitsToFloat(var0[var11 + 4 + 1]);
      double var14 = var2.getSpriteU16(var12);
      double var16 = var2.getSpriteV16(var13);
      float var18 = Float.intBitsToFloat(var0[var11]);
      float var19 = Float.intBitsToFloat(var0[var11 + 1]);
      float var20 = Float.intBitsToFloat(var0[var11 + 2]);
      float var21;
      float var22;
      switch (var4) {
         case 0:
            var21 = var18;
            var22 = 1.0F - var20;
            break;
         case 1:
            var21 = var18;
            var22 = var20;
            break;
         case 2:
            var21 = 1.0F - var18;
            var22 = 1.0F - var19;
            break;
         case 3:
            var21 = var18;
            var22 = 1.0F - var19;
            break;
         case 4:
            var21 = var20;
            var22 = 1.0F - var19;
            break;
         case 5:
            var21 = 1.0F - var20;
            var22 = 1.0F - var19;
            break;
         default:
            return;
      }

      float var23 = 15.968F;
      float var24 = 15.968F;
      if (var14 < (double)var5) {
         var21 = (float)((double)var21 + ((double)var5 - var14) / (double)var23);
         var14 = (double)var5;
      }

      if (var14 > (double)var7) {
         var21 = (float)((double)var21 - (var14 - (double)var7) / (double)var23);
         var14 = (double)var7;
      }

      if (var16 < (double)var6) {
         var22 = (float)((double)var22 + ((double)var6 - var16) / (double)var24);
         var16 = (double)var6;
      }

      if (var16 > (double)var8) {
         var22 = (float)((double)var22 - (var16 - (double)var8) / (double)var24);
         var16 = (double)var8;
      }

      switch (var4) {
         case 0:
            var18 = var21;
            var20 = 1.0F - var22;
            break;
         case 1:
            var18 = var21;
            var20 = var22;
            break;
         case 2:
            var18 = 1.0F - var21;
            var19 = 1.0F - var22;
            break;
         case 3:
            var18 = var21;
            var19 = 1.0F - var22;
            break;
         case 4:
            var20 = var21;
            var19 = 1.0F - var22;
            break;
         case 5:
            var20 = 1.0F - var21;
            var19 = 1.0F - var22;
            break;
         default:
            return;
      }

      var0[var11 + 4] = Float.floatToRawIntBits(var3.getInterpolatedU(var14));
      var0[var11 + 4 + 1] = Float.floatToRawIntBits(var3.getInterpolatedV(var16));
      var0[var11] = Float.floatToRawIntBits(var18);
      var0[var11 + 1] = Float.floatToRawIntBits(var19);
      var0[var11 + 2] = Float.floatToRawIntBits(var20);
   }

   static {
      long[] var0 = new long[]{-3253116308547436541L, -8149563554962341884L, 3751389629358538754L};
      CORNER_BOTTOM_RIGHT = (int)var0[2];
      CORNER_COUNT = (int)var0[1];
      CORNER_BOTTOM_LEFT = (int)var0[0];
   }
}
