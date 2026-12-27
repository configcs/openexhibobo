package net.minecraft.world.gen.feature;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLeaves;
import net.minecraft.block.BlockLog;
import net.minecraft.block.BlockLog$EnumAxis;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class WorldGenBigTree extends WorldGenAbstractTree {
   public Random rand;
   public World world;
   public BlockPos basePos;
   int heightLimit;
   int height;
   double heightAttenuation;
   double branchSlope;
   double scaleWidth;
   double leafDensity;
   int trunkSize;
   int heightLimitLimit;
   int leafDistanceLimit;
   List V;

   public WorldGenBigTree(boolean var1) {
      super(var1);
      this.basePos = BlockPos.ORIGIN;
      this.heightAttenuation = 0.618;
      this.branchSlope = 0.381;
      this.scaleWidth = (double)1.0F;
      this.leafDensity = (double)1.0F;
      this.trunkSize = 1;
      this.heightLimitLimit = 12;
      this.leafDistanceLimit = 4;
   }

   void generateLeafNodeList() {
      this.height = (int)((double)this.heightLimit * this.heightAttenuation);
      if (this.height >= this.heightLimit) {
         this.height = this.heightLimit - 1;
      }

      int var2 = (int)(1.382 + Math.pow(this.leafDensity * (double)this.heightLimit / (double)13.0F, (double)2.0F));
      if (var2 < 1) {
         var2 = 1;
      }

      int var3 = this.basePos.getY() + this.height;
      int var4 = this.heightLimit - this.leafDistanceLimit;
      this.V = Lists.newArrayList();
      this.V.add(new WorldGenBigTree$FoliageCoordinates(this.basePos.up(var4), var3));

      for(; var4 >= 0; --var4) {
         float var5 = this.layerSize(var4);
         if (var5 >= 0.0F) {
            for(int var6 = 0; var6 < var2; ++var6) {
               double var7 = this.scaleWidth * (double)var5 * ((double)this.rand.nextFloat() + 0.328);
               double var9 = (double)(this.rand.nextFloat() * 2.0F) * Math.PI;
               double var11 = var7 * Math.sin(var9) + (double)0.5F;
               double var13 = var7 * Math.cos(var9) + (double)0.5F;
               BlockPos var15 = this.basePos.add(var11, (double)(var4 - 1), var13);
               BlockPos var16 = var15.up(this.leafDistanceLimit);
               if (this.checkBlockLine(var15, var16) == -1) {
                  int var17 = this.basePos.getX() - var15.getX();
                  int var18 = this.basePos.getZ() - var15.getZ();
                  double var19 = (double)var15.getY() - Math.sqrt((double)(var17 * var17 + var18 * var18)) * this.branchSlope;
                  int var21 = var19 > (double)var3 ? var3 : (int)var19;
                  BlockPos var22 = new BlockPos(this.basePos.getX(), var21, this.basePos.getZ());
                  if (this.checkBlockLine(var22, var15) == -1) {
                     this.V.add(new WorldGenBigTree$FoliageCoordinates(var15, var22.getY()));
                  }
               }
            }
         }
      }

   }

   void A(BlockPos var1, float var2, IBlockState var3) {
      int var5 = (int)((double)var2 + 0.618);

      for(int var6 = -var5; var6 <= var5; ++var6) {
         for(int var7 = -var5; var7 <= var5; ++var7) {
            if (Math.pow((double)Math.abs(var6) + (double)0.5F, (double)2.0F) + Math.pow((double)Math.abs(var7) + (double)0.5F, (double)2.0F) <= (double)(var2 * var2)) {
               BlockPos var8 = var1.add(var6, 0, var7);
               Material var9 = this.world.getBlockState(var8).getBlock().getMaterial();
               if (var9 == Material.air || var9 == Material.leaves) {
                  this.setBlockAndNotifyAdequately(this.world, var8, var3);
               }
            }
         }
      }

   }

   float layerSize(int var1) {
      if ((float)var1 < (float)this.heightLimit * 0.3F) {
         return -1.0F;
      } else {
         float var3 = (float)this.heightLimit / 2.0F;
         float var4 = var3 - (float)var1;
         float var5 = MathHelper.sqrt_float(var3 * var3 - var4 * var4);
         if (var4 == 0.0F) {
            var5 = var3;
         } else if (Math.abs(var4) >= var3) {
            return 0.0F;
         }

         return var5 * 0.5F;
      }
   }

   float leafSize(int var1) {
      return var1 >= 0 && var1 < this.leafDistanceLimit ? (var1 != 0 && var1 != this.leafDistanceLimit - 1 ? 3.0F : 2.0F) : -1.0F;
   }

   void generateLeafNode(BlockPos var1) {
      for(int var3 = 0; var3 < this.leafDistanceLimit; ++var3) {
         this.A(var1.up(var3), this.leafSize(var3), Blocks.leaves.getDefaultState().withProperty(BlockLeaves.CHECK_DECAY, false));
      }

   }

   void b(BlockPos var1, BlockPos var2, Block var3) {
      BlockPos var5 = var2.add(-var1.getX(), -var1.getY(), -var1.getZ());
      int var6 = this.getGreatestDistance(var5);
      float var7 = (float)var5.getX() / (float)var6;
      float var8 = (float)var5.getY() / (float)var6;
      float var9 = (float)var5.getZ() / (float)var6;

      for(int var10 = 0; var10 <= var6; ++var10) {
         BlockPos var11 = var1.add((double)(0.5F + (float)var10 * var7), (double)(0.5F + (float)var10 * var8), (double)(0.5F + (float)var10 * var9));
         BlockLog$EnumAxis var12 = this.g(var1, var11);
         this.setBlockAndNotifyAdequately(this.world, var11, var3.getDefaultState().withProperty(BlockLog.LOG_AXIS, var12));
      }

   }

   public int getGreatestDistance(BlockPos var1) {
      int var2 = MathHelper.abs_int(var1.getX());
      int var3 = MathHelper.abs_int(var1.getY());
      int var4 = MathHelper.abs_int(var1.getZ());
      return var4 > var2 && var4 > var3 ? var4 : (var3 > var2 ? var3 : var2);
   }

   public BlockLog$EnumAxis g(BlockPos var1, BlockPos var2) {
      BlockLog$EnumAxis var4 = BlockLog$EnumAxis.Y;
      int var5 = Math.abs(var2.getX() - var1.getX());
      int var6 = Math.abs(var2.getZ() - var1.getZ());
      int var7 = Math.max(var5, var6);
      if (var7 > 0) {
         if (var5 == var7) {
            var4 = BlockLog$EnumAxis.X;
         } else if (var6 == var7) {
            var4 = BlockLog$EnumAxis.Z;
         }
      }

      return var4;
   }

   void generateLeaves() {
      for(WorldGenBigTree$FoliageCoordinates var3 : client.util.DecompilerRuntime.<WorldGenBigTree$FoliageCoordinates>asIterable(this.V)) {
         this.generateLeafNode(var3);
      }

   }

   boolean leafNodeNeedsBase(int var1) {
      return (double)var1 >= (double)this.heightLimit * 0.2;
   }

   void generateTrunk() {
      BlockPos var1 = this.basePos;
      BlockPos var2 = this.basePos.up(this.height);
      Block var3 = Blocks.log;
      this.b(var1, var2, var3);
      if (this.trunkSize == 2) {
         this.b(var1.east(), var2.east(), var3);
         this.b(var1.east().south(), var2.east().south(), var3);
         this.b(var1.south(), var2.south(), var3);
      }

   }

   void generateLeafNodeBases() {
      for(WorldGenBigTree$FoliageCoordinates var3 : client.util.DecompilerRuntime.<WorldGenBigTree$FoliageCoordinates>asIterable(this.V)) {
         int var4 = var3.a();
         BlockPos var5 = new BlockPos(this.basePos.getX(), var4, this.basePos.getZ());
         if (!var5.equals(var3) && this.leafNodeNeedsBase(var4 - this.basePos.getY())) {
            this.b(var5, var3, Blocks.log);
         }
      }

   }

   int checkBlockLine(BlockPos var1, BlockPos var2) {
      BlockPos var4 = var2.add(-var1.getX(), -var1.getY(), -var1.getZ());
      int var5 = this.getGreatestDistance(var4);
      float var6 = (float)var4.getX() / (float)var5;
      float var7 = (float)var4.getY() / (float)var5;
      float var8 = (float)var4.getZ() / (float)var5;
      if (var5 == 0) {
         return -1;
      } else {
         for(int var9 = 0; var9 <= var5; ++var9) {
            BlockPos var10 = var1.add((double)(0.5F + (float)var9 * var6), (double)(0.5F + (float)var9 * var7), (double)(0.5F + (float)var9 * var8));
            if (!this.G(this.world.getBlockState(var10).getBlock())) {
               return var9;
            }
         }

         return -1;
      }
   }

   public void I() {
      this.leafDistanceLimit = 5;
   }

   public boolean generate(World var1, Random var2, BlockPos var3) {
      this.world = var1;
      this.basePos = var3;
      this.rand = new Random(var2.nextLong());
      if (this.heightLimit == 0) {
         this.heightLimit = 5 + this.rand.nextInt(this.heightLimitLimit);
      }

      if (!this.validTreeLocation()) {
         return false;
      } else {
         this.generateLeafNodeList();
         this.generateLeaves();
         this.generateTrunk();
         this.generateLeafNodeBases();
         return true;
      }
   }

   public boolean validTreeLocation() {
      Block var1 = this.world.getBlockState(this.basePos.down()).getBlock();
      if (var1 != Blocks.dirt && var1 != Blocks.grass && var1 != Blocks.farmland) {
         return false;
      } else {
         int var2 = this.checkBlockLine(this.basePos, this.basePos.up(this.heightLimit - 1));
         if (var2 == -1) {
            return true;
         } else if (var2 < 6) {
            return false;
         } else {
            this.heightLimit = var2;
            return true;
         }
      }
   }
}
