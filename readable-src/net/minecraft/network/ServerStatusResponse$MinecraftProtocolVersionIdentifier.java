package net.minecraft.network;

public class ServerStatusResponse$MinecraftProtocolVersionIdentifier {
   public final String name;
   public final int protocol;

   public ServerStatusResponse$MinecraftProtocolVersionIdentifier(String var1, int var2) {
      this.name = var1;
      this.protocol = var2;
   }

   public String getName() {
      return this.name;
   }

   public int getProtocol() {
      return this.protocol;
   }
}
