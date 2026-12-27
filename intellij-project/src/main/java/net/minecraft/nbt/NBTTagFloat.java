package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;
import net.minecraft.util.MathHelper;

public class NBTTagFloat extends NBTBase$NBTPrimitive {
   public float data;
   public static final long a = 6157618698728308735L;
   public static final long b = 96L;

   NBTTagFloat() {
   }

   public NBTTagFloat(float var1) {
      this.data = var1;
   }

   void write(DataOutput var1) throws IOException {
      var1.writeFloat(this.data);
   }

   void read(DataInput var1, int var2, NBTSizeTracker var3) throws IOException {
      var3.read(b);
      this.data = var1.readFloat();
   }

   public byte getId() {
      return 5;
   }

   public String toString() {
      return this.data + "f";
   }

   public NBTBase copy() {
      return new NBTTagFloat(this.data);
   }

   public boolean equals(Object var1) {
      if (super.equals(var1)) {
         NBTTagFloat var2 = (NBTTagFloat)var1;
         return this.data == var2.data;
      } else {
         return false;
      }
   }

   public int hashCode() {
      return super.hashCode() ^ Float.floatToIntBits(this.data);
   }

   public long getLong() {
      return (long)this.data;
   }

   public int getInt() {
      return MathHelper.floorFloat(this.data);
   }

   public short getShort() {
      return (short)(MathHelper.floorFloat(this.data) & (int)a);
   }

   public byte getByte() {
      return (byte)(MathHelper.floorFloat(this.data) & 255);
   }

   public double getDouble() {
      return (double)this.data;
   }

   public float getFloat() {
      return this.data;
   }
}
