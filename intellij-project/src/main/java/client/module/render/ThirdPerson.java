package client.module.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.module.Module;
import client.module.ModuleInfo;

public class ThirdPerson extends Module {
   public ThirdPerson(ModuleInfo var1) {
      super(var1);
   }

   public void onEnable() {
      mc.gameSettings.thirdPersonView = 1;
   }

   public void onDisable() {
      mc.gameSettings.thirdPersonView = 0;
   }

   @EventSubscribe(
      x = {}
   )
   public void onEvent(Event var1) {
   }
}
