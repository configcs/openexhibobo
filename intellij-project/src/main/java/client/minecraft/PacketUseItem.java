package client.minecraft;

import java.io.IOException;
import lombok.Generated;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NoOpPacket;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.EnumHand;

public class PacketUseItem extends NoOpPacket {
   public EnumHand enumHand;
   public int sequence;

   public PacketUseItem(EnumHand var1, int var2) {
      this.enumHand = var1;
      this.sequence = var2;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
   }

   public void handlePacket(INetHandlerPlayServer var1) {
   }

   @Generated
   public EnumHand getEnumHand() {
      return this.enumHand;
   }

   @Generated
   public int getSequence() {
      return this.sequence;
   }

   public void processPacket(INetHandler var1) {
      this.handlePacket((INetHandlerPlayServer)var1);
   }
}
