package client.network;

import java.io.IOException;
import lombok.Generated;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NoOpPacket;
import net.minecraft.network.PacketBuffer;
import net.minecraft.network.play.INetHandlerPlayServer;

public class ServerBoundPlayerCommandPacket extends NoOpPacket {
   public int entityId;
   public PlayerCommandAction playerCommandAction;
   public int data;

   public ServerBoundPlayerCommandPacket(int var1, PlayerCommandAction var2) {
      this.entityId = var1;
      this.playerCommandAction = var2;
      this.data = 0;
   }

   public void readPacketData(PacketBuffer var1) throws IOException {
   }

   public void writePacketData(PacketBuffer var1) throws IOException {
   }

   public void processPacket(INetHandlerPlayServer var1) {
   }

   @Generated
   public int getEntityId() {
      return this.entityId;
   }

   @Generated
   public PlayerCommandAction getPlayerCommandAction() {
      return this.playerCommandAction;
   }

   @Generated
   public int getData() {
      return this.data;
   }

   @Generated
   public void setEntityId(int var1) {
      this.entityId = var1;
   }

   @Generated
   public void setPlayerCommandAction(PlayerCommandAction var1) {
      this.playerCommandAction = var1;
   }

   @Generated
   public void setData(int var1) {
      this.data = var1;
   }

   @Generated
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ServerBoundPlayerCommandPacket)) {
         return false;
      } else {
         ServerBoundPlayerCommandPacket var2 = (ServerBoundPlayerCommandPacket)var1;
         if (!var2.canEqual(this)) {
            return false;
         } else if (this.getEntityId() != var2.getEntityId()) {
            return false;
         } else if (this.getData() != var2.getData()) {
            return false;
         } else {
            PlayerCommandAction var3 = this.getPlayerCommandAction();
            PlayerCommandAction var4 = var2.getPlayerCommandAction();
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
      return var1 instanceof ServerBoundPlayerCommandPacket;
   }

   @Generated
   public int hashCode() {
      boolean var2 = true;
      int var3 = 1;
      var3 = var3 * 59 + this.getEntityId();
      var3 = var3 * 59 + this.getData();
      PlayerCommandAction var4 = this.getPlayerCommandAction();
      var3 = var3 * 59 + (var4 == null ? 43 : var4.hashCode());
      return var3;
   }

   @Generated
   public String toString() {
      int var10000 = this.getEntityId();
      String var10001 = String.valueOf(this.getPlayerCommandAction());
      int var1 = this.getData();
      String var2 = var10001;
      int var3 = var10000;
      return "ServerBoundPlayerCommand(id=" + var3 + ", action=" + var2 + ", data=" + var1 + ")";
   }

   public void processPacket(INetHandler var1) {
      this.processPacket((INetHandlerPlayServer)var1);
   }
}
