package client.minecraft;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class EmissiveTextures {
   public static String suffix = null;
   public static String suffixPng = null;
   public static boolean enabled = false;
   public static boolean isUpdating = false;
   public static boolean isEmissiveTextureFound = false;
   public static boolean isFullBright = false;
   public static float savedBrightnessX = 0.0F;
   public static float savedBrightnessY = 0.0F;
   public static final String PNG_SUFFIX = ".png";
   public static final ResourceLocation resource;

   public static boolean isEnabled() {
      return enabled;
   }

   public static String getText() {
      return suffix;
   }

   public static void beginEmissivePass() {
      isUpdating = true;
      isEmissiveTextureFound = false;
   }

   public static ITextureObject computeITextureObject(ITextureObject var0, Map var1) {
      if (!isUpdating) {
         return var0;
      } else if (!(var0 instanceof SimpleTexture)) {
         return var0;
      } else {
         SimpleTexture var2 = (SimpleTexture)var0;
         ResourceLocation var3 = var2.C;
         if (!isFullBright) {
            if (var3 != null) {
               isEmissiveTextureFound = true;
            }

            return var0;
         } else {
            if (var3 == null) {
               var3 = resource;
            }

            Object var4 = (ITextureObject)var1.get(var3);
            if (var4 == null) {
               var4 = new SimpleTexture(var3);
               TextureManager var5 = Config.getTextureManager();
               var5.loadTexture(var3, (ITextureObject)var4);
            }

            return (ITextureObject)var4;
         }
      }
   }

   public static boolean isEmissiveTextureFound() {
      return isEmissiveTextureFound;
   }

   public static void setFullBright() {
      savedBrightnessX = OpenGlHelper.lastBrightnessX;
      savedBrightnessY = OpenGlHelper.lastBrightnessY;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, savedBrightnessY);
      isFullBright = true;
   }

   public static void restoreLightmap() {
      isFullBright = false;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, savedBrightnessX, savedBrightnessY);
   }

   public static void endEmissivePass() {
      isUpdating = false;
      isEmissiveTextureFound = false;
   }

   public static void reloadProperties() {
      enabled = false;
      suffix = null;
      suffixPng = null;
      if (Config.isEmissiveTextures()) {
         try {
            String var0 = "optifine/emissive.properties";
            ResourceLocation var1 = new ResourceLocation(var0);
            InputStream var2 = Config.getResourceStream(var1);
            if (var2 == null) {
               return;
            }

            logInfo("Loading " + var0);
            OrderedProperties var3 = new OrderedProperties();
            ((Properties)var3).load(var2);
            var2.close();
            suffix = ((Properties)var3).getProperty("suffix.emissive");
            if (suffix != null) {
               suffixPng = suffix + ".png";
            }

            enabled = suffix != null;
         } catch (FileNotFoundException var4) {
         } catch (IOException var5) {
            var5.printStackTrace();
         }
      }

   }

   public static void logInfo(String var0) {
      Config.info("EmissiveTextures: " + var0);
   }

   public static void logError(String var0) {
      Config.warn("EmissiveTextures: " + var0);
   }

   public static boolean isResourceLocation(ResourceLocation var0) {
      return suffixPng != null && var0.getResourcePath().endsWith(suffixPng);
   }

   public static void applyEmissiveTexture(ResourceLocation var0, SimpleTexture var1) {
      if (var0 != null && var1 != null) {
         var1.K = false;
         var1.C = null;
         if (suffixPng != null) {
            String var3 = var0.getResourcePath();
            if (var3.endsWith(".png")) {
               if (var3.endsWith(suffixPng)) {
                  var1.K = true;
               } else {
                  String var10000 = var3.substring(0, var3.length() - ".png".length());
                  String var4 = var10000 + suffixPng;
                  ResourceLocation var5 = new ResourceLocation(var0.C(), var4);
                  if (Config.hasResource(var5)) {
                     var1.C = var5;
                  }
               }
            }
         }
      }

   }

   static {
      suffix = null;
      suffixPng = null;
      enabled = false;
      isUpdating = false;
      isEmissiveTextureFound = false;
      isFullBright = false;
      resource = new ResourceLocation("mcpatcher/ctm/default/empty.png");
   }
}
