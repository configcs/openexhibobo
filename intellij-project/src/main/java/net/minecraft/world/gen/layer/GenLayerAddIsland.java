package net.minecraft.world.gen.layer;

public class GenLayerAddIsland extends GenLayer {
   public GenLayerAddIsland(long var1, GenLayer var3) {
      super(var1);
      this.parent = var3;
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      int var6 = var1 - 1;
      int var7 = var2 - 1;
      int var8 = var3 + 2;
      int var9 = var4 + 2;
      int[] var10 = this.parent.getInts(var6, var7, var8, var9);
      int[] var11 = IntCache.getIntCache(var3 * var4);
      int var12 = 0;
      if (var12 < var4) {
         int var13 = 0;
         if (var13 < var3) {
            int var14 = var10[var13 + 0 + (var12 + 0) * var8];
            int var15 = var10[var13 + 2 + (var12 + 0) * var8];
            int var16 = var10[var13 + 0 + (var12 + 2) * var8];
            int var17 = var10[var13 + 2 + (var12 + 2) * var8];
            int var18 = var10[var13 + 1 + (var12 + 1) * var8];
            this.initChunkSeed((long)(var13 + var1), (long)(var12 + var2));
            if (var18 != 0 || var14 == 0 && var15 == 0 && var16 == 0 && var17 == 0) {
               if (var18 > 0 && (var14 == 0 || var15 == 0 || var16 == 0 || var17 == 0)) {
                  if (this.nextInt(5) == 0) {
                     if (var18 == 4) {
                        var11[var13 + var12 * var3] = 4;
                     }

                     var11[var13 + var12 * var3] = 0;
                  }

                  var11[var13 + var12 * var3] = var18;
               }

               var11[var13 + var12 * var3] = var18;
            }

            int var19 = 1;
            int var20 = 1;
            if (var14 != 0 && this.nextInt(var19++) == 0) {
               var20 = var14;
            }

            if (var15 != 0 && this.nextInt(var19++) == 0) {
               var20 = var15;
            }

            if (var16 != 0 && this.nextInt(var19++) == 0) {
               var20 = var16;
            }

            if (var17 != 0 && this.nextInt(var19++) == 0) {
               var20 = var17;
            }

            if (this.nextInt(3) == 0) {
               var11[var13 + var12 * var3] = var20;
            }

            if (var20 == 4) {
               var11[var13 + var12 * var3] = 4;
            }

            var11[var13 + var12 * var3] = 0;
            ++var13;
         }

         ++var12;
      }

      return var11;
   }
}
