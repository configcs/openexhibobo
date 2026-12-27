package client.util;

import client.minecraft.IReflector;
import client.minecraft.Reflector;
import client.minecraft.ReflectorClass;
import java.lang.reflect.Constructor;

public class ReflectorConstructor implements IReflector {
   public ReflectorClass reflectorClass = null;
   public Class[] clazzArray = null;
   public boolean resolved = false;
   public Constructor constructor = null;

   public ReflectorConstructor(ReflectorClass var1, Class[] var2) {
      this.reflectorClass = var1;
      this.clazzArray = var2;
      ReflectionCleanupManager.processIReflector(this);
   }

   public Constructor getConstructor() {
      if (this.resolved) {
         return this.constructor;
      } else {
         this.resolved = true;
         Class var1 = this.reflectorClass.getTargetClass();
         if (var1 == null) {
            return null;
         } else {
            try {
               this.constructor = computeConstructor(var1, this.clazzArray);
               if (this.constructor == null) {
                  OptiFineLogger.info("(Reflector) Constructor not present: " + var1.getName() + ", params: " + ArrayUtil.joinObjects(this.clazzArray));
               }

               if (this.constructor != null) {
                  this.constructor.setAccessible(true);
               }
            } catch (Throwable var3) {
               var3.printStackTrace();
            }

            return this.constructor;
         }
      }
   }

   public static Constructor computeConstructor(Class var0, Class[] var1) {
      Constructor[] var3 = var0.getDeclaredConstructors();

      for(int var4 = 0; var4 < var3.length; ++var4) {
         Constructor var5 = var3[var4];
         Class[] var6 = var5.getParameterTypes();
         if (Reflector.matches(var1, var6)) {
            return var5;
         }
      }

      return null;
   }

   public boolean exists() {
      return this.resolved ? this.constructor != null : this.getConstructor() != null;
   }

   public void invalidate() {
      this.resolved = true;
      this.constructor = null;
   }

   public Object newInstance(Object[] var1) {
      return Reflector.newInstance(this, var1);
   }

   public void initialize() {
      Constructor var1 = this.getConstructor();
   }
}
