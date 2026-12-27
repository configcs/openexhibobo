package client.module.misc;

import client.event.Event;
import client.module.Module;
import client.module.ModuleInfo;

public class EmptyModule extends Module {
   public EmptyModule(ModuleInfo var1) {
      super(var1);
   }

   public void onEvent(Event var1) {
   }
}
