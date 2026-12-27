package net.minecraft.util;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Arrays;
import java.util.Iterator;
import java.util.NoSuchElementException;

public class Cartesian$Product$ProductIterator extends UnmodifiableIterator {
   public int index;
   public final Iterable[] iterables;
   public final Iterator[] iterators;
   public final Object[] results;
   public static final long a = -5650260126221729794L;

   public Cartesian$Product$ProductIterator(Class var1, Iterable[] var2) {
      this.index = (int)a;
      this.iterables = var2;
      this.iterators = (Iterator[])Cartesian.createArray(Iterator.class, this.iterables.length);

      for(int var4 = 0; var4 < this.iterables.length; ++var4) {
         this.iterators[var4] = var2[var4].iterator();
      }

      this.results = Cartesian.createArray(var1, this.iterators.length);
   }

   public void endOfData() {
      this.index = -1;
      Arrays.fill(this.iterators, (Object)null);
      Arrays.fill(this.results, (Object)null);
   }

   public boolean hasNext() {
      if (this.index == -2) {
         this.index = 0;

         for(Iterator var5 : this.iterators) {
            if (!var5.hasNext()) {
               this.endOfData();
               break;
            }
         }

         return true;
      } else {
         if (this.index >= this.iterators.length) {
            for(this.index = this.iterators.length - 1; this.index >= 0; --this.index) {
               Iterator var2 = this.iterators[this.index];
               if (var2.hasNext()) {
                  break;
               }

               if (this.index == 0) {
                  this.endOfData();
                  break;
               }

               var2 = this.iterables[this.index].iterator();
               this.iterators[this.index] = var2;
               if (!var2.hasNext()) {
                  this.endOfData();
                  break;
               }
            }
         }

         return this.index >= 0;
      }
   }

   public Object[] next() {
      if (!this.hasNext()) {
         throw new NoSuchElementException();
      } else {
         while(this.index < this.iterators.length) {
            this.results[this.index] = this.iterators[this.index].next();
            ++this.index;
         }

         return this.results.clone();
      }
   }

   public Object next2() {
      return this.next();
   }
}
