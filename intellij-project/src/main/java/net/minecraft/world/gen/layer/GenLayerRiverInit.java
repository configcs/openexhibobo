package net.minecraft.world.gen.layer;

public class GenLayerRiverInit extends GenLayer {
   public static final long a = 552361183999726559L;

   public GenLayerRiverInit(long var1, GenLayer var3) {
      super(var1);
      this.parent = var3;
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      int[] var6 = this.parent.getInts(var1, var2, var3, var4);
      int[] var7 = IntCache.getIntCache(var3 * var4);

      for(int var8 = 0; var8 < var4; ++var8) {
         for(int var9 = 0; var9 < var3; ++var9) {
            this.initChunkSeed((long)(var9 + var1), (long)(var8 + var2));
            var7[var9 + var8 * var3] = var6[var9 + var8 * var3] > 0 ? this.nextInt((int)a) + 2 : 0;
         }
      }

      return var7;
   }
}
