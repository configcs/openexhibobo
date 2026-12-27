package client.util;

import client.minecraft.ModelDebugUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.BlockNewLeaf;
import net.minecraft.block.BlockOldLeaf;
import net.minecraft.block.BlockPlanks$EnumType;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;

public class SmartLeaves {
   public static IBakedModel iBakedModel;
   public static IBakedModel iBakedModel_2;
   public static IBakedModel iBakedModel_3;
   public static IBakedModel iBakedModel_4;
   public static IBakedModel iBakedModel_5;
   public static IBakedModel iBakedModel_6;
   public static List acaciaQuads;
   public static List birchQuads;
   public static List darkOakQuads;
   public static List jungleQuads;
   public static List oakQuads;
   public static List spruceQuads;
   public static IBakedModel iBakedModel_7;
   public static IBakedModel iBakedModel_8;
   public static IBakedModel iBakedModel_9;
   public static IBakedModel iBakedModel_10;
   public static IBakedModel iBakedModel_11;
   public static IBakedModel iBakedModel_12;

   public static IBakedModel computeIBakedModel(IBakedModel var0, IBlockState var1) {
      if (!Config.isTreesSmart()) {
         return var0;
      } else {
         List var2 = var0.getGeneralQuads();
         return var2 == acaciaQuads ? iBakedModel_7 : (var2 == birchQuads ? iBakedModel_8 : (var2 == darkOakQuads ? iBakedModel_9 : (var2 == jungleQuads ? iBakedModel_10 : (var2 == oakQuads ? iBakedModel_11 : (var2 == spruceQuads ? iBakedModel_12 : var0)))));
      }
   }

   public static boolean isIBlockState(IBlockState var0, IBlockState var1) {
      if (var0 == var1) {
         return true;
      } else {
         boolean var10000;
         label33: {
            Block var2 = var0.getBlock();
            Block var3 = var1.getBlock();
            if (var2 == var3) {
               if (var2 instanceof BlockOldLeaf) {
                  if (((BlockPlanks$EnumType)var0.getValue(BlockOldLeaf.VARIANT)).equals(var1.getValue(BlockOldLeaf.VARIANT))) {
                     break label33;
                  }
               } else if (var2 instanceof BlockNewLeaf && ((BlockPlanks$EnumType)var0.getValue(BlockNewLeaf.VARIANT)).equals(var1.getValue(BlockNewLeaf.VARIANT))) {
                  break label33;
               }
            }

            var10000 = false;
            return var10000;
         }

         var10000 = true;
         return var10000;
      }
   }

   public static void updateModels() {
      ArrayList var0 = new ArrayList();
      iBakedModel = computeIBakedModel((String)"acacia", (List)var0);
      iBakedModel_2 = computeIBakedModel((String)"birch", (List)var0);
      iBakedModel_3 = computeIBakedModel((String)"dark_oak", (List)var0);
      iBakedModel_4 = computeIBakedModel((String)"jungle", (List)var0);
      iBakedModel_5 = computeIBakedModel((String)"oak", (List)var0);
      iBakedModel_6 = computeIBakedModel((String)"spruce", (List)var0);
      acaciaQuads = getListForIBakedModel(iBakedModel);
      birchQuads = getListForIBakedModel(iBakedModel_2);
      darkOakQuads = getListForIBakedModel(iBakedModel_3);
      jungleQuads = getListForIBakedModel(iBakedModel_4);
      oakQuads = getListForIBakedModel(iBakedModel_5);
      spruceQuads = getListForIBakedModel(iBakedModel_6);
      iBakedModel_7 = getIBakedModelForIBakedModel(iBakedModel);
      iBakedModel_8 = getIBakedModelForIBakedModel(iBakedModel_2);
      iBakedModel_9 = getIBakedModelForIBakedModel(iBakedModel_3);
      iBakedModel_10 = getIBakedModelForIBakedModel(iBakedModel_4);
      iBakedModel_11 = getIBakedModelForIBakedModel(iBakedModel_5);
      iBakedModel_12 = getIBakedModelForIBakedModel(iBakedModel_6);
      if (var0.size() > 0) {
         Config.info("Enable face culling: " + Config.join(var0.toArray()));
      }

   }

   public static List getListForIBakedModel(IBakedModel var0) {
      return var0 == null ? null : var0.getGeneralQuads();
   }

   static IBakedModel computeIBakedModel(String var0, List var1) {
      ModelManager var3 = Config.getModelManager();
      if (var3 == null) {
         return null;
      } else {
         ResourceLocation var4 = new ResourceLocation("blockstates/" + var0 + "_leaves.json");
         if (Config.findResourcePack(var4) != Config.getDefaultResourcePack()) {
            return null;
         } else {
            ResourceLocation var5 = new ResourceLocation("models/block/" + var0 + "_leaves.json");
            if (Config.findResourcePack(var5) != Config.getDefaultResourcePack()) {
               return null;
            } else {
               ModelResourceLocation var6 = new ModelResourceLocation(var0 + "_leaves", "normal");
               IBakedModel var7 = var3.getModel(var6);
               if (var7 != null && var7 != var3.getMissingModel()) {
                  List var8 = var7.getGeneralQuads();
                  if (var8.size() == 0) {
                     return var7;
                  } else if (var8.size() != 6) {
                     return null;
                  } else {
                     for(Object var10 : var8) {
                        BakedQuad var11 = (BakedQuad)var10;
                        List var12 = var7.getFaceQuads(var11.v());
                        if (var12.size() > 0) {
                           return null;
                        }

                        var12.add(var11);
                     }

                     var8.clear();
                     var1.add(var0 + "_leaves");
                     return var7;
                  }
               } else {
                  return null;
               }
            }
         }
      }
   }

   public static IBakedModel getIBakedModelForIBakedModel(IBakedModel var0) {
      if (var0 == null) {
         return null;
      } else if (var0.getGeneralQuads().size() > 0) {
         Config.warn("SmartLeaves: Model is not cube, general quads: " + var0.getGeneralQuads().size() + ", model: " + String.valueOf(var0));
         return var0;
      } else {
         EnumFacing[] var2 = EnumFacing.VALUES;
         int var3 = 0;
         if (var3 < var2.length) {
            EnumFacing var4 = var2[var3];
            List var5 = var0.getFaceQuads(var4);
            if (var5.size() != 1) {
               String var10000 = String.valueOf(var4);
               int var10001 = var5.size();
               String var13 = String.valueOf(var0);
               int var14 = var10001;
               String var15 = var10000;
               Config.warn("SmartLeaves: Model is not cube, side: " + var15 + ", quads: " + var14 + ", model: " + var13);
               return var0;
            }

            ++var3;
         }

         IBakedModel var17 = ModelDebugUtil.getIBakedModelForIBakedModel(var0);
         List[] var18 = new List[var2.length];
         int var19 = 0;
         if (var19 < var2.length) {
            EnumFacing var6 = var2[var19];
            List var7 = var17.getFaceQuads(var6);
            BakedQuad var8 = (BakedQuad)var7.get(0);
            BakedQuad var9 = new BakedQuad((int[])var8.getVertexData().clone(), var8.getTintIndex(), var8.v(), var8.e());
            int[] var10 = var9.getVertexData();
            int[] var11 = (int[])var10.clone();
            int var12 = var10.length / 4;
            System.arraycopy(var10, 0, var11, 3 * var12, var12);
            System.arraycopy(var10, var12, var11, 2 * var12, var12);
            System.arraycopy(var10, 2 * var12, var11, var12, var12);
            System.arraycopy(var10, 3 * var12, var11, 0, var12);
            System.arraycopy(var11, 0, var10, 0, var11.length);
            var7.add(var9);
            ++var19;
         }

         return var17;
      }
   }
}
