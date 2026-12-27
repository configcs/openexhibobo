package client.module.misc;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerMotionEvent;
import client.event.RenderGuiEvent;
import client.module.Module;
import client.module.ModuleInfo;

public class PlaceholderModule extends Module {
   public PlaceholderModule(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {RenderGuiEvent.class, PlayerMotionEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof RenderGuiEvent var2) {
         ;
      }

   }
}
