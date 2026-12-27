package net.minecraft.world.gen.layer;

public class GenLayerVoronoiZoom extends GenLayer {
   public GenLayerVoronoiZoom(long var1, GenLayer var3) {
      super(var1);
      super.parent = var3;
   }

   public int[] getInts(int var1, int var2, int var3, int var4) {
      var1 -= 2;
      var2 -= 2;
      int var6 = var1 >> 2;
      int var7 = var2 >> 2;
      int var8 = (var3 >> 2) + 2;
      int var9 = (var4 >> 2) + 2;
      int[] var10 = this.parent.getInts(var6, var7, var8, var9);
      int var11 = var8 - 1 << 2;
      int var12 = var9 - 1 << 2;
      int[] var13 = IntCache.getIntCache(var11 * var12);

      for(int var14 = 0; var14 < var9 - 1; ++var14) {
         int var15 = 0;
         int var16 = var10[var15 + 0 + (var14 + 0) * var8];

         for(int var17 = var10[var15 + 0 + (var14 + 1) * var8]; var15 < var8 - 1; ++var15) {
            double var18 = 3.6;
            this.initChunkSeed((long)(var15 + var6 << 2), (long)(var14 + var7 << 2));
            double var20 = ((double)this.nextInt(1024) / (double)1024.0F - (double)0.5F) * 3.6;
            double var22 = ((double)this.nextInt(1024) / (double)1024.0F - (double)0.5F) * 3.6;
            this.initChunkSeed((long)(var15 + var6 + 1 << 2), (long)(var14 + var7 << 2));
            double var24 = ((double)this.nextInt(1024) / (double)1024.0F - (double)0.5F) * 3.6 + (double)4.0F;
            double var26 = ((double)this.nextInt(1024) / (double)1024.0F - (double)0.5F) * 3.6;
            this.initChunkSeed((long)(var15 + var6 << 2), (long)(var14 + var7 + 1 << 2));
            double var28 = ((double)this.nextInt(1024) / (double)1024.0F - (double)0.5F) * 3.6;
            double var30 = ((double)this.nextInt(1024) / (double)1024.0F - (double)0.5F) * 3.6 + (double)4.0F;
            this.initChunkSeed((long)(var15 + var6 + 1 << 2), (long)(var14 + var7 + 1 << 2));
            double var32 = ((double)this.nextInt(1024) / (double)1024.0F - (double)0.5F) * 3.6 + (double)4.0F;
            double var34 = ((double)this.nextInt(1024) / (double)1024.0F - (double)0.5F) * 3.6 + (double)4.0F;
            int var36 = var10[var15 + 1 + (var14 + 0) * var8] & 255;
            int var37 = var10[var15 + 1 + (var14 + 1) * var8] & 255;

            for(int var38 = 0; var38 < 4; ++var38) {
               int var39 = ((var14 << 2) + var38) * var11 + (var15 << 2);

               for(int var40 = 0; var40 < 4; ++var40) {
                  double var41 = ((double)var38 - var22) * ((double)var38 - var22) + ((double)var40 - var20) * ((double)var40 - var20);
                  double var43 = ((double)var38 - var26) * ((double)var38 - var26) + ((double)var40 - var24) * ((double)var40 - var24);
                  double var45 = ((double)var38 - var30) * ((double)var38 - var30) + ((double)var40 - var28) * ((double)var40 - var28);
                  double var47 = ((double)var38 - var34) * ((double)var38 - var34) + ((double)var40 - var32) * ((double)var40 - var32);
                  if (var41 < var43 && var41 < var45 && var41 < var47) {
                     var13[var39++] = var16;
                  } else if (var43 < var41 && var43 < var45 && var43 < var47) {
                     var13[var39++] = var36;
                  } else if (var45 < var41 && var45 < var43 && var45 < var47) {
                     var13[var39++] = var17;
                  } else {
                     var13[var39++] = var37;
                  }
               }
            }

            var16 = var36;
            var17 = var37;
         }
      }

      int[] var51 = IntCache.getIntCache(var3 * var4);

      for(int var52 = 0; var52 < var4; ++var52) {
         System.arraycopy(var13, (var52 + (var2 & 3)) * var11 + (var1 & 3), var51, var52 * var3, var3);
      }

      return var51;
   }
}
