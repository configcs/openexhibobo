package net.minecraft.nbt;

public class NBTSizeTracker {
   public static final NBTSizeTracker INFINITE = new NBTSizeTracker$1(0L);
   public final long max;
   public long read;
   public static final long b = 8L;

   public NBTSizeTracker(long var1) {
      this.max = var1;
   }

   public void read(long var1) {
      this.read += var1 / b;
      if (this.read > this.max) {
         long var3 = this.max;
         long var5 = this.read;
         throw new RuntimeException("Tried to read NBT tag that was too big; tried to allocate: " + var5 + "bytes where max allowed: " + var3);
      }
   }
}
