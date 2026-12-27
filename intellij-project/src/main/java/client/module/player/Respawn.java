package client.module.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;

public class Respawn extends Module {
   public Respawn(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer.isDead) {
         mc.thePlayer.respawnPlayer();
      }

   }
}
