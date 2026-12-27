package net.minecraft.world.gen;

import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

public class MapGenRavine extends MapGenBase {
   public float[] p = new float[1024];

   public void S(long var1, int var3, int var4, ChunkPrimer var5, double var6, double var8, double var10, float var12, float var13, float var14, int var15, int var16, double var17) {
      Random var20 = new Random(var1);
      double var21 = (double)(var3 * 16 + 8);
      double var23 = (double)(var4 * 16 + 8);
      float var25 = 0.0F;
      float var26 = 0.0F;
      if (var16 <= 0) {
         int var27 = this.range * 16 - 16;
         var16 = var27 - var20.nextInt(var27 / 4);
      }

      boolean var65 = false;
      if (var15 == -1) {
         var15 = var16 / 2;
         var65 = true;
      }

      float var28 = 1.0F;

      for(int var29 = 0; var29 < 256; ++var29) {
         if (var29 == 0 || var20.nextInt(3) == 0) {
            var28 = 1.0F + var20.nextFloat() * var20.nextFloat() * 1.0F;
         }

         this.p[var29] = var28 * var28;
      }

      for(; var15 < var16; ++var15) {
         double var66 = (double)1.5F + (double)(MathHelper.sin((float)var15 * (float)Math.PI / (float)var16) * var12 * 1.0F);
         double var31 = var66 * var17;
         var66 *= (double)var20.nextFloat() * (double)0.25F + (double)0.75F;
         var31 *= (double)var20.nextFloat() * (double)0.25F + (double)0.75F;
         float var33 = MathHelper.cos(var14);
         float var34 = MathHelper.sin(var14);
         var6 += (double)(MathHelper.cos(var13) * var33);
         var8 += (double)var34;
         var10 += (double)(MathHelper.sin(var13) * var33);
         var14 *= 0.7F;
         var14 += var26 * 0.05F;
         var13 += var25 * 0.05F;
         var26 *= 0.8F;
         var25 *= 0.5F;
         var26 += (var20.nextFloat() - var20.nextFloat()) * var20.nextFloat() * 2.0F;
         var25 += (var20.nextFloat() - var20.nextFloat()) * var20.nextFloat() * 4.0F;
         if (var65 || var20.nextInt(4) != 0) {
            double var35 = var6 - var21;
            double var37 = var10 - var23;
            double var39 = (double)(var16 - var15);
            double var41 = (double)(var12 + 2.0F + 16.0F);
            if (var35 * var35 + var37 * var37 - var39 * var39 > var41 * var41) {
               return;
            }

            if (var6 >= var21 - (double)16.0F - var66 * (double)2.0F && var10 >= var23 - (double)16.0F - var66 * (double)2.0F && var6 <= var21 + (double)16.0F + var66 * (double)2.0F && var10 <= var23 + (double)16.0F + var66 * (double)2.0F) {
               int var43 = MathHelper.floorDouble(var6 - var66) - var3 * 16 - 1;
               int var44 = MathHelper.floorDouble(var6 + var66) - var3 * 16 + 1;
               int var45 = MathHelper.floorDouble(var8 - var31) - 1;
               int var46 = MathHelper.floorDouble(var8 + var31) + 1;
               int var47 = MathHelper.floorDouble(var10 - var66) - var4 * 16 - 1;
               int var48 = MathHelper.floorDouble(var10 + var66) - var4 * 16 + 1;
               if (var43 < 0) {
                  var43 = 0;
               }

               if (var44 > 16) {
                  var44 = 16;
               }

               if (var45 < 1) {
                  var45 = 1;
               }

               if (var46 > 248) {
                  var46 = 248;
               }

               if (var47 < 0) {
                  var47 = 0;
               }

               if (var48 > 16) {
                  var48 = 16;
               }

               boolean var49 = false;

               for(int var50 = var43; !var49 && var50 < var44; ++var50) {
                  for(int var51 = var47; !var49 && var51 < var48; ++var51) {
                     for(int var52 = var46 + 1; !var49 && var52 >= var45 - 1; --var52) {
                        if (var52 >= 0 && var52 < 256) {
                           IBlockState var53 = var5.getBlockState(var50, var52, var51);
                           if (var53.getBlock() == Blocks.flowing_water || var53.getBlock() == Blocks.water) {
                              var49 = true;
                           }

                           if (var52 != var45 - 1 && var50 != var43 && var50 != var44 - 1 && var51 != var47 && var51 != var48 - 1) {
                              var52 = var45;
                           }
                        }
                     }
                  }
               }

               if (!var49) {
                  BlockPos$MutableBlockPos var69 = new BlockPos$MutableBlockPos();

                  for(int var70 = var43; var70 < var44; ++var70) {
                     double var71 = ((double)(var70 + var3 * 16) + (double)0.5F - var6) / var66;

                     for(int var54 = var47; var54 < var48; ++var54) {
                        double var55 = ((double)(var54 + var4 * 16) + (double)0.5F - var10) / var66;
                        boolean var57 = false;
                        if (var71 * var71 + var55 * var55 < (double)1.0F) {
                           for(int var58 = var46; var58 > var45; --var58) {
                              double var59 = ((double)(var58 - 1) + (double)0.5F - var8) / var31;
                              if ((var71 * var71 + var55 * var55) * (double)this.p[var58 - 1] + var59 * var59 / (double)6.0F < (double)1.0F) {
                                 IBlockState var61 = var5.getBlockState(var70, var58, var54);
                                 if (var61.getBlock() == Blocks.grass) {
                                    var57 = true;
                                 }

                                 if (var61.getBlock() == Blocks.stone || var61.getBlock() == Blocks.dirt || var61.getBlock() == Blocks.grass) {
                                    if (var58 - 1 < 10) {
                                       var5.setBlockState(var70, var58, var54, Blocks.flowing_lava.getDefaultState());
                                    } else {
                                       var5.setBlockState(var70, var58, var54, Blocks.air.getDefaultState());
                                       if (var57 && var5.getBlockState(var70, var58 - 1, var54).getBlock() == Blocks.dirt) {
                                          var69.set(var70 + var3 * 16, 0, var54 + var4 * 16);
                                          var5.setBlockState(var70, var58 - 1, var54, this.worldObj.getBiomeGenForCoords(var69).topBlock);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (var65) {
                     break;
                  }
               }
            }
         }
      }

   }

   public void recursiveGenerate(World var1, int var2, int var3, int var4, int var5, ChunkPrimer var6) {
      if (this.rand.nextInt(50) == 0) {
         double var8 = (double)(var2 * 16 + this.rand.nextInt(16));
         double var10 = (double)(this.rand.nextInt(this.rand.nextInt(40) + 8) + 20);
         double var12 = (double)(var3 * 16 + this.rand.nextInt(16));
         byte var14 = 1;

         for(int var15 = 0; var15 < var14; ++var15) {
            float var16 = this.rand.nextFloat() * (float)Math.PI * 2.0F;
            float var17 = (this.rand.nextFloat() - 0.5F) * 2.0F / 8.0F;
            float var18 = (this.rand.nextFloat() * 2.0F + this.rand.nextFloat()) * 2.0F;
            this.S(this.rand.nextLong(), var4, var5, var6, var8, var10, var12, var18, var16, var17, 0, 0, (double)3.0F);
         }
      }

   }
}
