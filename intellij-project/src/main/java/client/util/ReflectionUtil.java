package client.util;

import client.minecraft.Reflector;
import client.minecraft.ReflectorClass;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ReflectionUtil {
   public static Field computeField(Class var0, Class var1) {
      try {
         Field[] var3 = var0.getDeclaredFields();

         for(int var4 = 0; var4 < var3.length; ++var4) {
            Field var5 = var3[var4];
            if (var5.getType() == var1) {
               var5.setAccessible(true);
               return var5;
            }
         }

         return null;
      } catch (Exception var6) {
         return null;
      }
   }

   public static Field[] computeFieldArray(Class var0, Class var1) {
      try {
         Field[] var2 = var0.getDeclaredFields();
         return computeFieldArray(var2, var1);
      } catch (Exception var3) {
         return null;
      }
   }

   public static Field[] computeFieldArray(Field[] var0, Class var1) {
      try {
         ArrayList var2 = new ArrayList();

         for(int var3 = 0; var3 < var0.length; ++var3) {
            Field var4 = var0[var3];
            if (var4.getType() == var1) {
               var4.setAccessible(true);
               var2.add(var4);
            }
         }

         Field[] var6 = (Field[])var2.toArray(new Field[var2.size()]);
         return var6;
      } catch (Exception var5) {
         return null;
      }
   }

   public static Field[] computeFieldArray(Class var0, Field var1, Class var2) {
      try {
         Field[] var3 = var0.getDeclaredFields();
         List var4 = Arrays.asList(var3);
         int var5 = var4.indexOf(var1);
         if (var5 < 0) {
            return new Field[0];
         } else {
            List var6 = var4.subList(var5 + 1, var4.size());
            Field[] var7 = (Field[])var6.toArray(new Field[var6.size()]);
            return computeFieldArray(var7, var2);
         }
      } catch (Exception var8) {
         return null;
      }
   }

   public static Field[] computeFieldArray(Object var0, Field[] var1, Class var2, Object var3) {
      try {
         ArrayList var5 = new ArrayList();

         for(int var6 = 0; var6 < var1.length; ++var6) {
            Field var7 = var1[var6];
            if (var7.getType() == var2) {
               boolean var8 = Modifier.isStatic(var7.getModifiers());
               if ((var0 != null || var8) && (var0 == null || !var8)) {
                  var7.setAccessible(true);
                  Object var9 = var7.get(var0);
                  if (var9 == var3) {
                     var5.add(var7);
                  } else if (var9 != null && var9.equals(var3)) {
                     var5.add(var7);
                  }
               }
            }
         }

         Field[] var11 = (Field[])var5.toArray(new Field[var5.size()]);
         return var11;
      } catch (Exception var10) {
         return null;
      }
   }

   public static Field computeField(Class var0, Class var1, int var2) {
      Field[] var3 = computeFieldArray(var0, var1);
      return var2 >= 0 && var2 < var3.length ? var3[var2] : null;
   }

   public static Field computeField(Class var0, Field var1, Class var2, int var3) {
      Field[] var4 = computeFieldArray(var0, var1, var2);
      return var3 >= 0 && var3 < var4.length ? var4[var3] : null;
   }

   public static Object getFieldValue(Object var0, Class var1, Class var2) {
      ReflectorField var3 = computeReflectorField(var1, var2);
      return var3 == null ? null : (!var3.exists() ? null : Reflector.getFieldValue(var0, var3));
   }

   public static Object getFieldValueAt(Object var0, Class var1, Class var2, int var3) {
      ReflectorField var4 = computeReflectorField(var1, var2, var3);
      return var4 == null ? null : (!var4.exists() ? null : Reflector.getFieldValue(var0, var4));
   }

   public static boolean setFieldValue(Object var0, Class var1, Class var2, Object var3) {
      ReflectorField var4 = computeReflectorField(var1, var2);
      return var4 != null && var4.exists() && Reflector.setFieldValue(var0, var4, var3);
   }

   public static boolean setFieldValueAt(Object var0, Class var1, Class var2, int var3, Object var4) {
      ReflectorField var5 = computeReflectorField(var1, var2, var3);
      return var5 != null && var5.exists() && Reflector.setFieldValue(var0, var5, var4);
   }

   public static ReflectorField computeReflectorField(Class var0, Class var1) {
      Field var2 = computeField(var0, var1);
      if (var2 == null) {
         return null;
      } else {
         ReflectorClass var3 = new ReflectorClass(var0);
         return new ReflectorField(var3, var2.getName());
      }
   }

   public static ReflectorField computeReflectorField(Class var0, Class var1, int var2) {
      Field var3 = computeField(var0, var1, var2);
      if (var3 == null) {
         return null;
      } else {
         ReflectorClass var4 = new ReflectorClass(var0);
         return new ReflectorField(var4, var3.getName());
      }
   }
}
