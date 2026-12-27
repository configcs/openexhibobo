package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S39PacketPlayerAbilities implements Packet {
   public boolean y;
   public boolean D;
   public boolean t;
   public boolean O;
   public float w;
   public float m;

   public S39PacketPlayerAbilities() {
   }

   public S39PacketPlayerAbilities(PlayerCapabilities var1) {
      this.m(var1.disableDamage);
      this.O(var1.isFlying);
      this.c(var1.allowFlying);
      this.K(var1.isCreativeMode);
      this.C(var1.getFlySpeed());
      this.b(var1.getWalkSpeed());
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      byte var2 = var1.readByte();
      this.m((var2 & 1) > 0);
      this.O((var2 & 2) > 0);
      this.c((var2 & 4) > 0);
      this.K((var2 & 8) > 0);
      this.C(var1.readFloat());
      this.b(var1.readFloat());
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      byte var2 = 0;
      if (this.X()) {
         var2 = (byte)(var2 | 1);
      }

      if (this.s()) {
         var2 = (byte)(var2 | 2);
      }

      if (this.j()) {
         var2 = (byte)(var2 | 4);
      }

      if (this.e()) {
         var2 = (byte)(var2 | 8);
      }

      var1.writeByte(var2);
      var1.writeFloat(this.w);
      var1.writeFloat(this.m);
   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handlePlayerAbilities(this);
   }

   public boolean X() {
      return this.y;
   }

   public void m(boolean var1) {
      this.y = var1;
   }

   public boolean s() {
      return this.D;
   }

   public void O(boolean var1) {
      this.D = var1;
   }

   public boolean j() {
      return this.t;
   }

   public void c(boolean var1) {
      this.t = var1;
   }

   public boolean e() {
      return this.O;
   }

   public void K(boolean var1) {
      this.O = var1;
   }

   public float o() {
      return this.w;
   }

   public void C(float var1) {
      this.w = var1;
   }

   public float Z() {
      return this.m;
   }

   public void b(float var1) {
      this.m = var1;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
