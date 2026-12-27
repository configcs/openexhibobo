package net.minecraft.client.gui;

import java.net.UnknownHostException;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.util.EnumChatFormatting;

public class ServerListEntryNormal$1 implements Runnable {
   final ServerListEntryNormal this$0;

   ServerListEntryNormal$1(ServerListEntryNormal var1) {
      this.this$0 = var1;
   }

   public void run() {
      try {
         this.this$0.owner.getOldServerPinger().ping(this.this$0.server);
      } catch (UnknownHostException var2) {
         this.this$0.server.pingToServer = -1L;
         ServerData var4 = this.this$0.server;
         String var5 = String.valueOf(EnumChatFormatting.DARK_RED);
         var4.serverMOTD = var5 + "Can't resolve hostname";
      } catch (Exception var3) {
         this.this$0.server.pingToServer = -1L;
         ServerData var10000 = this.this$0.server;
         String var10001 = String.valueOf(EnumChatFormatting.DARK_RED);
         var10000.serverMOTD = var10001 + "Can't connect to server.";
      }

   }
}
