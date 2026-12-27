package net.minecraft.network.play.server;

import client.util.ProtocolVersionUtil;
import java.io.IOException;
import java.util.Set;
import lombok.Generated;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;

public class S08PacketPlayerPosLook implements Packet {
   public double x;
   public double y;
   public double z;
   public float yaw;
   public float pitch;
   public Set h;
   public int b;

   public S08PacketPlayerPosLook() {
   }

   public S08PacketPlayerPosLook(double var1, double var3, double var5, float var7, float var8, Set var9) {
      this.x = var1;
      this.y = var3;
      this.z = var5;
      this.yaw = var7;
      this.pitch = var8;
      this.h = var9;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.x = var1.readDouble();
      this.y = var1.readDouble();
      this.z = var1.readDouble();
      this.yaw = var1.readFloat();
      this.pitch = var1.readFloat();
      this.h = S08PacketPlayerPosLook$EnumFlags.A(var1.readUnsignedByte());
      if (ProtocolVersionUtil.isAtLeast1_9()) {
         this.b = var1.readVarIntFromBuffer();
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeDouble(this.x);
      var1.writeDouble(this.y);
      var1.writeDouble(this.z);
      var1.writeFloat(this.yaw);
      var1.writeFloat(this.pitch);
      var1.writeByte(S08PacketPlayerPosLook$EnumFlags.t(this.h));
   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handlePlayerPosLook(this);
   }

   public Set F() {
      return this.h;
   }

   @Generated
   public double getX() {
      return this.x;
   }

   @Generated
   public double getY() {
      return this.y;
   }

   @Generated
   public double getZ() {
      return this.z;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public void I(float var1) {
      this.yaw = var1;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   @Generated
   public void O(float var1) {
      this.pitch = var1;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
