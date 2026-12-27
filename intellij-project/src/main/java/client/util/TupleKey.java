package client.util;

import net.minecraft.src.Config;

public class TupleKey {
   public final Object[] objArray;
   public int cachedHash;
   public static final long HASH_SEED = -7078859973647663097L;

   public TupleKey(Object[] var1) {
      this.cachedHash = 0;
      this.objArray = var1.clone();
   }

   public TupleKey(Object var1, Object var2) {
      this(new Object[]{var1, var2});
   }

   public TupleKey(Object var1, Object var2, Object var3) {
      this(new Object[]{var1, var2, var3});
   }

   public int hashCode() {
      if (this.cachedHash == 0) {
         this.cachedHash = (int)HASH_SEED;
         int var2 = 0;
         if (var2 < this.objArray.length) {
            Object var3 = this.objArray[var2];
            if (var3 != null) {
               this.cachedHash = 31 * this.cachedHash + var3.hashCode();
            }

            ++var2;
         }
      }

      return this.cachedHash;
   }

   public boolean equals(Object var1) {
      if (var1 == null) {
         return false;
      } else if (var1 == this) {
         return true;
      } else if (!(var1 instanceof TupleKey)) {
         return false;
      } else {
         TupleKey var3 = (TupleKey)var1;
         Object[] var4 = var3.getObjArray_2();
         if (var4.length != this.objArray.length) {
            return false;
         } else {
            int var5 = 0;
            if (var5 < this.objArray.length) {
               if (!objectsEqual(this.objArray[var5], var4[var5])) {
                  return false;
               }

               ++var5;
            }

            return true;
         }
      }
   }

   public static boolean objectsEqual(Object var0, Object var1) {
      return var0 == var1 || var0 != null && var1 != null && var0.equals(var1);
   }

   public Object[] getObjArray_2() {
      return this.objArray;
   }

   public Object[] getObjArray() {
      return this.objArray.clone();
   }

   public String toString() {
      return "[" + Config.join(this.objArray) + "]";
   }
}
