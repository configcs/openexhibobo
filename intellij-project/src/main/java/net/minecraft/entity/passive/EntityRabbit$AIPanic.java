package net.minecraft.entity.passive;

import net.minecraft.entity.ai.EntityAIPanic;

public class EntityRabbit$AIPanic extends EntityAIPanic {
   public EntityRabbit theEntity;

   public EntityRabbit$AIPanic(EntityRabbit var1, double var2) {
      super(var1, var2);
      this.theEntity = var1;
   }

   public void updateTask() {
      super.updateTask();
      this.theEntity.setMovementSpeed(this.speed);
   }
}
