package client.minecraft;

import java.io.IOException;
import lombok.Generated;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NoOpPacket;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;
import net.minecraft.util.EnumHand;

public class PacketTryUseItem extends NoOpPacket {
   EnumHand enumHand;
   public static final String TO_STRING_PREFIX = "CPacketPlayerTryUseItem(hand=";

   public void readPacketData(PacketBuffer var1) throws IOException {
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
   }

   public void handlePacket(INetHandlerPlayServer var1) {
   }

   @Generated
   public EnumHand getEnumHand() {
      return this.enumHand;
   }

   @Generated
   public void setEnumHand(EnumHand var1) {
      this.enumHand = var1;
   }

   @Generated
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof PacketTryUseItem)) {
         return false;
      } else {
         PacketTryUseItem var2 = (PacketTryUseItem)var1;
         if (!var2.canEqual(this)) {
            return false;
         } else {
            EnumHand var3 = this.getEnumHand();
            EnumHand var4 = var2.getEnumHand();
            if (var3 == null) {
               if (var4 != null) {
                  return false;
               }
            } else if (!var3.equals(var4)) {
               return false;
            }

            return true;
         }
      }
   }

   @Generated
   public boolean canEqual(Object var1) {
      return var1 instanceof PacketTryUseItem;
   }

   @Generated
   public int hashCode() {
      boolean var2 = true;
      int var3 = 1;
      EnumHand var4 = this.getEnumHand();
      var3 = var3 * 59 + (var4 == null ? 43 : var4.hashCode());
      return var3;
   }

   @Generated
   public String toString() {
      return "CPacketPlayerTryUseItem(hand=" + String.valueOf(this.getEnumHand()) + ")";
   }

   @Generated
   public PacketTryUseItem(EnumHand var1) {
      this.enumHand = var1;
   }

   public void processPacket(INetHandler var1) {
      this.handlePacket((INetHandlerPlayServer)var1);
   }
}
