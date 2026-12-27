package net.minecraft.entity.monster;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.EnumDifficulty;

public class EntityGuardian$AIGuardianAttack extends EntityAIBase {
   public EntityGuardian theEntity;
   public int tickCounter;
   public static final long a = -2772702724473487370L;

   public EntityGuardian$AIGuardianAttack(EntityGuardian var1) {
      this.theEntity = var1;
      this.setMutexBits(3);
   }

   public boolean shouldExecute() {
      EntityLivingBase var1 = this.theEntity.getAttackTarget();
      return var1 != null && var1.isEntityAlive();
   }

   public boolean continueExecuting() {
      return super.continueExecuting() && (this.theEntity.isElder() || this.theEntity.getDistanceSqToEntity(this.theEntity.getAttackTarget()) > (double)9.0F);
   }

   public void startExecuting() {
      this.tickCounter = (int)a;
      this.theEntity.getNavigator().clearPathEntity();
      this.theEntity.getLookHelper().setLookPositionWithEntity(this.theEntity.getAttackTarget(), 90.0F, 90.0F);
      this.theEntity.isAirBorne = true;
   }

   public void resetTask() {
      this.theEntity.setTargetedEntity(0);
      this.theEntity.setAttackTarget((EntityLivingBase)null);
      this.theEntity.wander.makeUpdate();
   }

   public void updateTask() {
      EntityLivingBase var2 = this.theEntity.getAttackTarget();
      this.theEntity.getNavigator().clearPathEntity();
      this.theEntity.getLookHelper().setLookPositionWithEntity(var2, 90.0F, 90.0F);
      if (!this.theEntity.canEntityBeSeen(var2)) {
         this.theEntity.setAttackTarget((EntityLivingBase)null);
      } else {
         ++this.tickCounter;
         if (this.tickCounter == 0) {
            this.theEntity.setTargetedEntity(this.theEntity.getAttackTarget().getEntityId());
            this.theEntity.worldObj.setEntityState(this.theEntity, (byte)21);
         } else if (this.tickCounter >= this.theEntity.U_int()) {
            float var3 = 1.0F;
            if (this.theEntity.worldObj.getDifficulty() == EnumDifficulty.HARD) {
               var3 += 2.0F;
            }

            if (this.theEntity.isElder()) {
               var3 += 2.0F;
            }

            var2.attackEntityFrom(DamageSource.causeIndirectMagicDamage(this.theEntity, this.theEntity), var3);
            var2.attackEntityFrom(DamageSource.causeMobDamage(this.theEntity), (float)this.theEntity.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue());
            this.theEntity.setAttackTarget((EntityLivingBase)null);
         } else if (this.tickCounter >= 60 && this.tickCounter % 20 == 0) {
         }

         super.updateTask();
      }

   }
}
