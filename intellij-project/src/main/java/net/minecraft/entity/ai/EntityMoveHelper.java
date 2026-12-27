package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.util.MathHelper;

public class EntityMoveHelper {
   public EntityLiving entity;
   public double posX;
   public double posY;
   public double posZ;
   public double speed;
   public boolean update;

   public EntityMoveHelper(EntityLiving var1) {
      this.entity = var1;
      this.posX = var1.posX;
      this.posY = var1.posY;
      this.posZ = var1.posZ;
   }

   public boolean isUpdating() {
      return this.update;
   }

   public double getSpeed() {
      return this.speed;
   }

   public void setMoveTo(double var1, double var3, double var5, double var7) {
      this.posX = var1;
      this.posY = var3;
      this.posZ = var5;
      this.speed = var7;
      this.update = true;
   }

   public void onUpdateMoveHelper() {
      this.entity.setMoveForward(0.0F);
      if (this.update) {
         this.update = false;
         int var1 = MathHelper.floorDouble(this.entity.getEntityBoundingBox().minY + (double)0.5F);
         double var2 = this.posX - this.entity.posX;
         double var4 = this.posZ - this.entity.posZ;
         double var6 = this.posY - (double)var1;
         double var8 = var2 * var2 + var6 * var6 + var4 * var4;
         if (var8 >= (double)2.5000003E-7F) {
            float var10 = (float)(MathHelper.atan2(var4, var2) * (double)180.0F / Math.PI) - 90.0F;
            this.entity.rotationYaw = this.limitAngle(this.entity.rotationYaw, var10, 30.0F);
            this.entity.setAIMoveSpeed((float)(this.speed * this.entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()));
            if (var6 > (double)0.0F && var2 * var2 + var4 * var4 < (double)1.0F) {
               this.entity.getJumpHelper().setJumping();
            }
         }
      }

   }

   public float limitAngle(float var1, float var2, float var3) {
      float var5 = MathHelper.wrapAngleTo180_float(var2 - var1);
      if (var5 > var3) {
         var5 = var3;
      }

      if (var5 < -var3) {
         var5 = -var3;
      }

      float var6 = var1 + var5;
      if (var6 < 0.0F) {
         var6 += 360.0F;
      } else if (var6 > 360.0F) {
         var6 -= 360.0F;
      }

      return var6;
   }

   public double getX() {
      return this.posX;
   }

   public double getY() {
      return this.posY;
   }

   public double getZ() {
      return this.posZ;
   }
}
