package net.minecraft.util;

import com.google.common.collect.Iterables;
import com.google.common.collect.Lists;
import java.lang.reflect.Array;
import java.util.ArrayList;

public class Cartesian {
   public static Iterable cartesianProduct(Class var0, Iterable var1) {
      return new Cartesian$Product(var0, (Iterable[])toArray(Iterable.class, var1));
   }

   public static Iterable cartesianProduct(Iterable var0) {
      return arraysAsLists(cartesianProduct(Object.class, var0));
   }

   public static Iterable arraysAsLists(Iterable var0) {
      return Iterables.transform(var0, new Cartesian$GetList());
   }

   public static Object[] toArray(Class var0, Iterable var1) {
      ArrayList var3 = Lists.newArrayList();

      for(Object var5 : var1) {
         var3.add(var5);
      }

      return var3.toArray(createArray(var0, var3.size()));
   }

   public static Object[] createArray(Class var0, int var1) {
      return (Object[]) Array.newInstance(var0, var1);
   }
}
