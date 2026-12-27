package net.minecraft.util;

public class LongHashMap {
   public transient LongHashMap$Entry[] hashArray = new LongHashMap$Entry[4096];
   public transient int numHashElements;
   public int mask;
   public int capacity = 3072;
   public final float percentUseable = 0.75F;
   public transient volatile int modCount;

   public LongHashMap() {
      this.mask = this.hashArray.length - 1;
   }

   public static int getHashedKey(long var0) {
      return (int)(var0 ^ var0 >>> 27);
   }

   public static int hash(int var0) {
      var0 = var0 ^ var0 >>> 20 ^ var0 >>> 12;
      return var0 ^ var0 >>> 7 ^ var0 >>> 4;
   }

   public static int getHashIndex(int var0, int var1) {
      return var0 & var1;
   }

   public int getNumHashElements() {
      return this.numHashElements;
   }

   public Object getValueByKey(long var1) {
      int var4 = getHashedKey(var1);

      for(LongHashMap$Entry var5 = this.hashArray[getHashIndex(var4, this.mask)]; var5 != null; var5 = var5.nextEntry) {
         if (var5.key == var1) {
            return var5.value;
         }
      }

      return null;
   }

   public boolean containsItem(long var1) {
      return this.getEntry(var1) != null;
   }

   final LongHashMap$Entry getEntry(long var1) {
      int var4 = getHashedKey(var1);

      for(LongHashMap$Entry var5 = this.hashArray[getHashIndex(var4, this.mask)]; var5 != null; var5 = var5.nextEntry) {
         if (var5.key == var1) {
            return var5;
         }
      }

      return null;
   }

   public void add(long var1, Object var3) {
      int var5 = getHashedKey(var1);
      int var6 = getHashIndex(var5, this.mask);

      for(LongHashMap$Entry var7 = this.hashArray[var6]; var7 != null; var7 = var7.nextEntry) {
         if (var7.key == var1) {
            var7.value = var3;
            return;
         }
      }

      ++this.modCount;
      this.createKey(var5, var1, var3, var6);
   }

   public void resizeTable(int var1) {
      LongHashMap$Entry[] var3 = this.hashArray;
      int var4 = var3.length;
      if (var4 == 1073741824) {
         this.capacity = Integer.MAX_VALUE;
      } else {
         LongHashMap$Entry[] var5 = new LongHashMap$Entry[var1];
         this.copyHashTableTo(var5);
         this.hashArray = var5;
         this.mask = this.hashArray.length - 1;
         float var6 = (float)var1;
         this.getClass();
         this.capacity = (int)(var6 * 0.75F);
      }

   }

   public void copyHashTableTo(LongHashMap$Entry[] var1) {
      LongHashMap$Entry[] var3 = this.hashArray;
      int var4 = var1.length;

      for(int var5 = 0; var5 < var3.length; ++var5) {
         LongHashMap$Entry var6 = var3[var5];
         if (var6 != null) {
            var3[var5] = null;

            while(true) {
               LongHashMap$Entry var7 = var6.nextEntry;
               int var8 = getHashIndex(var6.hash, var4 - 1);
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

   public Object remove(long var1) {
      LongHashMap$Entry var3 = this.removeKey(var1);
      return var3 == null ? null : var3.value;
   }

   final LongHashMap$Entry removeKey(long var1) {
      int var4 = getHashedKey(var1);
      int var5 = getHashIndex(var4, this.mask);
      LongHashMap$Entry var6 = this.hashArray[var5];

      LongHashMap$Entry var7;
      LongHashMap$Entry var8;
      for(var7 = var6; var7 != null; var7 = var8) {
         var8 = var7.nextEntry;
         if (var7.key == var1) {
            ++this.modCount;
            --this.numHashElements;
            if (var6 == var7) {
               this.hashArray[var5] = var8;
            } else {
               var6.nextEntry = var8;
            }

            return var7;
         }

         var6 = var7;
      }

      return var7;
   }

   public void createKey(int var1, long var2, Object var4, int var5) {
      LongHashMap$Entry var6 = this.hashArray[var5];
      this.hashArray[var5] = new LongHashMap$Entry(var1, var2, var4, var6);
      if (this.numHashElements++ >= this.capacity) {
         this.resizeTable(2 * this.hashArray.length);
      }

   }

   public double D() {
      int var2 = 0;

      for(int var3 = 0; var3 < this.hashArray.length; ++var3) {
         if (this.hashArray[var3] != null) {
            ++var2;
         }
      }

      return (double)1.0F * (double)var2 / (double)this.numHashElements;
   }
}
