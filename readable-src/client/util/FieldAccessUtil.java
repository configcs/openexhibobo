package client.util;

import client.obf.ReflectionNameResolver;
import exhibition.gui.generators.handlers.altening.stupidaltserviceshit.AltService;
import java.lang.reflect.Field;

public class FieldAccessUtil {
   public String className;
   public Class clazz;
   public static final String MODIFIERS = "modifiers";

   public FieldAccessUtil(String var1) {
      try {
         this.clazz = Class.forName(ReflectionNameResolver.resolveClassName(var1));
      } catch (ClassNotFoundException var3) {
         var3.printStackTrace();
      }

   }

   public void setStaticField(String var1, Object var2) throws NoSuchFieldException, IllegalAccessException {
      int[] var10000 = AltService.getValueArray();
      Class var10001 = this.clazz;
      Field var4 = var10001.getDeclaredField(ReflectionNameResolver.resolveFieldName(var10001, var1));
      int[] var3 = var10000;
      var4.setAccessible(true);
      Field var5 = Field.class.getDeclaredField("modifiers");
      var5.setAccessible(true);
      var5.setInt(var4, var4.getModifiers() & -17);
      var4.set((Object)null, var2);
      if (var3 == null) {
      }

   }
}
