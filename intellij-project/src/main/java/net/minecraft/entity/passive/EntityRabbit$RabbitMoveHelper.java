package net.minecraft.entity.passive;

import net.minecraft.entity.ai.EntityMoveHelper;

public class EntityRabbit$RabbitMoveHelper extends EntityMoveHelper {
   public EntityRabbit theEntity;

   public EntityRabbit$RabbitMoveHelper(EntityRabbit var1) {
      super(var1);
      this.theEntity = var1;
   }

   public void onUpdateMoveHelper() {
      if (this.theEntity.onGround && !this.theEntity.WAlt()) {
         this.theEntity.setMovementSpeed((double)0.0F);
      }

      super.onUpdateMoveHelper();
   }
}
