package net.minecraft.client.renderer;

import java.util.BitSet;
import net.minecraft.block.Block;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.IBlockAccess;

public class BlockModelRenderer$AmbientOcclusionFace {
   public final float[] vertexColorMultiplier;
   public final int[] vertexBrightness;
   public static final long a = -698392932494933761L;

   public BlockModelRenderer$AmbientOcclusionFace() {
      this((BlockModelRenderer)null);
   }

   public BlockModelRenderer$AmbientOcclusionFace(BlockModelRenderer var1) {
      this.vertexColorMultiplier = new float[4];
      this.vertexBrightness = new int[4];
   }

   public void Y() {
      short var1 = 240;
      int[] var10000 = this.vertexBrightness;
      var10000[0] |= var1;
      var10000 = this.vertexBrightness;
      var10000[1] |= var1;
      var10000 = this.vertexBrightness;
      var10000[2] |= var1;
      var10000 = this.vertexBrightness;
      var10000[3] |= var1;
      this.vertexColorMultiplier[0] = 1.0F;
      this.vertexColorMultiplier[1] = 1.0F;
      this.vertexColorMultiplier[2] = 1.0F;
      this.vertexColorMultiplier[3] = 1.0F;
   }

   public void updateVertexBrightness(IBlockAccess var1, Block var2, BlockPos var3, EnumFacing var4, float[] var5, BitSet var6) {
      BlockPos var8 = var6.get(0) ? var3.offset(var4) : var3;
      BlockModelRenderer$EnumNeighborInfo var9 = BlockModelRenderer$EnumNeighborInfo.getNeighbourInfo(var4);
      BlockPos var10 = var8.offset(var9.j[0]);
      BlockPos var11 = var8.offset(var9.j[1]);
      BlockPos var12 = var8.offset(var9.j[2]);
      BlockPos var13 = var8.offset(var9.j[3]);
      int var14 = var2.getMixedBrightnessForBlock(var1, var10);
      int var15 = var2.getMixedBrightnessForBlock(var1, var11);
      int var16 = var2.getMixedBrightnessForBlock(var1, var12);
      int var17 = var2.getMixedBrightnessForBlock(var1, var13);
      float var18 = BlockModelRenderer.S(var1.getBlockState(var10).getBlock().getAmbientOcclusionLightValue());
      float var19 = BlockModelRenderer.S(var1.getBlockState(var11).getBlock().getAmbientOcclusionLightValue());
      float var20 = BlockModelRenderer.S(var1.getBlockState(var12).getBlock().getAmbientOcclusionLightValue());
      float var21 = BlockModelRenderer.S(var1.getBlockState(var13).getBlock().getAmbientOcclusionLightValue());
      boolean var22 = var1.getBlockState(var10.offset(var4)).getBlock().isTranslucent();
      boolean var23 = var1.getBlockState(var11.offset(var4)).getBlock().isTranslucent();
      boolean var24 = var1.getBlockState(var12.offset(var4)).getBlock().isTranslucent();
      boolean var25 = var1.getBlockState(var13.offset(var4)).getBlock().isTranslucent();
      float var26;
      int var27;
      if (!var24 && !var22) {
         var26 = var18;
         var27 = var14;
      } else {
         BlockPos var28 = var10.offset(var9.j[2]);
         var26 = BlockModelRenderer.S(var1.getBlockState(var28).getBlock().getAmbientOcclusionLightValue());
         var27 = var2.getMixedBrightnessForBlock(var1, var28);
      }

      float var29;
      int var61;
      if (!var25 && !var22) {
         var29 = var18;
         var61 = var14;
      } else {
         BlockPos var30 = var10.offset(var9.j[3]);
         var29 = BlockModelRenderer.S(var1.getBlockState(var30).getBlock().getAmbientOcclusionLightValue());
         var61 = var2.getMixedBrightnessForBlock(var1, var30);
      }

      float var31;
      int var62;
      if (!var24 && !var23) {
         var31 = var19;
         var62 = var15;
      } else {
         BlockPos var32 = var11.offset(var9.j[2]);
         var31 = BlockModelRenderer.S(var1.getBlockState(var32).getBlock().getAmbientOcclusionLightValue());
         var62 = var2.getMixedBrightnessForBlock(var1, var32);
      }

      float var33;
      int var63;
      if (!var25 && !var23) {
         var33 = var19;
         var63 = var15;
      } else {
         BlockPos var34 = var11.offset(var9.j[3]);
         var33 = BlockModelRenderer.S(var1.getBlockState(var34).getBlock().getAmbientOcclusionLightValue());
         var63 = var2.getMixedBrightnessForBlock(var1, var34);
      }

      int var64 = var2.getMixedBrightnessForBlock(var1, var3);
      if (var6.get(0) || !var1.getBlockState(var3.offset(var4)).getBlock().isOpaqueCube()) {
         var64 = var2.getMixedBrightnessForBlock(var1, var3.offset(var4));
      }

      float var35 = var6.get(0) ? var1.getBlockState(var8).getBlock().getAmbientOcclusionLightValue() : var1.getBlockState(var3).getBlock().getAmbientOcclusionLightValue();
      var35 = BlockModelRenderer.S(var35);
      BlockModelRenderer$VertexTranslations var36 = BlockModelRenderer$VertexTranslations.getVertexTranslations(var4);
      if (var6.get(1) && var9.Q) {
         float var66 = (var21 + var18 + var29 + var35) * 0.25F;
         float var67 = (var20 + var18 + var26 + var35) * 0.25F;
         float var68 = (var20 + var19 + var31 + var35) * 0.25F;
         float var69 = (var21 + var19 + var33 + var35) * 0.25F;
         float var41 = var5[var9.r[0].q] * var5[var9.r[1].q];
         float var42 = var5[var9.r[2].q] * var5[var9.r[3].q];
         float var43 = var5[var9.r[4].q] * var5[var9.r[5].q];
         float var44 = var5[var9.r[6].q] * var5[var9.r[7].q];
         float var45 = var5[var9.T[0].q] * var5[var9.T[1].q];
         float var46 = var5[var9.T[2].q] * var5[var9.T[3].q];
         float var47 = var5[var9.T[4].q] * var5[var9.T[5].q];
         float var48 = var5[var9.T[6].q] * var5[var9.T[7].q];
         float var49 = var5[var9.L[0].q] * var5[var9.L[1].q];
         float var50 = var5[var9.L[2].q] * var5[var9.L[3].q];
         float var51 = var5[var9.L[4].q] * var5[var9.L[5].q];
         float var52 = var5[var9.L[6].q] * var5[var9.L[7].q];
         float var53 = var5[var9.y[0].q] * var5[var9.y[1].q];
         float var54 = var5[var9.y[2].q] * var5[var9.y[3].q];
         float var55 = var5[var9.y[4].q] * var5[var9.y[5].q];
         float var56 = var5[var9.y[6].q] * var5[var9.y[7].q];
         this.vertexColorMultiplier[var36.B] = var66 * var41 + var67 * var42 + var68 * var43 + var69 * var44;
         this.vertexColorMultiplier[var36.v] = var66 * var45 + var67 * var46 + var68 * var47 + var69 * var48;
         this.vertexColorMultiplier[var36.H] = var66 * var49 + var67 * var50 + var68 * var51 + var69 * var52;
         this.vertexColorMultiplier[var36.Z] = var66 * var53 + var67 * var54 + var68 * var55 + var69 * var56;
         int var57 = this.getAoBrightness(var17, var14, var61, var64);
         int var58 = this.getAoBrightness(var16, var14, var27, var64);
         int var59 = this.getAoBrightness(var16, var15, var62, var64);
         int var60 = this.getAoBrightness(var17, var15, var63, var64);
         this.vertexBrightness[var36.B] = this.getVertexBrightness(var57, var58, var59, var60, var41, var42, var43, var44);
         this.vertexBrightness[var36.v] = this.getVertexBrightness(var57, var58, var59, var60, var45, var46, var47, var48);
         this.vertexBrightness[var36.H] = this.getVertexBrightness(var57, var58, var59, var60, var49, var50, var51, var52);
         this.vertexBrightness[var36.Z] = this.getVertexBrightness(var57, var58, var59, var60, var53, var54, var55, var56);
      } else {
         float var37 = (var21 + var18 + var29 + var35) * 0.25F;
         float var38 = (var20 + var18 + var26 + var35) * 0.25F;
         float var39 = (var20 + var19 + var31 + var35) * 0.25F;
         float var40 = (var21 + var19 + var33 + var35) * 0.25F;
         this.vertexBrightness[var36.B] = this.getAoBrightness(var17, var14, var61, var64);
         this.vertexBrightness[var36.v] = this.getAoBrightness(var16, var14, var27, var64);
         this.vertexBrightness[var36.H] = this.getAoBrightness(var16, var15, var62, var64);
         this.vertexBrightness[var36.Z] = this.getAoBrightness(var17, var15, var63, var64);
         this.vertexColorMultiplier[var36.B] = var37;
         this.vertexColorMultiplier[var36.v] = var38;
         this.vertexColorMultiplier[var36.H] = var39;
         this.vertexColorMultiplier[var36.Z] = var40;
      }

   }

   public int getAoBrightness(int var1, int var2, int var3, int var4) {
      if (var1 == 0) {
         var1 = var4;
      }

      if (var2 == 0) {
         var2 = var4;
      }

      if (var3 == 0) {
         var3 = var4;
      }

      return var1 + var2 + var3 + var4 >> 2 & (int)a;
   }

   public int getVertexBrightness(int var1, int var2, int var3, int var4, float var5, float var6, float var7, float var8) {
      int var9 = (int)((float)(var1 >> 16 & 255) * var5 + (float)(var2 >> 16 & 255) * var6 + (float)(var3 >> 16 & 255) * var7 + (float)(var4 >> 16 & 255) * var8) & 255;
      int var10 = (int)((float)(var1 & 255) * var5 + (float)(var2 & 255) * var6 + (float)(var3 & 255) * var7 + (float)(var4 & 255) * var8) & 255;
      return var9 << 16 | var10;
   }
}
