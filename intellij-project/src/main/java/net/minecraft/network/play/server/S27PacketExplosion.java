package net.minecraft.network.play.server;

import com.google.common.collect.Lists;
import java.io.IOException;
import java.util.Iterator;
import java.util.List;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.BlockPos;
import net.minecraft.util.Vec3;

public class S27PacketExplosion implements Packet {
   public double posX;
   public double posY;
   public double posZ;
   public float strength;
   public List affectedBlockPositions;
   public float a;
   public float N;
   public float M;

   public S27PacketExplosion() {
   }

   public S27PacketExplosion(double var1, double var3, double var5, float var7, List var8, Vec3 var9) {
      this.posX = var1;
      this.posY = var3;
      this.posZ = var5;
      this.strength = var7;
      this.affectedBlockPositions = Lists.newArrayList(var8);
      if (var9 != null) {
         this.a = (float)var9.xCoord;
         this.N = (float)var9.yCoord;
         this.M = (float)var9.zCoord;
      }

   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.posX = (double)var1.readFloat();
      this.posY = (double)var1.readFloat();
      this.posZ = (double)var1.readFloat();
      this.strength = var1.readFloat();
      int var3 = var1.readInt();
      this.affectedBlockPositions = Lists.newArrayListWithCapacity(var3);
      int var4 = (int)this.posX;
      int var5 = (int)this.posY;
      int var6 = (int)this.posZ;
      int var7 = 0;
      if (var7 < var3) {
         int var8 = var1.readByte() + var4;
         int var9 = var1.readByte() + var5;
         int var10 = var1.readByte() + var6;
         this.affectedBlockPositions.add(new BlockPos(var8, var9, var10));
         ++var7;
      }

      this.a = var1.readFloat();
      this.N = var1.readFloat();
      this.M = var1.readFloat();
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeFloat((float)this.posX);
      var1.writeFloat((float)this.posY);
      var1.writeFloat((float)this.posZ);
      var1.writeFloat(this.strength);
      var1.writeInt(this.affectedBlockPositions.size());
      int var3 = (int)this.posX;
      int var4 = (int)this.posY;
      int var5 = (int)this.posZ;
      Iterator var6 = this.affectedBlockPositions.iterator();
      if (var6.hasNext()) {
         BlockPos var7 = (BlockPos)var6.next();
         int var8 = var7.getX() - var3;
         int var9 = var7.getY() - var4;
         int var10 = var7.getZ() - var5;
         var1.writeByte(var8);
         var1.writeByte(var9);
         var1.writeByte(var10);
      }

      var1.writeFloat(this.a);
      var1.writeFloat(this.N);
      var1.writeFloat(this.M);
   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleExplosion(this);
   }

   public float w() {
      return this.a;
   }

   public float I() {
      return this.N;
   }

   public float t() {
      return this.M;
   }

   public double getX() {
      return this.posX;
   }

   public double getY() {
      return this.posY;
   }

   public double getZ() {
      return this.posZ;
   }

   public float getStrength() {
      return this.strength;
   }

   public List getAffectedBlockPositions() {
      return this.affectedBlockPositions;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
