package client.event;

import net.minecraft.entity.player.EntityPlayer;

public class SpawnPlayerEvent extends Event {
   public EntityPlayer entityPlayer;

   public void processEntityPlayer(EntityPlayer var1) {
      this.entityPlayer = var1;
      super.fire();
   }

   public EntityPlayer getEntityPlayer() {
      return this.entityPlayer;
   }
}
