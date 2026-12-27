package net.minecraft.client.multiplayer;

import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;

public enum ServerData$ServerResourceMode {
   ENABLED("enabled"),
   DISABLED("disabled"),
   PROMPT("prompt");

   public final IChatComponent motd;
   public static final ServerData$ServerResourceMode[] $VALUES = o();

   ServerData$ServerResourceMode(String arg2) {
      this.motd = new ChatComponentTranslation("addServer.resourcePack." + arg2, new Object[0]);
   }

   public IChatComponent getMotd() {
      return this.motd;
   }

   public static ServerData$ServerResourceMode[] o() {
      return new ServerData$ServerResourceMode[]{ENABLED, DISABLED, PROMPT};
   }
}
