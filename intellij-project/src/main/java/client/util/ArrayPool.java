package client.util;

import java.lang.reflect.Array;
import java.util.ArrayDeque;

public class ArrayPool {
   public Class clazz = null;
   public int maxPoolSize = 0;
   public final ArrayDeque arrayDeque = new ArrayDeque();
   public static final String WRONG_TYPE_MESSAGE = "Wrong component type";

   public ArrayPool(Class var1, int var2) {
      this.clazz = var1;
      this.maxPoolSize = var2;
   }

   public synchronized Object acquire(int var1) {
      Object var2 = this.arrayDeque.pollLast();
      if (var2 == null || Array.getLength(var2) < var1) {
         var2 = Array.newInstance(this.clazz, var1);
      }

      return var2;
   }

   public synchronized void release(Object var1) {
      if (var1 != null) {
         Class var2 = var1.getClass();
         if (var2.getComponentType() != this.clazz) {
            throw new IllegalArgumentException("Wrong component type");
         }

         if (this.arrayDeque.size() < this.maxPoolSize) {
            this.arrayDeque.add(var1);
         }
      }

   }
}
