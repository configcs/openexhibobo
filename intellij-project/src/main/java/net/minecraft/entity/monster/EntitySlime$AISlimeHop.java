package net.minecraft.entity.monster;

import net.minecraft.entity.ai.EntityAIBase;

public class EntitySlime$AISlimeHop extends EntityAIBase {
   public EntitySlime slime;

   public EntitySlime$AISlimeHop(EntitySlime var1) {
      this.slime = var1;
      this.setMutexBits(5);
   }

   public boolean shouldExecute() {
      return true;
   }

   public void updateTask() {
      ((EntitySlime$SlimeMoveHelper)this.slime.getMoveHelper()).setSpeed((double)1.0F);
   }
}
