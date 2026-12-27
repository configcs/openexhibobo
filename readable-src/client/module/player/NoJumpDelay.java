package client.module.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.TickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import net.minecraft.client.entity.EntityPlayerSP;

public class NoJumpDelay extends Module {
   public NoJumpDelay(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {TickEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof TickEvent) {
         EntityPlayerSP var2 = mc.thePlayer;
         var2.q5 = 0;
      }

   }
}
