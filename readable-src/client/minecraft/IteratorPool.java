package client.minecraft;

import client.util.ResettableIterator;
import client.util.ReusableListIterator;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;

public class IteratorPool {
   public static final Deque deque = new ArrayDeque();

   public static Iterator getIteratorForList(List var0) {
      synchronized(deque) {
         Object var2 = (ResettableIterator)deque.pollFirst();
         if (var2 == null) {
            var2 = new ReusableListIterator();
         }

         ((ResettableIterator)var2).reset(var0);
         return (Iterator)var2;
      }
   }

   public static void processResettableIterator(ResettableIterator var0) {
      synchronized(deque) {
         if (deque.size() <= 1000) {
            var0.reset((List)null);
            deque.addLast(var0);
         }

      }
   }

   static {
      for(int var0 = 0; var0 < 1000; ++var0) {
         ReusableListIterator var1 = new ReusableListIterator();
         deque.add(var1);
      }

   }
}
