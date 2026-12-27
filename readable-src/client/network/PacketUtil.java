package client.network;

import client.minecraft.MinecraftHolder;
import net.minecraft.network.Packet;

public class PacketUtil implements MinecraftHolder {
   public static void processPacket(Packet var0) {
      if (mc != null && mc.getNetHandler() != null && mc.getNetHandler().getNetworkManager() != null) {
         mc.getNetHandler().getNetworkManager().y(var0);
      }
   }

   public static void processPacket_2(Packet var0) {
      mc.thePlayer.sendQueue.addToSendQueue(var0);
   }
}
