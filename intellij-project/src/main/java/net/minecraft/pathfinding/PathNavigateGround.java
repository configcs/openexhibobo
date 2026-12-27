package net.minecraft.pathfinding;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.pathfinder.WalkNodeProcessor;

public class PathNavigateGround extends PathNavigate {
   public WalkNodeProcessor nodeProcessor;
   public boolean shouldAvoidSun;

   public PathNavigateGround(EntityLiving var1, World var2) {
      super(var1, var2);
   }

   public PathFinder getPathFinder() {
      this.nodeProcessor = new WalkNodeProcessor();
      this.nodeProcessor.H(true);
      return new PathFinder(this.nodeProcessor);
   }

   public boolean canNavigate() {
      return this.theEntity.onGround || this.getCanSwim() && this.isInLiquid() || this.theEntity.isRiding() && this.theEntity instanceof EntityZombie && this.theEntity.ridingEntity instanceof EntityChicken;
   }

   public Vec3 getEntityPosition() {
      return new Vec3(this.theEntity.posX, (double)this.getPathablePosY(), this.theEntity.posZ);
   }

   public int getPathablePosY() {
      if (this.theEntity.isInWater() && this.getCanSwim()) {
         int var1 = (int)this.theEntity.getEntityBoundingBox().minY;
         Block var2 = this.worldObj.getBlockState(new BlockPos(MathHelper.floorDouble(this.theEntity.posX), var1, MathHelper.floorDouble(this.theEntity.posZ))).getBlock();
         int var3 = 0;

         while(var2 == Blocks.flowing_water || var2 == Blocks.water) {
            ++var1;
            var2 = this.worldObj.getBlockState(new BlockPos(MathHelper.floorDouble(this.theEntity.posX), var1, MathHelper.floorDouble(this.theEntity.posZ))).getBlock();
            ++var3;
            if (var3 > 16) {
               return (int)this.theEntity.getEntityBoundingBox().minY;
            }
         }

         return var1;
      } else {
         return (int)(this.theEntity.getEntityBoundingBox().minY + (double)0.5F);
      }
   }

   public void removeSunnyPath() {
      super.removeSunnyPath();
      if (this.shouldAvoidSun) {
         if (this.worldObj.canSeeSky(new BlockPos(MathHelper.floorDouble(this.theEntity.posX), (int)(this.theEntity.getEntityBoundingBox().minY + (double)0.5F), MathHelper.floorDouble(this.theEntity.posZ)))) {
            return;
         }

         for(int var2 = 0; var2 < this.currentPath.getCurrentPathLength(); ++var2) {
            PathPoint var3 = this.currentPath.getPathPointFromIndex(var2);
            if (this.worldObj.canSeeSky(new BlockPos(var3.xCoord, var3.yCoord, var3.zCoord))) {
               this.currentPath.setCurrentPathLength(var2 - 1);
               return;
            }
         }
      }

   }

   public boolean isDirectPathBetweenPoints(Vec3 var1, Vec3 var2, int var3, int var4, int var5) {
      int var7 = MathHelper.floorDouble(var1.xCoord);
      int var8 = MathHelper.floorDouble(var1.zCoord);
      double var9 = var2.xCoord - var1.xCoord;
      double var11 = var2.zCoord - var1.zCoord;
      double var13 = var9 * var9 + var11 * var11;
      if (var13 < 1.0E-8) {
         return false;
      } else {
         double var15 = (double)1.0F / Math.sqrt(var13);
         var9 *= var15;
         var11 *= var15;
         var3 += 2;
         var5 += 2;
         if (!this.isSafeToStandAt(var7, (int)var1.yCoord, var8, var3, var4, var5, var1, var9, var11)) {
            return false;
         } else {
            var3 -= 2;
            var5 -= 2;
            double var17 = (double)1.0F / Math.abs(var9);
            double var19 = (double)1.0F / Math.abs(var11);
            double var21 = (double)(var7 * 1) - var1.xCoord;
            double var23 = (double)(var8 * 1) - var1.zCoord;
            if (var9 >= (double)0.0F) {
               ++var21;
            }

            if (var11 >= (double)0.0F) {
               ++var23;
            }

            var21 /= var9;
            var23 /= var11;
            int var25 = var9 < (double)0.0F ? -1 : 1;
            int var26 = var11 < (double)0.0F ? -1 : 1;
            int var27 = MathHelper.floorDouble(var2.xCoord);
            int var28 = MathHelper.floorDouble(var2.zCoord);
            int var29 = var27 - var7;
            int var30 = var28 - var8;

            while(var29 * var25 > 0 || var30 * var26 > 0) {
               if (var21 < var23) {
                  var21 += var17;
                  var7 += var25;
                  var29 = var27 - var7;
               } else {
                  var23 += var19;
                  var8 += var26;
                  var30 = var28 - var8;
               }

               if (!this.isSafeToStandAt(var7, (int)var1.yCoord, var8, var3, var4, var5, var1, var9, var11)) {
                  return false;
               }
            }

            return true;
         }
      }
   }

   public boolean isSafeToStandAt(int var1, int var2, int var3, int var4, int var5, int var6, Vec3 var7, double var8, double var10) {
      int var13 = var1 - var4 / 2;
      int var14 = var3 - var6 / 2;
      if (!this.isPositionClear(var13, var2, var14, var4, var5, var6, var7, var8, var10)) {
         return false;
      } else {
         for(int var15 = var13; var15 < var13 + var4; ++var15) {
            for(int var16 = var14; var16 < var14 + var6; ++var16) {
               double var17 = (double)var15 + (double)0.5F - var7.xCoord;
               double var19 = (double)var16 + (double)0.5F - var7.zCoord;
               if (var17 * var8 + var19 * var10 >= (double)0.0F) {
                  Block var21 = this.worldObj.getBlockState(new BlockPos(var15, var2 - 1, var16)).getBlock();
                  Material var22 = var21.getMaterial();
                  if (var22 == Material.air) {
                     return false;
                  }

                  if (var22 == Material.water && !this.theEntity.isInWater()) {
                     return false;
                  }

                  if (var22 == Material.lava) {
                     return false;
                  }
               }
            }
         }

         return true;
      }
   }

   public boolean isPositionClear(int var1, int var2, int var3, int var4, int var5, int var6, Vec3 var7, double var8, double var10) {
      for(BlockPos var14 : client.util.DecompilerRuntime.<BlockPos>asIterable(BlockPos.getAllInBox(new BlockPos(var1, var2, var3), new BlockPos(var1 + var4 - 1, var2 + var5 - 1, var3 + var6 - 1)))) {
         double var15 = (double)var14.getX() + (double)0.5F - var7.xCoord;
         double var17 = (double)var14.getZ() + (double)0.5F - var7.zCoord;
         if (var15 * var8 + var17 * var10 >= (double)0.0F) {
            Block var19 = this.worldObj.getBlockState(var14).getBlock();
            if (!var19.isPassable(this.worldObj, var14)) {
               return false;
            }
         }
      }

      return true;
   }

   public void setAvoidsWater(boolean var1) {
      this.nodeProcessor.setAvoidsWater(var1);
   }

   public boolean getAvoidsWater() {
      return this.nodeProcessor.getAvoidsWater();
   }

   public void p(boolean var1) {
      this.nodeProcessor.e(var1);
   }

   public void M(boolean var1) {
      this.nodeProcessor.H(var1);
   }

   public boolean O() {
      return this.nodeProcessor.m();
   }

   public void setCanSwim(boolean var1) {
      this.nodeProcessor.setCanSwim(var1);
   }

   public boolean getCanSwim() {
      return this.nodeProcessor.getCanSwim();
   }

   public void setAvoidSun(boolean var1) {
      this.shouldAvoidSun = var1;
   }
}
