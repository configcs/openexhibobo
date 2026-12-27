package net.minecraft.entity.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityLookHelper;
import net.minecraft.entity.ai.EntityMoveHelper;
import net.minecraft.util.MathHelper;

public class EntityGuardian$GuardianMoveHelper extends EntityMoveHelper {
   public EntityGuardian entityGuardian;

   public EntityGuardian$GuardianMoveHelper(EntityGuardian var1) {
      super(var1);
      this.entityGuardian = var1;
   }

   public void onUpdateMoveHelper() {
      if (this.update && !this.entityGuardian.getNavigator().noPath()) {
         double var2 = this.posX - this.entityGuardian.posX;
         double var4 = this.posY - this.entityGuardian.posY;
         double var6 = this.posZ - this.entityGuardian.posZ;
         double var8 = var2 * var2 + var4 * var4 + var6 * var6;
         var8 = (double)MathHelper.sqrt_double(var8);
         var4 /= var8;
         float var10 = (float)(MathHelper.atan2(var6, var2) * (double)180.0F / Math.PI) - 90.0F;
         this.entityGuardian.rotationYaw = this.limitAngle(this.entityGuardian.rotationYaw, var10, 30.0F);
         this.entityGuardian.renderYawOffset = this.entityGuardian.rotationYaw;
         float var11 = (float)(this.speed * this.entityGuardian.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue());
         this.entityGuardian.setAIMoveSpeed(this.entityGuardian.getAIMoveSpeed() + (var11 - this.entityGuardian.getAIMoveSpeed()) * 0.125F);
         double var12 = Math.sin((double)(this.entityGuardian.ticksExisted + this.entityGuardian.getEntityId()) * (double)0.5F) * 0.05;
         double var14 = Math.cos((double)(this.entityGuardian.rotationYaw * (float)Math.PI / 180.0F));
         double var16 = Math.sin((double)(this.entityGuardian.rotationYaw * (float)Math.PI / 180.0F));
         EntityGuardian var10000 = this.entityGuardian;
         var10000.motionX += var12 * var14;
         var10000 = this.entityGuardian;
         var10000.motionZ += var12 * var16;
         var12 = Math.sin((double)(this.entityGuardian.ticksExisted + this.entityGuardian.getEntityId()) * (double)0.75F) * 0.05;
         var10000 = this.entityGuardian;
         var10000.motionY += var12 * (var16 + var14) * (double)0.25F;
         var10000 = this.entityGuardian;
         var10000.motionY += (double)this.entityGuardian.getAIMoveSpeed() * var4 * 0.1;
         EntityLookHelper var18 = this.entityGuardian.getLookHelper();
         double var19 = this.entityGuardian.posX + var2 / var8 * (double)2.0F;
         double var21 = (double)this.entityGuardian.getEyeHeight() + this.entityGuardian.posY + var4 / var8 * (double)1.0F;
         double var23 = this.entityGuardian.posZ + var6 / var8 * (double)2.0F;
         double var25 = var18.getLookPosX();
         double var27 = var18.getLookPosY();
         double var29 = var18.getLookPosZ();
         if (!var18.getIsLooking()) {
            var25 = var19;
            var27 = var21;
            var29 = var23;
         }

         this.entityGuardian.getLookHelper().setLookPosition(var25 + (var19 - var25) * (double)0.125F, var27 + (var21 - var27) * (double)0.125F, var29 + (var23 - var29) * (double)0.125F, 10.0F, 40.0F);
         this.entityGuardian.G(true);
      } else {
         this.entityGuardian.setAIMoveSpeed(0.0F);
         this.entityGuardian.G(false);
      }

   }
}
