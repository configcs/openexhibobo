package net.minecraft.entity.monster;

import net.minecraft.entity.ai.EntityAIBase;

public class EntitySlime$AISlimeFaceRandom extends EntityAIBase {
   public EntitySlime slime;
   public float x;
   public int r;

   public EntitySlime$AISlimeFaceRandom(EntitySlime var1) {
      this.slime = var1;
      this.setMutexBits(2);
   }

   public boolean shouldExecute() {
      return this.slime.getAttackTarget() == null && (this.slime.onGround || this.slime.isInWater() || this.slime.isInLava());
   }

   public void updateTask() {
      if (--this.r <= 0) {
         this.r = 40 + this.slime.getRNG().nextInt(60);
         this.x = (float)this.slime.getRNG().nextInt(360);
      }

      ((EntitySlime$SlimeMoveHelper)this.slime.getMoveHelper()).a(this.x, false);
   }
}
