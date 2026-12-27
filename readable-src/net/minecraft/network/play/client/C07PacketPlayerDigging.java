package net.minecraft.network.play.client;

import java.io.IOException;
import lombok.Generated;
import net.minecraft.network.INetHandler;
import net.minecraft.network.Packet;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class C07PacketPlayerDigging implements Packet {
   public BlockPos position;
   public EnumFacing facing;
   public C07PacketPlayerDigging$Action status;
   public boolean J = false;
   public boolean R = false;
   public int O = -999;
   public static final Integer[] c = new Integer[]{null, -999};

   public C07PacketPlayerDigging() {
   }

   public C07PacketPlayerDigging(C07PacketPlayerDigging$Action var1, BlockPos var2, EnumFacing var3) {
      this.status = var1;
      this.position = var2;
      this.facing = var3;
   }

   public C07PacketPlayerDigging(C07PacketPlayerDigging$Action var1, BlockPos var2, EnumFacing var3, int var4) {
      this.status = var1;
      this.position = var2;
      this.facing = var3;
      this.O = var4;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
      this.status = (C07PacketPlayerDigging$Action)var1.readEnumValue(C07PacketPlayerDigging$Action.class);
      this.position = var1.readBlockPos();
      this.facing = EnumFacing.a(var1.readUnsignedByte());
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
      var1.writeEnumValue(this.status);
      var1.writeBlockPos(this.position);
      var1.writeByte(this.facing.getIndex());
   }

   public void processPacket(INetHandlerPlayServer var1) {
      var1.processPlayerDigging(this);
   }

   @Generated
   public BlockPos getPosition() {
      return this.position;
   }

   @Generated
   public EnumFacing getFacing() {
      return this.facing;
   }

   @Generated
   public C07PacketPlayerDigging$Action getStatus() {
      return this.status;
   }

   @Generated
   public boolean z() {
      return this.J;
   }

   @Generated
   public boolean X() {
      return this.R;
   }

   @Generated
   public int B() {
      return this.O;
   }

   @Generated
   public String toString() {
      String var10000 = String.valueOf(this.getPosition());
      String var10001 = String.valueOf(this.getFacing());
      String var10002 = String.valueOf(this.getStatus());
      boolean var10003 = this.z();
      boolean var10004 = this.X();
      int var1 = this.B();
      boolean var2 = var10004;
      boolean var3 = var10003;
      String var4 = var10002;
      String var5 = var10001;
      String var6 = var10000;
      return "C07PacketPlayerDigging(position=" + var6 + ", facing=" + var5 + ", status=" + var4 + ", startDestroyingBlock=" + var3 + ", cancelDestroyingBlock=" + var2 + ", sequence=" + var1 + ")";
   }

   @Generated
   public void R(boolean var1) {
      this.J = var1;
   }

   @Generated
   public void M(boolean var1) {
      this.R = var1;
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayServer)var1);
   }
}
