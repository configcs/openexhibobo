package net.minecraft.entity.passive;

import net.minecraft.entity.ai.EntityJumpHelper;

public class EntityRabbit$RabbitJumpHelper extends EntityJumpHelper {
   public EntityRabbit theEntity;
   public boolean u = false;

   public EntityRabbit$RabbitJumpHelper(final EntityRabbit var1, EntityRabbit var2) {
      super(var2);
      this.theEntity = var2;
   }

   public boolean H() {
      return this.isJumping;
   }

   public boolean c() {
      return this.u;
   }

   public void R(boolean var1) {
      this.u = var1;
   }

   public void doJump() {
      if (this.isJumping) {
         this.theEntity.doMovementAction(EntityRabbit$EnumMoveType.STEP);
         this.isJumping = false;
      }

   }
}
