package client.util;

import java.lang.reflect.Method;
import net.minecraft.src.Config;

public class ReflectorLongMethod implements TimeProvider {
   public boolean failed;
   final Method method;
   final Object targetObject;
   public static final String MESSAGE_SEPARATOR = ": ";

   ReflectorLongMethod(Method var1, Object var2) {
      this.method = var1;
      this.targetObject = var2;
      this.failed = false;
   }

   public long getLongValue() {
      if (this.failed) {
         return -1L;
      } else {
         try {
            return (Long)this.method.invoke(this.targetObject);
         } catch (Throwable var2) {
            String var10000 = var2.getClass().getName();
            Config.warn(var10000 + ": " + var2.getMessage());
            this.failed = true;
            return -1L;
         }
      }
   }
}
