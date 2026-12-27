package net.minecraft.entity.ai;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.MathHelper;

public class EntityLookHelper {
   public EntityLiving entity;
   public float deltaLookYaw;
   public float deltaLookPitch;
   public boolean isLooking;
   public double posX;
   public double posY;
   public double posZ;

   public EntityLookHelper(EntityLiving var1) {
      this.entity = var1;
   }

   public void setLookPositionWithEntity(Entity var1, float var2, float var3) {
      this.posX = var1.posX;
      if (var1 instanceof EntityLivingBase) {
         this.posY = var1.posY + (double)var1.getEyeHeight();
      } else {
         this.posY = (var1.getEntityBoundingBox().minY + var1.getEntityBoundingBox().maxY) / (double)2.0F;
      }

      this.posZ = var1.posZ;
      this.deltaLookYaw = var2;
      this.deltaLookPitch = var3;
      this.isLooking = true;
   }

   public void setLookPosition(double var1, double var3, double var5, float var7, float var8) {
      this.posX = var1;
      this.posY = var3;
      this.posZ = var5;
      this.deltaLookYaw = var7;
      this.deltaLookPitch = var8;
      this.isLooking = true;
   }

   public void onUpdateLook() {
      this.entity.rotationPitch = 0.0F;
      if (this.isLooking) {
         this.isLooking = false;
         double var2 = this.posX - this.entity.posX;
         double var4 = this.posY - (this.entity.posY + (double)this.entity.getEyeHeight());
         double var6 = this.posZ - this.entity.posZ;
         double var8 = (double)MathHelper.sqrt_double(var2 * var2 + var6 * var6);
         float var10 = (float)(MathHelper.atan2(var6, var2) * (double)180.0F / Math.PI) - 90.0F;
         float var11 = (float)(-(MathHelper.atan2(var4, var8) * (double)180.0F / Math.PI));
         this.entity.rotationPitch = this.updateRotation(this.entity.rotationPitch, var11, this.deltaLookPitch);
         this.entity.rotationYawHead = this.updateRotation(this.entity.rotationYawHead, var10, this.deltaLookYaw);
      } else {
         this.entity.rotationYawHead = this.updateRotation(this.entity.rotationYawHead, this.entity.renderYawOffset, 10.0F);
      }

      float var12 = MathHelper.wrapAngleTo180_float(this.entity.rotationYawHead - this.entity.renderYawOffset);
      if (!this.entity.getNavigator().noPath()) {
         if (var12 < -75.0F) {
            this.entity.rotationYawHead = this.entity.renderYawOffset - 75.0F;
         }

         if (var12 > 75.0F) {
            this.entity.rotationYawHead = this.entity.renderYawOffset + 75.0F;
         }
      }

   }

   public float updateRotation(float var1, float var2, float var3) {
      float var4 = MathHelper.wrapAngleTo180_float(var2 - var1);
      if (var4 > var3) {
         var4 = var3;
      }

      if (var4 < -var3) {
         var4 = -var3;
      }

      return var1 + var4;
   }

   public boolean getIsLooking() {
      return this.isLooking;
   }

   public double getLookPosX() {
      return this.posX;
   }

   public double getLookPosY() {
      return this.posY;
   }

   public double getLookPosZ() {
      return this.posZ;
   }
}
