package net.minecraft.pathfinding;

import net.minecraft.entity.EntityLiving;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition$MovingObjectType;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.pathfinder.SwimNodeProcessor;

public class PathNavigateSwimmer extends PathNavigate {
   public PathNavigateSwimmer(EntityLiving var1, World var2) {
      super(var1, var2);
   }

   public PathFinder getPathFinder() {
      return new PathFinder(new SwimNodeProcessor());
   }

   public boolean canNavigate() {
      return this.isInLiquid();
   }

   public Vec3 getEntityPosition() {
      return new Vec3(this.theEntity.posX, this.theEntity.posY + (double)this.theEntity.height * (double)0.5F, this.theEntity.posZ);
   }

   public void pathFollow() {
      Vec3 var2 = this.getEntityPosition();
      float var3 = this.theEntity.width * this.theEntity.width;
      byte var4 = 6;
      if (var2.b(this.currentPath.getVectorFromIndex(this.theEntity, this.currentPath.getCurrentPathIndex())) < (double)var3) {
         this.currentPath.incrementPathIndex();
      }

      for(int var5 = Math.min(this.currentPath.getCurrentPathIndex() + var4, this.currentPath.getCurrentPathLength() - 1); var5 > this.currentPath.getCurrentPathIndex(); --var5) {
         Vec3 var6 = this.currentPath.getVectorFromIndex(this.theEntity, var5);
         if (var6.b(var2) <= (double)36.0F && this.isDirectPathBetweenPoints(var2, var6, 0, 0, 0)) {
            this.currentPath.setCurrentPathIndex(var5);
            break;
         }
      }

      this.checkForStuck(var2);
   }

   public void removeSunnyPath() {
      super.removeSunnyPath();
   }

   public boolean isDirectPathBetweenPoints(Vec3 var1, Vec3 var2, int var3, int var4, int var5) {
      MovingObjectPosition var6 = this.worldObj.rayTraceBlocks(var1, new Vec3(var2.xCoord, var2.yCoord + (double)this.theEntity.height * (double)0.5F, var2.zCoord), false, true, false);
      return var6 == null || var6.typeOfHit == MovingObjectPosition$MovingObjectType.MISS;
   }
}
