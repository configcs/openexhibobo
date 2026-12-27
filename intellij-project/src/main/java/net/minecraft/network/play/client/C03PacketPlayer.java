package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C03PacketPlayer implements Packet {
   public double E;
   public double O;
   public double a;
   public float V;
   public float R;
   public boolean onGround;
   public boolean moving;
   public boolean k;

   public C03PacketPlayer() {
   }

   public C03PacketPlayer(boolean var1) {
      this.onGround = var1;
   }

   public void processPacket(INetHandlerPlayServer var1) {
      var1.processPlayer(this);
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.onGround = var1.readUnsignedByte() != 0;
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeByte(this.onGround ? 1 : 0);
   }

   public double H() {
      return this.E;
   }

   public double O() {
      return this.O;
   }

   public double t() {
      return this.a;
   }

   public float l() {
      return this.V;
   }

   public float z() {
      return this.R;
   }

   public boolean isOnGround() {
      return this.onGround;
   }

   public boolean isMoving() {
      return this.moving;
   }

   public boolean P() {
      return this.k;
   }

   public void setMoving(boolean var1) {
      this.moving = var1;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayServer)var1);
   }
}
