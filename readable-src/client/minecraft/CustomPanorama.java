package client.minecraft;

import client.util.MathUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Properties;
import java.util.Random;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class CustomPanorama {
   public static CustomPanoramaProperties customPanoramaProperties = null;
   public static final Random RANDOM = new Random();

   public static CustomPanoramaProperties getCustomPanoramaProperties() {
      return customPanoramaProperties;
   }

   public static void reloadPanorama() {
      customPanoramaProperties = null;
      String[] var0 = getTextArray();
      if (var0.length > 1) {
         Properties[] var1 = computePropertiesArray(var0);
         int[] var2 = computeValueArray(var1);
         int var3 = selectWeightedIndex(var2);
         String var4 = var0[var3];
         Object var5 = var1[var3];
         if (var5 == null) {
            var5 = var1[0];
         }

         if (var5 == null) {
            var5 = new OrderedProperties();
         }

         CustomPanoramaProperties var6 = new CustomPanoramaProperties(var4, (Properties)var5);
         customPanoramaProperties = var6;
      }

   }

   public static String[] getTextArray() {
      ArrayList var1 = new ArrayList();
      var1.add("textures/gui/title/background");

      for(int var2 = 0; var2 < 100; ++var2) {
         String var3 = "optifine/gui/background" + var2;
         String var4 = var3 + "/panorama_0.png";
         ResourceLocation var5 = new ResourceLocation(var4);
         if (Config.hasResource(var5)) {
            var1.add(var3);
         }
      }

      String[] var6 = (String[])var1.toArray(new String[var1.size()]);
      return var6;
   }

   public static Properties[] computePropertiesArray(String[] var0) {
      Properties[] var2 = new Properties[var0.length];

      for(int var3 = 0; var3 < var0.length; ++var3) {
         String var4 = var0[var3];
         if (var3 == 0) {
            var4 = "optifine/gui";
         } else {
            Config.info("CustomPanorama: " + var4);
         }

         ResourceLocation var5 = new ResourceLocation(var4 + "/background.properties");

         try {
            InputStream var6 = Config.getResourceStream(var5);
            if (var6 != null) {
               OrderedProperties var7 = new OrderedProperties();
               ((Properties)var7).load(var6);
               Config.info("CustomPanorama: " + var5.getResourcePath());
               var2[var3] = var7;
               var6.close();
            }
         } catch (IOException var8) {
         }
      }

      return var2;
   }

   public static int[] computeValueArray(Properties[] var0) {
      int[] var2 = new int[var0.length];
      int var3 = 0;
      if (var3 < var2.length) {
         Properties var4 = var0[var3];
         if (var4 == null) {
            var4 = var0[0];
         }

         if (var4 == null) {
            var2[var3] = 1;
         }

         String var5 = var4.getProperty("weight", (String)null);
         var2[var3] = Config.parseInt(var5, 1);
         ++var3;
      }

      return var2;
   }

   public static int selectWeightedIndex(int[] var0) {
      int var2 = MathUtils.sum(var0);
      int var3 = RANDOM.nextInt(var2);
      int var4 = 0;

      for(int var5 = 0; var5 < var0.length; ++var5) {
         var4 += var0[var5];
         if (var4 > var3) {
            return var5;
         }
      }

      return var0.length - 1;
   }
}
