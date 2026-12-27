package client.minecraft;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import java.util.Properties;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class TextureProperties {
   public static Properties getPropertiesForResourceLocation(ResourceLocation var0) {
      String var1 = var0.getResourcePath();
      OrderedProperties var2 = new OrderedProperties();
      String var3 = ".png";
      if (!var1.endsWith(var3)) {
         return var2;
      } else {
         String var10000 = var1.substring(0, var1.length() - var3.length());
         String var4 = var10000 + ".properties";

         try {
            ResourceLocation var5 = new ResourceLocation(var0.C(), var4);
            InputStream var6 = Config.getResourceStream(Config.getResourceManager(), var5);
            if (var6 == null) {
               return var2;
            }

            Config.logInfo("Loading " + var4);
            ((Properties)var2).load(var6);
            var6.close();
         } catch (FileNotFoundException var7) {
         } catch (IOException var8) {
            var8.printStackTrace();
         }

         return var2;
      }
   }

   public static void loadWidths(Properties var0, float[] var1) {
      Iterator var3 = var0.keySet().iterator();
      if (var3.hasNext()) {
         Object var4 = var3.next();
         String var5 = (String)var4;
         String var6 = "width.";
         if (var5.startsWith(var6)) {
            String var7 = var5.substring(var6.length());
            int var8 = Config.parseInt(var7, -1);
            if (var8 >= 0 && var8 < var1.length) {
               String var9 = var0.getProperty(var5);
               float var10 = Config.parseFloat(var9, -1.0F);
               if (var10 >= 0.0F) {
                  var1[var8] = var10;
               }
            }
         }
      }

   }

   public static float getFloatProperty(Properties var0, String var1, float var2) {
      String var3 = var0.getProperty(var1);
      if (var3 == null) {
         return var2;
      } else {
         float var4 = Config.parseFloat(var3, Float.MIN_VALUE);
         if (var4 == Float.MIN_VALUE) {
            Config.warn("Invalid value for " + var1 + ": " + var3);
            return var2;
         } else {
            return var4;
         }
      }
   }

   public static boolean isProperties(Properties var0, String var1, boolean var2) {
      String var3 = var0.getProperty(var1);
      if (var3 == null) {
         return var2;
      } else {
         String var4 = var3.toLowerCase().trim();
         if (!var4.equals("true") && !var4.equals("on")) {
            if (!var4.equals("false") && !var4.equals("off")) {
               Config.warn("Invalid value for " + var1 + ": " + var3);
               return var2;
            } else {
               return false;
            }
         } else {
            return true;
         }
      }
   }

   public static ResourceLocation getResourceLocationForResourceLocation(ResourceLocation var0) {
      if (!Config.isCustomFonts()) {
         return var0;
      } else if (var0 == null) {
         return var0;
      } else if (!Config.isMainThread()) {
         return var0;
      } else {
         String var1 = var0.getResourcePath();
         String var2 = "textures/";
         String var3 = "mcpatcher/";
         if (!var1.startsWith(var2)) {
            return var0;
         } else {
            var1 = var1.substring(var2.length());
            var1 = var3 + var1;
            ResourceLocation var4 = new ResourceLocation(var0.C(), var1);
            return Config.hasResource(Config.getResourceManager(), var4) ? var4 : var0;
         }
      }
   }
}
