package client.util;

import client.minecraft.ModelDebugUtil;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block$EnumOffsetType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.BlockPartRotation;
import net.minecraft.client.renderer.block.model.BreakingFour;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.ModelRotation;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.src.Config;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import org.lwjgl.util.vector.Vector3f;

public class ModelLoader {
   public static final float EPSILON = 1.0E-6F;
   public static final String NORMAL = "normal";

   public static IBakedModel computeIBakedModel(String var0, int var1) {
      TextureAtlasSprite var2 = Config.getMinecraft().getTextureMapBlocks().getAtlasSprite(var0);
      return computeIBakedModel(var2, var1);
   }

   public static IBakedModel computeIBakedModel(TextureAtlasSprite var0, int var1) {
      ArrayList var3 = new ArrayList();
      EnumFacing[] var4 = EnumFacing.VALUES;
      ArrayList var5 = new ArrayList();

      for(int var6 = 0; var6 < var4.length; ++var6) {
         EnumFacing var7 = var4[var6];
         ArrayList var8 = new ArrayList();
         var8.add(computeBakedQuad(var7, var0, var1));
         var5.add(var8);
      }

      SimpleBakedModel var9 = new SimpleBakedModel(var3, var5, true, true, var0, ItemCameraTransforms.DEFAULT);
      return var9;
   }

   public static IBakedModel computeIBakedModel(IBakedModel var0, IBakedModel var1) {
      ArrayList var3 = new ArrayList();
      var3.addAll(var0.getGeneralQuads());
      var3.addAll(var1.getGeneralQuads());
      EnumFacing[] var4 = EnumFacing.VALUES;
      ArrayList var5 = new ArrayList();

      for(int var6 = 0; var6 < var4.length; ++var6) {
         EnumFacing var7 = var4[var6];
         ArrayList var8 = new ArrayList();
         var8.addAll(var0.getFaceQuads(var7));
         var8.addAll(var1.getFaceQuads(var7));
         var5.add(var8);
      }

      boolean var11 = var0.isAmbientOcclusion();
      boolean var12 = var0.isBuiltInRenderer();
      TextureAtlasSprite var13 = var0.getParticleTexture();
      ItemCameraTransforms var9 = var0.getItemCameraTransforms();
      SimpleBakedModel var10 = new SimpleBakedModel(var3, var5, var11, var12, var13, var9);
      return var10;
   }

   public static BakedQuad computeBakedQuad(EnumFacing var0, TextureAtlasSprite var1, int var2) {
      Vector3f var3 = new Vector3f(0.0F, 0.0F, 0.0F);
      Vector3f var4 = new Vector3f(16.0F, 16.0F, 16.0F);
      BlockFaceUV var5 = new BlockFaceUV(new float[]{0.0F, 0.0F, 16.0F, 16.0F}, 0);
      BlockPartFace var6 = new BlockPartFace(var0, var2, "#" + var0.getName(), var5);
      ModelRotation var7 = ModelRotation.X0_Y0;
      Object var8 = null;
      boolean var9 = false;
      boolean var10 = true;
      FaceBakery var11 = new FaceBakery();
      BakedQuad var12 = var11.makeBakedQuad(var3, var4, var6, var1, var0, var7, (BlockPartRotation)var8, var9, var10);
      return var12;
   }

   public static IBakedModel computeIBakedModel(String var0, String var1, String var2) {
      TextureMap var3 = Config.getMinecraft().getTextureMapBlocks();
      TextureAtlasSprite var4 = var3.getRegisteredSprite(var1);
      TextureAtlasSprite var5 = var3.getRegisteredSprite(var2);
      return computeIBakedModel(var0, var4, var5);
   }

   public static IBakedModel computeIBakedModel(String var0, TextureAtlasSprite var1, TextureAtlasSprite var2) {
      if (var1 != null && var2 != null) {
         ModelManager var4 = Config.getModelManager();
         if (var4 == null) {
            return null;
         } else {
            ModelResourceLocation var5 = new ModelResourceLocation(var0, "normal");
            IBakedModel var6 = var4.getModel(var5);
            if (var6 != null && var6 != var4.getMissingModel()) {
               IBakedModel var7 = ModelDebugUtil.getIBakedModelForIBakedModel(var6);
               EnumFacing[] var8 = EnumFacing.VALUES;

               for(int var9 = 0; var9 < var8.length; ++var9) {
                  EnumFacing var10 = var8[var9];
                  List var11 = var7.getFaceQuads(var10);
                  replaceSprites(var11, var1, var2);
               }

               List var12 = var7.getGeneralQuads();
               replaceSprites(var12, var1, var2);
               return var7;
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   public static void replaceSprites(List var0, TextureAtlasSprite var1, TextureAtlasSprite var2) {
      ArrayList var4 = new ArrayList();

      for(Object var6 : var0) {
         if (((BakedQuad)var6).e() == var1) {
            var6 = new BreakingFour((BakedQuad)var6, var2);
         }

         var4.add(var6);
      }

      var0.clear();
      var0.addAll(var4);
   }

   public static void processVector3f(Vector3f var0) {
      var0.setX(snapToUnit(var0.getX()));
      var0.setY(snapToUnit(var0.getY()));
      var0.setZ(snapToUnit(var0.getZ()));
   }

   public static float snapToUnit(float var0) {
      return var0 > -1.0E-6F && var0 < 1.0E-6F ? 0.0F : (var0 > 0.999999F && var0 < 1.000001F ? 1.0F : var0);
   }

   public static AxisAlignedBB computeAxisAlignedBB(AxisAlignedBB var0, Block$EnumOffsetType var1, BlockPos var2) {
      int var3 = var2.getX();
      int var4 = var2.getZ();
      long var5 = (long)var3 * 3129871L ^ (long)var4 * 116129781L;
      var5 = var5 * var5 * 42317861L + var5 * 11L;
      double var7 = ((double)((float)(var5 >> 16 & 15L) / 15.0F) - (double)0.5F) * (double)0.5F;
      double var9 = ((double)((float)(var5 >> 24 & 15L) / 15.0F) - (double)0.5F) * (double)0.5F;
      double var11 = (double)0.0F;
      if (var1 == Block$EnumOffsetType.XYZ) {
         var11 = ((double)((float)(var5 >> 20 & 15L) / 15.0F) - (double)1.0F) * 0.2;
      }

      return var0.offset(var7, var11, var9);
   }
}
