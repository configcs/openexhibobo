package exhibition.module.impl.render;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

public class Brightness extends Module {
   public Brightness(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      mc.thePlayer.addPotionEffect(new PotionEffect(Potion.nightVision.getId(), 5200, 1));
   }

   public void onEnable() {
   }

   public void onDisable() {
      if (mc.thePlayer != null && mc.theWorld != null) {
         mc.thePlayer.removePotionEffect(Potion.nightVision.getId());
      }
   }
}
