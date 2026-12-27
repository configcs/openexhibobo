package client.module.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.GameTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import net.minecraft.client.settings.KeyBinding;

public class Sprint extends Module {
   public Sprint(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {GameTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof GameTickEvent var2) {
         if (var2.isPreTick()) {
            KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), true);
         }
      }

   }

   public void onDisable() {
      KeyBinding.setKeyBindState(mc.gameSettings.keyBindSprint.getKeyCode(), false);
   }
}
