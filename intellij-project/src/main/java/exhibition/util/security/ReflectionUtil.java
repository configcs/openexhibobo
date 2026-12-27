package exhibition.util.security;

import java.lang.reflect.Field;

public class ReflectionUtil {
   public static void setStaticField(Object var0, Object var1) {
      try {
         Class var2 = Class.forName("sun.misc.Unsafe");
         Field var3 = var2.getDeclaredField("theUnsafe");
         Class var4 = Class.forName("java.lang.reflect.Field");
         var4.getMethod("setAccessible", Boolean.TYPE).invoke(var3, true);
         Object var5 = var4.getMethod("get", Object.class).invoke(var3, null);
         var2.getMethod("getAndSetObject", Object.class, Long.TYPE, Object.class).invoke(var5, var2.getMethod("staticFieldBase", Field.class).invoke(var5, var0), var2.getMethod("staticFieldOffset", Field.class).invoke(var5, var0), var1);
      } catch (Exception var6) {
      }

   }

   public static void setField(Object var0, Object var1, Object var2) {
      try {
         Class var3 = Class.forName("sun.misc.Unsafe");
         Field var4 = var3.getDeclaredField("theUnsafe");
         Class var5 = Class.forName("java.lang.reflect.Field");
         var5.getMethod("setAccessible", Boolean.TYPE).invoke(var4, true);
         Object var6 = var5.getMethod("get", Object.class).invoke(var4, null);
         var3.getMethod("putObject", Object.class, Long.TYPE, Object.class).invoke(var6, var1, var3.getMethod("objectFieldOffset", Field.class).invoke(var6, var0), var2);
      } catch (Exception var7) {
      }

   }

   public static Object getFieldValue(Object var0, Object var1) {
      Object var2 = null;

      try {
         Class var3 = Class.forName("java.lang.reflect.Field");
         var3.getMethod("setAccessible", Boolean.TYPE).invoke(var0, true);
         var2 = var3.getMethod("get", Object.class).invoke(var0, var1);
      } catch (Exception var4) {
      }

      return var2;
   }
}
