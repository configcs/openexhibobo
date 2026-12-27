package client.event;

import net.minecraft.entity.Entity;

public class SpawnEntityEvent extends Event {
   public Entity entity;

   public void processEntity(Entity var1) {
      this.entity = var1;
      super.fire();
   }

   public Entity getEntity() {
      return this.entity;
   }
}
