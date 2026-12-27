package net.minecraft.network.play.client;

import java.io.IOException;
import net.minecraft.entity.player.PlayerCapabilities;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class C13PacketPlayerAbilities implements Packet {
   public boolean B;
   public boolean P;
   public boolean k;
   public boolean T;
   public float A;
   public float h;

   public C13PacketPlayerAbilities() {
   }

   public C13PacketPlayerAbilities(PlayerCapabilities var1) {
      this.E(var1.disableDamage);
      this.Q(var1.isFlying);
      this.u(var1.allowFlying);
      this.v(var1.isCreativeMode);
      this.J(var1.getFlySpeed());
      this.T(var1.getWalkSpeed());
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      byte var3 = var1.readByte();
      this.E((var3 & 1) > 0);
      this.Q((var3 & 2) > 0);
      this.u((var3 & 4) > 0);
      this.v((var3 & 8) > 0);
      this.J(var1.readFloat());
      this.T(var1.readFloat());
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      byte var2 = 0;
      if (this.d()) {
         var2 = (byte)(var2 | 1);
      }

      if (this.c()) {
         var2 = (byte)(var2 | 2);
      }

      if (this.J()) {
         var2 = (byte)(var2 | 4);
      }

      if (this.f()) {
         var2 = (byte)(var2 | 8);
      }

      var1.writeByte(var2);
      var1.writeFloat(this.A);
      var1.writeFloat(this.h);
   }

   public void processPacket(INetHandlerPlayServer var1) {
      var1.processPlayerAbilities(this);
   }

   public boolean d() {
      return this.B;
   }

   public void E(boolean var1) {
      this.B = var1;
   }

   public boolean c() {
      return this.P;
   }

   public void Q(boolean var1) {
      this.P = var1;
   }

   public boolean J() {
      return this.k;
   }

   public void u(boolean var1) {
      this.k = var1;
   }

   public boolean f() {
      return this.T;
   }

   public void v(boolean var1) {
      this.T = var1;
   }

   public void J(float var1) {
      this.A = var1;
   }

   public void T(float var1) {
      this.h = var1;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayServer)var1);
   }
}
