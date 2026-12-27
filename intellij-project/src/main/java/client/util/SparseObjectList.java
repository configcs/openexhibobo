package client.util;

import java.util.ArrayList;

public class SparseObjectList {
   public ArrayList arrayList;
   public int initialCapacity;
   public float loadFactor;
   public int nonNullCount;

   public SparseObjectList() {
      this(10, 0.75F);
   }

   public SparseObjectList(int var1) {
      this(var1, 0.75F);
   }

   public SparseObjectList(int var1, float var2) {
      this.arrayList = null;
      this.initialCapacity = 0;
      this.loadFactor = 1.0F;
      this.nonNullCount = 0;
      this.arrayList = new ArrayList(var1);
      this.initialCapacity = var1;
      this.loadFactor = var2;
   }

   public void add(int var1, Object var2) {
      if (var2 != null) {
         ++this.nonNullCount;
      }

      this.arrayList.add(var1, var2);
   }

   public boolean add(Object var1) {
      if (var1 != null) {
         ++this.nonNullCount;
      }

      return this.arrayList.add(var1);
   }

   public Object set(int var1, Object var2) {
      Object var3 = this.arrayList.set(var1, var2);
      if (var2 != var3) {
         if (var3 == null) {
            ++this.nonNullCount;
         }

         if (var2 == null) {
            --this.nonNullCount;
         }
      }

      return var3;
   }

   public Object remove(int var1) {
      Object var2 = this.arrayList.remove(var1);
      if (var2 != null) {
         --this.nonNullCount;
      }

      return var2;
   }

   public void clear() {
      this.arrayList.clear();
      this.nonNullCount = 0;
   }

   public void compact() {
      if (this.nonNullCount <= 0 && this.arrayList.size() <= 0) {
         this.clear();
      }

      if (this.arrayList.size() > this.initialCapacity) {
         float var2 = (float)this.nonNullCount / (float)this.arrayList.size();
         if (var2 <= this.loadFactor) {
            int var3 = 0;
            int var4 = 0;
            if (var4 < this.arrayList.size()) {
               Object var5 = this.arrayList.get(var4);
               if (var5 != null) {
                  if (var4 != var3) {
                     this.arrayList.set(var3, var5);
                  }

                  ++var3;
               }

               ++var4;
            }

            var4 = this.arrayList.size() - 1;
            if (var4 >= var3) {
               this.arrayList.remove(var4);
               --var4;
            }
         }
      }

   }

   public boolean contains(Object var1) {
      return this.arrayList.contains(var1);
   }

   public Object get(int var1) {
      return this.arrayList.get(var1);
   }

   public boolean isEmpty() {
      return this.arrayList.isEmpty();
   }

   public int size() {
      return this.arrayList.size();
   }

   public int getNonNullCount() {
      return this.nonNullCount;
   }
}
