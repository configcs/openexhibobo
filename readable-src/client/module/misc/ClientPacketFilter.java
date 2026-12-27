package client.module.misc;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.event.PlayerTickEvent;
import client.module.Module;
import client.module.ModuleInfo;
import client.util.CombatUtil;
import net.minecraft.network.play.client.C03PacketPlayer;

public class ClientPacketFilter extends Module {
   public ClientPacketFilter(ModuleInfo var1) {
      super(var1);
   }

   @EventSubscribe(
      x = {PacketEvent.class, PlayerTickEvent.class}
   )
   public void onEvent(Event var1) {
      if (mc.thePlayer != null && mc.theWorld != null) {
         if (var1 instanceof PacketEvent) {
            PacketEvent var2 = (PacketEvent)var1.getEvent();
            if (var2.getPacket() instanceof C03PacketPlayer && !CombatUtil.isMoving()) {
               var2.setCancelled(true);
            }
         }

      }
   }
}
