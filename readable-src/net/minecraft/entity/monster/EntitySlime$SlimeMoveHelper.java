package net.minecraft.entity.monster;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityMoveHelper;

public class EntitySlime$SlimeMoveHelper extends EntityMoveHelper {
   public float t;
   public int T;
   public EntitySlime slime;
   public boolean d;

   public EntitySlime$SlimeMoveHelper(EntitySlime var1) {
      super(var1);
      this.slime = var1;
   }

   public void a(float var1, boolean var2) {
      this.t = var1;
      this.d = var2;
   }

   public void setSpeed(double var1) {
      this.speed = var1;
      this.update = true;
   }

   public void onUpdateMoveHelper() {
      this.entity.rotationYaw = this.limitAngle(this.entity.rotationYaw, this.t, 30.0F);
      this.entity.rotationYawHead = this.entity.rotationYaw;
      this.entity.renderYawOffset = this.entity.rotationYaw;
      if (!this.update) {
         this.entity.setMoveForward(0.0F);
      } else {
         this.update = false;
         if (this.entity.onGround) {
            this.entity.setAIMoveSpeed((float)(this.speed * this.entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()));
            if (this.T-- <= 0) {
               this.T = this.slime.getJumpDelay();
               if (this.d) {
                  this.T /= 3;
               }

               this.slime.getJumpHelper().setJumping();
               if (this.slime.makesSoundOnJump()) {
                  this.slime.playSound(this.slime.getJumpSound(), this.slime.getSoundVolume(), ((this.slime.getRNG().nextFloat() - this.slime.getRNG().nextFloat()) * 0.2F + 1.0F) * 0.8F);
               }
            } else {
               this.slime.moveStrafing = this.slime.moveForward = 0.0F;
               this.entity.setAIMoveSpeed(0.0F);
            }
         } else {
            this.entity.setAIMoveSpeed((float)(this.speed * this.entity.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue()));
         }
      }

   }
}
