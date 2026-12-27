package net.minecraft.nbt;

import java.io.DataInput;
import java.io.DataOutput;
import java.io.IOException;

public class NBTTagEnd extends NBTBase {
   public static final String a = "END";
   public static final long b = 64L;

   void read(DataInput var1, int var2, NBTSizeTracker var3) throws IOException {
      var3.read(b);
   }

   void write(DataOutput var1) throws IOException {
   }

   public byte getId() {
      return 0;
   }

   public String toString() {
      return "END";
   }

   public NBTBase copy() {
      return new NBTTagEnd();
   }
}
