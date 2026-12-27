package exhibition.util.security;

import client.misc.OperationResult;
import client.security.AuthenticationUtil;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Vector;

public class InstrumentationCheck {
   public static Object checkInstrumentation() {
      boolean var1 = false;
      if (AuthenticationUtil.getMagicConstant() != 32161752) {
         try {
            Field var2 = ClassLoader.class.getDeclaredField("classes");
            var2.setAccessible(true);
            Vector var3 = (Vector)var2.get(ClassLoader.getSystemClassLoader());
            ArrayList var4 = new ArrayList();
            Iterator var5 = (new Vector(var3)).iterator();
            if (var5.hasNext()) {
               Class var6 = (Class)var5.next();
               Class[] var7 = var6.getInterfaces();
               int var8 = var7.length;
               int var9 = 0;
               if (var9 < var8) {
                  Class var10 = var7[var9];
                  if (var10.getName().startsWith("java.lang.instrument") && !var4.contains(var6.getName())) {
                     var4.add(var6.getName());
                     var1 = true;
                  }

                  ++var9;
               }

               try {
                  Field[] var21 = var6.getFields();
                  var8 = var21.length;
                  var9 = 0;
                  if (var9 < var8) {
                     Field var30 = var21[var9];
                     if (var30.getType().getName().startsWith("java.lang.instrument") && !var4.contains(var6.getName())) {
                        var4.add(var6.getName());
                        var1 = true;
                     }

                     ++var9;
                  }
               } catch (Throwable var19) {
               }

               try {
                  Method[] var22 = var6.getMethods();
                  var8 = var22.length;
                  var9 = 0;
                  if (var9 < var8) {
                     Method var31 = var22[var9];
                     Class[] var11 = var31.getParameterTypes();
                     Class[] var12 = var31.getExceptionTypes();
                     boolean var13 = false;
                     int var15 = var11.length;
                     int var16 = 0;
                     if (var16 < var15) {
                        Class var17 = var11[var16];
                        if (var17.getName().startsWith("java.lang.instrument")) {
                           var13 = true;
                        }

                        ++var16;
                     }

                     if (!var13) {
                        var15 = var12.length;
                        var16 = 0;
                        if (var16 < var15) {
                           Class var36 = var12[var16];
                           if (var36.getName().startsWith("java.lang.instrument")) {
                              var13 = true;
                           }

                           ++var16;
                        }
                     }

                     if (var13 && !var4.contains(var6.getName())) {
                        var4.add(var6.getName());
                        var1 = true;
                     }

                     ++var9;
                  }
               } catch (Throwable var18) {
                  var18.printStackTrace();
               }

               if (var1) {
                  SnitchReporter.snitch(2, (String[])var4.toArray(new String[0]));
               }

               return new OperationResult(new ArrayList(), var1);
            }
         } catch (Exception var20) {
         }
      }

      return new OperationResult(new ArrayList(), AuthenticationUtil.getMagicConstant() != 32161752);
   }
}
