package net.minecraft.world.gen.feature;

import com.google.common.base.Predicate;
import java.util.Random;
import net.minecraft.block.state.IBlockState;
import net.minecraft.block.state.pattern.BlockHelper;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenMinable extends WorldGenerator {
   public final IBlockState oreBlock;
   public final int numberOfBlocks;
   public final Predicate predicate;

   public WorldGenMinable(IBlockState var1, int var2) {
      this(var1, var2, BlockHelper.forBlock(Blocks.stone));
   }

   public WorldGenMinable(IBlockState var1, int var2, Predicate var3) {
      this.oreBlock = var1;
      this.numberOfBlocks = var2;
      this.predicate = var3;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      float var5 = var2.nextFloat() * (float)Math.PI;
      double var6 = (double)((float)(var3.getX() + 8) + MathHelper.sin(var5) * (float)this.numberOfBlocks / 8.0F);
      double var8 = (double)((float)(var3.getX() + 8) - MathHelper.sin(var5) * (float)this.numberOfBlocks / 8.0F);
      double var10 = (double)((float)(var3.getZ() + 8) + MathHelper.cos(var5) * (float)this.numberOfBlocks / 8.0F);
      double var12 = (double)((float)(var3.getZ() + 8) - MathHelper.cos(var5) * (float)this.numberOfBlocks / 8.0F);
      double var14 = (double)(var3.getY() + var2.nextInt(3) - 2);
      double var16 = (double)(var3.getY() + var2.nextInt(3) - 2);

      for(int var18 = 0; var18 < this.numberOfBlocks; ++var18) {
         float var19 = (float)var18 / (float)this.numberOfBlocks;
         double var20 = var6 + (var8 - var6) * (double)var19;
         double var22 = var14 + (var16 - var14) * (double)var19;
         double var24 = var10 + (var12 - var10) * (double)var19;
         double var26 = var2.nextDouble() * (double)this.numberOfBlocks / (double)16.0F;
         double var28 = (double)(MathHelper.sin((float)Math.PI * var19) + 1.0F) * var26 + (double)1.0F;
         double var30 = (double)(MathHelper.sin((float)Math.PI * var19) + 1.0F) * var26 + (double)1.0F;
         int var32 = MathHelper.floorDouble(var20 - var28 / (double)2.0F);
         int var33 = MathHelper.floorDouble(var22 - var30 / (double)2.0F);
         int var34 = MathHelper.floorDouble(var24 - var28 / (double)2.0F);
         int var35 = MathHelper.floorDouble(var20 + var28 / (double)2.0F);
         int var36 = MathHelper.floorDouble(var22 + var30 / (double)2.0F);
         int var37 = MathHelper.floorDouble(var24 + var28 / (double)2.0F);

         for(int var38 = var32; var38 <= var35; ++var38) {
            double var39 = ((double)var38 + (double)0.5F - var20) / (var28 / (double)2.0F);
            if (var39 * var39 < (double)1.0F) {
               for(int var41 = var33; var41 <= var36; ++var41) {
                  double var42 = ((double)var41 + (double)0.5F - var22) / (var30 / (double)2.0F);
                  if (var39 * var39 + var42 * var42 < (double)1.0F) {
                     for(int var44 = var34; var44 <= var37; ++var44) {
                        double var45 = ((double)var44 + (double)0.5F - var24) / (var28 / (double)2.0F);
                        if (var39 * var39 + var42 * var42 + var45 * var45 < (double)1.0F) {
                           BlockPos var47 = new BlockPos(var38, var41, var44);
                           if (this.predicate.apply(var1.getBlockState(var47))) {
                              var1.setBlockState(var47, this.oreBlock, 2);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return true;
   }
}
