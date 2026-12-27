package client.minecraft;

import client.util.ModelLoader;
import client.util.ResourcePackUtil;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.block.BlockGlass;
import net.minecraft.block.BlockPane;
import net.minecraft.block.BlockQuartz;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.BlockStainedGlass;
import net.minecraft.block.BlockStainedGlassPane;
import net.minecraft.block.state.BlockStateBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.init.Blocks;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.biome.BiomeGenBase;

public class BlockModelRenderer {
   public static Map[] mapArray = null;
   public static Map[] mapArray_2 = null;
   public static Map[][] mapMatrix = null;
   public static ConnectedProperties[][] connectedPropertiesMatrix = null;
   public static ConnectedProperties[][] connectedPropertiesMatrix_2 = null;
   public static boolean multipass = false;
   public static final int SIDE_NONE = -1;
   public static final int Y_NEG_DOWN = 0;
   public static final int Y_POS_UP = 1;
   public static final int Z_NEG_NORTH = 2;
   public static final int Z_POS_SOUTH = 3;
   public static final int X_NEG_WEST = 4;
   public static final int X_POS_EAST = 5;
   public static final int Y_AXIS = 0;
   public static final int Z_AXIS = 1;
   public static final int X_AXIS = 2;
   public static final IBlockState iBlockState = Blocks.air.getDefaultState();
   public static TextureAtlasSprite textureAtlasSprite = null;
   public static final BlockDirection[] blockDirectionArray = new BlockDirection[]{
      BlockDirection.WEST, BlockDirection.EAST, BlockDirection.NORTH, BlockDirection.SOUTH
   };
   public static final BlockDirection[] blockDirectionArray_2 = new BlockDirection[]{
      BlockDirection.WEST, BlockDirection.EAST, BlockDirection.SOUTH, BlockDirection.NORTH
   };
   public static final BlockDirection[] blockDirectionArray_3 = new BlockDirection[]{
      BlockDirection.EAST, BlockDirection.WEST, BlockDirection.DOWN, BlockDirection.INSTANCE
   };
   public static final BlockDirection[] blockDirectionArray_4 = new BlockDirection[]{
      BlockDirection.WEST, BlockDirection.EAST, BlockDirection.DOWN, BlockDirection.INSTANCE
   };
   public static final BlockDirection[] blockDirectionArray_5 = new BlockDirection[]{
      BlockDirection.NORTH, BlockDirection.SOUTH, BlockDirection.DOWN, BlockDirection.INSTANCE
   };
   public static final BlockDirection[] blockDirectionArray_6 = new BlockDirection[]{
      BlockDirection.SOUTH, BlockDirection.NORTH, BlockDirection.DOWN, BlockDirection.INSTANCE
   };
   public static final BlockDirection[] blockDirectionArray_7 = new BlockDirection[]{
      BlockDirection.WEST, BlockDirection.EAST, BlockDirection.INSTANCE, BlockDirection.DOWN
   };
   public static final BlockDirection[] blockDirectionArray_8 = new BlockDirection[]{
      BlockDirection.NORTH, BlockDirection.SOUTH, BlockDirection.INSTANCE, BlockDirection.DOWN
   };
   public static final BlockDirection[] blockDirectionArray_9 = new BlockDirection[]{
      BlockDirection.NORTH_EAST, BlockDirection.NORTH_WEST, BlockDirection.SOUTH_EAST, BlockDirection.SOUTH_WEST
   };
   public static final BlockDirection[] blockDirectionArray_10 = new BlockDirection[]{
      BlockDirection.SOUTH_EAST, BlockDirection.SOUTH_WEST, BlockDirection.NORTH_EAST, BlockDirection.NORTH_WEST
   };
   public static final BlockDirection[] blockDirectionArray_11 = new BlockDirection[]{
      BlockDirection.DOWN_WEST, BlockDirection.DOWN_EAST, BlockDirection.UP_WEST, BlockDirection.UP_EAST
   };
   public static final BlockDirection[] blockDirectionArray_12 = new BlockDirection[]{
      BlockDirection.DOWN_EAST, BlockDirection.DOWN_WEST, BlockDirection.UP_EAST, BlockDirection.UP_WEST
   };
   public static final BlockDirection[] blockDirectionArray_13 = new BlockDirection[]{
      BlockDirection.DOWN_SOUTH, BlockDirection.DOWN_NORTH, BlockDirection.UP_SOUTH, BlockDirection.UP_NORTH
   };
   public static final BlockDirection[] blockDirectionArray_14 = new BlockDirection[]{
      BlockDirection.DOWN_NORTH, BlockDirection.DOWN_SOUTH, BlockDirection.UP_NORTH, BlockDirection.UP_SOUTH
   };
   public static final BlockDirection[] blockDirectionArray_15 = new BlockDirection[]{
      BlockDirection.UP_EAST, BlockDirection.UP_WEST, BlockDirection.DOWN_EAST, BlockDirection.DOWN_WEST
   };
   public static final BlockDirection[] blockDirectionArray_16 = new BlockDirection[]{
      BlockDirection.UP_SOUTH, BlockDirection.UP_NORTH, BlockDirection.DOWN_SOUTH, BlockDirection.DOWN_NORTH
   };
   public static final TextureAtlasSprite textureAtlasSprite_2 = new TextureAtlasSprite("<default>");

   public static BakedQuad[] computeBakedQuadArray(IBlockAccess var0, IBlockState var1, BlockPos var2, BakedQuad var3, BlockRenderContext var4) {
      TextureAtlasSprite var5 = var3.e();
      if (var5 == null) {
         return var4.getBakedQuadArrayForBakedQuad(var3);
      } else {
         Block var6 = var1.getBlock();
         if (isIBlockAccess(var0, var1, var2, var3, var4)) {
            var3 = computeBakedQuad(textureAtlasSprite, var3);
            return var4.getBakedQuadArrayForBakedQuad(var3);
         } else {
            EnumFacing var7 = var3.v();
            return computeBakedQuadArray(var0, var1, var2, var7, var3, var4);
         }
      }
   }

   public static boolean isIBlockAccess(IBlockAccess var0, IBlockState var1, BlockPos var2, BakedQuad var3, BlockRenderContext var4) {
      Block var5 = var1.getBlock();
      if (var5 instanceof BlockPane) {
         TextureAtlasSprite var6 = var3.e();
         if (var6.getIconName().startsWith("minecraft:blocks/glass_pane_top")) {
            IBlockState var14 = var0.getBlockState(var2.offset(var3.v()));
            return var14 == var1;
         }
      }

      if (var5 instanceof BlockPane) {
         EnumFacing var13 = var3.v();
         if (var13 != EnumFacing.UP && var13 != EnumFacing.DOWN) {
            return false;
         } else if (!var3.e2()) {
            return false;
         } else {
            BlockPos var7 = var2.offset(var3.v());
            IBlockState var8 = var0.getBlockState(var7);
            if (var8.getBlock() != var5) {
               return false;
            } else if (var5 == Blocks.stained_glass_pane && var8.getValue(BlockStainedGlassPane.COLOR) != var1.getValue(BlockStainedGlassPane.COLOR)) {
               return false;
            } else {
               var8 = var8.getBlock().getActualState(var8, var0, var7);
               double var9 = var3.I();
               if (var9 < 0.4) {
                  return (Boolean)var8.getValue(BlockPane.WEST);
               } else if (var9 > 0.6) {
                  return (Boolean)var8.getValue(BlockPane.EAST);
               } else {
                  double var11 = var3.L();
                  if (var11 < 0.4) {
                     return (Boolean)var8.getValue(BlockPane.NORTH);
                  } else {
                     return var11 <= 0.6 ? true : (Boolean)var8.getValue(BlockPane.SOUTH);
                  }
               }
            }
         }
      } else {
         return false;
      }
   }

   public static BakedQuad[] computeBakedQuadArray(TextureAtlasSprite var0, BakedQuad var1, BlockRenderContext var2) {
      if (var0 == null) {
         return null;
      }

      if (var0 == textureAtlasSprite_2) {
         return var2.getBakedQuadArrayForBakedQuad(var1);
      }

      BakedQuad var3 = computeBakedQuad(var0, var1);
      return var2.getBakedQuadArrayForBakedQuad(var3);
   }

   public static synchronized BakedQuad computeBakedQuad(TextureAtlasSprite var0, BakedQuad var1) {
      if (mapArray == null) {
         return var1;
      }

      int var2 = var0.getIndexInMap();
      if (var2 >= 0 && var2 < mapArray.length) {
         Map var3 = mapArray[var2];
         if (var3 == null) {
            var3 = new IdentityHashMap(1);
            mapArray[var2] = var3;
         }

         BakedQuad var4 = (BakedQuad)var3.get(var1);
         if (var4 == null) {
            var4 = computeBakedQuad(var1, var0);
            var3.put(var1, var4);
         }

         return var4;
      } else {
         return var1;
      }
   }

   public static synchronized BakedQuad computeBakedQuad(TextureAtlasSprite var0, BakedQuad var1, int var2) {
      if (mapArray_2 == null) {
         return null;
      }

      if (var0 == null) {
         return null;
      }

      int var3 = var0.getIndexInMap();
      if (var3 >= 0 && var3 < mapArray_2.length) {
         Map var4 = mapArray_2[var3];
         if (var4 == null) {
            var4 = new EnumMap<>(EnumFacing.class);
            mapArray_2[var3] = var4;
         }

         EnumFacing var5 = var1.v();
         BakedQuad var6 = (BakedQuad)var4.get(var5);
         if (var6 == null) {
            var6 = ModelLoader.computeBakedQuad(var5, var0, var2);
            var4.put(var5, var6);
         }

         return var6;
      } else {
         return null;
      }
   }

   public static BakedQuad computeBakedQuad(BakedQuad var0, TextureAtlasSprite var1) {
      int[] var3 = (int[])var0.getVertexData().clone();
      TextureAtlasSprite var4 = var0.e();
      int var5 = 0;
      if (var5 < 4) {
         fixVertex(var3, var5, var4, var1);
         var5++;
      }

      return new BakedQuad(var3, var0.getTintIndex(), var0.v(), var1);
   }

   public static void fixVertex(int[] var0, int var1, TextureAtlasSprite var2, TextureAtlasSprite var3) {
      int var4 = var0.length / 4;
      int var5 = var4 * var1;
      float var6 = Float.intBitsToFloat(var0[var5 + 4]);
      float var7 = Float.intBitsToFloat(var0[var5 + 4 + 1]);
      double var8 = var2.getSpriteU16(var6);
      double var10 = var2.getSpriteV16(var7);
      var0[var5 + 4] = Float.floatToRawIntBits(var3.getInterpolatedU(var8));
      var0[var5 + 4 + 1] = Float.floatToRawIntBits(var3.getInterpolatedV(var10));
   }

   public static BakedQuad[] computeBakedQuadArray(
      IBlockAccess var0, IBlockState var1, BlockPos var2, EnumFacing var3, BakedQuad var4, BlockRenderContext var5
   ) {
      BakedQuad[] var7 = computeBakedQuadArray(var0, var1, var2, var3, var4, true, 0, var5);
      if (!multipass) {
         return var7;
      }

      if (var7.length == 1 && var7[0] == var4) {
         return var7;
      }

      List var8 = var5.toQuadList(var7);

      for (int var9 = 0; var9 < var8.size(); var9++) {
         BakedQuad var10 = (BakedQuad)var8.get(var9);
         BakedQuad var11 = var10;

         for (int var12 = 0; var12 < 3; var12++) {
            BakedQuad[] var13 = computeBakedQuadArray(var0, var1, var2, var3, var11, false, var12 + 1, var5);
            if (var13.length != 1 || var13[0] == var11) {
               break;
            }

            var11 = var13[0];
         }

         var8.set(var9, var11);
      }

      for (int var14 = 0; var14 < var7.length; var14++) {
         var7[var14] = (BakedQuad)var8.get(var14);
      }

      return var7;
   }

   public static BakedQuad[] computeBakedQuadArray(
      IBlockAccess var0, IBlockState var1, BlockPos var2, EnumFacing var3, BakedQuad var4, boolean var5, int var6, BlockRenderContext var7
   ) {
      Block var9 = var1.getBlock();
      if (!(var1 instanceof BlockStateBase var10)) {
         return var7.getBakedQuadArrayForBakedQuad(var4);
      } else {
         TextureAtlasSprite var11 = var4.e();
         if (connectedPropertiesMatrix_2 != null) {
            int var12 = var11.getIndexInMap();
            if (var12 >= 0 && var12 < connectedPropertiesMatrix_2.length) {
               ConnectedProperties[] var13 = connectedPropertiesMatrix_2[var12];
               if (var13 != null) {
                  int var14 = getIntForEnumFacing(var3);
                  int var15 = 0;
                  if (var15 < var13.length) {
                     ConnectedProperties var16 = var13[var15];
                     if (var16 != null && var16.matches(var10.k())) {
                        BakedQuad[] var17 = computeBakedQuadArray(var16, var0, var10, var2, var14, var4, var6, var7);
                        if (var17 != null) {
                           return var17;
                        }
                     }

                     var15++;
                  }
               }
            }
         }

         if (connectedPropertiesMatrix != null && var5) {
            int var18 = var7.getBlockId();
            if (var18 >= 0 && var18 < connectedPropertiesMatrix.length) {
               ConnectedProperties[] var19 = connectedPropertiesMatrix[var18];
               if (var19 != null) {
                  int var20 = getIntForEnumFacing(var3);
                  int var22 = 0;
                  if (var22 < var19.length) {
                     ConnectedProperties var24 = var19[var22];
                     if (var24 != null && var24.isTextureAtlasSprite(var11)) {
                        BakedQuad[] var25 = computeBakedQuadArray(var24, var0, var10, var2, var20, var4, var6, var7);
                        if (var25 != null) {
                           return var25;
                        }
                     }

                     var22++;
                  }
               }
            }
         }

         return var7.getBakedQuadArrayForBakedQuad(var4);
      }
   }

   public static int getIntForEnumFacing(EnumFacing var0) {
      if (var0 == null) {
         return -1;
      }

      switch (QWEnumSwitchMap.valueArray[var0.ordinal()]) {
         case 1:
            return 0;
         case 2:
            return 1;
         case 3:
            return 5;
         case 4:
            return 4;
         case 5:
            return 2;
         case 6:
            return 3;
         default:
            return -1;
      }
   }

   public static EnumFacing computeEnumFacing(int var0) {
      switch (var0) {
         case 0:
            return EnumFacing.DOWN;
         case 1:
            return EnumFacing.UP;
         case 2:
            return EnumFacing.NORTH;
         case 3:
            return EnumFacing.SOUTH;
         case 4:
            return EnumFacing.WEST;
         case 5:
            return EnumFacing.EAST;
         default:
            return EnumFacing.UP;
      }
   }

   public static BakedQuad[] computeBakedQuadArray(
      ConnectedProperties var0, IBlockAccess var1, BlockStateBase var2, BlockPos var3, int var4, BakedQuad var5, int var6, BlockRenderContext var7
   ) {
      int var8 = 0;
      int var9 = var2.e();
      int var10 = var9;
      Block var11 = var2.getBlock();
      if (var11 instanceof BlockRotatedPillar) {
         var8 = getWoodAxis(var4, var9);
         if (var0.getMaxMetadata() <= 3) {
            var10 = var9 & 3;
         }
      }

      if (var11 instanceof BlockQuartz) {
         var8 = getQuartzAxis(var4, var9);
         if (var0.getMaxMetadata() <= 2 && var10 > 2) {
            var10 = 2;
         }
      }

      if (!var0.matches(var2.k(), var10)) {
         return null;
      }

      if (var4 >= 0 && var0.faces != 63) {
         int var12 = var4;
         if (var8 != 0) {
            var12 = fixSideByAxis(var4, var8);
         }

         if ((1 << var12 & var0.faces) == 0) {
            return null;
         }
      }

      int var14 = var3.getY();
      if (var0.intRangeList != null && !var0.intRangeList.matches(var14)) {
         return null;
      }

      if (var0.biomeGenBaseArray != null) {
         BiomeGenBase var13 = var1.getBiomeGenForCoords(var3);
         if (!var0.isBiomeGenBase(var13)) {
            return null;
         }
      }

      if (var0.nbtTagValue != null) {
         String var15 = TileEntityNameHelper.getTileEntityName(var1, var3);
         if (!var0.nbtTagValue.matchesValue(var15)) {
            return null;
         }
      }

      TextureAtlasSprite var16 = var5.e();
      switch (var0.method) {
         case 1:
            return computeBakedQuadArray(computeTextureAtlasSprite(var0, var1, var2, var3, var8, var4, var16, var9, var7), var5, var7);
         case 2:
            return computeBakedQuadArray(computeTextureAtlasSprite(var0, var1, var2, var3, var8, var4, var16, var9), var5, var7);
         case 3:
            return computeBakedQuadArray(computeTextureAtlasSprite_5(var0, var1, var2, var3, var8, var4, var16, var9), var5, var7);
         case 4:
            return computeBakedQuadArray(computeTextureAtlasSprite(var0, var1, var2, var3, var4), var5, var7);
         case 5:
            return computeBakedQuadArray(computeTextureAtlasSprite(var0, var3, var4), var5, var7);
         case 6:
            return computeBakedQuadArray(computeTextureAtlasSprite_2(var0, var1, var2, var3, var8, var4, var16, var9), var5, var7);
         case 7:
            return computeBakedQuadArray(computeTextureAtlasSprite(var0), var5, var7);
         case 8:
            return computeBakedQuadArray(computeTextureAtlasSprite_3(var0, var1, var2, var3, var8, var4, var16, var9), var5, var7);
         case 9:
            return computeBakedQuadArray(computeTextureAtlasSprite_4(var0, var1, var2, var3, var8, var4, var16, var9), var5, var7);
         case 10:
            if (var6 == 0) {
               return computeBakedQuadArray(var0, var1, var2, var3, var8, var4, var5, var9, var7);
            }
         default:
            return null;
         case 11:
            return computeBakedQuadArray_2(var0, var1, var2, var3, var8, var4, var5, var9, var7);
         case 12:
            return computeBakedQuadArray(var0, var5, var7);
         case 13:
            return computeBakedQuadArray(var0, var1, var2, var3, var4, var5, var7);
         case 14:
            return computeBakedQuadArray(var0, var3, var4, var5, var7);
         case 15:
            return computeBakedQuadArray_3(var0, var1, var2, var3, var8, var4, var5, var9, var7);
      }
   }

   public static int fixSideByAxis(int var0, int var1) {
      switch (var1) {
         case 0:
            return var0;
         case 1:
            switch (var0) {
               case 0:
                  return 2;
               case 1:
                  return 3;
               case 2:
                  return 1;
               case 3:
                  return 0;
               default:
                  return var0;
            }
         case 2:
            switch (var0) {
               case 0:
                  return 4;
               case 1:
                  return 5;
               case 2:
               case 3:
               default:
                  return var0;
               case 4:
                  return 1;
               case 5:
                  return 0;
            }
         default:
            return var0;
      }
   }

   public static int getWoodAxis(int var0, int var1) {
      int var2 = (var1 & 12) >> 2;
      switch (var2) {
         case 1:
            return 2;
         case 2:
            return 1;
         default:
            return 0;
      }
   }

   public static int getQuartzAxis(int var0, int var1) {
      switch (var1) {
         case 3:
            return 2;
         case 4:
            return 1;
         default:
            return 0;
      }
   }

   public static TextureAtlasSprite computeTextureAtlasSprite(ConnectedProperties var0, IBlockAccess var1, BlockStateBase var2, BlockPos var3, int var4) {
      if (var0.textureAtlasSpriteArray_2.length == 1) {
         return var0.textureAtlasSpriteArray_2[0];
      }

      int var6 = var4 / var0.symmetry * var0.symmetry;
      if (var0.linked) {
         BlockPos var7 = var3.down();
         IBlockState var8 = var1.getBlockState(var7);
         if (var8.getBlock() == var2.getBlock()) {
            var3 = var7;
            var7 = var7.down();
            if (var7.getY() < 0) {
            }

            var8 = var1.getBlockState(var7);
         }
      }

      int var13 = Config.getBlockHash(var3, var6) & 2147483647;
      int var15 = 0;
      if (var15 < var0.randomLoops) {
         var13 = Config.hash(var13);
         var15++;
      }

      var15 = 0;
      if (var0.valueArray_3 == null) {
         var15 = var13 % var0.textureAtlasSpriteArray_2.length;
      }

      int var9 = var13 % var0.weightSum;
      int[] var10 = var0.valueArray_4;
      int var11 = 0;
      if (var11 < var10.length) {
         if (var9 < var10[var11]) {
            var15 = var11;
         }

         var11++;
      }

      return var0.textureAtlasSpriteArray_2[var15];
   }

   public static TextureAtlasSprite computeTextureAtlasSprite(ConnectedProperties var0) {
      return var0.textureAtlasSpriteArray_2[0];
   }

   public static TextureAtlasSprite computeTextureAtlasSprite(ConnectedProperties var0, BlockPos var1, int var2) {
      if (var0.textureAtlasSpriteArray_2.length == 1) {
         return var0.textureAtlasSpriteArray_2[0];
      }

      int var4 = var1.getX();
      int var5 = var1.getY();
      int var6 = var1.getZ();
      int var7 = 0;
      int var8 = 0;
      switch (var2) {
         case 0:
            var7 = var4;
            var8 = -var6 - 1;
            break;
         case 1:
            var7 = var4;
            var8 = var6;
            break;
         case 2:
            var7 = -var4 - 1;
            var8 = -var5;
            break;
         case 3:
            var7 = var4;
            var8 = -var5;
            break;
         case 4:
            var7 = var6;
            var8 = -var5;
            break;
         case 5:
            var7 = -var6 - 1;
            var8 = -var5;
      }

      var7 %= var0.width;
      var8 %= var0.height;
      if (var7 < 0) {
         var7 += var0.width;
      }

      if (var8 < 0) {
         var8 += var0.height;
      }

      int var9 = var8 * var0.width + var7;
      return var0.textureAtlasSpriteArray_2[var9];
   }

   public static TextureAtlasSprite computeTextureAtlasSprite(
      ConnectedProperties var0,
      IBlockAccess var1,
      IBlockState var2,
      BlockPos var3,
      int var4,
      int var5,
      TextureAtlasSprite var6,
      int var7,
      BlockRenderContext var8
   ) {
      int var9 = getCtmIndex(var0, var1, var2, var3, var4, var5, var6, var7, var8);
      return var0.textureAtlasSpriteArray_2[var9];
   }

   public static synchronized BakedQuad[] computeBakedQuadArray(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, int var4, int var5, BakedQuad var6, int var7, BlockRenderContext var8
   ) {
      TextureAtlasSprite var9 = var6.e();
      int var10 = getCtmIndex(var0, var1, var2, var3, var4, var5, var9, var7, var8);
      return ModelQuadBuilder.computeBakedQuadArray(var10, var0, var5, var6, var8);
   }

   public static BakedQuad[] computeBakedQuadArray_2(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, int var4, int var5, BakedQuad var6, int var7, BlockRenderContext var8
   ) {
      if (!var6.U()) {
         return null;
      }

      TextureAtlasSprite var10 = var6.e();
      BlockDirection[] var11 = computeBlockDirectionArray(var5, var4);
      boolean[] var12 = var8.getFlagArray();
      int var13 = 0;
      if (var13 < 4) {
         var12[var13] = isConnectedProperties(var0, var1, var2, var11[var13].getBlockPosForBlockPos(var3), var5, var10, var7);
         var13++;
      }

      BlockModelList var24 = var8.computeBlockModelList(var0.enumWorldBlockLayer);

      Object var14;
      try {
         if (!var12[0] || !var12[1] || !var12[2] || !var12[3]) {
            if (var12[0] && var12[1] && var12[2]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[5], var6, var0.tintIndex), var0.iBlockState);
               var14 = null;
               return (BakedQuad[])var14;
            }

            if (var12[0] && var12[2] && var12[3]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[6], var6, var0.tintIndex), var0.iBlockState);
               var14 = null;
               return (BakedQuad[])var14;
            }

            if (var12[1] && var12[2] && var12[3]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[12], var6, var0.tintIndex), var0.iBlockState);
               var14 = null;
               return (BakedQuad[])var14;
            }

            if (var12[0] && var12[1] && var12[3]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[13], var6, var0.tintIndex), var0.iBlockState);
               var14 = null;
               return (BakedQuad[])var14;
            }

            BlockDirection[] var15 = computeBlockDirectionArray_2(var5, var4);
            boolean[] var16 = var8.getFlagArray_2();
            int var17 = 0;
            if (var17 < 4) {
               var16[var17] = isConnectedProperties(var0, var1, var2, var15[var17].getBlockPosForBlockPos(var3), var5, var10, var7);
               var17++;
            }

            if (var12[1] && var12[2]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[3], var6, var0.tintIndex), var0.iBlockState);
               if (var16[3]) {
                  var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[16], var6, var0.tintIndex), var0.iBlockState);
               }

               Object var34 = null;
               return (BakedQuad[])var34;
            }

            if (var12[0] && var12[2]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[4], var6, var0.tintIndex), var0.iBlockState);
               if (var16[2]) {
                  var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[14], var6, var0.tintIndex), var0.iBlockState);
               }

               Object var33 = null;
               return (BakedQuad[])var33;
            }

            if (var12[1] && var12[3]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[10], var6, var0.tintIndex), var0.iBlockState);
               if (var16[1]) {
                  var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[2], var6, var0.tintIndex), var0.iBlockState);
               }

               Object var32 = null;
               return (BakedQuad[])var32;
            }

            if (var12[0] && var12[3]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[11], var6, var0.tintIndex), var0.iBlockState);
               if (var16[0]) {
                  var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[0], var6, var0.tintIndex), var0.iBlockState);
               }

               Object var31 = null;
               return (BakedQuad[])var31;
            }

            boolean[] var30 = var8.getFlagArray_3();
            int var18 = 0;
            if (var18 < 4) {
               var30[var18] = isConnectedProperties_2(var0, var1, var2, var11[var18].getBlockPosForBlockPos(var3), var5, var10, var7);
               var18++;
            }

            if (var12[0]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[9], var6, var0.tintIndex), var0.iBlockState);
            }

            if (var12[1]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[7], var6, var0.tintIndex), var0.iBlockState);
            }

            if (var12[2]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[1], var6, var0.tintIndex), var0.iBlockState);
            }

            if (var12[3]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[15], var6, var0.tintIndex), var0.iBlockState);
            }

            if (var16[0] && (var30[1] || var30[2]) && !var12[1] && !var12[2]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[0], var6, var0.tintIndex), var0.iBlockState);
            }

            if (var16[1] && (var30[0] || var30[2]) && !var12[0] && !var12[2]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[2], var6, var0.tintIndex), var0.iBlockState);
            }

            if (var16[2] && (var30[1] || var30[3]) && !var12[1] && !var12[3]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[14], var6, var0.tintIndex), var0.iBlockState);
            }

            if (var16[3] && (var30[0] || var30[3]) && !var12[0] && !var12[3]) {
               var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[16], var6, var0.tintIndex), var0.iBlockState);
            }

            Object var36 = null;
            return (BakedQuad[])var36;
         }

         var24.add(computeBakedQuad(var0.textureAtlasSpriteArray_2[8], var6, var0.tintIndex), var0.iBlockState);
         var14 = null;
      } finally {
         if (var24.size() > 0) {
            var8.setHasExtraLayerQuads(true);
         }
      }

      return (BakedQuad[])var14;
   }

   public static BakedQuad[] computeBakedQuadArray(ConnectedProperties var0, BakedQuad var1, BlockRenderContext var2) {
      if (!var1.U()) {
         return null;
      }

      BlockModelList var3 = var2.computeBlockModelList(var0.enumWorldBlockLayer);

      Object var4;
      try {
         TextureAtlasSprite var5 = computeTextureAtlasSprite(var0);
         if (var5 != null) {
            var3.add(computeBakedQuad(var5, var1, var0.tintIndex), var0.iBlockState);
         }

         var4 = null;
      } finally {
         if (var3.size() > 0) {
            var2.setHasExtraLayerQuads(true);
         }
      }

      return (BakedQuad[])var4;
   }

   public static BakedQuad[] computeBakedQuadArray(
      ConnectedProperties var0, IBlockAccess var1, BlockStateBase var2, BlockPos var3, int var4, BakedQuad var5, BlockRenderContext var6
   ) {
      if (!var5.U()) {
         return null;
      }

      BlockModelList var7 = var6.computeBlockModelList(var0.enumWorldBlockLayer);

      Object var8;
      try {
         TextureAtlasSprite var9 = computeTextureAtlasSprite(var0, var1, var2, var3, var4);
         if (var9 != null) {
            var7.add(computeBakedQuad(var9, var5, var0.tintIndex), var0.iBlockState);
         }

         var8 = null;
      } finally {
         if (var7.size() > 0) {
            var6.setHasExtraLayerQuads(true);
         }
      }

      return (BakedQuad[])var8;
   }

   public static BakedQuad[] computeBakedQuadArray(ConnectedProperties var0, BlockPos var1, int var2, BakedQuad var3, BlockRenderContext var4) {
      if (!var3.U()) {
         return null;
      }

      BlockModelList var5 = var4.computeBlockModelList(var0.enumWorldBlockLayer);

      Object var6;
      try {
         TextureAtlasSprite var7 = computeTextureAtlasSprite(var0, var1, var2);
         if (var7 != null) {
            var5.add(computeBakedQuad(var7, var3, var0.tintIndex), var0.iBlockState);
         }

         var6 = null;
      } finally {
         if (var5.size() > 0) {
            var4.setHasExtraLayerQuads(true);
         }
      }

      return (BakedQuad[])var6;
   }

   public static BakedQuad[] computeBakedQuadArray_3(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, int var4, int var5, BakedQuad var6, int var7, BlockRenderContext var8
   ) {
      if (!var6.U()) {
         return null;
      }

      BlockModelList var9 = var8.computeBlockModelList(var0.enumWorldBlockLayer);

      Object var10;
      try {
         TextureAtlasSprite var11 = computeTextureAtlasSprite(var0, var1, var2, var3, var4, var5, var6.e(), var7, var8);
         if (var11 != null) {
            var9.add(computeBakedQuad(var11, var6, var0.tintIndex), var0.iBlockState);
         }

         var10 = null;
      } finally {
         if (var9.size() > 0) {
            var8.setHasExtraLayerQuads(true);
         }
      }

      return (BakedQuad[])var10;
   }

   public static BlockDirection[] computeBlockDirectionArray(int var0, int var1) {
      switch (var0) {
         case 0:
            return blockDirectionArray;
         case 1:
            return blockDirectionArray_2;
         case 2:
            if (var1 == 1) {
               return blockDirectionArray_7;
            }

            return blockDirectionArray_3;
         case 3:
            return blockDirectionArray_4;
         case 4:
            return blockDirectionArray_5;
         case 5:
            if (var1 == 2) {
               return blockDirectionArray_8;
            }

            return blockDirectionArray_6;
         default:
            throw new IllegalArgumentException("Unknown side: " + var0);
      }
   }

   public static BlockDirection[] computeBlockDirectionArray_2(int var0, int var1) {
      switch (var0) {
         case 0:
            return blockDirectionArray_9;
         case 1:
            return blockDirectionArray_10;
         case 2:
            if (var1 == 1) {
               return blockDirectionArray_15;
            }

            return blockDirectionArray_11;
         case 3:
            return blockDirectionArray_12;
         case 4:
            return blockDirectionArray_13;
         case 5:
            if (var1 == 2) {
               return blockDirectionArray_16;
            }

            return blockDirectionArray_14;
         default:
            throw new IllegalArgumentException("Unknown side: " + var0);
      }
   }

   public static Map[][] getMapMatrix() {
      return mapMatrix;
   }

   public static int getCtmIndex(
      ConnectedProperties var0,
      IBlockAccess var1,
      IBlockState var2,
      BlockPos var3,
      int var4,
      int var5,
      TextureAtlasSprite var6,
      int var7,
      BlockRenderContext var8
   ) {
      boolean[] var10 = var8.getFlagArray();
      switch (var5) {
         case 0:
            var10[0] = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
            var10[1] = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
            var10[2] = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
            var10[3] = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var17 = var3.down();
               var10[0] = var10[0] && !isConnectedProperties_3(var0, var1, var2, var17.west(), var5, var6, var7);
               var10[1] = var10[1] && !isConnectedProperties_3(var0, var1, var2, var17.east(), var5, var6, var7);
               var10[2] = var10[2] && !isConnectedProperties_3(var0, var1, var2, var17.north(), var5, var6, var7);
               var10[3] = var10[3] && !isConnectedProperties_3(var0, var1, var2, var17.south(), var5, var6, var7);
            }
            break;
         case 1:
            var10[0] = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
            var10[1] = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
            var10[2] = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
            var10[3] = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var16 = var3.up();
               var10[0] = var10[0] && !isConnectedProperties_3(var0, var1, var2, var16.west(), var5, var6, var7);
               var10[1] = var10[1] && !isConnectedProperties_3(var0, var1, var2, var16.east(), var5, var6, var7);
               var10[2] = var10[2] && !isConnectedProperties_3(var0, var1, var2, var16.south(), var5, var6, var7);
               var10[3] = var10[3] && !isConnectedProperties_3(var0, var1, var2, var16.north(), var5, var6, var7);
            }
            break;
         case 2:
            var10[0] = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
            var10[1] = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
            var10[2] = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
            var10[3] = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var15 = var3.north();
               var10[0] = var10[0] && !isConnectedProperties_3(var0, var1, var2, var15.east(), var5, var6, var7);
               var10[1] = var10[1] && !isConnectedProperties_3(var0, var1, var2, var15.west(), var5, var6, var7);
               var10[2] = var10[2] && !isConnectedProperties_3(var0, var1, var2, var15.down(), var5, var6, var7);
               var10[3] = var10[3] && !isConnectedProperties_3(var0, var1, var2, var15.up(), var5, var6, var7);
            }

            if (var4 == 1) {
               swapFlags(0, 1, var10);
               swapFlags(2, 3, var10);
            }
            break;
         case 3:
            var10[0] = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
            var10[1] = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
            var10[2] = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
            var10[3] = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var14 = var3.south();
               var10[0] = var10[0] && !isConnectedProperties_3(var0, var1, var2, var14.west(), var5, var6, var7);
               var10[1] = var10[1] && !isConnectedProperties_3(var0, var1, var2, var14.east(), var5, var6, var7);
               var10[2] = var10[2] && !isConnectedProperties_3(var0, var1, var2, var14.down(), var5, var6, var7);
               var10[3] = var10[3] && !isConnectedProperties_3(var0, var1, var2, var14.up(), var5, var6, var7);
            }
            break;
         case 4:
            var10[0] = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
            var10[1] = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
            var10[2] = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
            var10[3] = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var13 = var3.west();
               var10[0] = var10[0] && !isConnectedProperties_3(var0, var1, var2, var13.north(), var5, var6, var7);
               var10[1] = var10[1] && !isConnectedProperties_3(var0, var1, var2, var13.south(), var5, var6, var7);
               var10[2] = var10[2] && !isConnectedProperties_3(var0, var1, var2, var13.down(), var5, var6, var7);
               var10[3] = var10[3] && !isConnectedProperties_3(var0, var1, var2, var13.up(), var5, var6, var7);
            }
            break;
         case 5:
            var10[0] = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
            var10[1] = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
            var10[2] = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
            var10[3] = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var11 = var3.east();
               var10[0] = var10[0] && !isConnectedProperties_3(var0, var1, var2, var11.south(), var5, var6, var7);
               var10[1] = var10[1] && !isConnectedProperties_3(var0, var1, var2, var11.north(), var5, var6, var7);
               var10[2] = var10[2] && !isConnectedProperties_3(var0, var1, var2, var11.down(), var5, var6, var7);
               var10[3] = var10[3] && !isConnectedProperties_3(var0, var1, var2, var11.up(), var5, var6, var7);
            }

            if (var4 == 2) {
               swapFlags(0, 1, var10);
               swapFlags(2, 3, var10);
            }
      }

      byte var18 = 0;
      if (var10[0] & !var10[1] & !var10[2] & !var10[3]) {
         var18 = 3;
      } else if (!var10[0] & var10[1] & !var10[2] & !var10[3]) {
         var18 = 1;
      } else if (!var10[0] & !var10[1] & var10[2] & !var10[3]) {
         var18 = 12;
      } else if (!var10[0] & !var10[1] & !var10[2] & var10[3]) {
         var18 = 36;
      } else if (var10[0] & var10[1] & !var10[2] & !var10[3]) {
         var18 = 2;
      } else if (!var10[0] & !var10[1] & var10[2] & var10[3]) {
         var18 = 24;
      } else if (var10[0] & !var10[1] & var10[2] & !var10[3]) {
         var18 = 15;
      } else if (var10[0] & !var10[1] & !var10[2] & var10[3]) {
         var18 = 39;
      } else if (!var10[0] & var10[1] & var10[2] & !var10[3]) {
         var18 = 13;
      } else if (!var10[0] & var10[1] & !var10[2] & var10[3]) {
         var18 = 37;
      } else if (!var10[0] & var10[1] & var10[2] & var10[3]) {
         var18 = 25;
      } else if (var10[0] & !var10[1] & var10[2] & var10[3]) {
         var18 = 27;
      } else if (var10[0] & var10[1] & !var10[2] & var10[3]) {
         var18 = 38;
      } else if (var10[0] & var10[1] & var10[2] & !var10[3]) {
         var18 = 14;
      } else if (var10[0] & var10[1] & var10[2] & var10[3]) {
         var18 = 26;
      }

      if (var18 == 0) {
         return var18;
      }

      if (!Config.S7()) {
         return var18;
      }

      switch (var5) {
         case 0:
            var10[0] = !isConnectedProperties_3(var0, var1, var2, var3.east().north(), var5, var6, var7);
            var10[1] = !isConnectedProperties_3(var0, var1, var2, var3.west().north(), var5, var6, var7);
            var10[2] = !isConnectedProperties_3(var0, var1, var2, var3.east().south(), var5, var6, var7);
            var10[3] = !isConnectedProperties_3(var0, var1, var2, var3.west().south(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var23 = var3.down();
               var10[0] = var10[0] || isConnectedProperties_3(var0, var1, var2, var23.east().north(), var5, var6, var7);
               var10[1] = var10[1] || isConnectedProperties_3(var0, var1, var2, var23.west().north(), var5, var6, var7);
               var10[2] = var10[2] || isConnectedProperties_3(var0, var1, var2, var23.east().south(), var5, var6, var7);
               var10[3] = var10[3] || isConnectedProperties_3(var0, var1, var2, var23.west().south(), var5, var6, var7);
            }
            break;
         case 1:
            var10[0] = !isConnectedProperties_3(var0, var1, var2, var3.east().south(), var5, var6, var7);
            var10[1] = !isConnectedProperties_3(var0, var1, var2, var3.west().south(), var5, var6, var7);
            var10[2] = !isConnectedProperties_3(var0, var1, var2, var3.east().north(), var5, var6, var7);
            var10[3] = !isConnectedProperties_3(var0, var1, var2, var3.west().north(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var22 = var3.up();
               var10[0] = var10[0] || isConnectedProperties_3(var0, var1, var2, var22.east().south(), var5, var6, var7);
               var10[1] = var10[1] || isConnectedProperties_3(var0, var1, var2, var22.west().south(), var5, var6, var7);
               var10[2] = var10[2] || isConnectedProperties_3(var0, var1, var2, var22.east().north(), var5, var6, var7);
               var10[3] = var10[3] || isConnectedProperties_3(var0, var1, var2, var22.west().north(), var5, var6, var7);
            }
            break;
         case 2:
            var10[0] = !isConnectedProperties_3(var0, var1, var2, var3.west().down(), var5, var6, var7);
            var10[1] = !isConnectedProperties_3(var0, var1, var2, var3.east().down(), var5, var6, var7);
            var10[2] = !isConnectedProperties_3(var0, var1, var2, var3.west().up(), var5, var6, var7);
            var10[3] = !isConnectedProperties_3(var0, var1, var2, var3.east().up(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var21 = var3.north();
               var10[0] = var10[0] || isConnectedProperties_3(var0, var1, var2, var21.west().down(), var5, var6, var7);
               var10[1] = var10[1] || isConnectedProperties_3(var0, var1, var2, var21.east().down(), var5, var6, var7);
               var10[2] = var10[2] || isConnectedProperties_3(var0, var1, var2, var21.west().up(), var5, var6, var7);
               var10[3] = var10[3] || isConnectedProperties_3(var0, var1, var2, var21.east().up(), var5, var6, var7);
            }

            if (var4 == 1) {
               swapFlags(0, 3, var10);
               swapFlags(1, 2, var10);
            }
            break;
         case 3:
            var10[0] = !isConnectedProperties_3(var0, var1, var2, var3.east().down(), var5, var6, var7);
            var10[1] = !isConnectedProperties_3(var0, var1, var2, var3.west().down(), var5, var6, var7);
            var10[2] = !isConnectedProperties_3(var0, var1, var2, var3.east().up(), var5, var6, var7);
            var10[3] = !isConnectedProperties_3(var0, var1, var2, var3.west().up(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var20 = var3.south();
               var10[0] = var10[0] || isConnectedProperties_3(var0, var1, var2, var20.east().down(), var5, var6, var7);
               var10[1] = var10[1] || isConnectedProperties_3(var0, var1, var2, var20.west().down(), var5, var6, var7);
               var10[2] = var10[2] || isConnectedProperties_3(var0, var1, var2, var20.east().up(), var5, var6, var7);
               var10[3] = var10[3] || isConnectedProperties_3(var0, var1, var2, var20.west().up(), var5, var6, var7);
            }
            break;
         case 4:
            var10[0] = !isConnectedProperties_3(var0, var1, var2, var3.down().south(), var5, var6, var7);
            var10[1] = !isConnectedProperties_3(var0, var1, var2, var3.down().north(), var5, var6, var7);
            var10[2] = !isConnectedProperties_3(var0, var1, var2, var3.up().south(), var5, var6, var7);
            var10[3] = !isConnectedProperties_3(var0, var1, var2, var3.up().north(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var19 = var3.west();
               var10[0] = var10[0] || isConnectedProperties_3(var0, var1, var2, var19.down().south(), var5, var6, var7);
               var10[1] = var10[1] || isConnectedProperties_3(var0, var1, var2, var19.down().north(), var5, var6, var7);
               var10[2] = var10[2] || isConnectedProperties_3(var0, var1, var2, var19.up().south(), var5, var6, var7);
               var10[3] = var10[3] || isConnectedProperties_3(var0, var1, var2, var19.up().north(), var5, var6, var7);
            }
            break;
         case 5:
            var10[0] = !isConnectedProperties_3(var0, var1, var2, var3.down().north(), var5, var6, var7);
            var10[1] = !isConnectedProperties_3(var0, var1, var2, var3.down().south(), var5, var6, var7);
            var10[2] = !isConnectedProperties_3(var0, var1, var2, var3.up().north(), var5, var6, var7);
            var10[3] = !isConnectedProperties_3(var0, var1, var2, var3.up().south(), var5, var6, var7);
            if (var0.innerSeams) {
               BlockPos var12 = var3.east();
               var10[0] = var10[0] || isConnectedProperties_3(var0, var1, var2, var12.down().north(), var5, var6, var7);
               var10[1] = var10[1] || isConnectedProperties_3(var0, var1, var2, var12.down().south(), var5, var6, var7);
               var10[2] = var10[2] || isConnectedProperties_3(var0, var1, var2, var12.up().north(), var5, var6, var7);
               var10[3] = var10[3] || isConnectedProperties_3(var0, var1, var2, var12.up().south(), var5, var6, var7);
            }

            if (var4 == 2) {
               swapFlags(0, 3, var10);
               swapFlags(1, 2, var10);
            }
      }

      if (var18 == 13 && var10[0]) {
         var18 = 4;
      } else if (var18 == 15 && var10[1]) {
         var18 = 5;
      } else if (var18 == 37 && var10[2]) {
         var18 = 16;
      } else if (var18 == 39 && var10[3]) {
         var18 = 17;
      } else if (var18 == 14 && var10[0] && var10[1]) {
         var18 = 7;
      } else if (var18 == 25 && var10[0] && var10[2]) {
         var18 = 6;
      } else if (var18 == 27 && var10[3] && var10[1]) {
         var18 = 19;
      } else if (var18 == 38 && var10[3] && var10[2]) {
         var18 = 18;
      } else if (var18 == 14 && !var10[0] && var10[1]) {
         var18 = 31;
      } else if (var18 == 25 && var10[0] && !var10[2]) {
         var18 = 30;
      } else if (var18 == 27 && !var10[3] && var10[1]) {
         var18 = 41;
      } else if (var18 == 38 && var10[3] && !var10[2]) {
         var18 = 40;
      } else if (var18 == 14 && var10[0] && !var10[1]) {
         var18 = 29;
      } else if (var18 == 25 && !var10[0] && var10[2]) {
         var18 = 28;
      } else if (var18 == 27 && var10[3] && !var10[1]) {
         var18 = 43;
      } else if (var18 == 38 && !var10[3] && var10[2]) {
         var18 = 42;
      } else if (var18 == 26 && var10[0] && var10[1] && var10[2] && var10[3]) {
         var18 = 46;
      } else if (var18 == 26 && !var10[0] && var10[1] && var10[2] && var10[3]) {
         var18 = 9;
      } else if (var18 == 26 && var10[0] && !var10[1] && var10[2] && var10[3]) {
         var18 = 21;
      } else if (var18 == 26 && var10[0] && var10[1] && !var10[2] && var10[3]) {
         var18 = 8;
      } else if (var18 == 26 && var10[0] && var10[1] && var10[2] && !var10[3]) {
         var18 = 20;
      } else if (var18 == 26 && var10[0] && var10[1] && !var10[2] && !var10[3]) {
         var18 = 11;
      } else if (var18 == 26 && !var10[0] && !var10[1] && var10[2] && var10[3]) {
         var18 = 22;
      } else if (var18 == 26 && !var10[0] && var10[1] && !var10[2] && var10[3]) {
         var18 = 23;
      } else if (var18 == 26 && var10[0] && !var10[1] && var10[2] && !var10[3]) {
         var18 = 10;
      } else if (var18 == 26 && var10[0] && !var10[1] && !var10[2] && var10[3]) {
         var18 = 34;
      } else if (var18 == 26 && !var10[0] && var10[1] && var10[2] && !var10[3]) {
         var18 = 35;
      } else if (var18 == 26 && var10[0] && !var10[1] && !var10[2] && !var10[3]) {
         var18 = 32;
      } else if (var18 == 26 && !var10[0] && var10[1] && !var10[2] && !var10[3]) {
         var18 = 33;
      } else if (var18 == 26 && !var10[0] && !var10[1] && var10[2] && !var10[3]) {
         var18 = 44;
      } else if (var18 == 26 && !var10[0] && !var10[1] && !var10[2] && var10[3]) {
         var18 = 45;
      }

      return var18;
   }

   public static void swapFlags(int var0, int var1, boolean[] var2) {
      boolean var3 = var2[var0];
      var2[var0] = var2[var1];
      var2[var1] = var3;
   }

   public static boolean isConnectedProperties(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, int var4, TextureAtlasSprite var5, int var6
   ) {
      IBlockState var7 = var1.getBlockState(var3);
      if (!isIBlockState(var7)) {
         return false;
      }

      if (var0.matchBlockArray_2 != null) {
         BlockStateBase var8 = (BlockStateBase)var7;
         if (!MatchUtils.matches(var8.k(), var8.e(), var0.matchBlockArray_2)) {
            return false;
         }
      }

      if (var0.textureAtlasSpriteArray_3 != null) {
         TextureAtlasSprite var9 = computeTextureAtlasSprite(var1, var2, var3, var7, var4);
         if (!Config.containsIdentity(var9, var0.textureAtlasSpriteArray_3)) {
            return false;
         }
      }

      IBlockState var10 = var1.getBlockState(var3.offset(computeEnumFacing(var4)));
      return !var10.getBlock().isOpaqueCube()
         && (var4 != 1 || var10.getBlock() != Blocks.snow_layer)
         && !isConnectedProperties(var0, var1, var2, var3, var7, var4, var5, var6);
   }

   public static boolean isIBlockState(IBlockState var0) {
      if (var0.getBlock().isFullCube()) {
         return true;
      }

      Block var1 = var0.getBlock();
      return var1 instanceof BlockGlass || var1 instanceof BlockStainedGlass;
   }

   public static boolean isConnectedProperties_2(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, int var4, TextureAtlasSprite var5, int var6
   ) {
      IBlockState var7 = var1.getBlockState(var3);
      if (var7 == iBlockState) {
         return false;
      } else if (var0.matchBlockArray != null && var7 instanceof BlockStateBase var8 && !var0.matches(var8.k(), var8.e())) {
         return false;
      } else {
         if (var0.textureAtlasSpriteArray != null) {
            TextureAtlasSprite var9 = computeTextureAtlasSprite(var1, var2, var3, var7, var4);
            if (var9 != var5) {
               return false;
            }
         }

         IBlockState var10 = var1.getBlockState(var3.offset(computeEnumFacing(var4)));
         return !var10.getBlock().isOpaqueCube() && (var4 != 1 || var10.getBlock() != Blocks.snow_layer);
      }
   }

   public static boolean isConnectedProperties_3(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, int var4, TextureAtlasSprite var5, int var6
   ) {
      IBlockState var7 = var1.getBlockState(var3);
      return isConnectedProperties(var0, var1, var2, var3, var7, var4, var5, var6);
   }

   public static boolean isConnectedProperties(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, IBlockState var4, int var5, TextureAtlasSprite var6, int var7
   ) {
      if (var2 == var4) {
         return true;
      }

      if (var0.connect == 2) {
         if (var4 == null) {
            return false;
         }

         if (var4 == iBlockState) {
            return false;
         }

         TextureAtlasSprite var11 = computeTextureAtlasSprite(var1, var2, var3, var4, var5);
         return var11 == var6;
      } else if (var0.connect == 3) {
         return var4 != null && var4 != iBlockState && var4.getBlock().getMaterial() == var2.getBlock().getMaterial();
      } else if (!(var4 instanceof BlockStateBase var8)) {
         return false;
      } else {
         Block var9 = var8.getBlock();
         int var10 = var8.e();
         return var9 == var2.getBlock() && var10 == var7;
      }
   }

   public static TextureAtlasSprite computeTextureAtlasSprite(IBlockAccess var0, IBlockState var1, BlockPos var2, IBlockState var3, int var4) {
      var3 = var3.getBlock().getActualState(var3, var0, var2);
      IBakedModel var6 = Minecraft.getMinecraft().getBlockRendererDispatcher().getBlockModelShapes().getModelForState(var3);
      if (var6 == null) {
         return null;
      }

      if (Reflector.reflectorMethod_25.exists()) {
         var3 = (IBlockState)Reflector.invokeObject(var3.getBlock(), Reflector.reflectorMethod_25, new Object[]{var3, var0, var2});
      }

      EnumFacing var7 = computeEnumFacing(var4);
      List var8 = var6.getFaceQuads(var7);
      if (var8 == null) {
         return null;
      }

      if (Config.isBetterGrass()) {
         var8 = BetterGrass.getFaceQuads(var0, var3, var2, var7, var8);
      }

      if (var8.size() > 0) {
         BakedQuad var13 = (BakedQuad)var8.get(0);
         return var13.e();
      }

      List var9 = var6.getGeneralQuads();
      if (var9 == null) {
         return null;
      }

      int var10 = 0;
      if (var10 < var9.size()) {
         BakedQuad var11 = (BakedQuad)var9.get(var10);
         if (var11.v() == var7) {
            return var11.e();
         }

         var10++;
      }

      return null;
   }

   public static TextureAtlasSprite computeTextureAtlasSprite(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, int var4, int var5, TextureAtlasSprite var6, int var7
   ) {
      boolean var9;
      boolean var10;
      var9 = false;
      var10 = false;
      label46:
      switch (var4) {
         case 0:
            switch (var5) {
               case 0:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
                  break label46;
               case 1:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
                  break label46;
               case 2:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
                  break label46;
               case 3:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
                  break label46;
               case 4:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
                  break label46;
               case 5:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
               default:
                  break label46;
            }
         case 1:
            switch (var5) {
               case 0:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
                  break label46;
               case 1:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
                  break label46;
               case 2:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
                  break label46;
               case 3:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
                  break label46;
               case 4:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
                  break label46;
               case 5:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
               default:
                  break label46;
            }
         case 2:
            switch (var5) {
               case 0:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
                  break;
               case 1:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
                  break;
               case 2:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
                  break;
               case 3:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
                  break;
               case 4:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
                  break;
               case 5:
                  var9 = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
                  var10 = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
            }
      }

      byte var11 = 3;
      if (var9) {
         if (var10) {
            var11 = 1;
         } else {
            var11 = 2;
         }
      } else if (var10) {
         var11 = 0;
      } else {
         var11 = 3;
      }

      return var0.textureAtlasSpriteArray_2[var11];
   }

   public static TextureAtlasSprite computeTextureAtlasSprite_2(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, int var4, int var5, TextureAtlasSprite var6, int var7
   ) {
      boolean var9 = false;
      boolean var10 = false;
      switch (var4) {
         case 0:
            if (var5 == 1) {
               var9 = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
               var10 = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
            } else if (var5 == 0) {
               var9 = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
               var10 = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
            } else {
               var9 = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
               var10 = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
            }
            break;
         case 1:
            if (var5 == 3) {
               var9 = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
               var10 = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
            } else if (var5 == 2) {
               var9 = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
               var10 = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
            } else {
               var9 = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
               var10 = isConnectedProperties_3(var0, var1, var2, var3.north(), var5, var6, var7);
            }
            break;
         case 2:
            if (var5 == 5) {
               var9 = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
               var10 = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
            } else if (var5 == 4) {
               var9 = isConnectedProperties_3(var0, var1, var2, var3.down(), var5, var6, var7);
               var10 = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
            } else {
               var9 = isConnectedProperties_3(var0, var1, var2, var3.west(), var5, var6, var7);
               var10 = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
            }
      }

      byte var11 = 3;
      if (var9) {
         if (var10) {
            var11 = 1;
         } else {
            var11 = 2;
         }
      } else if (var10) {
         var11 = 0;
      } else {
         var11 = 3;
      }

      return var0.textureAtlasSpriteArray_2[var11];
   }

   public static TextureAtlasSprite computeTextureAtlasSprite_3(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, int var4, int var5, TextureAtlasSprite var6, int var7
   ) {
      TextureAtlasSprite[] var8 = var0.textureAtlasSpriteArray_2;
      TextureAtlasSprite var9 = computeTextureAtlasSprite(var0, var1, var2, var3, var4, var5, var6, var7);
      if (var9 != null && var9 != var6 && var9 != var8[3]) {
         return var9;
      }

      TextureAtlasSprite var10 = computeTextureAtlasSprite_2(var0, var1, var2, var3, var4, var5, var6, var7);
      return var10 == var8[0] ? var8[4] : (var10 == var8[1] ? var8[5] : (var10 == var8[2] ? var8[6] : var10));
   }

   public static TextureAtlasSprite computeTextureAtlasSprite_4(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, int var4, int var5, TextureAtlasSprite var6, int var7
   ) {
      TextureAtlasSprite[] var8 = var0.textureAtlasSpriteArray_2;
      TextureAtlasSprite var9 = computeTextureAtlasSprite_2(var0, var1, var2, var3, var4, var5, var6, var7);
      if (var9 != null && var9 != var6 && var9 != var8[3]) {
         return var9;
      }

      TextureAtlasSprite var10 = computeTextureAtlasSprite(var0, var1, var2, var3, var4, var5, var6, var7);
      return var10 == var8[0] ? var8[4] : (var10 == var8[1] ? var8[5] : (var10 == var8[2] ? var8[6] : var10));
   }

   public static TextureAtlasSprite computeTextureAtlasSprite_5(
      ConnectedProperties var0, IBlockAccess var1, IBlockState var2, BlockPos var3, int var4, int var5, TextureAtlasSprite var6, int var7
   ) {
      boolean var9 = false;
      switch (var4) {
         case 0:
            if (var5 == 1 || var5 == 0) {
               return null;
            }

            var9 = isConnectedProperties_3(var0, var1, var2, var3.up(), var5, var6, var7);
            break;
         case 1:
            if (var5 == 3 || var5 == 2) {
               return null;
            }

            var9 = isConnectedProperties_3(var0, var1, var2, var3.south(), var5, var6, var7);
            break;
         case 2:
            if (var5 == 5 || var5 == 4) {
               return null;
            }

            var9 = isConnectedProperties_3(var0, var1, var2, var3.east(), var5, var6, var7);
      }

      return var9 ? var0.textureAtlasSpriteArray_2[0] : null;
   }

   public static void processTextureMap(TextureMap var0) {
      connectedPropertiesMatrix = null;
      connectedPropertiesMatrix_2 = null;
      mapArray = null;
      mapMatrix = null;
      if (Config.isConnectedTextures()) {
         IResourcePack[] var2 = Config.getResourcePacks();

         for (int var3 = var2.length - 1; var3 >= 0; var3--) {
            IResourcePack var4 = var2[var3];
            updateIcons(var0, var4);
         }

         updateIcons(var0, Config.getDefaultResourcePack());
         ResourceLocation var5 = new ResourceLocation("mcpatcher/ctm/default/empty");
         textureAtlasSprite = var0.registerSprite(var5);
         mapArray = new Map[var0.getSpriteIndexCount() + 1];
         mapArray_2 = new Map[var0.getSpriteIndexCount() + 1];
         mapMatrix = new Map[var0.getSpriteIndexCount() + 1][];
         if (connectedPropertiesMatrix.length <= 0) {
            connectedPropertiesMatrix = null;
         }

         if (connectedPropertiesMatrix_2.length <= 0) {
            connectedPropertiesMatrix_2 = null;
         }
      }
   }

   public static void processTextureMap_2(TextureMap var0) {
   }

   public static void updateIcons(TextureMap var0, IResourcePack var1) {
      String[] var3 = ResourcePackUtil.computeTextArray(var1, "mcpatcher/ctm/", ".properties", getTextArray());
      Arrays.sort(var3);
      List var4 = makePropertyList(connectedPropertiesMatrix_2);
      List var5 = makePropertyList(connectedPropertiesMatrix);

      for (int var6 = 0; var6 < var3.length; var6++) {
         String var7 = var3[var6];
         Config.info("ConnectedTextures: " + var7);

         try {
            ResourceLocation var8 = new ResourceLocation(var7);
            InputStream var9 = var1.getInputStream(var8);
            if (var9 == null) {
               Config.warn("ConnectedTextures file not found: " + var7);
            } else {
               OrderedProperties var10 = new OrderedProperties();
               var10.load(var9);
               var9.close();
               ConnectedProperties var11 = new ConnectedProperties(var10, var7);
               if (var11.isValid(var7)) {
                  var11.processTextureMap(var0);
                  addToTileList(var11, var4);
                  addToBlockList(var11, var5);
               }
            }
         } catch (FileNotFoundException var12) {
            Config.warn("ConnectedTextures file not found: " + var7);
         } catch (Exception var13) {
            var13.printStackTrace();
         }
      }

      connectedPropertiesMatrix = getConnectedPropertiesMatrixForList(var5);
      connectedPropertiesMatrix_2 = getConnectedPropertiesMatrixForList(var4);
      multipass = detectMultipass();
      Config.info("Multipass connected textures: " + multipass);
   }

   public static List makePropertyList(ConnectedProperties[][] var0) {
      ArrayList var2 = new ArrayList();
      if (var0 != null) {
         for (int var3 = 0; var3 < var0.length; var3++) {
            ConnectedProperties[] var4 = var0[var3];
            ArrayList var5 = null;
            if (var4 != null) {
               var5 = new ArrayList<>(Arrays.asList(var4));
            }

            var2.add(var5);
         }
      }

      return var2;
   }

   public static boolean detectMultipass() {
      ArrayList var1 = new ArrayList();

      for (int var2 = 0; var2 < connectedPropertiesMatrix_2.length; var2++) {
         ConnectedProperties[] var3 = connectedPropertiesMatrix_2[var2];
         if (var3 != null) {
            var1.addAll(Arrays.asList(var3));
         }
      }

      for (int var7 = 0; var7 < connectedPropertiesMatrix.length; var7++) {
         ConnectedProperties[] var9 = connectedPropertiesMatrix[var7];
         if (var9 != null) {
            var1.addAll(Arrays.asList(var9));
         }
      }

      ConnectedProperties[] var8 = (ConnectedProperties[]) var1.toArray(new ConnectedProperties[var1.size()]);
      HashSet var10 = new HashSet();
      HashSet var4 = new HashSet();

      for (int var5 = 0; var5 < var8.length; var5++) {
         ConnectedProperties var6 = var8[var5];
         if (var6.textureAtlasSpriteArray != null) {
            var10.addAll(Arrays.asList(var6.textureAtlasSpriteArray));
         }

         if (var6.textureAtlasSpriteArray_2 != null) {
            var4.addAll(Arrays.asList(var6.textureAtlasSpriteArray_2));
         }
      }

      var10.retainAll(var4);
      return !var10.isEmpty();
   }

   public static ConnectedProperties[][] getConnectedPropertiesMatrixForList(List var0) {
      ConnectedProperties[][] var2 = new ConnectedProperties[var0.size()][];
      int var3 = 0;
      if (var3 < var0.size()) {
         List var4 = (List)var0.get(var3);
         if (var4 != null) {
            ConnectedProperties[] var5 = (ConnectedProperties[]) var4.toArray(new ConnectedProperties[var4.size()]);
            var2[var3] = var5;
         }

         var3++;
      }

      return var2;
   }

   public static void addToTileList(ConnectedProperties var0, List var1) {
      if (var0.textureAtlasSpriteArray != null) {
         int var3 = 0;
         if (var3 < var0.textureAtlasSpriteArray.length) {
            TextureAtlasSprite var4 = var0.textureAtlasSpriteArray[var3];
            if (!(var4 instanceof TextureAtlasSprite)) {
               Config.warn("TextureAtlasSprite is not TextureAtlasSprite: " + var4 + ", name: " + var4.getIconName());
            }

            int var5 = var4.getIndexInMap();
            if (var5 < 0) {
               Config.warn("Invalid tile ID: " + var5 + ", icon: " + var4.getIconName());
            }

            addToList(var0, var1, var5);
            var3++;
         }
      }
   }

   public static void addToBlockList(ConnectedProperties var0, List var1) {
      if (var0.matchBlockArray != null) {
         int var3 = 0;
         if (var3 < var0.matchBlockArray.length) {
            int var4 = var0.matchBlockArray[var3].getBlockId();
            if (var4 < 0) {
               Config.warn("Invalid block ID: " + var4);
            }

            addToList(var0, var1, var4);
            var3++;
         }
      }
   }

   public static void addToList(ConnectedProperties var0, List var1, int var2) {
      while (var2 >= var1.size()) {
         var1.add(null);
      }

      List var4 = (List)var1.get(var2);
      if (var4 == null) {
         var4 = new ArrayList();
         var1.set(var2, var4);
      }

      var4.add(var0);
   }

   public static String[] getTextArray() {
      ArrayList var1 = new ArrayList();
      String var2 = "mcpatcher/ctm/default/";
      if (Config.isResourceFromDefaultPack(new ResourceLocation("textures/blocks/glass.png"))) {
         var1.add(var2 + "glass.properties");
         var1.add(var2 + "glasspane.properties");
      }

      if (Config.isResourceFromDefaultPack(new ResourceLocation("textures/blocks/bookshelf.png"))) {
         var1.add(var2 + "bookshelf.properties");
      }

      if (Config.isResourceFromDefaultPack(new ResourceLocation("textures/blocks/sandstone_normal.png"))) {
         var1.add(var2 + "sandstone.properties");
      }

      String[] var3 = new String[]{
         "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "silver", "cyan", "purple", "blue", "brown", "green", "red", "black"
      };
      int var4 = 0;
      if (var4 < var3.length) {
         String var5 = var3[var4];
         if (Config.isResourceFromDefaultPack(new ResourceLocation("textures/blocks/glass_" + var5 + ".png"))) {
            var1.add(var2 + var4 + "_glass_" + var5 + "/glass_" + var5 + ".properties");
            var1.add(var2 + var4 + "_glass_" + var5 + "/glass_pane_" + var5 + ".properties");
         }

         var4++;
      }

      return (String[]) var1.toArray(new String[var1.size()]);
   }
}
