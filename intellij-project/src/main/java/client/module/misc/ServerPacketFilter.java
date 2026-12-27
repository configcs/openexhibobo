package client.module.misc;

import client.event.Event;
import client.event.EventSubscribe;
import client.event.PacketEvent;
import client.module.Category;
import client.module.Module;
import client.module.ModuleInfo;
import net.minecraft.network.play.server.S02PacketChat;

public class ServerPacketFilter extends Module {
   public ServerPacketFilter(ModuleInfo var1) {
      super(var1);
   }

   public Category getCategory() {
      return super.getCategory();
   }

   @EventSubscribe(
      x = {PacketEvent.class}
   )
   public void onEvent(Event var1) {
      if (var1 instanceof PacketEvent var2) {
         if (var2.getPacket() instanceof S02PacketChat) {
            S02PacketChat var3 = (S02PacketChat)var2.getPacket();
            if (var3.getChatComponent().getUnformattedText().contains("WINDOW_CONFIRMATION")) {
               var1.setCancelled(true);
            }

            if (var3.getChatComponent().getUnformattedText().contains("PLAYER_FLYING")) {
               var1.setCancelled(true);
            }

            if (var3.getChatComponent().getUnformattedText().contains("KEEP_ALIVE")) {
               var1.setCancelled(true);
            }

            if (var3.getChatComponent().getUnformattedText().contains("PLAYER_POSITION")) {
               var1.setCancelled(true);
            }

            if (var3.getChatComponent().getUnformattedText().contains("PLAYER_ROTATION")) {
               var1.setCancelled(true);
            }

            if (var3.getChatComponent().getUnformattedText().contains("PLAYER_POSITION_AND_ROTATION")) {
               var1.setCancelled(true);
            }
         }
      }

   }
}
