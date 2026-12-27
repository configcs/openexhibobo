package client.minecraft;

import client.obf.ReflectionNameResolver;
import client.util.OptiFineLogger;
import client.util.ReflectionCleanupManager;
import client.util.ReflectorField;
import client.util.ReflectorMethod;

public class ReflectorClass implements IReflector {
   public String className = null;
   public boolean initialized = false;
   public Class clazz = null;
   public static final String NOT_PRESENT_MESSAGE = "(Reflector) Class not present: ";

   public ReflectorClass(String var1) {
      this.className = var1;
      ReflectionCleanupManager.processIReflector(this);
   }

   public ReflectorClass(Class var1) {
      this.clazz = var1;
      this.className = var1.getName();
      this.initialized = true;
   }

   public Class getTargetClass() {
      if (this.initialized) {
         return this.clazz;
      } else {
         this.initialized = true;

         try {
            this.clazz = Class.forName(ReflectionNameResolver.resolveClassName(this.className));
         } catch (ClassNotFoundException var2) {
            OptiFineLogger.logInfo("(Reflector) Class not present: " + this.className);
         } catch (Throwable var3) {
            var3.printStackTrace();
         }

         return this.clazz;
      }
   }

   public boolean exists() {
      return this.getTargetClass() != null;
   }

   public String getText() {
      return this.className;
   }

   public boolean isInstance(Object var1) {
      return this.getTargetClass() != null && this.getTargetClass().isInstance(var1);
   }

   public ReflectorField computeReflectorField(String var1) {
      return new ReflectorField(this, var1);
   }

   public ReflectorMethod computeReflectorMethod(String var1) {
      return new ReflectorMethod(this, var1);
   }

   public ReflectorMethod computeReflectorMethod(String var1, Class[] var2) {
      return new ReflectorMethod(this, var1, var2);
   }

   public void initialize() {
      Class var1 = this.getTargetClass();
   }
}
