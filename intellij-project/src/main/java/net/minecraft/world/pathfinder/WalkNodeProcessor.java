package net.minecraft.world.pathfinder;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.BlockFence;
import net.minecraft.block.BlockFenceGate;
import net.minecraft.block.BlockRailBase;
import net.minecraft.block.BlockWall;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.BlockPos;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

public class WalkNodeProcessor extends NodeProcessor {
   public boolean a;
   public boolean J;
   public boolean avoidsWater;
   public boolean canSwim;
   public boolean shouldAvoidWater;

   public void initProcessor(IBlockAccess var1, Entity var2) {
      super.initProcessor(var1, var2);
      this.shouldAvoidWater = this.avoidsWater;
   }

   public void postProcess() {
      super.postProcess();
      this.avoidsWater = this.shouldAvoidWater;
   }

   public PathPoint getPathPointTo(Entity var1) {
      int var3;
      if (this.canSwim && var1.isInWater()) {
         var3 = (int)var1.getEntityBoundingBox().minY;
         BlockPos$MutableBlockPos var4 = new BlockPos$MutableBlockPos(MathHelper.floorDouble(var1.posX), var3, MathHelper.floorDouble(var1.posZ));

         for(Block var5 = this.blockaccess.getBlockState(var4).getBlock(); var5 == Blocks.flowing_water || var5 == Blocks.water; var5 = this.blockaccess.getBlockState(var4).getBlock()) {
            ++var3;
            var4.set(MathHelper.floorDouble(var1.posX), var3, MathHelper.floorDouble(var1.posZ));
         }

         this.avoidsWater = false;
      } else {
         var3 = MathHelper.floorDouble(var1.getEntityBoundingBox().minY + (double)0.5F);
      }

      return this.openPoint(MathHelper.floorDouble(var1.getEntityBoundingBox().minX), var3, MathHelper.floorDouble(var1.getEntityBoundingBox().minZ));
   }

   public PathPoint getPathPointToCoords(Entity var1, double var2, double var4, double var6) {
      return this.openPoint(MathHelper.floorDouble(var2 - (double)(var1.width / 2.0F)), MathHelper.floorDouble(var4), MathHelper.floorDouble(var6 - (double)(var1.width / 2.0F)));
   }

   public int findPathOptions(PathPoint[] var1, Entity var2, PathPoint var3, PathPoint var4, float var5) {
      int var7 = 0;
      byte var8 = 0;
      if (this.getVerticalOffset(var2, var3.xCoord, var3.yCoord + 1, var3.zCoord) == 1) {
         var8 = 1;
      }

      PathPoint var9 = this.getSafePoint(var2, var3.xCoord, var3.yCoord, var3.zCoord + 1, var8);
      PathPoint var10 = this.getSafePoint(var2, var3.xCoord - 1, var3.yCoord, var3.zCoord, var8);
      PathPoint var11 = this.getSafePoint(var2, var3.xCoord + 1, var3.yCoord, var3.zCoord, var8);
      PathPoint var12 = this.getSafePoint(var2, var3.xCoord, var3.yCoord, var3.zCoord - 1, var8);
      if (var9 != null && !var9.visited && var9.distanceTo(var4) < var5) {
         var1[var7++] = var9;
      }

      if (var10 != null && !var10.visited && var10.distanceTo(var4) < var5) {
         var1[var7++] = var10;
      }

      if (var11 != null && !var11.visited && var11.distanceTo(var4) < var5) {
         var1[var7++] = var11;
      }

      if (var12 != null && !var12.visited && var12.distanceTo(var4) < var5) {
         var1[var7++] = var12;
      }

      return var7;
   }

   public PathPoint getSafePoint(Entity var1, int var2, int var3, int var4, int var5) {
      PathPoint var7 = null;
      int var8 = this.getVerticalOffset(var1, var2, var3, var4);
      if (var8 == 2) {
         return this.openPoint(var2, var3, var4);
      } else {
         if (var8 == 1) {
            var7 = this.openPoint(var2, var3, var4);
         }

         if (var7 == null && var5 > 0 && var8 != -3 && var8 != -4 && this.getVerticalOffset(var1, var2, var3 + var5, var4) == 1) {
            var7 = this.openPoint(var2, var3 + var5, var4);
            var3 += var5;
         }

         if (var7 != null) {
            int var9 = 0;

            int var10;
            for(var10 = 0; var3 > 0; var7 = this.openPoint(var2, var3, var4)) {
               var10 = this.getVerticalOffset(var1, var2, var3 - 1, var4);
               if (this.avoidsWater && var10 == -1) {
                  return null;
               }

               if (var10 != 1) {
                  break;
               }

               if (var9++ >= var1.getMaxFallHeight()) {
                  return null;
               }

               --var3;
               if (var3 <= 0) {
                  return null;
               }
            }

            if (var10 == -2) {
               return null;
            }
         }

         return var7;
      }
   }

   public int getVerticalOffset(Entity var1, int var2, int var3, int var4) {
      return C(this.blockaccess, var1, var2, var3, var4, this.p, this.s, this.Y, this.avoidsWater, this.J, this.a);
   }

   public static int C(IBlockAccess var0, Entity var1, int var2, int var3, int var4, int var5, int var6, int var7, boolean var8, boolean var9, boolean var10) {
      boolean var12 = false;
      BlockPos var13 = new BlockPos(var1);
      BlockPos$MutableBlockPos var14 = new BlockPos$MutableBlockPos();

      for(int var15 = var2; var15 < var2 + var5; ++var15) {
         for(int var16 = var3; var16 < var3 + var6; ++var16) {
            for(int var17 = var4; var17 < var4 + var7; ++var17) {
               var14.set(var15, var16, var17);
               Block var18 = var0.getBlockState(var14).getBlock();
               if (var18.getMaterial() != Material.air) {
                  if (var18 != Blocks.trapdoor && var18 != Blocks.iron_trapdoor) {
                     if (var18 != Blocks.flowing_water && var18 != Blocks.water) {
                        if (!var10 && var18 instanceof BlockDoor && var18.getMaterial() == Material.wood) {
                           return 0;
                        }
                     } else {
                        if (var8) {
                           return -1;
                        }

                        var12 = true;
                     }
                  } else {
                     var12 = true;
                  }

                  if (var1.worldObj.getBlockState(var14).getBlock() instanceof BlockRailBase) {
                     if (!(var1.worldObj.getBlockState(var13).getBlock() instanceof BlockRailBase) && !(var1.worldObj.getBlockState(var13.down()).getBlock() instanceof BlockRailBase)) {
                        return -3;
                     }
                  } else if (!var18.isPassable(var0, var14) && (!var9 || !(var18 instanceof BlockDoor) || var18.getMaterial() != Material.wood)) {
                     if (var18 instanceof BlockFence || var18 instanceof BlockFenceGate || var18 instanceof BlockWall) {
                        return -3;
                     }

                     if (var18 == Blocks.trapdoor || var18 == Blocks.iron_trapdoor) {
                        return -4;
                     }

                     Material var19 = var18.getMaterial();
                     if (var19 != Material.lava) {
                        return 0;
                     }

                     if (!var1.isInLava()) {
                        return -2;
                     }
                  }
               }
            }
         }
      }

      return var12 ? 2 : 1;
   }

   public void H(boolean var1) {
      this.a = var1;
   }

   public void e(boolean var1) {
      this.J = var1;
   }

   public void setAvoidsWater(boolean var1) {
      this.avoidsWater = var1;
   }

   public void setCanSwim(boolean var1) {
      this.canSwim = var1;
   }

   public boolean m() {
      return this.a;
   }

   public boolean getCanSwim() {
      return this.canSwim;
   }

   public boolean getAvoidsWater() {
      return this.avoidsWater;
   }
}
