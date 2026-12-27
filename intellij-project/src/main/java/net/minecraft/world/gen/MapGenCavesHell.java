package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

public class MapGenCavesHell extends MapGenBase {
   public void Y(long var1, int var3, int var4, ChunkPrimer var5, double var6, double var8, double var10) {
      this.E(var1, var3, var4, var5, var6, var8, var10, 1.0F + this.rand.nextFloat() * 6.0F, 0.0F, 0.0F, -1, -1, (double)0.5F);
   }

   public void E(long var1, int var3, int var4, ChunkPrimer var5, double var6, double var8, double var10, float var12, float var13, float var14, int var15, int var16, double var17) {
      double var20 = (double)(var3 * 16 + 8);
      double var22 = (double)(var4 * 16 + 8);
      float var24 = 0.0F;
      float var25 = 0.0F;
      Random var26 = new Random(var1);
      if (var16 <= 0) {
         int var27 = this.range * 16 - 16;
         var16 = var27 - var26.nextInt(var27 / 4);
      }

      boolean var64 = false;
      if (var15 == -1) {
         var15 = var16 / 2;
         var64 = true;
      }

      int var28 = var26.nextInt(var16 / 2) + var16 / 4;

      for(boolean var29 = var26.nextInt(6) == 0; var15 < var16; ++var15) {
         double var30 = (double)1.5F + (double)(MathHelper.sin((float)var15 * (float)Math.PI / (float)var16) * var12 * 1.0F);
         double var32 = var30 * var17;
         float var34 = MathHelper.cos(var14);
         float var35 = MathHelper.sin(var14);
         var6 += (double)(MathHelper.cos(var13) * var34);
         var8 += (double)var35;
         var10 += (double)(MathHelper.sin(var13) * var34);
         if (var29) {
            var14 *= 0.92F;
         } else {
            var14 *= 0.7F;
         }

         var14 += var25 * 0.1F;
         var13 += var24 * 0.1F;
         var25 *= 0.9F;
         var24 *= 0.75F;
         var25 += (var26.nextFloat() - var26.nextFloat()) * var26.nextFloat() * 2.0F;
         var24 += (var26.nextFloat() - var26.nextFloat()) * var26.nextFloat() * 4.0F;
         if (!var64 && var15 == var28 && var12 > 1.0F) {
            this.E(var26.nextLong(), var3, var4, var5, var6, var8, var10, var26.nextFloat() * 0.5F + 0.5F, var13 - ((float)Math.PI / 2F), var14 / 3.0F, var15, var16, (double)1.0F);
            this.E(var26.nextLong(), var3, var4, var5, var6, var8, var10, var26.nextFloat() * 0.5F + 0.5F, var13 + ((float)Math.PI / 2F), var14 / 3.0F, var15, var16, (double)1.0F);
            return;
         }

         if (var64 || var26.nextInt(4) != 0) {
            double var36 = var6 - var20;
            double var38 = var10 - var22;
            double var40 = (double)(var16 - var15);
            double var42 = (double)(var12 + 2.0F + 16.0F);
            if (var36 * var36 + var38 * var38 - var40 * var40 > var42 * var42) {
               return;
            }

            if (var6 >= var20 - (double)16.0F - var30 * (double)2.0F && var10 >= var22 - (double)16.0F - var30 * (double)2.0F && var6 <= var20 + (double)16.0F + var30 * (double)2.0F && var10 <= var22 + (double)16.0F + var30 * (double)2.0F) {
               int var44 = MathHelper.floorDouble(var6 - var30) - var3 * 16 - 1;
               int var45 = MathHelper.floorDouble(var6 + var30) - var3 * 16 + 1;
               int var46 = MathHelper.floorDouble(var8 - var32) - 1;
               int var47 = MathHelper.floorDouble(var8 + var32) + 1;
               int var48 = MathHelper.floorDouble(var10 - var30) - var4 * 16 - 1;
               int var49 = MathHelper.floorDouble(var10 + var30) - var4 * 16 + 1;
               if (var44 < 0) {
                  var44 = 0;
               }

               if (var45 > 16) {
                  var45 = 16;
               }

               if (var46 < 1) {
                  var46 = 1;
               }

               if (var47 > 120) {
                  var47 = 120;
               }

               if (var48 < 0) {
                  var48 = 0;
               }

               if (var49 > 16) {
                  var49 = 16;
               }

               boolean var50 = false;

               for(int var51 = var44; !var50 && var51 < var45; ++var51) {
                  for(int var52 = var48; !var50 && var52 < var49; ++var52) {
                     for(int var53 = var47 + 1; !var50 && var53 >= var46 - 1; --var53) {
                        if (var53 >= 0 && var53 < 128) {
                           IBlockState var54 = var5.getBlockState(var51, var53, var52);
                           if (var54.getBlock() == Blocks.flowing_lava || var54.getBlock() == Blocks.lava) {
                              var50 = true;
                           }

                           if (var53 != var46 - 1 && var51 != var44 && var51 != var45 - 1 && var52 != var48 && var52 != var49 - 1) {
                              var53 = var46;
                           }
                        }
                     }
                  }
               }

               if (!var50) {
                  for(int var65 = var44; var65 < var45; ++var65) {
                     double var66 = ((double)(var65 + var3 * 16) + (double)0.5F - var6) / var30;

                     for(int var67 = var48; var67 < var49; ++var67) {
                        double var55 = ((double)(var67 + var4 * 16) + (double)0.5F - var10) / var30;

                        for(int var57 = var47; var57 > var46; --var57) {
                           double var58 = ((double)(var57 - 1) + (double)0.5F - var8) / var32;
                           if (var58 > -0.7 && var66 * var66 + var58 * var58 + var55 * var55 < (double)1.0F) {
                              IBlockState var60 = var5.getBlockState(var65, var57, var67);
                              if (var60.getBlock() == Blocks.netherrack || var60.getBlock() == Blocks.dirt || var60.getBlock() == Blocks.grass) {
                                 var5.setBlockState(var65, var57, var67, Blocks.air.getDefaultState());
                              }
                           }
                        }
                     }
                  }

                  if (var64) {
                     break;
                  }
               }
            }
         }
      }

   }

   public void recursiveGenerate(World var1, int var2, int var3, int var4, int var5, ChunkPrimer var6) {
      int var8 = this.rand.nextInt(this.rand.nextInt(this.rand.nextInt(10) + 1) + 1);
      if (this.rand.nextInt(5) != 0) {
         var8 = 0;
      }

      for(int var9 = 0; var9 < var8; ++var9) {
         double var10 = (double)(var2 * 16 + this.rand.nextInt(16));
         double var12 = (double)this.rand.nextInt(128);
         double var14 = (double)(var3 * 16 + this.rand.nextInt(16));
         int var16 = 1;
         if (this.rand.nextInt(4) == 0) {
            this.Y(this.rand.nextLong(), var4, var5, var6, var10, var12, var14);
            var16 += this.rand.nextInt(4);
         }

         for(int var17 = 0; var17 < var16; ++var17) {
            float var18 = this.rand.nextFloat() * (float)Math.PI * 2.0F;
            float var19 = (this.rand.nextFloat() - 0.5F) * 2.0F / 8.0F;
            float var20 = this.rand.nextFloat() * 2.0F + this.rand.nextFloat();
            this.E(this.rand.nextLong(), var4, var5, var6, var10, var12, var14, var20 * 2.0F, var18, var19, 0, 0, (double)0.5F);
         }
      }

   }
}
