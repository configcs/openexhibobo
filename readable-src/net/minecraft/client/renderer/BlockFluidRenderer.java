package net.minecraft.client.renderer;

import client.minecraft.BlockRenderContext;
import client.minecraft.CustomColors;
import client.minecraft.SVertexBuilder;
import net.minecraft.block.BlockLiquid;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

public class BlockFluidRenderer {
   public TextureAtlasSprite[] atlasSpritesLava = new TextureAtlasSprite[2];
   public TextureAtlasSprite[] atlasSpritesWater = new TextureAtlasSprite[2];

   public BlockFluidRenderer() {
      this.initAtlasSprites();
   }

   public void initAtlasSprites() {
      TextureMap var1 = Minecraft.getMinecraft().getTextureMapBlocks();
      this.atlasSpritesLava[0] = var1.getAtlasSprite("minecraft:blocks/lava_still");
      this.atlasSpritesLava[1] = var1.getAtlasSprite("minecraft:blocks/lava_flow");
      this.atlasSpritesWater[0] = var1.getAtlasSprite("minecraft:blocks/water_still");
      this.atlasSpritesWater[1] = var1.getAtlasSprite("minecraft:blocks/water_flow");
   }

   public boolean renderFluid(IBlockAccess var1, IBlockState var2, BlockPos var3, WorldRenderer var4) {
      int var68;
      boolean varResult = false;
      try {
         if (Config.isShaders()) {
            SVertexBuilder.pushEntity(var2, var3, var1, var4);
         }

         BlockLiquid var7 = (BlockLiquid)var2.getBlock();
         var7.setBlockBoundsBasedOnState(var1, var3);
         TextureAtlasSprite[] var8 = var7.getMaterial() == Material.lava ? this.atlasSpritesLava : this.atlasSpritesWater;
         BlockRenderContext var9 = var4.M(var2, var3);
         int var10 = CustomColors.getBlockColor(var1, var2, var3, var9);
         float var11 = (float)(var10 >> 16 & 255) / 255.0F;
         float var12 = (float)(var10 >> 8 & 255) / 255.0F;
         float var13 = (float)(var10 & 255) / 255.0F;
         boolean var14 = var7.shouldSideBeRendered(var1, var3.up(), EnumFacing.UP);
         boolean var15 = var7.shouldSideBeRendered(var1, var3.down(), EnumFacing.DOWN);
         boolean[] var16 = var9.getFlagArray();
         var16[0] = var7.shouldSideBeRendered(var1, var3.north(), EnumFacing.NORTH);
         var16[1] = var7.shouldSideBeRendered(var1, var3.south(), EnumFacing.SOUTH);
         var16[2] = var7.shouldSideBeRendered(var1, var3.west(), EnumFacing.WEST);
         var16[3] = var7.shouldSideBeRendered(var1, var3.east(), EnumFacing.EAST);
         if (!var14 && !var15 && !var16[0] && !var16[1] && !var16[2] && !var16[3]) {
            boolean var63 = false;
            return var63;
         }

         boolean var6 = false;
         float var17 = 0.5F;
         float var18 = 1.0F;
         float var19 = 0.8F;
         float var20 = 0.6F;
         Material var21 = var7.getMaterial();
         float var22 = this.getFluidHeight(var1, var3, var21);
         float var23 = this.getFluidHeight(var1, var3.south(), var21);
         float var24 = this.getFluidHeight(var1, var3.east().south(), var21);
         float var25 = this.getFluidHeight(var1, var3.east(), var21);
         double var26 = (double)var3.getX();
         double var28 = (double)var3.getY();
         double var30 = (double)var3.getZ();
         float var32 = 0.001F;
         if (var14) {
            var6 = true;
            TextureAtlasSprite var33 = var8[0];
            float var34 = (float)BlockLiquid.getFlowDirection(var1, var3, var21);
            if (var34 > -999.0F) {
               var33 = var8[1];
            }

            var4.L(var33);
            var22 -= var32;
            var23 -= var32;
            var24 -= var32;
            var25 -= var32;
            float var35;
            float var36;
            float var37;
            float var38;
            float var39;
            float var40;
            float var41;
            float var42;
            if (var34 < -999.0F) {
               var35 = var33.getInterpolatedU((double)0.0F);
               var39 = var33.getInterpolatedV((double)0.0F);
               var36 = var35;
               var40 = var33.getInterpolatedV((double)16.0F);
               var37 = var33.getInterpolatedU((double)16.0F);
               var41 = var40;
               var38 = var37;
               var42 = var39;
            } else {
               float var43 = MathHelper.sin(var34) * 0.25F;
               float var44 = MathHelper.cos(var34) * 0.25F;
               float var45 = 8.0F;
               var35 = var33.getInterpolatedU((double)(8.0F + (-var44 - var43) * 16.0F));
               var39 = var33.getInterpolatedV((double)(8.0F + (-var44 + var43) * 16.0F));
               var36 = var33.getInterpolatedU((double)(8.0F + (-var44 + var43) * 16.0F));
               var40 = var33.getInterpolatedV((double)(8.0F + (var44 + var43) * 16.0F));
               var37 = var33.getInterpolatedU((double)(8.0F + (var44 + var43) * 16.0F));
               var41 = var33.getInterpolatedV((double)(8.0F + (var44 - var43) * 16.0F));
               var38 = var33.getInterpolatedU((double)(8.0F + (var44 - var43) * 16.0F));
               var42 = var33.getInterpolatedV((double)(8.0F + (-var44 - var43) * 16.0F));
            }

            int var82 = var7.getMixedBrightnessForBlock(var1, var3);
            int var83 = var82 >> 16 & '\uffff';
            int var85 = var82 & '\uffff';
            float var46 = var18 * var11;
            float var47 = var18 * var12;
            float var48 = var18 * var13;
            var4.pos(var26 + (double)0.0F, var28 + (double)var22, var30 + (double)0.0F).color(var46, var47, var48, 1.0F).tex((double)var35, (double)var39).lightmap(var83, var85).w();
            var4.pos(var26 + (double)0.0F, var28 + (double)var23, var30 + (double)1.0F).color(var46, var47, var48, 1.0F).tex((double)var36, (double)var40).lightmap(var83, var85).w();
            var4.pos(var26 + (double)1.0F, var28 + (double)var24, var30 + (double)1.0F).color(var46, var47, var48, 1.0F).tex((double)var37, (double)var41).lightmap(var83, var85).w();
            var4.pos(var26 + (double)1.0F, var28 + (double)var25, var30 + (double)0.0F).color(var46, var47, var48, 1.0F).tex((double)var38, (double)var42).lightmap(var83, var85).w();
            if (var7.shouldRenderSides(var1, var3.up())) {
               var4.pos(var26 + (double)0.0F, var28 + (double)var22, var30 + (double)0.0F).color(var46, var47, var48, 1.0F).tex((double)var35, (double)var39).lightmap(var83, var85).w();
               var4.pos(var26 + (double)1.0F, var28 + (double)var25, var30 + (double)0.0F).color(var46, var47, var48, 1.0F).tex((double)var38, (double)var42).lightmap(var83, var85).w();
               var4.pos(var26 + (double)1.0F, var28 + (double)var24, var30 + (double)1.0F).color(var46, var47, var48, 1.0F).tex((double)var37, (double)var41).lightmap(var83, var85).w();
               var4.pos(var26 + (double)0.0F, var28 + (double)var23, var30 + (double)1.0F).color(var46, var47, var48, 1.0F).tex((double)var36, (double)var40).lightmap(var83, var85).w();
            }
         }

         if (var15) {
            var4.L(var8[0]);
            float var64 = var8[0].getMinU();
            float var66 = var8[0].getMaxU();
            float var69 = var8[0].getMinV();
            float var71 = var8[0].getMaxV();
            int var73 = var7.getMixedBrightnessForBlock(var1, var3.down());
            int var75 = var73 >> 16 & '\uffff';
            int var77 = var73 & '\uffff';
            float var79 = FaceBakery.P(EnumFacing.DOWN);
            var4.pos(var26, var28, var30 + (double)1.0F).color(var11 * var79, var12 * var79, var13 * var79, 1.0F).tex((double)var64, (double)var71).lightmap(var75, var77).w();
            var4.pos(var26, var28, var30).color(var11 * var79, var12 * var79, var13 * var79, 1.0F).tex((double)var64, (double)var69).lightmap(var75, var77).w();
            var4.pos(var26 + (double)1.0F, var28, var30).color(var11 * var79, var12 * var79, var13 * var79, 1.0F).tex((double)var66, (double)var69).lightmap(var75, var77).w();
            var4.pos(var26 + (double)1.0F, var28, var30 + (double)1.0F).color(var11 * var79, var12 * var79, var13 * var79, 1.0F).tex((double)var66, (double)var71).lightmap(var75, var77).w();
            var6 = true;
         }

         for(int var65 = 0; var65 < 4; ++var65) {
            var68 = 0;
            int var70 = 0;
            if (var65 == 0) {
               --var70;
            }

            if (var65 == 1) {
               ++var70;
            }

            if (var65 == 2) {
               --var68;
            }

            if (var65 == 3) {
               ++var68;
            }

            BlockPos var72 = var3.add(var68, 0, var70);
            TextureAtlasSprite var74 = var8[1];
            var4.L(var74);
            if (var16[var65]) {
               float var76;
               float var78;
               double var80;
               double var81;
               double var84;
               double var86;
               if (var65 == 0) {
                  var76 = var22;
                  var78 = var25;
                  var80 = var26;
                  var84 = var26 + (double)1.0F;
                  var81 = var30 + (double)var32;
                  var86 = var30 + (double)var32;
               } else if (var65 == 1) {
                  var76 = var24;
                  var78 = var23;
                  var80 = var26 + (double)1.0F;
                  var84 = var26;
                  var81 = var30 + (double)1.0F - (double)var32;
                  var86 = var30 + (double)1.0F - (double)var32;
               } else if (var65 == 2) {
                  var76 = var23;
                  var78 = var22;
                  var80 = var26 + (double)var32;
                  var84 = var26 + (double)var32;
                  var81 = var30 + (double)1.0F;
                  var86 = var30;
               } else {
                  var76 = var25;
                  var78 = var24;
                  var80 = var26 + (double)1.0F - (double)var32;
                  var84 = var26 + (double)1.0F - (double)var32;
                  var81 = var30;
                  var86 = var30 + (double)1.0F;
               }

               var6 = true;
               float var87 = var74.getInterpolatedU((double)0.0F);
               float var49 = var74.getInterpolatedU((double)8.0F);
               float var50 = var74.getInterpolatedV((double)((1.0F - var76) * 16.0F * 0.5F));
               float var51 = var74.getInterpolatedV((double)((1.0F - var78) * 16.0F * 0.5F));
               float var52 = var74.getInterpolatedV((double)8.0F);
               int var53 = var7.getMixedBrightnessForBlock(var1, var72);
               int var54 = var53 >> 16 & '\uffff';
               int var55 = var53 & '\uffff';
               float var56 = var65 < 2 ? FaceBakery.P(EnumFacing.NORTH) : FaceBakery.P(EnumFacing.WEST);
               float var57 = var18 * var56 * var11;
               float var58 = var18 * var56 * var12;
               float var59 = var18 * var56 * var13;
               var4.pos(var80, var28 + (double)var76, var81).color(var57, var58, var59, 1.0F).tex((double)var87, (double)var50).lightmap(var54, var55).w();
               var4.pos(var84, var28 + (double)var78, var86).color(var57, var58, var59, 1.0F).tex((double)var49, (double)var51).lightmap(var54, var55).w();
               var4.pos(var84, var28 + (double)0.0F, var86).color(var57, var58, var59, 1.0F).tex((double)var49, (double)var52).lightmap(var54, var55).w();
               var4.pos(var80, var28 + (double)0.0F, var81).color(var57, var58, var59, 1.0F).tex((double)var87, (double)var52).lightmap(var54, var55).w();
               var4.pos(var80, var28 + (double)0.0F, var81).color(var57, var58, var59, 1.0F).tex((double)var87, (double)var52).lightmap(var54, var55).w();
               var4.pos(var84, var28 + (double)0.0F, var86).color(var57, var58, var59, 1.0F).tex((double)var49, (double)var52).lightmap(var54, var55).w();
               var4.pos(var84, var28 + (double)var78, var86).color(var57, var58, var59, 1.0F).tex((double)var49, (double)var51).lightmap(var54, var55).w();
               var4.pos(var80, var28 + (double)var76, var81).color(var57, var58, var59, 1.0F).tex((double)var87, (double)var50).lightmap(var54, var55).w();
            }
         }

         var4.L((TextureAtlasSprite)null);
         varResult = var6;
      } finally {
         if (Config.isShaders()) {
            SVertexBuilder.processWorldRenderer_2(var4);
         }

      }

      return varResult;
   }

   public float getFluidHeight(IBlockAccess var1, BlockPos var2, Material var3) {
      int var5 = 0;
      float var6 = 0.0F;

      for(int var7 = 0; var7 < 4; ++var7) {
         BlockPos var8 = var2.add(-(var7 & 1), 0, -(var7 >> 1 & 1));
         if (var1.getBlockState(var8.up()).getBlock().getMaterial() == var3) {
            return 1.0F;
         }

         IBlockState var9 = var1.getBlockState(var8);
         Material var10 = var9.getBlock().getMaterial();
         if (var10 != var3) {
            if (!var10.isSolid()) {
               ++var6;
               ++var5;
            }
         } else {
            int var11 = (Integer)var9.getValue(BlockLiquid.LEVEL);
            if (var11 >= 8 || var11 == 0) {
               var6 += BlockLiquid.getLiquidHeightPercent(var11) * 10.0F;
               var5 += 10;
            }

            var6 += BlockLiquid.getLiquidHeightPercent(var11);
            ++var5;
         }
      }

      return 1.0F - var6 / (float)var5;
   }
}
