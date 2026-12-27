package net.minecraft.network.play.server;

import java.io.IOException;
import java.util.Collection;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.Vec4b;
import net.minecraft.world.storage.MapData;

public class S34PacketMaps implements Packet {
   public int mapId;
   public byte mapScale;
   public Vec4b[] mapVisiblePlayersVec4b;
   public int mapMinX;
   public int mapMinY;
   public int mapMaxX;
   public int mapMaxY;
   public byte[] mapDataBytes;
   public static final String a = "icon-";

   public S34PacketMaps() {
   }

   public S34PacketMaps(int var1, byte var2, Collection var3, byte[] var4, int var5, int var6, int var7, int var8) {
      this.mapId = var1;
      this.mapScale = var2;
      this.mapVisiblePlayersVec4b = (Vec4b[])var3.toArray(new Vec4b[var3.size()]);
      this.mapMinX = var5;
      this.mapMinY = var6;
      this.mapMaxX = var7;
      this.mapMaxY = var8;
      this.mapDataBytes = new byte[var7 * var8];
      int var10 = 0;
      if (var10 < var7) {
         int var11 = 0;
         if (var11 < var8) {
            this.mapDataBytes[var10 + var11 * var7] = var4[var5 + var10 + (var6 + var11) * 128];
            ++var11;
         }

         ++var10;
      }

   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.mapId = var1.readVarIntFromBuffer();
      this.mapScale = var1.readByte();
      this.mapVisiblePlayersVec4b = new Vec4b[var1.readVarIntFromBuffer()];
      int var3 = 0;
      if (var3 < this.mapVisiblePlayersVec4b.length) {
         short var4 = (short)var1.readByte();
         this.mapVisiblePlayersVec4b[var3] = new Vec4b((byte)(var4 >> 4 & 15), var1.readByte(), var1.readByte(), (byte)(var4 & 15));
         ++var3;
      }

      this.mapMaxX = var1.readUnsignedByte();
      if (this.mapMaxX > 0) {
         this.mapMaxY = var1.readUnsignedByte();
         this.mapMinX = var1.readUnsignedByte();
         this.mapMinY = var1.readUnsignedByte();
         this.mapDataBytes = var1.readByteArray();
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeVarIntToBuffer(this.mapId);
      var1.writeByte(this.mapScale);
      var1.writeVarIntToBuffer(this.mapVisiblePlayersVec4b.length);
      Vec4b[] var3 = this.mapVisiblePlayersVec4b;
      int var4 = var3.length;
      int var5 = 0;
      if (var5 < var4) {
         Vec4b var6 = var3[var5];
         var1.writeByte((var6.B() & 15) << 4 | var6.b() & 15);
         var1.writeByte(var6.f());
         var1.writeByte(var6.U());
         ++var5;
      }

      var1.writeByte(this.mapMaxX);
      if (this.mapMaxX > 0) {
         var1.writeByte(this.mapMaxY);
         var1.writeByte(this.mapMinX);
         var1.writeByte(this.mapMinY);
         var1.writeByteArray(this.mapDataBytes);
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleMaps(this);
   }

   public int getMapId() {
      return this.mapId;
   }

   public void setMapdataTo(MapData var1) {
      var1.scale = this.mapScale;
      var1.mapDecorations.clear();
      int var3 = 0;
      if (var3 < this.mapVisiblePlayersVec4b.length) {
         Vec4b var4 = this.mapVisiblePlayersVec4b[var3];
         var1.mapDecorations.put("icon-" + var3, var4);
         ++var3;
      }

      var3 = 0;
      if (var3 < this.mapMaxX) {
         int var8 = 0;
         if (var8 < this.mapMaxY) {
            var1.colors[this.mapMinX + var3 + (this.mapMinY + var8) * 128] = this.mapDataBytes[var3 + var8 * this.mapMaxX];
            ++var8;
         }

         ++var3;
      }

   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
