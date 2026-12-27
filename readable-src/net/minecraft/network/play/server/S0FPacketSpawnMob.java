package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.List;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S0FPacketSpawnMob implements Packet {
   public int entityId;
   public int type;
   public int x;
   public int y;
   public int z;
   public int velocityX;
   public int velocityY;
   public int velocityZ;
   public byte yaw;
   public byte pitch;
   public byte headPitch;
   public DataWatcher R;
   public List watcher;

   public S0FPacketSpawnMob() {
   }

   public S0FPacketSpawnMob(EntityLivingBase var1) {
      this.entityId = var1.getEntityId();
      this.type = (byte)EntityList.getEntityID(var1);
      this.x = MathHelper.floorDouble(var1.posX * (double)32.0F);
      this.y = MathHelper.floorDouble(var1.posY * (double)32.0F);
      this.z = MathHelper.floorDouble(var1.posZ * (double)32.0F);
      this.yaw = (byte)((int)(var1.rotationYaw * 256.0F / 360.0F));
      this.pitch = (byte)((int)(var1.rotationPitch * 256.0F / 360.0F));
      this.headPitch = (byte)((int)(var1.rotationYawHead * 256.0F / 360.0F));
      double var3 = 3.9;
      double var5 = var1.motionX;
      double var7 = var1.motionY;
      double var9 = var1.motionZ;
      if (var5 < -var3) {
         var5 = -var3;
      }

      if (var7 < -var3) {
         var7 = -var3;
      }

      if (var9 < -var3) {
         var9 = -var3;
      }

      if (var5 > var3) {
         var5 = var3;
      }

      if (var7 > var3) {
         var7 = var3;
      }

      if (var9 > var3) {
         var9 = var3;
      }

      this.velocityX = (int)(var5 * (double)8000.0F);
      this.velocityY = (int)(var7 * (double)8000.0F);
      this.velocityZ = (int)(var9 * (double)8000.0F);
      this.R = var1.getDataWatcher();
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.entityId = var1.readVarIntFromBuffer();
      this.type = var1.readByte() & 255;
      this.x = var1.readInt();
      this.y = var1.readInt();
      this.z = var1.readInt();
      this.yaw = var1.readByte();
      this.pitch = var1.readByte();
      this.headPitch = var1.readByte();
      this.velocityX = var1.readShort();
      this.velocityY = var1.readShort();
      this.velocityZ = var1.readShort();
      this.watcher = DataWatcher.readWatchedListFromPacketBuffer(var1);
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeVarIntToBuffer(this.entityId);
      var1.writeByte(this.type & 255);
      var1.writeInt(this.x);
      var1.writeInt(this.y);
      var1.writeInt(this.z);
      var1.writeByte(this.yaw);
      var1.writeByte(this.pitch);
      var1.writeByte(this.headPitch);
      var1.writeShort(this.velocityX);
      var1.writeShort(this.velocityY);
      var1.writeShort(this.velocityZ);
      this.R.writeTo(var1);
   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleSpawnMob(this);
   }

   public List r() {
      if (this.watcher == null) {
         this.watcher = this.R.e();
      }

      return this.watcher;
   }

   public int getEntityID() {
      return this.entityId;
   }

   public int getEntityType() {
      return this.type;
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public int getZ() {
      return this.z;
   }

   public int getVelocityX() {
      return this.velocityX;
   }

   public int getVelocityY() {
      return this.velocityY;
   }

   public int getVelocityZ() {
      return this.velocityZ;
   }

   public byte getYaw() {
      return this.yaw;
   }

   public byte getPitch() {
      return this.pitch;
   }

   public byte getHeadPitch() {
      return this.headPitch;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
