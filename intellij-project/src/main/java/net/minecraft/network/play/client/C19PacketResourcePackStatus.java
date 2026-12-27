package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C19PacketResourcePackStatus implements Packet {
   public String hash;
   public C19PacketResourcePackStatus$Action status;

   public C19PacketResourcePackStatus() {
   }

   public C19PacketResourcePackStatus(String var1, C19PacketResourcePackStatus$Action var2) {
      if (var1.length() > 40) {
         var1 = var1.substring(0, 40);
      }

      this.hash = var1;
      this.status = var2;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.hash = var1.readStringFromBuffer(40);
      this.status = (C19PacketResourcePackStatus$Action)var1.readEnumValue(C19PacketResourcePackStatus$Action.class);
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeString(this.hash);
      var1.writeEnumValue(this.status);
   }

   public void processPacket(INetHandlerPlayServer var1) {
      var1.handleResourcePackStatus(this);
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayServer)var1);
   }
}
