package client.util;

import client.minecraft.BetterGrass;
import client.minecraft.BlockModelRenderer;
import client.minecraft.BlockRenderContext;
import com.google.common.collect.ImmutableList;
import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.src.Config;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.world.IBlockAccess;

public class BlockModelCustomizer {
   public static final List EMPTY_LIST = ImmutableList.of();

   public static IBakedModel computeIBakedModel(IBakedModel var0, IBlockState var1, BlockRenderContext var2) {
      if (var2.isSmartLeaves()) {
         var0 = SmartLeaves.computeIBakedModel(var0, var1);
      }

      return var0;
   }

   public static List getBakedQuadList(List var0, IBlockAccess var1, IBlockState var2, BlockPos var3, EnumFacing var4, EnumWorldBlockLayer var5, long var6, BlockRenderContext var8) {
      if (var4 != null) {
         if (var8.isSmartLeaves() && SmartLeaves.isIBlockState(var1.getBlockState(var3.offset(var4)), var2)) {
            return EMPTY_LIST;
         }

         if (!var8.hasBreakingQuads(var0) && Config.isBetterGrass()) {
            var0 = BetterGrass.getFaceQuads(var1, var2, var3, var4, var0);
         }
      }

      List var10 = var8.getQuadList();
      var10.clear();

      for(int var11 = 0; var11 < var0.size(); ++var11) {
         BakedQuad var12 = (BakedQuad)var0.get(var11);
         BakedQuad[] var13 = computeBakedQuadArray(var12, var1, var2, var3, var4, var6, var8);
         if (var11 == 0 && var0.size() == 1 && var13.length == 1 && var13[0] == var12 && var12.p() == null) {
            return var0;
         }

         for(int var14 = 0; var14 < var13.length; ++var14) {
            BakedQuad var15 = var13[var14];
            var10.add(var15);
            if (var15.p() != null) {
               var8.computeBlockModelList(computeEnumWorldBlockLayer(var5)).add(var15.p(), var2);
               var8.setHasExtraLayerQuads(true);
            }
         }
      }

      return var10;
   }

   public static EnumWorldBlockLayer computeEnumWorldBlockLayer(EnumWorldBlockLayer var0) {
      return var0 != null && var0 != EnumWorldBlockLayer.SOLID ? var0 : EnumWorldBlockLayer.CUTOUT_MIPPED;
   }

   public static BakedQuad[] computeBakedQuadArray(BakedQuad var0, IBlockAccess var1, IBlockState var2, BlockPos var3, EnumFacing var4, long var5, BlockRenderContext var7) {
      if (var7.isBakedQuad(var0)) {
         return var7.getBakedQuadArrayForBakedQuad(var0);
      } else {
         BakedQuad var8 = var0;
         if (Config.isConnectedTextures()) {
            BakedQuad[] var9 = BlockModelRenderer.computeBakedQuadArray(var1, var2, var3, var0, var7);
            if (var9.length != 1 || var9[0] != var0) {
               return var9;
            }
         }

         if (Config.isNaturalTextures()) {
            var0 = NaturalTextures.computeBakedQuad(var3, var0);
            if (var0 != var8) {
               return var7.getBakedQuadArrayForBakedQuad(var0);
            }
         }

         return var7.getBakedQuadArrayForBakedQuad(var0);
      }
   }
}
