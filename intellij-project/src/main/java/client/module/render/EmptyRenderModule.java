package client.module.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.Render3DEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;

public class EmptyRenderModule extends Module {
   public EmptyRenderModule(ModuleInfo var1) {
      super(var1);
   }

   public Category getCategory() {
      return Category.category_6;
   }

   @EventSubscribe(
      x = {Render3DEvent.class}
   )
   public void onEvent(Event var1) {
      Render3DEvent var2 = (Render3DEvent)var1;
   }
}
