package net.minecraft.network.play.client;

import client.minecraft.ViaLoadingBase;
import java.io.IOException;
import lombok.Generated;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumHand;

public class C08PacketPlayerBlockPlacement implements Packet {
   public static final BlockPos Z = new BlockPos(-1, -1, -1);
   public BlockPos position;
   public int placedBlockDirection;
   public ItemStack stack;
   public float S;
   public float k;
   public float R;
   public EnumHand g;
   public boolean L;
   public boolean r;
   public int a;
   public float n;
   public float z;

   public C08PacketPlayerBlockPlacement() {
      this.a = -999;
   }

   public C08PacketPlayerBlockPlacement(ItemStack var1) {
      this(Z, 255, var1, EnumHand.MAIN_HAND, Float.MAX_VALUE, Float.MAX_VALUE, -999, false, 0.0F, 0.0F, 0.0F);
   }

   public C08PacketPlayerBlockPlacement(ItemStack var1, int var2) {
      this(Z, 255, var1, EnumHand.MAIN_HAND, Float.MAX_VALUE, Float.MAX_VALUE, var2, false, 0.0F, 0.0F, 0.0F);
   }

   public C08PacketPlayerBlockPlacement(ItemStack var1, int var2, float var3, float var4) {
      this(Z, 255, var1, EnumHand.MAIN_HAND, var3, var4, var2, false, 0.0F, 0.0F, 0.0F);
   }

   public C08PacketPlayerBlockPlacement(BlockPos var1, int var2, ItemStack var3, float var4, float var5, float var6) {
      this.a = -999;
      this.position = var1;
      this.placedBlockDirection = var2;
      this.stack = var3 != null ? var3.copy() : null;
      this.S = var4;
      this.k = var5;
      this.R = var6;
   }

   public C08PacketPlayerBlockPlacement(BlockPos var1, int var2, ItemStack var3, EnumHand var4, float var5, float var6, int var7, boolean var8, float var9, float var10, float var11) {
      this.a = -999;
      this.position = var1;
      this.placedBlockDirection = var2;
      this.stack = var3 != null ? var3.copy() : null;
      this.S = var9;
      this.k = var10;
      this.R = var11;
      this.r = var8;
      this.L = !var8;
      this.a = var7;
      this.n = var5;
      this.z = var6;
      this.g = var4;
   }

   public C08PacketPlayerBlockPlacement(ItemStack var1, EnumHand var2, int var3) {
      this(Z, 255, var1, var2, Minecraft.getMinecraft().thePlayer.rotationYaw, Minecraft.getMinecraft().thePlayer.rotationPitch, var3, false, 0.0F, 0.0F, 0.0F);
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.position = var1.readBlockPos();
      this.placedBlockDirection = var1.readUnsignedByte();
      this.stack = var1.readItemStackFromBuffer();
      if (ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() <= 47) {
         this.S = (float)var1.readUnsignedByte() / 16.0F;
         this.k = (float)var1.readUnsignedByte() / 16.0F;
         this.R = (float)var1.readUnsignedByte() / 16.0F;
      } else {
         this.S = (float)var1.readUnsignedByte();
         this.k = (float)var1.readUnsignedByte();
         this.R = (float)var1.readUnsignedByte();
      }

   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeBlockPos(this.position);
      var1.writeByte(this.placedBlockDirection);
      var1.writeItemStackToBuffer(this.stack);
      if (ViaLoadingBase.getINSTANCE().getProtocolVersion().getVersion() <= 47) {
         var1.writeByte((int)(this.S * 16.0F));
         var1.writeByte((int)(this.k * 16.0F));
         var1.writeByte((int)(this.R * 16.0F));
      }

      var1.writeByte((int)this.S);
      var1.writeByte((int)this.k);
      var1.writeByte((int)this.R);
   }

   public void processPacket(INetHandlerPlayServer var1) {
      var1.processPlayerBlockPlacement(this);
   }

   public float L() {
      return this.S;
   }

   public float u() {
      return this.k;
   }

   public float D() {
      return this.R;
   }

   @Generated
   public BlockPos getPosition() {
      return this.position;
   }

   @Generated
   public int getPlacedBlockDirection() {
      return this.placedBlockDirection;
   }

   @Generated
   public ItemStack getStack() {
      return this.stack;
   }

   @Generated
   public float E() {
      return this.S;
   }

   @Generated
   public float X() {
      return this.k;
   }

   @Generated
   public float T() {
      return this.R;
   }

   @Generated
   public EnumHand y() {
      return this.g;
   }

   @Generated
   public boolean x() {
      return this.L;
   }

   @Generated
   public boolean c() {
      return this.r;
   }

   @Generated
   public int A() {
      return this.a;
   }

   @Generated
   public float B() {
      return this.n;
   }

   @Generated
   public float H() {
      return this.z;
   }

   @Generated
   public String toString() {
      String var10000 = String.valueOf(this.getPosition());
      int var10001 = this.getPlacedBlockDirection();
      String var10002 = String.valueOf(this.getStack());
      float var10003 = this.E();
      float var10004 = this.X();
      float var10005 = this.T();
      String var10006 = String.valueOf(this.y());
      boolean var10007 = this.x();
      boolean var10008 = this.c();
      int var10009 = this.A();
      float var10010 = this.B();
      float var1 = this.H();
      float var2 = var10010;
      int var3 = var10009;
      boolean var4 = var10008;
      boolean var5 = var10007;
      String var6 = var10006;
      float var7 = var10005;
      float var8 = var10004;
      float var9 = var10003;
      String var10 = var10002;
      int var11 = var10001;
      String var12 = var10000;
      return "C08PacketPlayerBlockPlacement(position=" + var12 + ", placedBlockDirection=" + var11 + ", stack=" + var10 + ", facingX=" + var9 + ", facingY=" + var8 + ", facingZ=" + var7 + ", hand=" + var6 + ", useItem=" + var5 + ", placeBlock=" + var4 + ", sequence=" + var3 + ", rotationYaw=" + var2 + ", rotationPitch=" + var1 + ")";
   }

   @Generated
   public void E(int var1) {
      this.placedBlockDirection = var1;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayServer)var1);
   }
}
