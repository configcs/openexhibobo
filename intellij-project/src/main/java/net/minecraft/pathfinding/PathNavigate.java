package net.minecraft.pathfinding;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkCache;
import net.minecraft.world.World;

public abstract class PathNavigate {
   public EntityLiving theEntity;
   public World worldObj;
   public PathEntity currentPath;
   public double speed;
   public final IAttributeInstance pathSearchRange;
   public int totalTicks;
   public int ticksAtLastPos;
   public Vec3 lastPosCheck = new Vec3((double)0.0F, (double)0.0F, (double)0.0F);
   public float heightRequirement = 1.0F;
   public final PathFinder pathFinder;

   public PathNavigate(EntityLiving var1, World var2) {
      this.theEntity = var1;
      this.worldObj = var2;
      this.pathSearchRange = var1.getEntityAttribute(SharedMonsterAttributes.followRange);
      this.pathFinder = this.getPathFinder();
   }

   public abstract PathFinder getPathFinder();

   public void setSpeed(double var1) {
      this.speed = var1;
   }

   public float getPathSearchRange() {
      return (float)this.pathSearchRange.getAttributeValue();
   }

   public final PathEntity getPathToXYZ(double var1, double var3, double var5) {
      return this.getPathToPos(new BlockPos(MathHelper.floorDouble(var1), (int)var3, MathHelper.floorDouble(var5)));
   }

   public PathEntity getPathToPos(BlockPos var1) {
      if (!this.canNavigate()) {
         return null;
      } else {
         float var2 = this.getPathSearchRange();
         this.worldObj.theProfiler.startSection("pathfind");
         BlockPos var3 = new BlockPos(this.theEntity);
         int var4 = (int)(var2 + 8.0F);
         ChunkCache var5 = new ChunkCache(this.worldObj, var3.add(-var4, -var4, -var4), var3.add(var4, var4, var4), 0);
         PathEntity var6 = this.pathFinder.createEntityPathTo(var5, this.theEntity, (BlockPos)var1, var2);
         this.worldObj.theProfiler.endSection();
         return var6;
      }
   }

   public boolean tryMoveToXYZ(double var1, double var3, double var5, double var7) {
      PathEntity var9 = this.getPathToXYZ((double)MathHelper.floorDouble(var1), (double)((int)var3), (double)MathHelper.floorDouble(var5));
      return this.setPath(var9, var7);
   }

   public void setHeightRequirement(float var1) {
      this.heightRequirement = var1;
   }

   public PathEntity getPathToEntityLiving(Entity var1) {
      if (!this.canNavigate()) {
         return null;
      } else {
         float var2 = this.getPathSearchRange();
         this.worldObj.theProfiler.startSection("pathfind");
         BlockPos var3 = (new BlockPos(this.theEntity)).up();
         int var4 = (int)(var2 + 16.0F);
         ChunkCache var5 = new ChunkCache(this.worldObj, var3.add(-var4, -var4, -var4), var3.add(var4, var4, var4), 0);
         PathEntity var6 = this.pathFinder.createEntityPathTo(var5, this.theEntity, (Entity)var1, var2);
         this.worldObj.theProfiler.endSection();
         return var6;
      }
   }

   public boolean tryMoveToEntityLiving(Entity var1, double var2) {
      PathEntity var4 = this.getPathToEntityLiving(var1);
      return var4 != null ? this.setPath(var4, var2) : false;
   }

   public boolean setPath(PathEntity var1, double var2) {
      if (var1 == null) {
         this.currentPath = null;
         return false;
      } else {
         if (!var1.isSamePath(this.currentPath)) {
            this.currentPath = var1;
         }

         this.removeSunnyPath();
         if (this.currentPath.getCurrentPathLength() == 0) {
            return false;
         } else {
            this.speed = var2;
            Vec3 var4 = this.getEntityPosition();
            this.ticksAtLastPos = this.totalTicks;
            this.lastPosCheck = var4;
            return true;
         }
      }
   }

   public PathEntity getPath() {
      return this.currentPath;
   }

   public void onUpdateNavigation() {
      ++this.totalTicks;
      if (!this.noPath()) {
         if (this.canNavigate()) {
            this.pathFollow();
         } else if (this.currentPath != null && this.currentPath.getCurrentPathIndex() < this.currentPath.getCurrentPathLength()) {
            Vec3 var2 = this.getEntityPosition();
            Vec3 var3 = this.currentPath.getVectorFromIndex(this.theEntity, this.currentPath.getCurrentPathIndex());
            if (var2.yCoord > var3.yCoord && !this.theEntity.onGround && MathHelper.floorDouble(var2.xCoord) == MathHelper.floorDouble(var3.xCoord) && MathHelper.floorDouble(var2.zCoord) == MathHelper.floorDouble(var3.zCoord)) {
               this.currentPath.setCurrentPathIndex(this.currentPath.getCurrentPathIndex() + 1);
            }
         }

         if (!this.noPath()) {
            Vec3 var9 = this.currentPath.getPosition(this.theEntity);
            if (var9 != null) {
               AxisAlignedBB var10 = (new AxisAlignedBB(var9.xCoord, var9.yCoord, var9.zCoord, var9.xCoord, var9.yCoord, var9.zCoord)).p((double)0.5F, (double)0.5F, (double)0.5F);
               List var4 = this.worldObj.getCollidingBoundingBoxes(this.theEntity, var10.addCoord((double)0.0F, (double)-1.0F, (double)0.0F));
               double var5 = (double)-1.0F;
               var10 = var10.offset((double)0.0F, (double)1.0F, (double)0.0F);

               for(AxisAlignedBB var8 : client.util.DecompilerRuntime.<AxisAlignedBB>asIterable(var4)) {
                  var5 = var8.X(var10, var5);
               }

               this.theEntity.getMoveHelper().setMoveTo(var9.xCoord, var9.yCoord + var5, var9.zCoord, this.speed);
            }
         }
      }

   }

   public void pathFollow() {
      Vec3 var2 = this.getEntityPosition();
      int var3 = this.currentPath.getCurrentPathLength();

      for(int var4 = this.currentPath.getCurrentPathIndex(); var4 < this.currentPath.getCurrentPathLength(); ++var4) {
         if (this.currentPath.getPathPointFromIndex(var4).yCoord != (int)var2.yCoord) {
            var3 = var4;
            break;
         }
      }

      float var9 = this.theEntity.width * this.theEntity.width * this.heightRequirement;

      for(int var5 = this.currentPath.getCurrentPathIndex(); var5 < var3; ++var5) {
         Vec3 var6 = this.currentPath.getVectorFromIndex(this.theEntity, var5);
         if (var2.b(var6) < (double)var9) {
            this.currentPath.setCurrentPathIndex(var5 + 1);
         }
      }

      int var10 = MathHelper.ceilFloat(this.theEntity.width);
      int var11 = (int)this.theEntity.height + 1;
      int var7 = var10;

      for(int var8 = var3 - 1; var8 >= this.currentPath.getCurrentPathIndex(); --var8) {
         if (this.isDirectPathBetweenPoints(var2, this.currentPath.getVectorFromIndex(this.theEntity, var8), var10, var11, var7)) {
            this.currentPath.setCurrentPathIndex(var8);
            break;
         }
      }

      this.checkForStuck(var2);
   }

   public void checkForStuck(Vec3 var1) {
      if (this.totalTicks - this.ticksAtLastPos > 100) {
         if (var1.b(this.lastPosCheck) < (double)2.25F) {
            this.clearPathEntity();
         }

         this.ticksAtLastPos = this.totalTicks;
         this.lastPosCheck = var1;
      }

   }

   public boolean noPath() {
      return this.currentPath == null || this.currentPath.isFinished();
   }

   public void clearPathEntity() {
      this.currentPath = null;
   }

   public abstract Vec3 getEntityPosition();

   public abstract boolean canNavigate();

   public boolean isInLiquid() {
      return this.theEntity.isInWater() || this.theEntity.isInLava();
   }

   public void removeSunnyPath() {
   }

   public abstract boolean isDirectPathBetweenPoints(Vec3 var1, Vec3 var2, int var3, int var4, int var5);
}
