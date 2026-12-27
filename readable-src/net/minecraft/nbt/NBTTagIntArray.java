package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import java.util.Arrays;

public class NBTTagIntArray extends NBTBase {
   public int[] intArray;
   public static final long a = 192L;

   NBTTagIntArray() {
   }

   public NBTTagIntArray(int[] var1) {
      this.intArray = var1;
   }

   void write(DataOutput var1) throws IOException {
      var1.writeInt(this.intArray.length);

      for(int var3 = 0; var3 < this.intArray.length; ++var3) {
         var1.writeInt(this.intArray[var3]);
      }

   }

   void read(DataInput var1, int var2, NBTSizeTracker var3) throws IOException {
      var3.read(a);
      int var5 = var1.readInt();
      var3.read((long)(32 * var5));
      this.intArray = new int[var5];

      for(int var6 = 0; var6 < var5; ++var6) {
         this.intArray[var6] = var1.readInt();
      }

   }

   public byte getId() {
      return 11;
   }

   public String toString() {
      String var2 = "[";

      for(int var6 : this.intArray) {
         var2 = var2 + var6 + ",";
      }

      return var2 + "]";
   }

   public NBTBase copy() {
      int[] var1 = new int[this.intArray.length];
      System.arraycopy(this.intArray, 0, var1, 0, this.intArray.length);
      return new NBTTagIntArray(var1);
   }

   public boolean equals(Object var1) {
      return super.equals(var1) ? Arrays.equals(this.intArray, ((NBTTagIntArray)var1).intArray) : false;
   }

   public int hashCode() {
      return super.hashCode() ^ Arrays.hashCode(this.intArray);
   }

   public int[] getIntArray() {
      return this.intArray;
   }
}
