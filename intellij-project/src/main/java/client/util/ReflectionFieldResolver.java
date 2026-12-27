package client.util;

import client.minecraft.ReflectorClass;
import java.lang.reflect.Field;

public class ReflectionFieldResolver implements ReflectorFieldAccessor {
   public ReflectorClass reflectorClass = null;
   public String fieldName = null;
   public static final String FIELD_NOT_PRESENT_MESSAGE = "(Reflector) Field not present: ";

   public ReflectionFieldResolver(ReflectorClass var1, String var2) {
      this.reflectorClass = var1;
      this.fieldName = var2;
   }

   public Field getField() {
      Class var1 = this.reflectorClass.getTargetClass();
      if (var1 == null) {
         return null;
      } else {
         try {
            Field var2 = this.computeField(var1, this.fieldName);
            var2.setAccessible(true);
            return var2;
         } catch (NoSuchFieldException var3) {
            OptiFineLogger.logInfo("(Reflector) Field not present: " + var1.getName() + "." + this.fieldName);
            return null;
         } catch (SecurityException var4) {
            var4.printStackTrace();
            return null;
         } catch (Throwable var5) {
            var5.printStackTrace();
            return null;
         }
      }
   }

   public Field computeField(Class var1, String var2) throws NoSuchFieldException {
      Field[] var4 = var1.getDeclaredFields();

      for(int var5 = 0; var5 < var4.length; ++var5) {
         Field var6 = var4[var5];
         if (var6.getName().equals(var2)) {
            return var6;
         }
      }

      if (var1 == Object.class) {
         throw new NoSuchFieldException(var2);
      } else {
         return this.computeField(var1.getSuperclass(), var2);
      }
   }
}
