package net.minecraft.world.pathfinder;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.util.BlockPos$MutableBlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;

public class SwimNodeProcessor extends NodeProcessor {
   public void initProcessor(IBlockAccess var1, Entity var2) {
      super.initProcessor(var1, var2);
   }

   public void postProcess() {
      super.postProcess();
   }

   public PathPoint getPathPointTo(Entity var1) {
      return this.openPoint(MathHelper.floorDouble(var1.getEntityBoundingBox().minX), MathHelper.floorDouble(var1.getEntityBoundingBox().minY + (double)0.5F), MathHelper.floorDouble(var1.getEntityBoundingBox().minZ));
   }

   public PathPoint getPathPointToCoords(Entity var1, double var2, double var4, double var6) {
      return this.openPoint(MathHelper.floorDouble(var2 - (double)(var1.width / 2.0F)), MathHelper.floorDouble(var4 + (double)0.5F), MathHelper.floorDouble(var6 - (double)(var1.width / 2.0F)));
   }

   public int findPathOptions(PathPoint[] var1, Entity var2, PathPoint var3, PathPoint var4, float var5) {
      int var7 = 0;

      for(EnumFacing var11 : EnumFacing.values()) {
         PathPoint var12 = this.getSafePoint(var2, var3.xCoord + var11.G(), var3.yCoord + var11.W(), var3.zCoord + var11.m());
         if (var12 != null && !var12.visited && var12.distanceTo(var4) < var5) {
            var1[var7++] = var12;
         }
      }

      return var7;
   }

   public PathPoint getSafePoint(Entity var1, int var2, int var3, int var4) {
      int var5 = this.N(var1, var2, var3, var4);
      return var5 == -1 ? this.openPoint(var2, var3, var4) : null;
   }

   public int N(Entity var1, int var2, int var3, int var4) {
      BlockPos$MutableBlockPos var6 = new BlockPos$MutableBlockPos();

      for(int var7 = var2; var7 < var2 + this.p; ++var7) {
         for(int var8 = var3; var8 < var3 + this.s; ++var8) {
            for(int var9 = var4; var9 < var4 + this.Y; ++var9) {
               Block var10 = this.blockaccess.getBlockState(var6.set(var7, var8, var9)).getBlock();
               if (var10.getMaterial() != Material.water) {
                  return 0;
               }
            }
         }
      }

      return -1;
   }
}
