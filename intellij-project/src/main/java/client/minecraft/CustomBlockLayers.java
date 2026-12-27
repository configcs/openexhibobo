package client.minecraft;

import client.util.ResourcePackUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import net.minecraft.block.state.BlockStateBase;
import net.minecraft.block.state.IBlockState;
import net.minecraft.src.Config;
import net.minecraft.util.EnumWorldBlockLayer;

public class CustomBlockLayers {
   public static EnumWorldBlockLayer[] enumWorldBlockLayerArray;
   public static boolean hasCustomLayers = false;

   public static EnumWorldBlockLayer getEnumWorldBlockLayerForIBlockState(IBlockState var0) {
      if (enumWorldBlockLayerArray == null) {
         return null;
      } else if (var0.getBlock().isOpaqueCube()) {
         return null;
      } else if (!(var0 instanceof BlockStateBase)) {
         return null;
      } else {
         BlockStateBase var1 = (BlockStateBase)var0;
         int var2 = var1.k();
         return var2 > 0 && var2 < enumWorldBlockLayerArray.length ? enumWorldBlockLayerArray[var2] : null;
      }
   }

   public static void reloadBlockLayers() {
      enumWorldBlockLayerArray = null;
      hasCustomLayers = false;
      ArrayList var0 = new ArrayList();
      String var1 = "optifine/block.properties";
      Properties var2 = ResourcePackUtil.computeProperties(var1, "CustomBlockLayers");
      if (var2 != null) {
         parseLayerProperties(var1, var2, var0);
      }

      if (Config.isShaders()) {
         OrderedProperties var3 = BlockAliases.getOrderedProperties();
         if (var3 != null) {
            String var4 = "shaders/block.properties";
            parseLayerProperties(var4, var3, var0);
         }
      }

      if (!var0.isEmpty()) {
         enumWorldBlockLayerArray = (EnumWorldBlockLayer[])var0.toArray(new EnumWorldBlockLayer[var0.size()]);
         hasCustomLayers = true;
      }

   }

   public static void parseLayerProperties(String var0, Properties var1, List var2) {
      Config.info("CustomBlockLayers: " + var0);
      applyBlockLayer("solid", EnumWorldBlockLayer.SOLID, var1, var2);
      applyBlockLayer("cutout", EnumWorldBlockLayer.CUTOUT, var1, var2);
      applyBlockLayer("cutout_mipped", EnumWorldBlockLayer.CUTOUT_MIPPED, var1, var2);
      applyBlockLayer("translucent", EnumWorldBlockLayer.TRANSLUCENT, var1, var2);
   }

   public static void applyBlockLayer(String var0, EnumWorldBlockLayer var1, Properties var2, List var3) {
      String var5 = "layer." + var0;
      String var6 = var2.getProperty(var5);
      if (var6 != null) {
         ConnectedParser var7 = new ConnectedParser("CustomBlockLayers");
         MatchBlock[] var8 = var7.computeMatchBlockArray(var6);
         if (var8 != null) {
            for(int var9 = 0; var9 < var8.length; ++var9) {
               MatchBlock var10 = var8[var9];
               int var11 = var10.getBlockId();
               if (var11 > 0) {
                  while(var3.size() < var11 + 1) {
                     var3.add((Object)null);
                  }

                  if (var3.get(var11) != null) {
                     Config.warn("CustomBlockLayers: Block layer is already set, block: " + var11 + ", layer: " + var0);
                  }

                  var3.set(var11, var1);
               }
            }
         }
      }

   }

   public static boolean hasCustomLayers() {
      return hasCustomLayers;
   }
}
