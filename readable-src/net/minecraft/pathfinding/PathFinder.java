package net.minecraft.pathfinding;

import net.minecraft.entity.Entity;
import net.minecraft.util.BlockPos;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.pathfinder.NodeProcessor;

public class PathFinder {
   public Path path = new Path();
   public PathPoint[] pathOptions = new PathPoint[32];
   public NodeProcessor nodeProcessor;

   public PathFinder(NodeProcessor var1) {
      this.nodeProcessor = var1;
   }

   public PathEntity createEntityPathTo(IBlockAccess var1, Entity var2, Entity var3, float var4) {
      return this.createEntityPathTo(var1, var2, var3.posX, var3.getEntityBoundingBox().minY, var3.posZ, var4);
   }

   public PathEntity createEntityPathTo(IBlockAccess var1, Entity var2, BlockPos var3, float var4) {
      return this.createEntityPathTo(var1, var2, (double)((float)var3.getX() + 0.5F), (double)((float)var3.getY() + 0.5F), (double)((float)var3.getZ() + 0.5F), var4);
   }

   public PathEntity createEntityPathTo(IBlockAccess var1, Entity var2, double var3, double var5, double var7, float var9) {
      this.path.clearPath();
      this.nodeProcessor.initProcessor(var1, var2);
      PathPoint var10 = this.nodeProcessor.getPathPointTo(var2);
      PathPoint var11 = this.nodeProcessor.getPathPointToCoords(var2, var3, var5, var7);
      PathEntity var12 = this.addToPath(var2, var10, var11, var9);
      this.nodeProcessor.postProcess();
      return var12;
   }

   public PathEntity addToPath(Entity var1, PathPoint var2, PathPoint var3, float var4) {
      var2.totalPathDistance = 0.0F;
      var2.distanceToNext = var2.A(var3);
      var2.distanceToTarget = var2.distanceToNext;
      this.path.clearPath();
      this.path.addPoint(var2);
      PathPoint var6 = var2;

      while(!this.path.isPathEmpty()) {
         PathPoint var7 = this.path.dequeue();
         if (var7.equals(var3)) {
            return this.createEntityPath(var2, var3);
         }

         if (var7.A(var3) < var6.A(var3)) {
            var6 = var7;
         }

         var7.visited = true;
         int var8 = this.nodeProcessor.findPathOptions(this.pathOptions, var1, var7, var3, var4);

         for(int var9 = 0; var9 < var8; ++var9) {
            PathPoint var10 = this.pathOptions[var9];
            float var11 = var7.totalPathDistance + var7.A(var10);
            if (var11 < var4 * 2.0F && (!var10.isAssigned() || var11 < var10.totalPathDistance)) {
               var10.previous = var7;
               var10.totalPathDistance = var11;
               var10.distanceToNext = var10.A(var3);
               if (var10.isAssigned()) {
                  this.path.changeDistance(var10, var10.totalPathDistance + var10.distanceToNext);
               } else {
                  var10.distanceToTarget = var10.totalPathDistance + var10.distanceToNext;
                  this.path.addPoint(var10);
               }
            }
         }
      }

      if (var6 == var2) {
         return null;
      } else {
         return this.createEntityPath(var2, var6);
      }
   }

   public PathEntity createEntityPath(PathPoint var1, PathPoint var2) {
      int var4 = 1;

      for(PathPoint var5 = var2; var5.previous != null; var5 = var5.previous) {
         ++var4;
      }

      PathPoint[] var8 = new PathPoint[var4];
      PathPoint var6 = var2;
      --var4;

      for(var8[var4] = var2; var6.previous != null; var8[var4] = var6) {
         var6 = var6.previous;
         --var4;
      }

      return new PathEntity(var8);
   }
}
