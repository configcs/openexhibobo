package client.util;

import net.minecraft.entity.Entity;

public class PositionRotation {
   public final double x;
   public final double y;
   public final double z;
   public final float yaw;
   public final float pitch;

   public PositionRotation(double var1, double var3, double var5, float var7, float var8) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
      this.yaw = var7;
      this.pitch = var8;
   }

   public PositionRotation(Entity var1) {
      this.x = var1.posX;
      this.y = var1.posY;
      this.z = var1.posZ;
      this.yaw = var1.rotationYaw;
      this.pitch = var1.rotationPitch;
   }

   public double getVal() {
      return this.x;
   }

   public double getVal_2() {
      return this.y;
   }

   public double getVal_3() {
      return this.z;
   }

   public float getAmount() {
      return this.yaw;
   }

   public float getAmount_2() {
      return this.pitch;
   }
}
