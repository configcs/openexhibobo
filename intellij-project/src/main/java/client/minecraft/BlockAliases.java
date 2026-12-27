package client.minecraft;

import client.util.ShaderPackSource;
import client.util.ShaderPreprocessor;
import client.util.StringPathUtils;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.src.Config;
import net.minecraft.util.ResourceLocation;

public class BlockAliases {
   public static BlockAlias[][] blockAliasMatrix;
   public static OrderedProperties orderedProperties;
   public static boolean isLoadDelayed = false;

   public static int getAliasedBlockId(int var0, int var1) {
      if (blockAliasMatrix == null) {
         return var0;
      } else if (var0 >= 0 && var0 < blockAliasMatrix.length) {
         BlockAlias[] var3 = blockAliasMatrix[var0];
         if (var3 == null) {
            return var0;
         } else {
            for(int var4 = 0; var4 < var3.length; ++var4) {
               BlockAlias var5 = var3[var4];
               if (var5.matches(var0, var1)) {
                  return var5.getBlockId();
               }
            }

            return var0;
         }
      } else {
         return var0;
      }
   }

   public static void processDelayedLoad() {
      if (isLoadDelayed) {
         isLoadDelayed = false;
         processShaderPackSource(Shaders.getShaderPackSource());
      }

   }

   public static void processShaderPackSource(ShaderPackSource var0) {
      reset();
      if (var0 != null) {
         if (Reflector.reflectorMethod_98.exists() && Minecraft.getMinecraft().getResourcePackRepository() == null) {
            Config.info("[Shaders] Delayed loading of block mappings after resources are loaded");
            isLoadDelayed = true;
         } else {
            ArrayList var2 = new ArrayList();
            String var3 = "/shaders/block.properties";
            InputStream var4 = var0.computeInputStream(var3);
            if (var4 != null) {
               loadFromStream(var4, var3, var2);
            }

            loadFromResourceDomains(var2);
            if (var2.size() > 0) {
               blockAliasMatrix = getBlockAliasMatrixForList(var2);
            }
         }
      }

   }

   public static void loadFromResourceDomains(List var0) {
      String[] var2 = ReflectorForge.getTextArray();

      for(int var3 = 0; var3 < var2.length; ++var3) {
         String var4 = var2[var3];

         try {
            ResourceLocation var5 = new ResourceLocation(var4, "shaders/block.properties");
            InputStream var6 = Config.getResourceStream(var5);
            loadFromStream(var6, var5.toString(), var0);
         } catch (IOException var7) {
         }
      }

   }

   public static void loadFromStream(InputStream var0, String var1, List var2) {
      if (var0 != null) {
         try {
            var0 = ShaderPreprocessor.computeInputStream(var0, var1);
            OrderedProperties var4 = new OrderedProperties();
            ((Properties)var4).load(var0);
            var0.close();
            Config.info("[Shaders] Parsing block mappings: " + var1);
            ConnectedParser var5 = new ConnectedParser("Shaders");

            for(Object var7 : ((Properties)var4).keySet()) {
               String var8 = (String)var7;
               String var9 = ((Properties)var4).getProperty(var8);
               if (var8.startsWith("layer.")) {
                  if (orderedProperties == null) {
                     orderedProperties = new OrderedProperties();
                  }

                  orderedProperties.put(var8, var9);
               } else {
                  String var10 = "block.";
                  if (!var8.startsWith(var10)) {
                     Config.warn("[Shaders] Invalid block ID: " + var8);
                  } else {
                     String var11 = StringPathUtils.removePrefix(var8, var10);
                     int var12 = Config.parseInt(var11, -1);
                     if (var12 < 0) {
                        Config.warn("[Shaders] Invalid block ID: " + var8);
                     } else {
                        MatchBlock[] var13 = var5.computeMatchBlockArray(var9);
                        if (var13 != null && var13.length >= 1) {
                           BlockAlias var14 = new BlockAlias(var12, var13);
                           addAlias(var2, var14);
                        } else {
                           Config.warn("[Shaders] Invalid block ID mapping: " + var8 + "=" + var9);
                        }
                     }
                  }
               }
            }
         } catch (IOException var15) {
            Config.warn("[Shaders] Error reading: " + var1);
         }
      }

   }

   public static void addAlias(List var0, BlockAlias var1) {
      int[] var3 = var1.getValueArray();

      for(int var4 = 0; var4 < var3.length; ++var4) {
         int var5 = var3[var4];

         while(var5 >= var0.size()) {
            var0.add((Object)null);
         }

         Object var6 = (List)var0.get(var5);
         if (var6 == null) {
            var6 = new ArrayList();
            var0.set(var5, var6);
         }

         BlockAlias var7 = new BlockAlias(var1.getBlockId(), var1.computeMatchBlockArray(var5));
         ((List)var6).add(var7);
      }

   }

   public static BlockAlias[][] getBlockAliasMatrixForList(List var0) {
      BlockAlias[][] var2 = new BlockAlias[var0.size()][];

      for(int var3 = 0; var3 < var2.length; ++var3) {
         List var4 = (List)var0.get(var3);
         if (var4 != null) {
            var2[var3] = (BlockAlias[])var4.toArray(new BlockAlias[var4.size()]);
         }
      }

      return var2;
   }

   public static OrderedProperties getOrderedProperties() {
      return orderedProperties;
   }

   public static void reset() {
      blockAliasMatrix = null;
      orderedProperties = null;
   }
}
