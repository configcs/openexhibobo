package client.util;

import client.minecraft.ReflectorClass;
import java.lang.reflect.Field;

public class ReflectorFieldType implements ReflectorFieldAccessor {
   public ReflectorClass reflectorClass;
   public Class clazz;
   public final int fieldIndex;

   public ReflectorFieldType(ReflectorClass var1, Class var2) {
      this(var1, var2, 0);
   }

   public ReflectorFieldType(ReflectorClass var1, Class var2, int var3) {
      this.reflectorClass = null;
      this.clazz = null;
      this.reflectorClass = var1;
      this.clazz = var2;
      this.fieldIndex = var3;
   }

   public Field getField() {
      Class var2 = this.reflectorClass.getTargetClass();
      if (var2 == null) {
         return null;
      } else {
         try {
            Field[] var3 = var2.getDeclaredFields();
            int var4 = 0;

            for(int var5 = 0; var5 < var3.length; ++var5) {
               Field var6 = var3[var5];
               if (var6.getType() == this.clazz) {
                  if (var4 == this.fieldIndex) {
                     var6.setAccessible(true);
                     return var6;
                  }

                  ++var4;
               }
            }

            String var10000 = var2.getName();
            String var10001 = String.valueOf(this.clazz);
            int var7 = this.fieldIndex;
            String var8 = var10001;
            String var9 = var10000;
            OptiFineLogger.logInfo("(Reflector) Field not present: " + var9 + ".(type: " + var8 + ", index: " + var7 + ")");
            return null;
         } catch (SecurityException var10) {
            var10.printStackTrace();
            return null;
         } catch (Throwable var11) {
            var11.printStackTrace();
            return null;
         }
      }
   }
}
