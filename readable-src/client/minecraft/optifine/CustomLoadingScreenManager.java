package client.minecraft.optifine;

import client.minecraft.LoadingScreenBackground;
import client.util.ResourcePackUtil;
import client.util.StringPathUtils;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Properties;
import java.util.Set;
import net.minecraft.network.PacketThreadUtil;
import net.minecraft.src.Config;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;

public class CustomLoadingScreenManager {
   public static LoadingScreenBackground[] loadingScreenBackgroundArray;
   public static int minDimensionId = 0;

   public static LoadingScreenBackground getLoadingScreenBackground() {
      if (loadingScreenBackgroundArray == null) {
         return null;
      } else {
         int var0 = PacketThreadUtil.T;
         int var1 = var0 - minDimensionId;
         LoadingScreenBackground var2 = null;
         if (var1 >= 0 && var1 < loadingScreenBackgroundArray.length) {
            var2 = loadingScreenBackgroundArray[var1];
         }

         return var2;
      }
   }

   public static void reload() {
      loadingScreenBackgroundArray = null;
      minDimensionId = 0;
      Pair var0 = getPair();
      loadingScreenBackgroundArray = (LoadingScreenBackground[])var0.getLeft();
      minDimensionId = (Integer)var0.getRight();
   }

   public static Pair getPair() {
      String var1 = "optifine/gui/loading/background";
      String var2 = ".png";
      String[] var3 = ResourcePackUtil.computeTextArray(var1, var2);
      HashMap var4 = new HashMap();
      int var5 = 0;
      if (var5 < var3.length) {
         String var6 = var3[var5];
         String var7 = StringPathUtils.stripPrefixAndSuffix(var6, var1, var2);
         int var8 = Config.parseInt(var7, Integer.MIN_VALUE);
         if (var8 == Integer.MIN_VALUE) {
            logWarning("Invalid dimension ID: " + var7 + ", path: " + var6);
         }

         var4.put(var8, var6);
         ++var5;
      }

      Set var17 = var4.keySet();
      Integer[] var18 = (Integer[])var17.toArray(new Integer[var17.size()]);
      Arrays.sort(var18);
      if (var18.length <= 0) {
         return new ImmutablePair((Object)null, 0);
      } else {
         String var19 = "optifine/gui/loading/loading.properties";
         Properties var20 = ResourcePackUtil.computeProperties(var19, "CustomLoadingScreens");
         int var9 = var18[0];
         int var10 = var18[var18.length - 1];
         int var11 = var10 - var9 + 1;
         LoadingScreenBackground[] var12 = new LoadingScreenBackground[var11];
         int var13 = 0;
         if (var13 < var18.length) {
            Integer var14 = var18[var13];
            String var15 = (String)var4.get(var14);
            var12[var14 - var9] = LoadingScreenBackground.computeLoadingScreenBackground(var15, var14, var20);
            ++var13;
         }

         return new ImmutablePair(var12, var9);
      }
   }

   public static void logWarning(String var0) {
      Config.warn("CustomLoadingScreen: " + var0);
   }

   public static void logInfo(String var0) {
      Config.info("CustomLoadingScreen: " + var0);
   }
}
