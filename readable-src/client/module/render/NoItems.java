package client.module.render;

import client.event.Event;
import client.module.Module;
import client.module.ModuleInfo;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;

public class NoItems extends Module {
   public NoItems(ModuleInfo var1) {
      super(var1);
   }

   public void onEvent(Event var1) {
      for(Entity var4 : client.util.DecompilerRuntime.<Entity>asIterable(mc.theWorld.loadedEntityList)) {
         if (var4 instanceof EntityItem) {
            mc.theWorld.removeEntity(var4);
         }
      }

   }
}
