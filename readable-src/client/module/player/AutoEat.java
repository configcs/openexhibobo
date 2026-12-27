package client.module.player;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import exhibition.util.Timer;

public class AutoEat extends Module {
   Timer timer = new Timer();

   public AutoEat(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer.getFoodStats().getFoodLevel() < 20 && this.timer.matches(2000L)) {
         mc.thePlayer.sendChatMessage("/eat");
         this.timer.reset();
      }

      if (this.timer.matches(60000L)) {
         mc.thePlayer.sendChatMessage("/eat");
         this.timer.reset();
      }

   }
}
