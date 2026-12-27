package net.minecraft.util;

import java.util.Objects;

public class IntHashMap {
   public transient IntHashMap$Entry[] slots = new IntHashMap$Entry[16];
   public transient int count;
   public int threshold = 12;
   public final float growFactor = 0.75F;

   public static int computeHash(int var0) {
      var0 = var0 ^ var0 >>> 20 ^ var0 >>> 12;
      return var0 ^ var0 >>> 7 ^ var0 >>> 4;
   }

   public static int getSlotIndex(int var0, int var1) {
      return var0 & var1 - 1;
   }

   public Object lookup(int var1) {
      int var3 = computeHash(var1);

      for(IntHashMap$Entry var4 = this.slots[getSlotIndex(var3, this.slots.length)]; var4 != null; var4 = var4.nextEntry) {
         if (var4.hashEntry == var1) {
            return var4.valueEntry;
         }
      }

      return null;
   }

   public boolean containsItem(int var1) {
      return this.lookupEntry(var1) != null;
   }

   final IntHashMap$Entry lookupEntry(int var1) {
      int var3 = computeHash(var1);

      for(IntHashMap$Entry var4 = this.slots[getSlotIndex(var3, this.slots.length)]; var4 != null; var4 = var4.nextEntry) {
         if (var4.hashEntry == var1) {
            return var4;
         }
      }

      return null;
   }

   public void addKey(int var1, Object var2) {
      int var4 = computeHash(var1);
      int var5 = getSlotIndex(var4, this.slots.length);

      for(IntHashMap$Entry var6 = this.slots[var5]; var6 != null; var6 = var6.nextEntry) {
         if (var6.hashEntry == var1) {
            var6.valueEntry = var2;
            return;
         }
      }

      this.insert(var4, var1, var2, var5);
   }

   public void grow(int var1) {
      IntHashMap$Entry[] var3 = this.slots;
      int var4 = var3.length;
      if (var4 == 1073741824) {
         this.threshold = Integer.MAX_VALUE;
      } else {
         IntHashMap$Entry[] var5 = new IntHashMap$Entry[var1];
         this.copyTo(var5);
         this.slots = var5;
         float var10001 = (float)var1;
         Objects.requireNonNull(this);
         this.threshold = (int)(var10001 * 0.75F);
      }

   }

   public void copyTo(IntHashMap$Entry[] var1) {
      IntHashMap$Entry[] var3 = this.slots;
      int var4 = var1.length;

      for(int var5 = 0; var5 < var3.length; ++var5) {
         IntHashMap$Entry var6 = var3[var5];
         if (var6 != null) {
            var3[var5] = null;

            while(true) {
               IntHashMap$Entry var7 = var6.nextEntry;
               int var8 = getSlotIndex(var6.slotHash, var4);
               var6.nextEntry = var1[var8];
               var1[var8] = var6;
               var6 = var7;
               if (var7 == null) {
                  break;
               }
            }
         }
      }

   }

   public Object removeObject(int var1) {
      IntHashMap$Entry var2 = this.removeEntry(var1);
      return var2 == null ? null : var2.valueEntry;
   }

   final IntHashMap$Entry removeEntry(int var1) {
      int var3 = computeHash(var1);
      int var4 = getSlotIndex(var3, this.slots.length);
      IntHashMap$Entry var5 = this.slots[var4];

      IntHashMap$Entry var6;
      IntHashMap$Entry var7;
      for(var6 = var5; var6 != null; var6 = var7) {
         var7 = var6.nextEntry;
         if (var6.hashEntry == var1) {
            --this.count;
            if (var5 == var6) {
               this.slots[var4] = var7;
            } else {
               var5.nextEntry = var7;
            }

            return var6;
         }

         var5 = var6;
      }

      return var6;
   }

   public void clearMap() {
      IntHashMap$Entry[] var2 = this.slots;

      for(int var3 = 0; var3 < var2.length; ++var3) {
         var2[var3] = null;
      }

      this.count = 0;
   }

   public void insert(int var1, int var2, Object var3, int var4) {
      IntHashMap$Entry var5 = this.slots[var4];
      this.slots[var4] = new IntHashMap$Entry(var1, var2, var3, var5);
      if (this.count++ >= this.threshold) {
         this.grow(2 * this.slots.length);
      }

   }
}
