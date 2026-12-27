package net.minecraft.client.multiplayer;

import net.minecraft.nbt.NBTTagCompound;

public class ServerData {
   public String serverName;
   public String serverIP;
   public String populationInfo;
   public String serverMOTD;
   public long pingToServer;
   public int version;
   public String gameVersion;
   public boolean I;
   public String playerList;
   public ServerData$ServerResourceMode resourceMode;
   public String serverIcon;
   public boolean lanServer;
   public static final long c = -2787143667243024337L;

   public ServerData(String var1, String var2, boolean var3) {
      this.version = (int)c;
      this.gameVersion = "1.8.9";
      this.resourceMode = ServerData$ServerResourceMode.PROMPT;
      this.serverName = var1;
      this.serverIP = var2;
      this.lanServer = var3;
   }

   public NBTTagCompound getNBTCompound() {
      NBTTagCompound var2 = new NBTTagCompound();
      var2.setString("name", this.serverName);
      var2.setString("ip", this.serverIP);
      if (this.serverIcon != null) {
         var2.setString("icon", this.serverIcon);
      }

      if (this.resourceMode == ServerData$ServerResourceMode.ENABLED) {
         var2.setBoolean("acceptTextures", true);
      } else if (this.resourceMode == ServerData$ServerResourceMode.DISABLED) {
         var2.setBoolean("acceptTextures", false);
      }

      return var2;
   }

   public ServerData$ServerResourceMode getResourceMode() {
      return this.resourceMode;
   }

   public void setResourceMode(ServerData$ServerResourceMode var1) {
      this.resourceMode = var1;
   }

   public static ServerData getServerDataFromNBTCompound(NBTTagCompound var0) {
      ServerData var2 = new ServerData(var0.getString("name"), var0.getString("ip"), false);
      if (var0.hasKey("icon", 8)) {
         var2.setBase64EncodedIconData(var0.getString("icon"));
      }

      if (var0.hasKey("acceptTextures", 1)) {
         if (var0.getBoolean("acceptTextures")) {
            var2.setResourceMode(ServerData$ServerResourceMode.ENABLED);
         } else {
            var2.setResourceMode(ServerData$ServerResourceMode.DISABLED);
         }
      } else {
         var2.setResourceMode(ServerData$ServerResourceMode.PROMPT);
      }

      return var2;
   }

   public String getBase64EncodedIconData() {
      return this.serverIcon;
   }

   public void setBase64EncodedIconData(String var1) {
      this.serverIcon = var1;
   }

   public boolean isOnLAN() {
      return this.lanServer;
   }

   public void copyFrom(ServerData var1) {
      this.serverIP = var1.serverIP;
      this.serverName = var1.serverName;
      this.setResourceMode(var1.getResourceMode());
      this.serverIcon = var1.serverIcon;
      this.lanServer = var1.lanServer;
   }
}
