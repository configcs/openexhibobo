package client.minecraft;

import client.minecraft.optifine.CustomTextureManager;
import client.util.BlendUtil;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Properties;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class CustomSky {
   public static CustomSkyLayer[][] customSkyLayerMatrix;
   public static final long TICKS_PER_DAY = 24000L;

   public static void clearSkyLayers() {
      customSkyLayerMatrix = null;
   }

   public static void reloadSkyLayers() {
      clearSkyLayers();
      if (Config.isCustomSky()) {
         customSkyLayerMatrix = getCustomSkyLayerMatrix();
      }

   }

   public static CustomSkyLayer[][] getCustomSkyLayerMatrix() {
      CustomSkyLayer[][] var1 = new CustomSkyLayer[10][0];
      String var2 = "mcpatcher/sky/world";
      int var3 = -1;

      for(int var4 = 0; var4 < var1.length; ++var4) {
         String var5 = var2 + var4 + "/sky";
         ArrayList var6 = new ArrayList();

         for(int var7 = 1; var7 < 1000; ++var7) {
            String var8 = var5 + var7 + ".properties";

            try {
               ResourceLocation var9 = new ResourceLocation(var8);
               InputStream var10 = Config.getResourceStream(var9);
               if (var10 == null) {
                  break;
               }

               OrderedProperties var11 = new OrderedProperties();
               ((Properties)var11).load(var10);
               var10.close();
               Config.info("CustomSky properties: " + var8);
               String var12 = var5 + var7 + ".png";
               CustomSkyLayer var13 = new CustomSkyLayer(var11, var12);
               if (var13.normalizeAndValidate(var8)) {
                  ResourceLocation var14 = new ResourceLocation(var13.source);
                  ITextureObject var15 = CustomTextureManager.getITextureObjectForResourceLocation(var14);
                  if (var15 == null) {
                     Config.logInfo("CustomSky: Texture not found: " + String.valueOf(var14));
                  } else {
                     var13.glTextureId = var15.getGlTextureId();
                     var6.add(var13);
                     var10.close();
                  }
               }
            } catch (FileNotFoundException var16) {
               break;
            } catch (IOException var17) {
               var17.printStackTrace();
            }
         }

         if (var6.size() > 0) {
            CustomSkyLayer[] var20 = (CustomSkyLayer[])var6.toArray(new CustomSkyLayer[var6.size()]);
            var1[var4] = var20;
            var3 = var4;
         }
      }

      if (var3 < 0) {
         return null;
      } else {
         int var18 = var3 + 1;
         CustomSkyLayer[][] var19 = new CustomSkyLayer[var18][0];
         System.arraycopy(var1, 0, var19, 0, var19.length);
         return var19;
      }
   }

   public static void renderSky(World var0, TextureManager var1, float var2) {
      if (customSkyLayerMatrix != null) {
         int var4 = var0.provider.getDimensionId();
         if (var4 >= 0 && var4 < customSkyLayerMatrix.length) {
            CustomSkyLayer[] var5 = customSkyLayerMatrix[var4];
            if (var5 != null) {
               long var6 = var0.z();
               int var8 = (int)(var6 % TICKS_PER_DAY);
               float var9 = var0.getCelestialAngle(var2);
               float var10 = var0.getRainStrength(var2);
               float var11 = var0.getThunderStrength(var2);
               if (var10 > 0.0F) {
                  var11 /= var10;
               }

               int var12 = 0;
               if (var12 < var5.length) {
                  CustomSkyLayer var13 = var5[var12];
                  if (var13.isWorld(var0, var8)) {
                     var13.renderLayer(var0, var8, var9, var10, var11);
                  }

                  ++var12;
               }

               float var15 = 1.0F - var10;
               BlendUtil.applyBlend(var15);
            }
         }
      }

   }

   public static boolean isWorld(World var0) {
      if (customSkyLayerMatrix == null) {
         return false;
      } else {
         int var1 = var0.provider.getDimensionId();
         if (var1 >= 0 && var1 < customSkyLayerMatrix.length) {
            CustomSkyLayer[] var2 = customSkyLayerMatrix[var1];
            return var2 != null && var2.length > 0;
         } else {
            return false;
         }
      }
   }
}
