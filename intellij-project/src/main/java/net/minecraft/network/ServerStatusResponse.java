package net.minecraft.network;

import net.minecraft.util.IChatComponent;

public class ServerStatusResponse {
   public IChatComponent serverMotd;
   public ServerStatusResponse$PlayerCountData playerCount;
   public ServerStatusResponse$MinecraftProtocolVersionIdentifier protocolVersion;
   public String favicon;

   public IChatComponent getServerDescription() {
      return this.serverMotd;
   }

   public void setServerDescription(IChatComponent var1) {
      this.serverMotd = var1;
   }

   public ServerStatusResponse$PlayerCountData getPlayerCountData() {
      return this.playerCount;
   }

   public void setPlayerCountData(ServerStatusResponse$PlayerCountData var1) {
      this.playerCount = var1;
   }

   public ServerStatusResponse$MinecraftProtocolVersionIdentifier getProtocolVersionInfo() {
      return this.protocolVersion;
   }

   public void setProtocolVersionInfo(ServerStatusResponse$MinecraftProtocolVersionIdentifier var1) {
      this.protocolVersion = var1;
   }

   public void setFavicon(String var1) {
      this.favicon = var1;
   }

   public String getFavicon() {
      return this.favicon;
   }
}
