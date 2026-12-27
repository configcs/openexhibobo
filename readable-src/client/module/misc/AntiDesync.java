package client.module.misc;

import client.event.BlockDamageEvent;
import client.event.Event;
import client.event.EventSubscribe;
import client.module.Module;
import client.module.ModuleInfo;

public class AntiDesync extends Module {
   public AntiDesync(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {BlockDamageEvent.class}
   )
   public void onEvent(Event var1) {
   }
}
