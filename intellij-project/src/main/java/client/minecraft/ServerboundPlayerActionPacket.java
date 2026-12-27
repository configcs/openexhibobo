package client.minecraft;

import java.io.IOException;
import lombok.Generated;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NoOpPacket;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.network.play.client.C07PacketPlayerDigging$Action;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;

public class ServerboundPlayerActionPacket extends NoOpPacket {
   public BlockPos blockPos;
   public EnumFacing facing;
   public C07PacketPlayerDigging$Action action;
   public int sequence;

   public ServerboundPlayerActionPacket(C07PacketPlayerDigging$Action var1, BlockPos var2, EnumFacing var3, int var4) {
      this.blockPos = var2;
      this.facing = var3;
      this.action = var1;
      this.sequence = var4;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
   }

   public void handlePacket(INetHandlerPlayServer var1) {
   }

   @Generated
   public BlockPos getBlockPos() {
      return this.blockPos;
   }

   @Generated
   public EnumFacing getFacing() {
      return this.facing;
   }

   @Generated
   public C07PacketPlayerDigging$Action getAction() {
      return this.action;
   }

   @Generated
   public int getSequence() {
      return this.sequence;
   }

   @Generated
   public void setBlockPos(BlockPos var1) {
      this.blockPos = var1;
   }

   @Generated
   public void setFacing(EnumFacing var1) {
      this.facing = var1;
   }

   @Generated
   public void setAction(C07PacketPlayerDigging$Action var1) {
      this.action = var1;
   }

   @Generated
   public void setSequence(int var1) {
      this.sequence = var1;
   }

   @Generated
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ServerboundPlayerActionPacket)) {
         return false;
      } else {
         ServerboundPlayerActionPacket var2 = (ServerboundPlayerActionPacket)var1;
         if (!var2.canEqual(this)) {
            return false;
         } else if (this.getSequence() != var2.getSequence()) {
            return false;
         } else {
            BlockPos var3 = this.getBlockPos();
            BlockPos var4 = var2.getBlockPos();
            if (var3 == null) {
               if (var4 != null) {
                  return false;
               }
            } else if (!var3.equals(var4)) {
               return false;
            }

            EnumFacing var5 = this.getFacing();
            EnumFacing var6 = var2.getFacing();
            if (var5 == null) {
               if (var6 != null) {
                  return false;
               }
            } else if (!var5.equals(var6)) {
               return false;
            }

            C07PacketPlayerDigging$Action var7 = this.getAction();
            C07PacketPlayerDigging$Action var8 = var2.getAction();
            if (var7 == null) {
               if (var8 != null) {
                  return false;
               }
            } else if (!var7.equals(var8)) {
               return false;
            }

            return true;
         }
      }
   }

   @Generated
   public boolean canEqual(Object var1) {
      return var1 instanceof ServerboundPlayerActionPacket;
   }

   @Generated
   public int hashCode() {
      boolean var2 = true;
      int var3 = 1;
      var3 = var3 * 59 + this.getSequence();
      BlockPos var4 = this.getBlockPos();
      var3 = var3 * 59 + (var4 == null ? 43 : var4.hashCode());
      EnumFacing var5 = this.getFacing();
      var3 = var3 * 59 + (var5 == null ? 43 : var5.hashCode());
      C07PacketPlayerDigging$Action var6 = this.getAction();
      var3 = var3 * 59 + (var6 == null ? 43 : var6.hashCode());
      return var3;
   }

   @Generated
   public String toString() {
      String var10000 = String.valueOf(this.getBlockPos());
      String var10001 = String.valueOf(this.getFacing());
      String var10002 = String.valueOf(this.getAction());
      int var1 = this.getSequence();
      String var2 = var10002;
      String var3 = var10001;
      String var4 = var10000;
      return "ServerBoundPlayerAction(pos=" + var4 + ", facing=" + var3 + ", action=" + var2 + ", id=" + var1 + ")";
   }

   public void processPacket(INetHandler var1) {
      this.handlePacket((INetHandlerPlayServer)var1);
   }
}
