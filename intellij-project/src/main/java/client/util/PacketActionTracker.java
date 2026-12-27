package client.util;

import net.minecraft.network.Packet;
import net.minecraft.network.play.client.C02PacketUseEntity;
import net.minecraft.network.play.client.C03PacketPlayer;
import net.minecraft.network.play.client.C07PacketPlayerDigging;
import net.minecraft.network.play.client.C08PacketPlayerBlockPlacement;
import net.minecraft.network.play.client.C09PacketHeldItemChange;
import net.minecraft.network.play.client.C0APacketAnimation;
import net.minecraft.network.play.client.C0DPacketCloseWindow;
import net.minecraft.network.play.client.C0EPacketClickWindow;
import net.minecraft.network.play.client.C16PacketClientStatus;
import net.minecraft.network.play.client.C16PacketClientStatus$EnumState;
import net.minecraft.util.BlockPos;

public class PacketActionTracker {
   public boolean usedEntity = false;
   public boolean diggingBlock = false;
   public boolean placedBlock = false;
   public boolean changedHeldItem = false;
   public boolean swungArm = false;
   public boolean inventoryAction = false;

   public void processPacket(Packet var1) {
      if (var1 instanceof C02PacketUseEntity) {
         this.usedEntity = true;
      }

      if (var1 instanceof C07PacketPlayerDigging) {
         this.diggingBlock = true;
      }

      if (var1 instanceof C08PacketPlayerBlockPlacement) {
         BlockPos var3 = ((C08PacketPlayerBlockPlacement)var1).getPosition();
         if (var3.getX() != -1 || var3.getY() != -1 || var3.getZ() != -1) {
            this.placedBlock = true;
         }
      }

      if (var1 instanceof C09PacketHeldItemChange) {
         this.changedHeldItem = true;
      }

      if (var1 instanceof C0APacketAnimation) {
         this.swungArm = true;
      }

      if (var1 instanceof C0DPacketCloseWindow || var1 instanceof C0EPacketClickWindow || var1 instanceof C16PacketClientStatus && ((C16PacketClientStatus)var1).getStatus() == C16PacketClientStatus$EnumState.OPEN_INVENTORY_ACHIEVEMENT) {
         this.inventoryAction = true;
      }

      if (var1 instanceof C03PacketPlayer) {
         this.usedEntity = false;
         this.diggingBlock = false;
         this.placedBlock = false;
         this.changedHeldItem = false;
         this.swungArm = false;
      }

   }

   public boolean hasAnyAction() {
      return this.matches(false, false, false, false, false, false);
   }

   public boolean matches(boolean var1, boolean var2, boolean var3, boolean var4, boolean var5, boolean var6) {
      if (this.changedHeldItem && !var1) {
         return true;
      } else if (this.usedEntity && !var2) {
         return true;
      } else if (this.swungArm && !var3) {
         return true;
      } else if (this.placedBlock && !var4) {
         return true;
      } else if (this.inventoryAction && !var5) {
         return true;
      } else {
         return this.diggingBlock && !var6;
      }
   }
}
