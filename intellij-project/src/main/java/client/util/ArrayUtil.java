package client.util;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;

public class ArrayUtil {
   public static boolean matches(Object[] var0, Object var1) {
      if (var0 == null) {
         return false;
      } else {
         int var3 = 0;
         if (var3 < var0.length) {
            Object var4 = var0[var3];
            if (var4 == var1) {
               return true;
            }

            ++var3;
         }

         return false;
      }
   }

   public static int[] computeValueArray(int[] var0, int[] var1) {
      if (var0 != null && var1 != null) {
         int var2 = var0.length;
         int var3 = var2 + var1.length;
         int[] var4 = new int[var3];
         System.arraycopy(var0, 0, var4, 0, var2);
         System.arraycopy(var1, 0, var4, 0 + var2, var1.length);
         return var4;
      } else {
         throw new NullPointerException("The given array is NULL");
      }
   }

   public static int[] computeValueArray(int[] var0, int var1) {
      return computeValueArray(var0, new int[]{var1});
   }

   public static Object[] computeObjArray(Object[] var0, Object[] var1) {
      if (var0 == null) {
         throw new NullPointerException("The given array is NULL");
      } else if (var1.length == 0) {
         return var0;
      } else {
         int var2 = var0.length;
         int var3 = var2 + var1.length;
         Object[] var4 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var3);         System.arraycopy(var0, 0, var4, 0, var2);
         System.arraycopy(var1, 0, var4, var2, var1.length);
         return var4;
      }
   }

   public static Object[] computeObjArray(Object[] var0, Object var1) {
      if (var0 == null) {
         throw new NullPointerException("The given array is NULL");
      } else {
         int var2 = var0.length;
         int var3 = var2 + 1;
         Object[] var4 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var3);         System.arraycopy(var0, 0, var4, 0, var2);
         var4[var2] = var1;
         return var4;
      }
   }

   public static Object[] computeObjArray(Object[] var0, Object var1, int var2) {
      ArrayList var3 = new ArrayList(Arrays.asList(var0));
      var3.add(var2, var1);
      Object[] var4 = (Object[])Array.newInstance(var0.getClass().getComponentType(), var3.size());      return var3.toArray(var4);
   }

   public static String joinBooleans(boolean[] var0, String var1) {
      if (var0 == null) {
         return "";
      } else {
         StringBuffer var3 = new StringBuffer(var0.length * 5);
         int var4 = 0;
         if (var4 < var0.length) {
            boolean var5 = var0[var4];
            if (var4 > 0) {
               var3.append(var1);
            }

            var3.append(var5);
            ++var4;
         }

         return var3.toString();
      }
   }

   public static String joinFloats(float[] var0) {
      return joinFloats(var0, ", ");
   }

   public static String joinFloats(float[] var0, String var1) {
      if (var0 == null) {
         return "";
      } else {
         StringBuffer var3 = new StringBuffer(var0.length * 5);
         int var4 = 0;
         if (var4 < var0.length) {
            float var5 = var0[var4];
            if (var4 > 0) {
               var3.append(var1);
            }

            var3.append(var5);
            ++var4;
         }

         return var3.toString();
      }
   }

   public static String formatFloats(float[] var0, String var1, String var2) {
      if (var0 == null) {
         return "";
      } else {
         StringBuffer var4 = new StringBuffer(var0.length * 5);
         int var5 = 0;
         if (var5 < var0.length) {
            float var6 = var0[var5];
            if (var5 > 0) {
               var4.append(var1);
            }

            var4.append(String.format(var2, var6));
            ++var5;
         }

         return var4.toString();
      }
   }

   public static String joinInts(int[] var0) {
      return joinInts(var0, ", ");
   }

   public static String joinInts(int[] var0, String var1) {
      if (var0 == null) {
         return "";
      } else {
         StringBuffer var3 = new StringBuffer(var0.length * 5);
         int var4 = 0;
         if (var4 < var0.length) {
            int var5 = var0[var4];
            if (var4 > 0) {
               var3.append(var1);
            }

            var3.append(var5);
            ++var4;
         }

         return var3.toString();
      }
   }

   public static String joinHexInts(int[] var0, String var1) {
      if (var0 == null) {
         return "";
      } else {
         StringBuffer var3 = new StringBuffer(var0.length * 5);
         int var4 = 0;
         if (var4 < var0.length) {
            int var5 = var0[var4];
            if (var4 > 0) {
               var3.append(var1);
            }

            var3.append("0x");
            var3.append(Integer.toHexString(var5));
            ++var4;
         }

         return var3.toString();
      }
   }

   public static String joinObjects(Object[] var0) {
      return joinObjects(var0, ", ");
   }

   public static String joinObjects(Object[] var0, String var1) {
      if (var0 == null) {
         return "";
      } else {
         StringBuffer var3 = new StringBuffer(var0.length * 5);
         int var4 = 0;
         if (var4 < var0.length) {
            Object var5 = var0[var4];
            if (var4 > 0) {
               var3.append(var1);
            }

            var3.append(var5);
            ++var4;
         }

         return var3.toString();
      }
   }

   public static Object[] computeObjArray(Collection var0, Class var1) {
      if (var0 == null) {
         return null;
      } else if (var1 == null) {
         return null;
      } else if (var1.isPrimitive()) {
         throw new IllegalArgumentException("Can not make arrays with primitive elements (int, double), element class: " + String.valueOf(var1));
      } else {
         Object[] var2 = (Object[])Array.newInstance(var1, var0.size());         return var0.toArray(var2);
      }
   }

   public static boolean matches(int var0, int[] var1) {
      int var3 = 0;
      if (var3 < var1.length) {
         if (var1[var3] == var0) {
            return true;
         }

         ++var3;
      }

      return false;
   }

   public static boolean containsEqual(Object var0, Object[] var1) {
      if (var1 == null) {
         return false;
      } else {
         int var3 = 0;
         if (var3 < var1.length) {
            Object var4 = var1[var3];
            if (areEqual(var0, var4)) {
               return true;
            }

            ++var3;
         }

         return false;
      }
   }

   public static boolean areEqual(Object var0, Object var1) {
      return var0 == var1 || var0 != null && var0.equals(var1);
   }

   public static boolean containsReference(Object var0, Object[] var1) {
      if (var1 == null) {
         return false;
      } else {
         int var3 = 0;
         if (var3 < var1.length) {
            Object var4 = var1[var3];
            if (var0 == var4) {
               return true;
            }

            ++var3;
         }

         return false;
      }
   }

   public static Object[] computeObjArray_2(Object[] var0, Object var1) {
      ArrayList var2 = new ArrayList(Arrays.asList(var0));
      var2.remove(var1);
      Object[] var3 = computeObjArray((Collection)var2, (Class)var0.getClass().getComponentType());
      return var3;
   }

   public static int[] computeValueArray(Integer[] var0) {
      if (var0 == null) {
         return null;
      } else if (var0.length == 0) {
         return new int[0];
      } else {
         int[] var2 = new int[var0.length];
         int var3 = 0;
         if (var3 < var2.length) {
            var2[var3] = var0[var3];
            ++var3;
         }

         return var2;
      }
   }
}
