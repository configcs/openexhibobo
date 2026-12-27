package client.network;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NoOpPacket;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class PacketPlayerAction extends NoOpPacket {
   public void readPacketData(PacketBuffer var1) throws IOException {
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
   }

   public void processPacket(INetHandlerPlayServer var1) {
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayServer)var1);
   }
}
