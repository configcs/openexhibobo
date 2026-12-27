package client.event;

import net.minecraft.entity.Entity;

public class AttackEvent extends Event {
   public Entity entity;
   public boolean preAttack;

   public void fire(Entity var1, boolean var2) {
      this.entity = var1;
      this.preAttack = var2;
      super.fire();
   }

   public Entity getEntity() {
      return this.entity;
   }

   public boolean isPreAttack() {
      return this.preAttack;
   }

   public boolean isPostAttack() {
      return !this.preAttack;
   }
}
