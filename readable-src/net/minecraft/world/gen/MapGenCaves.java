package net.minecraft.world.gen;

import com.google.common.base.Objects;
import java.util.Random;
import net.minecraft.block.BlockSand;
import net.minecraft.block.BlockSand$EnumType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkPrimer;

public class MapGenCaves extends MapGenBase {
   public void I(long var1, int var3, int var4, ChunkPrimer var5, double var6, double var8, double var10) {
      this.U(var1, var3, var4, var5, var6, var8, var10, 1.0F + this.rand.nextFloat() * 6.0F, 0.0F, 0.0F, -1, -1, (double)0.5F);
   }

   public void U(long var1, int var3, int var4, ChunkPrimer var5, double var6, double var8, double var10, float var12, float var13, float var14, int var15, int var16, double var17) {
      double var20 = (double)(var3 * 16 + 8);
      double var22 = (double)(var4 * 16 + 8);
      float var24 = 0.0F;
      float var25 = 0.0F;
      Random var26 = new Random(var1);
      if (var16 <= 0) {
         int var27 = this.range * 16 - 16;
         var16 = var27 - var26.nextInt(var27 / 4);
      }

      boolean var67 = false;
      if (var15 == -1) {
         var15 = var16 / 2;
         var67 = true;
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
         if (!var67 && var15 == var28 && var12 > 1.0F && var16 > 0) {
            this.U(var26.nextLong(), var3, var4, var5, var6, var8, var10, var26.nextFloat() * 0.5F + 0.5F, var13 - ((float)Math.PI / 2F), var14 / 3.0F, var15, var16, (double)1.0F);
            this.U(var26.nextLong(), var3, var4, var5, var6, var8, var10, var26.nextFloat() * 0.5F + 0.5F, var13 + ((float)Math.PI / 2F), var14 / 3.0F, var15, var16, (double)1.0F);
            return;
         }

         if (var67 || var26.nextInt(4) != 0) {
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

               if (var47 > 248) {
                  var47 = 248;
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
                        if (var53 >= 0 && var53 < 256) {
                           IBlockState var54 = var5.getBlockState(var51, var53, var52);
                           if (var54.getBlock() == Blocks.flowing_water || var54.getBlock() == Blocks.water) {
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
                  BlockPos$MutableBlockPos var68 = new BlockPos$MutableBlockPos();

                  for(int var69 = var44; var69 < var45; ++var69) {
                     double var70 = ((double)(var69 + var3 * 16) + (double)0.5F - var6) / var30;

                     for(int var55 = var48; var55 < var49; ++var55) {
                        double var56 = ((double)(var55 + var4 * 16) + (double)0.5F - var10) / var30;
                        boolean var58 = false;
                        if (var70 * var70 + var56 * var56 < (double)1.0F) {
                           for(int var59 = var47; var59 > var46; --var59) {
                              double var60 = ((double)(var59 - 1) + (double)0.5F - var8) / var32;
                              if (var60 > -0.7 && var70 * var70 + var60 * var60 + var56 * var56 < (double)1.0F) {
                                 IBlockState var62 = var5.getBlockState(var69, var59, var55);
                                 IBlockState var63 = (IBlockState)Objects.firstNonNull(var5.getBlockState(var69, var59 + 1, var55), Blocks.air.getDefaultState());
                                 if (var62.getBlock() == Blocks.grass || var62.getBlock() == Blocks.mycelium) {
                                    var58 = true;
                                 }

                                 if (this.G(var62, var63)) {
                                    if (var59 - 1 < 10) {
                                       var5.setBlockState(var69, var59, var55, Blocks.lava.getDefaultState());
                                    } else {
                                       var5.setBlockState(var69, var59, var55, Blocks.air.getDefaultState());
                                       if (var63.getBlock() == Blocks.sand) {
                                          var5.setBlockState(var69, var59 + 1, var55, var63.getValue(BlockSand.VARIANT) == BlockSand$EnumType.RED_SAND ? Blocks.red_sandstone.getDefaultState() : Blocks.sandstone.getDefaultState());
                                       }

                                       if (var58 && var5.getBlockState(var69, var59 - 1, var55).getBlock() == Blocks.dirt) {
                                          var68.set(var69 + var3 * 16, 0, var55 + var4 * 16);
                                          var5.setBlockState(var69, var59 - 1, var55, this.worldObj.getBiomeGenForCoords(var68).topBlock.getBlock().getDefaultState());
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }

                  if (var67) {
                     break;
                  }
               }
            }
         }
      }

   }

   public boolean G(IBlockState var1, IBlockState var2) {
      return var1.getBlock() == Blocks.stone ? true : (var1.getBlock() == Blocks.dirt ? true : (var1.getBlock() == Blocks.grass ? true : (var1.getBlock() == Blocks.hardened_clay ? true : (var1.getBlock() == Blocks.stained_hardened_clay ? true : (var1.getBlock() == Blocks.sandstone ? true : (var1.getBlock() == Blocks.red_sandstone ? true : (var1.getBlock() == Blocks.mycelium ? true : (var1.getBlock() == Blocks.snow_layer ? true : (var1.getBlock() == Blocks.sand || var1.getBlock() == Blocks.gravel) && var2.getBlock().getMaterial() != Material.water))))))));
   }

   public void recursiveGenerate(World var1, int var2, int var3, int var4, int var5, ChunkPrimer var6) {
      int var8 = this.rand.nextInt(this.rand.nextInt(this.rand.nextInt(15) + 1) + 1);
      if (this.rand.nextInt(7) != 0) {
         var8 = 0;
      }

      for(int var9 = 0; var9 < var8; ++var9) {
         double var10 = (double)(var2 * 16 + this.rand.nextInt(16));
         double var12 = (double)this.rand.nextInt(this.rand.nextInt(120) + 8);
         double var14 = (double)(var3 * 16 + this.rand.nextInt(16));
         int var16 = 1;
         if (this.rand.nextInt(4) == 0) {
            this.I(this.rand.nextLong(), var4, var5, var6, var10, var12, var14);
            var16 += this.rand.nextInt(4);
         }

         for(int var17 = 0; var17 < var16; ++var17) {
            float var18 = this.rand.nextFloat() * (float)Math.PI * 2.0F;
            float var19 = (this.rand.nextFloat() - 0.5F) * 2.0F / 8.0F;
            float var20 = this.rand.nextFloat() * 2.0F + this.rand.nextFloat();
            if (this.rand.nextInt(10) == 0) {
               var20 *= this.rand.nextFloat() * this.rand.nextFloat() * 3.0F + 1.0F;
            }

            this.U(this.rand.nextLong(), var4, var5, var6, var10, var12, var14, var20, var18, var19, 0, 0, (double)1.0F);
         }
      }

   }
}
