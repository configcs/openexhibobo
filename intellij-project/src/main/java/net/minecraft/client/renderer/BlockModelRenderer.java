package net.minecraft.client.renderer;

import client.minecraft.BetterGrassHelper;
import client.minecraft.BlockModelList;
import client.minecraft.BlockRenderContext;
import client.minecraft.CustomColors;
import client.minecraft.Reflector;
import client.minecraft.SVertexBuilder;
import client.minecraft.Shaders;
import client.util.BlockModelCustomizer;
import exhibition.Client;
import exhibition.module.impl.render.Xray;
import java.util.BitSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Block$EnumOffsetType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.crash.CrashReport;
import net.minecraft.crash.CrashReportCategory;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ReportedException;
import net.minecraft.util.Vec3i;
import net.minecraft.world.IBlockAccess;

public class BlockModelRenderer {
   public static float T = 0.2F;
   public static boolean Q = false;
   public static final EnumWorldBlockLayer[] p = new EnumWorldBlockLayer[]{
      EnumWorldBlockLayer.CUTOUT, EnumWorldBlockLayer.CUTOUT_MIPPED, EnumWorldBlockLayer.TRANSLUCENT
   };
   public static final long b = 4633671277413909007L;

   public BlockModelRenderer() {
      if (Reflector.reflectorField_13.exists()) {
         Reflector.isReflectorField(Reflector.reflectorField_13, Boolean.valueOf(false));
      }
   }

   public boolean renderModel(IBlockAccess var1, IBakedModel var2, IBlockState var3, BlockPos var4, WorldRenderer var5) {
      Block var6 = var3.getBlock();
      var6.setBlockBoundsBasedOnState(var1, var4);
      return this.renderModel(var1, var2, var3, var4, var5, true);
   }

   public boolean renderModel(IBlockAccess var1, IBakedModel var2, IBlockState var3, BlockPos var4, WorldRenderer var5, boolean var6) {
      boolean var7 = Minecraft.a() && var3.getBlock().getLightValue() == 0 && var2.isAmbientOcclusion();

      try {
         Block var8 = var3.getBlock();
         if (Client.getModuleManager().isClass(Xray.class)) {
            return this.O(var1, var2, var8, var4, var5, var6);
         }

         if (Config.isShaders()) {
            SVertexBuilder.pushEntity(var3, var4, var1, var5);
         }

         BlockRenderContext var13 = var5.M(var3, var4);
         var2 = BlockModelCustomizer.computeIBakedModel(var2, var3, var13);
         boolean var14 = var7 ? this.Z(var1, var2, var3, var4, var5, var6) : this.N(var1, var2, var3, var4, var5, var6);
         if (var14) {
            this.U(var1, var2, var3, var4, var5, var6, 0L, var13, var7);
         }

         if (Config.isShaders()) {
            SVertexBuilder.processWorldRenderer_2(var5);
         }

         return var14;
      } catch (Throwable var11) {
         CrashReport var9 = CrashReport.makeCrashReport(var11, "Tesselating block model");
         CrashReportCategory var10 = var9.makeCategory("Block model being tesselated");
         CrashReportCategory.addBlockInfo(var10, var4, var3);
         var10.addCrashSection("Using AO", var7);
         throw new ReportedException(var9);
      }
   }

   public boolean O(IBlockAccess var1, IBakedModel var2, Block var3, BlockPos var4, WorldRenderer var5, boolean var6) {
      IBlockState var7 = var1.getBlockState(var4);
      return this.Z(var1, var2, var7, var4, var5, var6);
   }

   public boolean Z(IBlockAccess var1, IBakedModel var2, IBlockState var3, BlockPos var4, WorldRenderer var5, boolean var6) {
      boolean var8 = false;
      Block var9 = var3.getBlock();
      BlockRenderContext var10 = var5.M(var3, var4);
      EnumWorldBlockLayer var11 = var5.f();

      for (EnumFacing var15 : EnumFacing.VALUES) {
         List var16 = var2.getFaceQuads(var15);
         if (!var16.isEmpty()) {
            BlockPos var17 = var4.offset(var15);
            if (!var6 || var9.shouldSideBeRendered(var1, var17, var15)) {
               var16 = BlockModelCustomizer.getBakedQuadList(var16, var1, var3, var4, var15, var11, 0L, var10);
               this.q(var1, var3, var4, var5, var16, var10);
               var8 = true;
            }
         }
      }

      List var18 = var2.getGeneralQuads();
      if (var18.size() > 0) {
         var18 = BlockModelCustomizer.getBakedQuadList(var18, var1, var3, var4, (EnumFacing)null, var11, 0L, var10);
         this.q(var1, var3, var4, var5, var18, var10);
         var8 = true;
      }

      return var8;
   }

   public boolean u(IBlockAccess var1, IBakedModel var2, Block var3, BlockPos var4, WorldRenderer var5, boolean var6) {
      IBlockState var7 = var1.getBlockState(var4);
      return this.N(var1, var2, var7, var4, var5, var6);
   }

   public boolean N(IBlockAccess var1, IBakedModel var2, IBlockState var3, BlockPos var4, WorldRenderer var5, boolean var6) {
      boolean var8 = false;
      Block var9 = var3.getBlock();
      BlockRenderContext var10 = var5.M(var3, var4);
      EnumWorldBlockLayer var11 = var5.f();

      for (EnumFacing var15 : EnumFacing.VALUES) {
         List var16 = var2.getFaceQuads(var15);
         if (!var16.isEmpty()) {
            BlockPos var17 = var4.offset(var15);
            if (!var6 || var9.shouldSideBeRendered(var1, var17, var15)) {
               int var18 = var9.getMixedBrightnessForBlock(var1, var17);
               var16 = BlockModelCustomizer.getBakedQuadList(var16, var1, var3, var4, var15, var11, 0L, var10);
               this.Y(var1, var3, var4, var15, var18, false, var5, var16, var10);
               var8 = true;
            }
         }
      }

      List var19 = var2.getGeneralQuads();
      if (var19.size() > 0) {
         var19 = BlockModelCustomizer.getBakedQuadList(var19, var1, var3, var4, (EnumFacing)null, var11, 0L, var10);
         this.Y(var1, var3, var4, (EnumFacing)null, -1, true, var5, var19, var10);
         var8 = true;
      }

      return var8;
   }

   public void q(IBlockAccess var1, IBlockState var2, BlockPos var3, WorldRenderer var4, List var5, BlockRenderContext var6) {
      Block var8 = var2.getBlock();
      float[] var9 = var6.getAmountArray();
      BitSet var10 = var6.getBitSet();
      BlockModelRenderer$AmbientOcclusionFace var11 = var6.getAmbientOcclusionFace();
      double var12 = var3.getX();
      double var14 = var3.getY();
      double var16 = var3.getZ();
      Block$EnumOffsetType var18 = var8.getOffsetType();
      if (var18 != Block$EnumOffsetType.NONE) {
         long var19 = MathHelper.getPositionRandom(var3);
         var12 += ((float)(var19 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
         var16 += ((float)(var19 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
         if (var18 == Block$EnumOffsetType.XYZ) {
            var14 += ((float)(var19 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
         }
      }

      for (BakedQuad var20 : client.util.DecompilerRuntime.<BakedQuad>asIterable(var5)) {
         this.fillQuadBounds(var8, var20.getVertexData(), var20.v(), var9, var10);
         var11.updateVertexBrightness(var1, var8, var3, var20.v(), var9, var10);
         if (var20.e().isEmissive) {
            var11.Y();
         }

         if (var4.I()) {
            var4.addVertexData(var20.y());
         } else {
            var4.addVertexData(var20.getVertexData());
         }

         var4.R(var20.e());
         var4.putBrightness4(var11.vertexBrightness[0], var11.vertexBrightness[1], var11.vertexBrightness[2], var11.vertexBrightness[3]);
         int var21 = CustomColors.getQuadColor(var20, var2, var1, var3, var6);
         if (!var20.hasTintIndex() && var21 == -1) {
            if (Q) {
               var4.j(1.0F, 1.0F, 1.0F, var11.vertexColorMultiplier[0], 4);
               var4.j(1.0F, 1.0F, 1.0F, var11.vertexColorMultiplier[1], 3);
               var4.j(1.0F, 1.0F, 1.0F, var11.vertexColorMultiplier[2], 2);
               var4.j(1.0F, 1.0F, 1.0F, var11.vertexColorMultiplier[3], 1);
            } else {
               var4.putColorMultiplier(var11.vertexColorMultiplier[0], var11.vertexColorMultiplier[0], var11.vertexColorMultiplier[0], 4);
               var4.putColorMultiplier(var11.vertexColorMultiplier[1], var11.vertexColorMultiplier[1], var11.vertexColorMultiplier[1], 3);
               var4.putColorMultiplier(var11.vertexColorMultiplier[2], var11.vertexColorMultiplier[2], var11.vertexColorMultiplier[2], 2);
               var4.putColorMultiplier(var11.vertexColorMultiplier[3], var11.vertexColorMultiplier[3], var11.vertexColorMultiplier[3], 1);
            }
         } else {
            int var22;
            if (var21 != -1) {
               var22 = var21;
            } else {
               var22 = var8.colorMultiplier(var1, var3, var20.getTintIndex());
            }

            if (EntityRenderer.anaglyphEnable) {
               var22 = TextureUtil.anaglyphColor(var22);
            }

            float var23 = (var22 >> 16 & 0xFF) / 255.0F;
            float var24 = (var22 >> 8 & 0xFF) / 255.0F;
            float var25 = (var22 & 0xFF) / 255.0F;
            if (Q) {
               var4.j(var23, var24, var25, var11.vertexColorMultiplier[0], 4);
               var4.j(var23, var24, var25, var11.vertexColorMultiplier[1], 3);
               var4.j(var23, var24, var25, var11.vertexColorMultiplier[2], 2);
               var4.j(var23, var24, var25, var11.vertexColorMultiplier[3], 1);
            } else {
               var4.putColorMultiplier(
                  var11.vertexColorMultiplier[0] * var23, var11.vertexColorMultiplier[0] * var24, var11.vertexColorMultiplier[0] * var25, 4
               );
               var4.putColorMultiplier(
                  var11.vertexColorMultiplier[1] * var23, var11.vertexColorMultiplier[1] * var24, var11.vertexColorMultiplier[1] * var25, 3
               );
               var4.putColorMultiplier(
                  var11.vertexColorMultiplier[2] * var23, var11.vertexColorMultiplier[2] * var24, var11.vertexColorMultiplier[2] * var25, 2
               );
               var4.putColorMultiplier(
                  var11.vertexColorMultiplier[3] * var23, var11.vertexColorMultiplier[3] * var24, var11.vertexColorMultiplier[3] * var25, 1
               );
            }
         }

         var4.putPosition(var12, var14, var16);
      }
   }

   public void fillQuadBounds(Block var1, int[] var2, EnumFacing var3, float[] var4, BitSet var5) {
      float var7 = 32.0F;
      float var8 = 32.0F;
      float var9 = 32.0F;
      float var10 = -32.0F;
      float var11 = -32.0F;
      float var12 = -32.0F;
      int var13 = var2.length / 4;

      for (int var14 = 0; var14 < 4; var14++) {
         float var15 = Float.intBitsToFloat(var2[var14 * var13]);
         float var16 = Float.intBitsToFloat(var2[var14 * var13 + 1]);
         float var17 = Float.intBitsToFloat(var2[var14 * var13 + 2]);
         var7 = Math.min(var7, var15);
         var8 = Math.min(var8, var16);
         var9 = Math.min(var9, var17);
         var10 = Math.max(var10, var15);
         var11 = Math.max(var11, var16);
         var12 = Math.max(var12, var17);
      }

      if (var4 != null) {
         var4[EnumFacing.WEST.getIndex()] = var7;
         var4[EnumFacing.EAST.getIndex()] = var10;
         var4[EnumFacing.DOWN.getIndex()] = var8;
         var4[EnumFacing.UP.getIndex()] = var11;
         var4[EnumFacing.NORTH.getIndex()] = var9;
         var4[EnumFacing.SOUTH.getIndex()] = var12;
         int var18 = EnumFacing.VALUES.length;
         var4[EnumFacing.WEST.getIndex() + var18] = 1.0F - var7;
         var4[EnumFacing.EAST.getIndex() + var18] = 1.0F - var10;
         var4[EnumFacing.DOWN.getIndex() + var18] = 1.0F - var8;
         var4[EnumFacing.UP.getIndex() + var18] = 1.0F - var11;
         var4[EnumFacing.NORTH.getIndex() + var18] = 1.0F - var9;
         var4[EnumFacing.SOUTH.getIndex() + var18] = 1.0F - var12;
      }

      float var19 = 1.0E-4F;
      float var20 = 0.9999F;
      switch (BlockModelRenderer$1.$SwitchMap$net$minecraft$util$EnumFacing[var3.ordinal()]) {
         case 1:
            var5.set(1, var7 >= 1.0E-4F || var9 >= 1.0E-4F || var10 <= 0.9999F || var12 <= 0.9999F);
            var5.set(0, (var8 < 1.0E-4F || var1.isFullCube()) && var8 == var11);
            break;
         case 2:
            var5.set(1, var7 >= 1.0E-4F || var9 >= 1.0E-4F || var10 <= 0.9999F || var12 <= 0.9999F);
            var5.set(0, (var11 > 0.9999F || var1.isFullCube()) && var8 == var11);
            break;
         case 3:
            var5.set(1, var7 >= 1.0E-4F || var8 >= 1.0E-4F || var10 <= 0.9999F || var11 <= 0.9999F);
            var5.set(0, (var9 < 1.0E-4F || var1.isFullCube()) && var9 == var12);
            break;
         case 4:
            var5.set(1, var7 >= 1.0E-4F || var8 >= 1.0E-4F || var10 <= 0.9999F || var11 <= 0.9999F);
            var5.set(0, (var12 > 0.9999F || var1.isFullCube()) && var9 == var12);
            break;
         case 5:
            var5.set(1, var8 >= 1.0E-4F || var9 >= 1.0E-4F || var11 <= 0.9999F || var12 <= 0.9999F);
            var5.set(0, (var7 < 1.0E-4F || var1.isFullCube()) && var7 == var10);
            break;
         case 6:
            var5.set(1, var8 >= 1.0E-4F || var9 >= 1.0E-4F || var11 <= 0.9999F || var12 <= 0.9999F);
            var5.set(0, (var10 > 0.9999F || var1.isFullCube()) && var7 == var10);
      }
   }

   public void Y(
      IBlockAccess var1, IBlockState var2, BlockPos var3, EnumFacing var4, int var5, boolean var6, WorldRenderer var7, List var8, BlockRenderContext var9
   ) {
      Block var11 = var2.getBlock();
      BitSet var12 = var9.getBitSet();
      double var13 = var3.getX();
      double var15 = var3.getY();
      double var17 = var3.getZ();
      Block$EnumOffsetType var19 = var11.getOffsetType();
      if (var19 != Block$EnumOffsetType.NONE) {
         int var20 = var3.getX();
         int var21 = var3.getZ();
         long var22 = var20 * (int)b ^ var21 * 116129781L;
         var22 = var22 * var22 * 42317861L + var22 * 11L;
         var13 += ((float)(var22 >> 16 & 15L) / 15.0F - 0.5) * 0.5;
         var17 += ((float)(var22 >> 24 & 15L) / 15.0F - 0.5) * 0.5;
         if (var19 == Block$EnumOffsetType.XYZ) {
            var15 += ((float)(var22 >> 20 & 15L) / 15.0F - 1.0) * 0.2;
         }
      }

      for (BakedQuad var28 : client.util.DecompilerRuntime.<BakedQuad>asIterable(var8)) {
         if (var6) {
            this.fillQuadBounds(var11, var28.getVertexData(), var28.v(), (float[])null, var12);
            var5 = var12.get(0) ? var11.getMixedBrightnessForBlock(var1, var3.offset(var28.v())) : var11.getMixedBrightnessForBlock(var1, var3);
         }

         if (var28.e().isEmissive) {
            var5 |= 240;
         }

         if (var7.I()) {
            var7.addVertexData(var28.y());
         } else {
            var7.addVertexData(var28.getVertexData());
         }

         var7.R(var28.e());
         var7.putBrightness4(var5, var5, var5, var5);
         int var30 = CustomColors.getQuadColor(var28, var2, var1, var3, var9);
         if (var28.hasTintIndex() || var30 != -1) {
            int var23;
            if (var30 != -1) {
               var23 = var30;
            } else {
               var23 = var11.colorMultiplier(var1, var3, var28.getTintIndex());
            }

            if (EntityRenderer.anaglyphEnable) {
               var23 = TextureUtil.anaglyphColor(var23);
            }

            float var24 = (var23 >> 16 & 0xFF) / 255.0F;
            float var25 = (var23 >> 8 & 0xFF) / 255.0F;
            float var26 = (var23 & 0xFF) / 255.0F;
            var7.putColorMultiplier(var24, var25, var26, 4);
            var7.putColorMultiplier(var24, var25, var26, 3);
            var7.putColorMultiplier(var24, var25, var26, 2);
            var7.putColorMultiplier(var24, var25, var26, 1);
         }

         var7.putPosition(var13, var15, var17);
      }
   }

   public void renderModelBrightnessColor(IBakedModel var1, float var2, float var3, float var4, float var5) {
      for (EnumFacing var10 : EnumFacing.VALUES) {
         this.renderModelBrightnessColorQuads(var2, var3, var4, var5, var1.getFaceQuads(var10));
      }

      this.renderModelBrightnessColorQuads(var2, var3, var4, var5, var1.getGeneralQuads());
   }

   public void renderModelBrightness(IBakedModel var1, IBlockState var2, float var3, boolean var4) {
      Block var5 = var2.getBlock();
      var5.setBlockBoundsForItemRender();
      GlStateManager.rotate(90.0F, 0.0F, 1.0F, 0.0F);
      int var6 = var5.getRenderColor(var5.getStateForEntityRender(var2));
      if (EntityRenderer.anaglyphEnable) {
         var6 = TextureUtil.anaglyphColor(var6);
      }

      float var7 = (var6 >> 16 & 0xFF) / 255.0F;
      float var8 = (var6 >> 8 & 0xFF) / 255.0F;
      float var9 = (var6 & 0xFF) / 255.0F;
      if (!var4) {
         GlStateManager.color(var3, var3, var3, 1.0F);
      }

      this.renderModelBrightnessColor(var1, var3, var7, var8, var9);
   }

   public void renderModelBrightnessColorQuads(float var1, float var2, float var3, float var4, List var5) {
      Tessellator var7 = Tessellator.getInstance();
      WorldRenderer var8 = var7.getWorldRenderer();

      for (BakedQuad var10 : client.util.DecompilerRuntime.<BakedQuad>asIterable(var5)) {
         var8.begin(7, DefaultVertexFormats.ITEM);
         var8.addVertexData(var10.getVertexData());
         var8.R(var10.e());
         if (var10.hasTintIndex()) {
            var8.putColorRGB_F4(var2 * var1, var3 * var1, var4 * var1);
         } else {
            var8.putColorRGB_F4(var1, var1, var1);
         }

         Vec3i var11 = var10.v().getDirectionVec();
         var8.putNormal(var11.getX(), var11.getY(), var11.getZ());
         var7.draw();
      }
   }

   public static float S(float var0) {
      return var0 == 0.2F ? T : var0;
   }

   public static void Y() {
      T = 1.0F - Config.getAoLevel() * 0.8F;
      Q = Config.isShaders() && Shaders.isSeparateAo();
   }

   public void U(
      IBlockAccess var1, IBakedModel var2, IBlockState var3, BlockPos var4, WorldRenderer var5, boolean var6, long var7, BlockRenderContext var9, boolean var10
   ) {
      if (var9.hasExtraLayerQuads()) {
         for (int var12 = 0; var12 < p.length; var12++) {
            EnumWorldBlockLayer var13 = p[var12];
            BlockModelList var14 = var9.computeBlockModelList(var13);
            if (var14.size() > 0) {
               RegionRenderCacheBuilder var15 = var9.getRegionRenderCacheBuilder();
               if (var15 != null) {
                  WorldRenderer var16 = var15.getWorldRendererByLayer(var13);
                  if (!var16.isColorDisabled()) {
                     var16.begin(7, DefaultVertexFormats.BLOCK);
                     var16.setTranslation(var5.D(), var5.V(), var5.p());
                  }

                  for (int var17 = 0; var17 < var14.size(); var17++) {
                     BakedQuad var18 = var14.computeBakedQuad(var17);
                     List var19 = var14.getListForBakedQuad(var18);
                     IBlockState var20 = var14.computeIBlockState(var17);
                     if (var18.p() != null) {
                        var14.add(var18.p(), var20);
                     }

                     var9.reset(var20, var4);
                     if (var10) {
                        this.q(var1, var20, var4, var16, var19, var9);
                     } else {
                        int var21 = var20.getBlock().getMixedBrightnessForBlock(var1, var4.offset(var18.v()));
                        this.Y(var1, var20, var4, var18.v(), var21, false, var16, var19, var9);
                     }
                  }
               }

               var14.clear();
            }
         }
      }

      if (Config.isBetterSnow() && !var9.isBreaking() && BetterGrassHelper.isIBlockAccess(var1, var3, var4)) {
         IBakedModel var22 = BetterGrassHelper.getIBakedModel();
         IBlockState var23 = BetterGrassHelper.getIBlockState();
         this.renderModel(var1, var22, var23, var4, var5, var6);
      }
   }
}
