package client.minecraft;

import client.util.ShaderPackSource;
import client.util.ShaderPreprocessor;
import client.util.StringPathUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class EntityAliases {
   public static int[] valueArray = null;
   public static boolean reloadPending = false;

   public static int getAliasId(int var0) {
      if (valueArray == null) {
         return -1;
      } else if (var0 >= 0 && var0 < valueArray.length) {
         int var1 = valueArray[var0];
         return var1;
      } else {
         return -1;
      }
   }

   public static void reloadIfPending() {
      if (reloadPending) {
         reloadPending = false;
         processShaderPackSource(Shaders.getShaderPackSource());
      }

   }

   public static void processShaderPackSource(ShaderPackSource var0) {
      reset();
      if (var0 != null) {
         if (Reflector.reflectorMethod_98.exists() && Config.getResourceManager() == null) {
            Config.info("[Shaders] Delayed loading of entity mappings after resources are loaded");
            reloadPending = true;
         } else {
            ArrayList var2 = new ArrayList();
            String var3 = "/shaders/entity.properties";
            InputStream var4 = var0.computeInputStream(var3);
            if (var4 != null) {
               parseProperties(var4, var3, var2);
            }

            loadDefaultProperties(var2);
            if (var2.size() > 0) {
               valueArray = getValueArrayForList(var2);
            }
         }
      }

   }

   public static void loadDefaultProperties(List var0) {
      String[] var2 = ReflectorForge.getTextArray();

      for(int var3 = 0; var3 < var2.length; ++var3) {
         String var4 = var2[var3];

         try {
            ResourceLocation var5 = new ResourceLocation(var4, "shaders/entity.properties");
            InputStream var6 = Config.getResourceStream(var5);
            parseProperties(var6, var5.toString(), var0);
         } catch (IOException var7) {
         }
      }

   }

   public static void parseProperties(InputStream var0, String var1, List var2) {
      if (var0 != null) {
         try {
            var0 = ShaderPreprocessor.computeInputStream(var0, var1);
            OrderedProperties var4 = new OrderedProperties();
            ((Properties)var4).load(var0);
            var0.close();
            Config.info("[Shaders] Parsing entity mappings: " + var1);
            ConnectedParser var5 = new ConnectedParser("Shaders");

            for(Object var7 : ((Properties)var4).keySet()) {
               String var8 = (String)var7;
               String var9 = ((Properties)var4).getProperty(var8);
               String var10 = "entity.";
               if (!var8.startsWith(var10)) {
                  Config.warn("[Shaders] Invalid entity ID: " + var8);
               } else {
                  String var11 = StringPathUtils.removePrefix(var8, var10);
                  int var12 = Config.parseInt(var11, -1);
                  if (var12 < 0) {
                     Config.warn("[Shaders] Invalid entity alias ID: " + var12);
                  } else {
                     int[] var13 = var5.computeValueArray(var9);
                     if (var13 != null && var13.length >= 1) {
                        for(int var14 = 0; var14 < var13.length; ++var14) {
                           int var15 = var13[var14];
                           setAlias(var2, var15, var12);
                        }
                     } else {
                        Config.warn("[Shaders] Invalid entity ID mapping: " + var8 + "=" + var9);
                     }
                  }
               }
            }
         } catch (IOException var16) {
            Config.warn("[Shaders] Error reading: " + var1);
         }
      }

   }

   public static void setAlias(List var0, int var1, int var2) {
      while(var0.size() <= var1) {
         var0.add(-1);
      }

      var0.set(var1, var2);
   }

   public static int[] getValueArrayForList(List var0) {
      int[] var2 = new int[var0.size()];

      for(int var3 = 0; var3 < var2.length; ++var3) {
         var2[var3] = (Integer)var0.get(var3);
      }

      return var2;
   }

   public static void reset() {
      valueArray = null;
   }
}
