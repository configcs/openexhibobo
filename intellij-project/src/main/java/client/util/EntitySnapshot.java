package client.util;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;

public class EntitySnapshot {
   public final EntityLivingBase entityLivingBase;
   public final AxisAlignedBB boundingBox;
   public final double x;
   public final double y;
   public final double z;

   public EntitySnapshot(EntityLivingBase var1) {
      this.entityLivingBase = var1;
      double var2 = (double)var1.getCollisionBorderSize();
      this.boundingBox = var1.getEntityBoundingBox().p(var2, var2, var2);
      this.x = var1.posX;
      this.y = var1.posY;
      this.z = var1.posZ;
   }

   public EntityLivingBase getEntityLivingBase() {
      return this.entityLivingBase;
   }

   public AxisAlignedBB getBoundingBox() {
      return this.boundingBox;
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
}
