package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S2BPacketChangeGameState implements Packet {
   public static final String[] MESSAGE_NAMES = new String[]{"tile.bed.notValid"};
   public int state;
   public float k;

   public S2BPacketChangeGameState() {
   }

   public S2BPacketChangeGameState(int var1, float var2) {
      this.state = var1;
      this.k = var2;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.state = var1.readUnsignedByte();
      this.k = var1.readFloat();
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeByte(this.state);
      var1.writeFloat(this.k);
   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleChangeGameState(this);
   }

   public int getGameState() {
      return this.state;
   }

   public float E() {
      return this.k;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
