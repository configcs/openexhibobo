package client.util;

import client.minecraft.IReflector;
import client.minecraft.Reflector;
import client.minecraft.ReflectorClass;
import java.lang.reflect.Method;
import java.util.ArrayList;

public class ReflectorMethod implements IReflector {
   public ReflectorClass reflectorClass;
   public String methodName;
   public Class[] clazzArray;
   public boolean resolved;
   public Method method;

   public ReflectorMethod(ReflectorClass var1, String var2) {
      this(var1, var2, (Class[])null);
   }

   public ReflectorMethod(ReflectorClass var1, String var2, Class[] var3) {
      this.reflectorClass = null;
      this.methodName = null;
      this.clazzArray = null;
      this.resolved = false;
      this.method = null;
      this.reflectorClass = var1;
      this.methodName = var2;
      this.clazzArray = var3;
      ReflectionCleanupManager.processIReflector(this);
   }

   public Method getMethod() {
      if (this.resolved) {
         return this.method;
      } else {
         this.resolved = true;
         Class var2 = this.reflectorClass.getTargetClass();
         if (var2 == null) {
            return null;
         } else {
            try {
               if (this.clazzArray == null) {
                  Method[] var3 = computeMethodArray(var2, this.methodName);
                  if (var3.length <= 0) {
                     OptiFineLogger.logInfo("(Reflector) Method not present: " + var2.getName() + "." + this.methodName);
                     return null;
                  }

                  if (var3.length > 1) {
                     OptiFineLogger.warn("(Reflector) More than one method found: " + var2.getName() + "." + this.methodName);

                     for(int var4 = 0; var4 < var3.length; ++var4) {
                        Method var5 = var3[var4];
                        OptiFineLogger.warn("(Reflector)  - " + String.valueOf(var5));
                     }

                     return null;
                  }

                  this.method = var3[0];
               } else {
                  this.method = computeMethod(var2, this.methodName, this.clazzArray);
               }

               if (this.method == null) {
                  OptiFineLogger.logInfo("(Reflector) Method not present: " + var2.getName() + "." + this.methodName);
                  return null;
               } else {
                  this.method.setAccessible(true);
                  return this.method;
               }
            } catch (Throwable var6) {
               var6.printStackTrace();
               return null;
            }
         }
      }
   }

   public boolean exists() {
      return this.resolved ? this.method != null : this.getMethod() != null;
   }

   public Class getTargetClass() {
      Method var1 = this.getMethod();
      return var1 == null ? null : var1.getReturnType();
   }

   public void invalidate() {
      this.resolved = true;
      this.method = null;
   }

   public Object invokeObject(Object[] var1) {
      return Reflector.invokeStaticObject(this, var1);
   }

   public boolean matches(Object[] var1) {
      return Reflector.isReflectorMethod(this, var1);
   }

   public int invokeInt(Object[] var1) {
      return Reflector.invokeStaticInt(this, var1);
   }

   public float invokeFloat(Object[] var1) {
      return Reflector.invokeStaticFloat(this, var1);
   }

   public double invokeDouble(Object[] var1) {
      return Reflector.invokeStaticDouble(this, var1);
   }

   public String invokeString(Object[] var1) {
      return Reflector.invokeStaticString(this, var1);
   }

   public Object invokeObjectOn(Object var1) {
      return Reflector.invokeStaticObject(this, new Object[]{var1});
   }

   public boolean invokeBooleanOn(Object var1) {
      return Reflector.isReflectorMethod(this, new Object[]{var1});
   }

   public int invokeIntOn(Object var1) {
      return Reflector.invokeStaticInt(this, new Object[]{var1});
   }

   public float invokeFloatOn(Object var1) {
      return Reflector.invokeStaticFloat(this, new Object[]{var1});
   }

   public double invokeDoubleOn(Object var1) {
      return Reflector.invokeStaticDouble(this, new Object[]{var1});
   }

   public String invokeStringOn(Object var1) {
      return Reflector.invokeStaticString(this, new Object[]{var1});
   }

   public void invokeVoid(Object[] var1) {
      Reflector.invokeStatic(this, var1);
   }

   public static Method computeMethod(Class var0, String var1, Class[] var2) {
      Method[] var4 = var0.getDeclaredMethods();

      for(int var5 = 0; var5 < var4.length; ++var5) {
         Method var6 = var4[var5];
         if (var6.getName().equals(var1)) {
            Class[] var7 = var6.getParameterTypes();
            if (Reflector.matches(var2, var7)) {
               return var6;
            }
         }
      }

      return null;
   }

   public static Method[] computeMethodArray(Class var0, String var1) {
      ArrayList var3 = new ArrayList();
      Method[] var4 = var0.getDeclaredMethods();

      for(int var5 = 0; var5 < var4.length; ++var5) {
         Method var6 = var4[var5];
         if (var6.getName().equals(var1)) {
            var3.add(var6);
         }
      }

      Method[] var7 = (Method[])var3.toArray(new Method[var3.size()]);
      return var7;
   }

   public void initialize() {
      Method var1 = this.getMethod();
   }
}
