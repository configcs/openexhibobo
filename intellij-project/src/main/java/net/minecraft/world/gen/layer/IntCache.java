package net.minecraft.world.gen.layer;

import com.google.common.collect.Lists;
import java.util.List;

public class IntCache {
   public static int intCacheSize;
   public static List freeSmallArrays;
   public static List inUseSmallArrays;
   public static List freeLargeArrays;
   public static List inUseLargeArrays;

   public static synchronized int[] getIntCache(int var0) {
      if (var0 <= 256) {
         if (freeSmallArrays.isEmpty()) {
            int[] var5 = new int[256];
            inUseSmallArrays.add(var5);
            return var5;
         } else {
            int[] var4 = (int[])freeSmallArrays.remove(freeSmallArrays.size() - 1);
            inUseSmallArrays.add(var4);
            return var4;
         }
      } else if (var0 > intCacheSize) {
         intCacheSize = var0;
         freeLargeArrays.clear();
         inUseLargeArrays.clear();
         int[] var3 = new int[intCacheSize];
         inUseLargeArrays.add(var3);
         return var3;
      } else if (freeLargeArrays.isEmpty()) {
         int[] var2 = new int[intCacheSize];
         inUseLargeArrays.add(var2);
         return var2;
      } else {
         int[] var1 = (int[])freeLargeArrays.remove(freeLargeArrays.size() - 1);
         inUseLargeArrays.add(var1);
         return var1;
      }
   }

   public static synchronized void resetIntCache() {
      if (!freeLargeArrays.isEmpty()) {
         freeLargeArrays.remove(freeLargeArrays.size() - 1);
      }

      if (!freeSmallArrays.isEmpty()) {
         freeSmallArrays.remove(freeSmallArrays.size() - 1);
      }

      freeLargeArrays.addAll(inUseLargeArrays);
      freeSmallArrays.addAll(inUseSmallArrays);
      inUseLargeArrays.clear();
      inUseSmallArrays.clear();
   }

   public static synchronized String getCacheSizes() {
      int var10000 = freeLargeArrays.size();
      int var10001 = freeSmallArrays.size();
      int var10002 = inUseLargeArrays.size();
      int var0 = inUseSmallArrays.size();
      int var1 = var10002;
      int var2 = var10001;
      int var3 = var10000;
      return "cache: " + var3 + ", tcache: " + var2 + ", allocated: " + var1 + ", tallocated: " + var0;
   }

   static {
      long var0 = 2725235549076979968L;
      intCacheSize = (int)var0;
      freeSmallArrays = Lists.newArrayList();
      inUseSmallArrays = Lists.newArrayList();
      freeLargeArrays = Lists.newArrayList();
      inUseLargeArrays = Lists.newArrayList();
   }
}
