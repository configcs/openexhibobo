package net.minecraft.network.play.server;

import java.io.IOException;
import net.minecraft.entity.Entity;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayClient;
import net.minecraft.util.MathHelper;

public class S0EPacketSpawnObject implements Packet {
   public int H;
   public int V;
   public int x;
   public int w;
   public int I;
   public int l;
   public int S;
   public int Q;
   public int U;
   public int h;
   public int E;

   public S0EPacketSpawnObject() {
   }

   public S0EPacketSpawnObject(Entity var1, int var2) {
      this(var1, var2, 0);
   }

   public S0EPacketSpawnObject(Entity var1, int var2, int var3) {
      this.H = var1.getEntityId();
      this.V = MathHelper.floorDouble(var1.posX * (double)32.0F);
      this.x = MathHelper.floorDouble(var1.posY * (double)32.0F);
      this.w = MathHelper.floorDouble(var1.posZ * (double)32.0F);
      this.Q = MathHelper.floorFloat(var1.rotationPitch * 256.0F / 360.0F);
      this.U = MathHelper.floorFloat(var1.rotationYaw * 256.0F / 360.0F);
      this.h = var2;
      this.E = var3;
      if (var3 > 0) {
         double var4 = var1.motionX;
         double var6 = var1.motionY;
         double var8 = var1.motionZ;
         double var10 = 3.9;
         if (var4 < -var10) {
            var4 = -var10;
         }

         if (var6 < -var10) {
            var6 = -var10;
         }

         if (var8 < -var10) {
            var8 = -var10;
         }

         if (var4 > var10) {
            var4 = var10;
         }

         if (var6 > var10) {
            var6 = var10;
         }

         if (var8 > var10) {
            var8 = var10;
         }

         this.I = (int)(var4 * (double)8000.0F);
         this.l = (int)(var6 * (double)8000.0F);
         this.S = (int)(var8 * (double)8000.0F);
      }

   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.H = var1.readVarIntFromBuffer();
      this.h = var1.readByte();
      this.V = var1.readInt();
      this.x = var1.readInt();
      this.w = var1.readInt();
      this.Q = var1.readByte();
      this.U = var1.readByte();
      this.E = var1.readInt();
      if (this.E > 0) {
         this.I = var1.readShort();
         this.l = var1.readShort();
         this.S = var1.readShort();
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeVarIntToBuffer(this.H);
      var1.writeByte(this.h);
      var1.writeInt(this.V);
      var1.writeInt(this.x);
      var1.writeInt(this.w);
      var1.writeByte(this.Q);
      var1.writeByte(this.U);
      var1.writeInt(this.E);
      if (this.E > 0) {
         var1.writeShort(this.I);
         var1.writeShort(this.l);
         var1.writeShort(this.S);
      }

   }

   public void processPacket(INetHandlerPlayClient var1) {
      var1.handleSpawnObject(this);
   }

   public int a() {
      return this.H;
   }

   public int K() {
      return this.V;
   }

   public int E() {
      return this.x;
   }

   public int h() {
      return this.w;
   }

   public int b() {
      return this.I;
   }

   public int n() {
      return this.l;
   }

   public int T() {
      return this.S;
   }

   public int D() {
      return this.Q;
   }

   public int H() {
      return this.U;
   }

   public int v() {
      return this.h;
   }

   public int J() {
      return this.E;
   }

   public void M(int var1) {
      this.V = var1;
   }

   public void Q(int var1) {
      this.x = var1;
   }

   public void O(int var1) {
      this.w = var1;
   }

   public void V(int var1) {
      this.I = var1;
   }

   public void f(int var1) {
      this.l = var1;
   }

   public void e(int var1) {
      this.S = var1;
   }

   public void N(int var1) {
      this.E = var1;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayClient)var1);
   }
}
