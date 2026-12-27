package net.minecraft.entity.monster;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;

public class EntityGhast$AILookAround extends EntityAIBase {
   public EntityGhast parentEntity;

   public EntityGhast$AILookAround(EntityGhast var1) {
      this.parentEntity = var1;
      this.setMutexBits(2);
   }

   public boolean shouldExecute() {
      return true;
   }

   public void updateTask() {
      if (this.parentEntity.getAttackTarget() == null) {
         this.parentEntity.renderYawOffset = this.parentEntity.rotationYaw = -((float)MathHelper.atan2(this.parentEntity.motionX, this.parentEntity.motionZ)) * 180.0F / (float)Math.PI;
      } else {
         EntityLivingBase var2 = this.parentEntity.getAttackTarget();
         double var3 = (double)64.0F;
         if (var2.getDistanceSqToEntity(this.parentEntity) < var3 * var3) {
            double var5 = var2.posX - this.parentEntity.posX;
            double var7 = var2.posZ - this.parentEntity.posZ;
            this.parentEntity.renderYawOffset = this.parentEntity.rotationYaw = -((float)MathHelper.atan2(var5, var7)) * 180.0F / (float)Math.PI;
         }
      }

   }
}
