package net.minecraft.entity.monster;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;

public class EntitySlime$AISlimeAttack extends EntityAIBase {
   public EntitySlime slime;
   public int A;
   public static final long a = 2362000196235165996L;

   public EntitySlime$AISlimeAttack(EntitySlime var1) {
      this.slime = var1;
      this.setMutexBits(2);
   }

   public boolean shouldExecute() {
      EntityLivingBase var1 = this.slime.getAttackTarget();
      return var1 == null ? false : (!var1.isEntityAlive() ? false : !(var1 instanceof EntityPlayer) || !((EntityPlayer)var1).capabilities.disableDamage);
   }

   public void startExecuting() {
      this.A = (int)a;
      super.startExecuting();
   }

   public boolean continueExecuting() {
      EntityLivingBase var1 = this.slime.getAttackTarget();
      return var1 == null ? false : (!var1.isEntityAlive() ? false : (var1 instanceof EntityPlayer && ((EntityPlayer)var1).capabilities.disableDamage ? false : --this.A > 0));
   }

   public void updateTask() {
      this.slime.faceEntity(this.slime.getAttackTarget(), 10.0F, 10.0F);
      ((EntitySlime$SlimeMoveHelper)this.slime.getMoveHelper()).a(this.slime.rotationYaw, this.slime.WAlt());
   }
}
