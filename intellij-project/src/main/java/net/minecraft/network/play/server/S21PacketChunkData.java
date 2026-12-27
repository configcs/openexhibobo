package net.minecraft.network.play.server;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

public class S21PacketChunkData implements Packet {
   public int chunkX;
   public int chunkZ;
   public S21PacketChunkData$Extracted extractedData;
   public boolean P;
   public static final long a = 3108936086076850175L;

   public S21PacketChunkData() {
   }

   public S21PacketChunkData(Chunk var1, boolean var2, int var3) {
      this.chunkX = var1.xPosition;
      this.chunkZ = var1.zPosition;
      this.P = var2;
      this.extractedData = getExtractedData(var1, var2, !var1.getWorld().provider.T(), var3);
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.chunkX = var1.readInt();
      this.chunkZ = var1.readInt();
      this.P = var1.readBoolean();
      this.extractedData = new S21PacketChunkData$Extracted();
      this.extractedData.dataSize = var1.readShort();
      this.extractedData.data = var1.readByteArray();
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeInt(this.chunkX);
      var1.writeInt(this.chunkZ);
      var1.writeBoolean(this.P);
      var1.writeShort((short)(this.extractedData.dataSize & (int)a));
      var1.writeByteArray(this.extractedData.data);
   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleChunkData(this);
   }

   public byte[] getExtractedDataBytes() {
      return this.extractedData.data;
   }

   public static int g(int var0, boolean var1, boolean var2) {
      int var3 = var0 * 2 * 16 * 16 * 16;
      int var4 = var0 * 16 * 16 * 16 / 2;
      int var5 = var1 ? var0 * 16 * 16 * 16 / 2 : 0;
      int var6 = var2 ? 256 : 0;
      return var3 + var4 + var5 + var6;
   }

   public static S21PacketChunkData$Extracted getExtractedData(Chunk var0, boolean var1, boolean var2, int var3) {
      ExtendedBlockStorage[] var5 = var0.getBlockStorageArray();
      S21PacketChunkData$Extracted var6 = new S21PacketChunkData$Extracted();
      ArrayList var7 = Lists.newArrayList();
      int var8 = 0;
      if (var8 < var5.length) {
         ExtendedBlockStorage var9 = var5[var8];
         if (var9 != null && (!var1 || !var9.isEmpty()) && (var3 & 1 << var8) != 0) {
            var6.dataSize |= 1 << var8;
            var7.add(var9);
         }

         ++var8;
      }

      var6.data = new byte[g(Integer.bitCount(var6.dataSize), var2, var1)];
      var8 = 0;
      Iterator var19 = var7.iterator();
      if (var19.hasNext()) {
         ExtendedBlockStorage var10 = (ExtendedBlockStorage)var19.next();
         char[] var11 = var10.getData();
         int var13 = var11.length;
         int var14 = 0;
         if (var14 < var13) {
            char var15 = var11[var14];
            var6.data[var8++] = (byte)(var15 & 255);
            var6.data[var8++] = (byte)(var15 >> 8 & 255);
            ++var14;
         }
      }

      var19 = var7.iterator();
      if (var19.hasNext()) {
         ExtendedBlockStorage var22 = (ExtendedBlockStorage)var19.next();
         var8 = s(var22.p().getData(), var6.data, var8);
      }

      if (var2) {
         var19 = var7.iterator();
         if (var19.hasNext()) {
            ExtendedBlockStorage var23 = (ExtendedBlockStorage)var19.next();
            var8 = s(var23.a().getData(), var6.data, var8);
         }
      }

      if (var1) {
         s(var0.getBiomeArray(), var6.data, var8);
      }

      return var6;
   }

   public static int s(byte[] var0, byte[] var1, int var2) {
      System.arraycopy(var0, 0, var1, var2, var0.length);
      return var2 + var0.length;
   }

   public int getChunkX() {
      return this.chunkX;
   }

   public int getChunkZ() {
      return this.chunkZ;
   }

   public int getExtractedSize() {
      return this.extractedData.dataSize;
   }

   public boolean j() {
      return this.P;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
