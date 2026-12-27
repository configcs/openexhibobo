package client.module.misc;

import client.event.Event;
import client.module.Module;
import client.module.ModuleInfo;

public class NoOpModuleA extends Module {
   public NoOpModuleA(ModuleInfo var1) {
      super(var1);
   }

   public void onEvent(Event var1) {
   }
}
