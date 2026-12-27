package net.minecraft.pathfinding;

public class Path {
   public PathPoint[] pathPoints = new PathPoint[1024];
   public int count;
   public static final String a = "OW KNOWS!";

   public PathPoint addPoint(PathPoint var1) {
      if (var1.index >= 0) {
         throw new IllegalStateException("OW KNOWS!");
      } else {
         if (this.count == this.pathPoints.length) {
            PathPoint[] var2 = new PathPoint[this.count << 1];
            System.arraycopy(this.pathPoints, 0, var2, 0, this.count);
            this.pathPoints = var2;
         }

         this.pathPoints[this.count] = var1;
         var1.index = this.count;
         this.sortBack(this.count++);
         return var1;
      }
   }

   public void clearPath() {
      this.count = 0;
   }

   public PathPoint dequeue() {
      PathPoint var1 = this.pathPoints[0];
      this.pathPoints[0] = this.pathPoints[--this.count];
      this.pathPoints[this.count] = null;
      if (this.count > 0) {
         this.sortForward(0);
      }

      var1.index = -1;
      return var1;
   }

   public void changeDistance(PathPoint var1, float var2) {
      float var4 = var1.distanceToTarget;
      var1.distanceToTarget = var2;
      if (var2 < var4) {
         this.sortBack(var1.index);
      } else {
         this.sortForward(var1.index);
      }

   }

   public void sortBack(int var1) {
      PathPoint var3 = this.pathPoints[var1];

      int var4;
      for(float var5 = var3.distanceToTarget; var1 > 0; var1 = var4) {
         var4 = var1 - 1 >> 1;
         PathPoint var6 = this.pathPoints[var4];
         if (var5 >= var6.distanceToTarget) {
            break;
         }

         this.pathPoints[var1] = var6;
         var6.index = var1;
      }

      this.pathPoints[var1] = var3;
      var3.index = var1;
   }

   public void sortForward(int var1) {
      PathPoint var3 = this.pathPoints[var1];
      float var4 = var3.distanceToTarget;

      while(true) {
         int var5 = 1 + (var1 << 1);
         int var6 = var5 + 1;
         if (var5 >= this.count) {
            break;
         }

         PathPoint var7 = this.pathPoints[var5];
         float var8 = var7.distanceToTarget;
         PathPoint var9;
         float var10;
         if (var6 >= this.count) {
            var9 = null;
            var10 = Float.POSITIVE_INFINITY;
         } else {
            var9 = this.pathPoints[var6];
            var10 = var9.distanceToTarget;
         }

         if (var8 < var10) {
            if (var8 >= var4) {
               break;
            }

            this.pathPoints[var1] = var7;
            var7.index = var1;
            var1 = var5;
         } else {
            if (var10 >= var4) {
               break;
            }

            this.pathPoints[var1] = var9;
            var9.index = var1;
            var1 = var6;
         }
      }

      this.pathPoints[var1] = var3;
      var3.index = var1;
   }

   public boolean isPathEmpty() {
      return this.count == 0;
   }
}
