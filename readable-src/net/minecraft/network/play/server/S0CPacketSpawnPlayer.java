package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.List;
import java.util.UUID;
import net.minecraft.entity.DataWatcher;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S0CPacketSpawnPlayer implements Packet {
   public int entityId;
   public UUID playerId;
   public int x;
   public int y;
   public int z;
   public byte yaw;
   public byte pitch;
   public int currentItem;
   public DataWatcher watcher;
   public List S;

   public S0CPacketSpawnPlayer() {
   }

   public S0CPacketSpawnPlayer(EntityPlayer var1) {
      this.entityId = var1.getEntityId();
      this.playerId = var1.getGameProfile().getId();
      this.x = MathHelper.floorDouble(var1.posX * (double)32.0F);
      this.y = MathHelper.floorDouble(var1.posY * (double)32.0F);
      this.z = MathHelper.floorDouble(var1.posZ * (double)32.0F);
      this.yaw = (byte)((int)(var1.rotationYaw * 256.0F / 360.0F));
      this.pitch = (byte)((int)(var1.rotationPitch * 256.0F / 360.0F));
      ItemStack var3 = var1.inventory.getCurrentItem();
      this.currentItem = var3 == null ? 0 : Item.getIdFromItem(var3.getItem());
      this.watcher = var1.getDataWatcher();
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.entityId = var1.readVarIntFromBuffer();
      this.playerId = var1.readUuid();
      this.x = var1.readInt();
      this.y = var1.readInt();
      this.z = var1.readInt();
      this.yaw = var1.readByte();
      this.pitch = var1.readByte();
      this.currentItem = var1.readShort();
      this.S = DataWatcher.readWatchedListFromPacketBuffer(var1);
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeVarIntToBuffer(this.entityId);
      var1.writeUuid(this.playerId);
      var1.writeInt(this.x);
      var1.writeInt(this.y);
      var1.writeInt(this.z);
      var1.writeByte(this.yaw);
      var1.writeByte(this.pitch);
      var1.writeShort(this.currentItem);
      this.watcher.writeTo(var1);
   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleSpawnPlayer(this);
   }

   public List O() {
      if (this.S == null) {
         this.S = this.watcher.e();
      }

      return this.S;
   }

   public int getEntityID() {
      return this.entityId;
   }

   public UUID getPlayer() {
      return this.playerId;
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

   public byte getYaw() {
      return this.yaw;
   }

   public byte getPitch() {
      return this.pitch;
   }

   public int getCurrentItemID() {
      return this.currentItem;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
