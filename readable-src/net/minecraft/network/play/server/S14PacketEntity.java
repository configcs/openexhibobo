package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.World;

public class S14PacketEntity implements Packet {
   public int entityId;
   public byte T;
   public byte A;
   public byte X;
   public byte s;
   public byte L;
   public boolean b;
   public boolean w;
   public static final String a = "Entity_";

   public S14PacketEntity() {
   }

   public S14PacketEntity(int var1) {
      this.entityId = var1;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.entityId = var1.readVarIntFromBuffer();
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeVarIntToBuffer(this.entityId);
   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleEntityMovement(this);
   }

   public String toString() {
      return "Entity_" + super.toString();
   }

   public Entity getEntity(World var1) {
      return var1.getEntityByID(this.entityId);
   }

   public byte t() {
      return this.T;
   }

   public byte o() {
      return this.A;
   }

   public byte L() {
      return this.X;
   }

   public byte F() {
      return this.s;
   }

   public byte c() {
      return this.L;
   }

   public boolean D() {
      return this.w;
   }

   public boolean M() {
      return this.b;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
