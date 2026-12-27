package client.minecraft;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.src.Config;
import net.minecraft.util.EnumFacing;

public class ModelDebugUtil {
   public static void processIBakedModel(IBakedModel var0) {
      if (var0 != null) {
         String var10000 = String.valueOf(var0);
         boolean var10001 = var0.isAmbientOcclusion();
         boolean var10002 = var0.W();
         boolean var10003 = var0.isBuiltInRenderer();
         String var6 = String.valueOf(var0.getParticleTexture());
         boolean var7 = var10003;
         boolean var8 = var10002;
         boolean var9 = var10001;
         String var10 = var10000;
         Config.info("Model: " + var10 + ", ao: " + var9 + ", gui3d: " + var8 + ", builtIn: " + var7 + ", particle: " + var6);
         EnumFacing[] var2 = EnumFacing.VALUES;

         for(int var3 = 0; var3 < var2.length; ++var3) {
            EnumFacing var4 = var2[var3];
            List var5 = var0.getFaceQuads(var4);
            logQuads(var4.getName(), var5, "  ");
         }

         List var11 = var0.getGeneralQuads();
         logQuads("General", var11, "  ");
      }

   }

   public static void logQuads(String var0, List var1, String var2) {
      for(Object var5 : var1) {
         BakedQuad var6 = (BakedQuad)var5;
         logQuad(var0, var6, var2);
      }

   }

   public static void logQuad(String var0, BakedQuad var1, String var2) {
      String var10001 = var1.getClass().getName();
      String var10003 = String.valueOf(var1.v());
      int var10004 = var1.getTintIndex();
      String var3 = String.valueOf(var1.e());
      int var4 = var10004;
      String var5 = var10003;
      String var7 = var10001;
      Config.info(var2 + "Quad: " + var7 + ", type: " + var0 + ", face: " + var5 + ", tint: " + var4 + ", sprite: " + var3);
      logVertexData(var1.getVertexData(), "  " + var2);
   }

   public static void logVertexData(int[] var0, String var1) {
      int var3 = var0.length / 4;
      Config.info(var1 + "Length: " + var0.length + ", step: " + var3);

      for(int var4 = 0; var4 < 4; ++var4) {
         int var5 = var4 * var3;
         float var6 = Float.intBitsToFloat(var0[var5]);
         float var7 = Float.intBitsToFloat(var0[var5 + 1]);
         float var8 = Float.intBitsToFloat(var0[var5 + 2]);
         int var9 = var0[var5 + 3];
         float var10 = Float.intBitsToFloat(var0[var5 + 4]);
         float var11 = Float.intBitsToFloat(var0[var5 + 5]);
         Config.info(var1 + var4 + " xyz: " + var6 + "," + var7 + "," + var8 + " col: " + var9 + " u,v: " + var10 + "," + var11);
      }

   }

   public static IBakedModel getIBakedModelForIBakedModel(IBakedModel var0) {
      List var2 = getListForList(var0.getGeneralQuads());
      EnumFacing[] var3 = EnumFacing.VALUES;
      ArrayList var4 = new ArrayList();

      for(int var5 = 0; var5 < var3.length; ++var5) {
         EnumFacing var6 = var3[var5];
         List var7 = var0.getFaceQuads(var6);
         List var8 = getListForList(var7);
         var4.add(var8);
      }

      SimpleBakedModel var9 = new SimpleBakedModel(var2, var4, var0.isAmbientOcclusion(), var0.W(), var0.getParticleTexture(), var0.getItemCameraTransforms());
      return var9;
   }

   public static List getListForList(List var0) {
      ArrayList var2 = new ArrayList();

      for(Object var4 : var0) {
         BakedQuad var5 = (BakedQuad)var4;
         BakedQuad var6 = getBakedQuadForBakedQuad(var5);
         var2.add(var6);
      }

      return var2;
   }

   public static BakedQuad getBakedQuadForBakedQuad(BakedQuad var0) {
      BakedQuad var1 = new BakedQuad((int[])var0.getVertexData().clone(), var0.getTintIndex(), var0.v(), var0.e());
      return var1;
   }
}
