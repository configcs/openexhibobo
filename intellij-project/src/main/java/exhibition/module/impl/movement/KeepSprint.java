package exhibition.module.impl.movement;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.module.Module;
import client.module.ModuleInfo;
import exhibition.management.ChatOutput;
import net.minecraft.network.play.server.S06PacketUpdateHealth;

public class KeepSprint extends Module {
   public KeepSprint(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PacketEvent var2) {
         try {
            if (var2.isInbound() && var2.getPacket() instanceof S06PacketUpdateHealth) {
               S06PacketUpdateHealth var3 = (S06PacketUpdateHealth)var2.getPacket();
               ChatOutput.getInstance().print("Stats Updated.");
            }
         } catch (ClassCastException var4) {
            ChatOutput.getInstance().print("KeepSprint ClassCastException");
         }
      }

   }
}
