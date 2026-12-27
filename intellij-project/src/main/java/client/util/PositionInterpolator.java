package client.util;

import net.minecraft.src.Config;
import net.minecraft.util.Vec3;

public class PositionInterpolator {
   public Vec3 vec3 = null;
   public long lastUpdateTime = System.currentTimeMillis();

   public Vec3 computeVec3(double var1, double var3, double var5) {
      if (this.vec3 == null) {
         this.vec3 = new Vec3(var1, var3, var5);
         return this.vec3;
      } else {
         long var7 = System.currentTimeMillis();
         long var9 = var7 - this.lastUpdateTime;
         if (var9 == 0L) {
            return this.vec3;
         } else {
            this.lastUpdateTime = var7;
            if (Math.abs(var1 - this.vec3.xCoord) < 0.004 && Math.abs(var3 - this.vec3.yCoord) < 0.004 && Math.abs(var5 - this.vec3.zCoord) < 0.004) {
               return this.vec3;
            } else {
               double var11 = (double)var9 * 0.001;
               var11 = Config.clamp(var11, (double)0.0F, (double)1.0F);
               double var13 = var1 - this.vec3.xCoord;
               double var15 = var3 - this.vec3.yCoord;
               double var17 = var5 - this.vec3.zCoord;
               double var19 = this.vec3.xCoord + var13 * var11;
               double var21 = this.vec3.yCoord + var15 * var11;
               double var23 = this.vec3.zCoord + var17 * var11;
               this.vec3 = new Vec3(var19, var21, var23);
               return this.vec3;
            }
         }
      }
   }
}
