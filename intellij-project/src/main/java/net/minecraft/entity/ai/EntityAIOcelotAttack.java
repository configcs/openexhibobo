package net.minecraft.entity.ai;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;

public class EntityAIOcelotAttack extends EntityAIBase {
   World theWorld;
   EntityLiving theEntity;
   EntityLivingBase theVictim;
   int attackCountdown;
   public static final long a = -7524290787102687212L;

   public EntityAIOcelotAttack(EntityLiving var1) {
      this.theEntity = var1;
      this.theWorld = var1.worldObj;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      EntityLivingBase var1 = this.theEntity.getAttackTarget();
      if (var1 == null) {
         return false;
      } else {
         this.theVictim = var1;
         return true;
      }
   }

   public boolean continueExecuting() {
      return !this.theVictim.isEntityAlive() ? false : (this.theEntity.getDistanceSqToEntity(this.theVictim) > (double)225.0F ? false : !this.theEntity.getNavigator().noPath() || this.shouldExecute());
   }

   public void resetTask() {
      this.theVictim = null;
      this.theEntity.getNavigator().clearPathEntity();
   }

   public void updateTask() {
      this.theEntity.getLookHelper().setLookPositionWithEntity(this.theVictim, 30.0F, 30.0F);
      double var2 = (double)(this.theEntity.width * 2.0F * this.theEntity.width * 2.0F);
      double var4 = this.theEntity.getDistanceSq(this.theVictim.posX, this.theVictim.getEntityBoundingBox().minY, this.theVictim.posZ);
      double var6 = 0.8;
      if (var4 > var2 && var4 < (double)16.0F) {
         var6 = 1.33;
      } else if (var4 < (double)225.0F) {
         var6 = 0.6;
      }

      this.theEntity.getNavigator().tryMoveToEntityLiving(this.theVictim, var6);
      this.attackCountdown = Math.max(this.attackCountdown - 1, 0);
      if (var4 <= var2 && this.attackCountdown <= 0) {
         this.attackCountdown = (int)a;
         this.theEntity.attackEntityAsMob(this.theVictim);
      }

   }
}
