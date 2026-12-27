package client.module.hud;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.module.Module;
import client.module.ModuleInfo;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S45PacketTitle;

public class NoTitles extends Module {
   public NoTitles(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PacketEvent.class}
   )
   public void onEvent(Event var1) {
      PacketEvent var2 = (PacketEvent)var1.getEvent();
      Packet var3 = var2.getPacket();
      if (var3 instanceof S45PacketTitle) {
         var1.setCancelled(true);
      }

   }
}
