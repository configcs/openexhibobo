package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.entity.effect.EntityLightningBolt;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S2CPacketSpawnGlobalEntity implements Packet {
   public int entityId;
   public int x;
   public int y;
   public int z;
   public int type;

   public S2CPacketSpawnGlobalEntity() {
   }

   public S2CPacketSpawnGlobalEntity(Entity var1) {
      this.entityId = var1.getEntityId();
      this.x = MathHelper.floorDouble(var1.posX * (double)32.0F);
      this.y = MathHelper.floorDouble(var1.posY * (double)32.0F);
      this.z = MathHelper.floorDouble(var1.posZ * (double)32.0F);
      if (var1 instanceof EntityLightningBolt) {
         this.type = 1;
      }

   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.entityId = var1.readVarIntFromBuffer();
      this.type = var1.readByte();
      this.x = var1.readInt();
      this.y = var1.readInt();
      this.z = var1.readInt();
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeVarIntToBuffer(this.entityId);
      var1.writeByte(this.type);
      var1.writeInt(this.x);
      var1.writeInt(this.y);
      var1.writeInt(this.z);
   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleSpawnGlobalEntity(this);
   }

   public int b() {
      return this.entityId;
   }

   public int f() {
      return this.x;
   }

   public int a() {
      return this.y;
   }

   public int x() {
      return this.z;
   }

   public int P() {
      return this.type;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
