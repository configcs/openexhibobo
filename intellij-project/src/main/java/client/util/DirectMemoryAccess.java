package client.util;

import client.obf.ReflectionNameResolver;
import java.lang.reflect.Method;
import java.util.ArrayList;
import net.minecraft.src.Config;

public class DirectMemoryAccess {
   public static final TimeProvider timeProvider = computeTimeProvider(new String[][]{{"sun.misc.SharedSecrets", "getJavaNioAccess", "getDirectBufferPool", "getMemoryUsed"}, {"jdk.internal.misc.SharedSecrets", "getJavaNioAccess", "getDirectBufferPool", "getMemoryUsed"}});
   public static final TimeProvider timeProvider_2 = computeTimeProvider(new String[][]{{"sun.misc.VM", "maxDirectMemory"}, {"jdk.internal.misc.VM", "maxDirectMemory"}});

   public static long getUsedDirectMemory() {
      return timeProvider == null ? -1L : timeProvider.getLongValue();
   }

   public static long getMaxDirectMemory() {
      return timeProvider_2 == null ? -1L : timeProvider_2.getLongValue();
   }

   public static TimeProvider computeTimeProvider(String[][] var0) {
      ArrayList var1 = new ArrayList();

      for(int var2 = 0; var2 < var0.length; ++var2) {
         String[] var3 = var0[var2];

         try {
            TimeProvider var4 = computeTimeProvider(var3);
            return var4;
         } catch (Throwable var5) {
            var1.add(var5);
         }
      }

      for(Throwable var7 : client.util.DecompilerRuntime.<Throwable>asIterable(var1)) {
         String var10000 = var7.getClass().getName();
         Config.warn(var10000 + ": " + var7.getMessage());
      }

      return null;
   }

   public static TimeProvider computeTimeProvider(String[] var0) throws Exception {
      if (var0.length < 2) {
         return null;
      } else {
         Class var1 = Class.forName(ReflectionNameResolver.resolveClassName(var0[0]));
         String var10001 = var0[1];
         Class[] var10003 = new Class[0];
         Method var2 = var1.getMethod(ReflectionNameResolver.resolveMethodName(var10001, var1, var10003), var10003);
         var2.setAccessible(true);
         Object var3 = null;

         for(int var4 = 2; var4 < var0.length; ++var4) {
            String var5 = var0[var4];
            var3 = var2.invoke(var3);
            Class var10000 = var3.getClass();
            var10003 = new Class[0];
            var2 = var10000.getMethod(ReflectionNameResolver.resolveMethodName(var5, var10000, var10003), var10003);
            var2.setAccessible(true);
         }

         ReflectorLongMethod var6 = new ReflectorLongMethod(var2, var3);
         return var6;
      }
   }
}
