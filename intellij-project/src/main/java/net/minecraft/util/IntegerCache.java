package net.minecraft.util;

public class IntegerCache {
   public static final Integer[] CACHE;

   public static Integer getInteger(int var0) {
      return var0 >= 0 && var0 < CACHE.length ? CACHE[var0] : new Integer(var0);
   }

   static {
      long var0 = -6258144929436860417L;
      CACHE = new Integer[(int)var0];
      int var4 = 0;

      for(int var5 = CACHE.length; var4 < var5; ++var4) {
         CACHE[var4] = var4;
      }

   }
}
