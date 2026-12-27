package net.minecraft.world.gen.layer;

public class GenLayerZoom extends GenLayer {
   public GenLayerZoom(long var1, GenLayer var3) {
      super(var1);
      super.parent = var3;
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      int var6 = var1 >> 1;
      int var7 = var2 >> 1;
      int var8 = (var3 >> 1) + 2;
      int var9 = (var4 >> 1) + 2;
      int[] var10 = this.parent.getInts(var6, var7, var8, var9);
      int var11 = var8 - 1 << 1;
      int var12 = var9 - 1 << 1;
      int[] var13 = IntCache.getIntCache(var11 * var12);

      for(int var14 = 0; var14 < var9 - 1; ++var14) {
         int var15 = (var14 << 1) * var11;
         int var16 = 0;
         int var17 = var10[var16 + 0 + (var14 + 0) * var8];

         for(int var18 = var10[var16 + 0 + (var14 + 1) * var8]; var16 < var8 - 1; ++var16) {
            this.initChunkSeed((long)(var16 + var6 << 1), (long)(var14 + var7 << 1));
            int var19 = var10[var16 + 1 + (var14 + 0) * var8];
            int var20 = var10[var16 + 1 + (var14 + 1) * var8];
            var13[var15] = var17;
            var13[var15++ + var11] = this.q(var17, var18);
            var13[var15] = this.q(var17, var19);
            var13[var15++ + var11] = this.selectModeOrRandom(var17, var19, var18, var20);
            var17 = var19;
            var18 = var20;
         }
      }

      int[] var21 = IntCache.getIntCache(var3 * var4);

      for(int var23 = 0; var23 < var4; ++var23) {
         System.arraycopy(var13, (var23 + (var2 & 1)) * var11 + (var1 & 1), var21, var23 * var3, var3);
      }

      return var21;
   }

   public static GenLayer magnify(long var0, GenLayer var2, int var3) {
      Object var5 = var2;

      for(int var6 = 0; var6 < var3; ++var6) {
         var5 = new GenLayerZoom(var0 + (long)var6, (GenLayer)var5);
      }

      return (GenLayer)var5;
   }

   public int q(int var1, int var2) {
      int var3 = this.nextInt(2);
      return var3 == 0 ? var1 : var2;
   }
}
