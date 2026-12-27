package net.minecraft.world.gen.layer;

public class GenLayerEdge extends GenLayer {
   public final GenLayerEdge$Mode f;

   public GenLayerEdge(long var1, GenLayer var3, GenLayerEdge$Mode var4) {
      super(var1);
      this.parent = var3;
      this.f = var4;
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      switch (this.f.ordinal()) {
         case 0:
         default:
            return this.l(var1, var2, var3, var4);
         case 1:
            return this.J(var1, var2, var3, var4);
         case 2:
            return this.getIntsSpecial(var1, var2, var3, var4);
      }
   }

   public int[] l(int var1, int var2, int var3, int var4) {
      int var6 = var1 - 1;
      int var7 = var2 - 1;
      int var8 = 1 + var3 + 1;
      int var9 = 1 + var4 + 1;
      int[] var10 = this.parent.getInts(var6, var7, var8, var9);
      int[] var11 = IntCache.getIntCache(var3 * var4);

      for(int var12 = 0; var12 < var4; ++var12) {
         for(int var13 = 0; var13 < var3; ++var13) {
            this.initChunkSeed((long)(var13 + var1), (long)(var12 + var2));
            int var14 = var10[var13 + 1 + (var12 + 1) * var8];
            if (var14 == 1) {
               int var15 = var10[var13 + 1 + (var12 + 1 - 1) * var8];
               int var16 = var10[var13 + 1 + 1 + (var12 + 1) * var8];
               int var17 = var10[var13 + 1 - 1 + (var12 + 1) * var8];
               int var18 = var10[var13 + 1 + (var12 + 1 + 1) * var8];
               boolean var19 = var15 == 3 || var16 == 3 || var17 == 3 || var18 == 3;
               boolean var20 = var15 == 4 || var16 == 4 || var17 == 4 || var18 == 4;
               if (var19 || var20) {
                  var14 = 2;
               }
            }

            var11[var13 + var12 * var3] = var14;
         }
      }

      return var11;
   }

   public int[] J(int var1, int var2, int var3, int var4) {
      int var6 = var1 - 1;
      int var7 = var2 - 1;
      int var8 = 1 + var3 + 1;
      int var9 = 1 + var4 + 1;
      int[] var10 = this.parent.getInts(var6, var7, var8, var9);
      int[] var11 = IntCache.getIntCache(var3 * var4);

      for(int var12 = 0; var12 < var4; ++var12) {
         for(int var13 = 0; var13 < var3; ++var13) {
            int var14 = var10[var13 + 1 + (var12 + 1) * var8];
            if (var14 == 4) {
               int var15 = var10[var13 + 1 + (var12 + 1 - 1) * var8];
               int var16 = var10[var13 + 1 + 1 + (var12 + 1) * var8];
               int var17 = var10[var13 + 1 - 1 + (var12 + 1) * var8];
               int var18 = var10[var13 + 1 + (var12 + 1 + 1) * var8];
               boolean var19 = var15 == 2 || var16 == 2 || var17 == 2 || var18 == 2;
               boolean var20 = var15 == 1 || var16 == 1 || var17 == 1 || var18 == 1;
               if (var20 || var19) {
                  var14 = 3;
               }
            }

            var11[var13 + var12 * var3] = var14;
         }
      }

      return var11;
   }

   public int[] getIntsSpecial(int var1, int var2, int var3, int var4) {
      int[] var6 = this.parent.getInts(var1, var2, var3, var4);
      int[] var7 = IntCache.getIntCache(var3 * var4);

      for(int var8 = 0; var8 < var4; ++var8) {
         for(int var9 = 0; var9 < var3; ++var9) {
            this.initChunkSeed((long)(var9 + var1), (long)(var8 + var2));
            int var10 = var6[var9 + var8 * var3];
            if (var10 != 0 && this.nextInt(13) == 0) {
               var10 |= 1 + this.nextInt(15) << 8 & 3840;
            }

            var7[var9 + var8 * var3] = var10;
         }
      }

      return var7;
   }
}
