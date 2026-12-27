package net.minecraft.client.network;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.ServerStatusResponse;
import net.minecraft.network.status.INetHandlerStatusClient;
import net.minecraft.network.status.client.C01PacketPing;
import net.minecraft.network.status.server.S00PacketServerInfo;
import net.minecraft.network.status.server.S01PacketPong;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import org.apache.commons.lang3.ArrayUtils;

public class OldServerPinger$1 implements INetHandlerStatusClient {
   public boolean F;
   public boolean v;
   public long G;
   final NetworkManager val$networkmanager;
   final ServerData val$server;
   final OldServerPinger this$0;

   OldServerPinger$1(OldServerPinger var1, NetworkManager var2, ServerData var3) {
      this.this$0 = var1;
      this.val$networkmanager = var2;
      this.val$server = var3;
      this.F = false;
      this.v = false;
      this.G = 0L;
   }

   public void handleServerInfo(S00PacketServerInfo var1) {
      if (this.v) {
         this.val$networkmanager.closeChannel(new ChatComponentText("Received unrequested status"));
      } else {
         this.v = true;
         ServerStatusResponse var3 = var1.getResponse();
         if (var3.getServerDescription() != null) {
            this.val$server.serverMOTD = var3.getServerDescription().getFormattedText();
         } else {
            this.val$server.serverMOTD = "";
         }

         if (var3.getProtocolVersionInfo() != null) {
            this.val$server.gameVersion = var3.getProtocolVersionInfo().getName();
            this.val$server.version = var3.getProtocolVersionInfo().getProtocol();
         } else {
            this.val$server.gameVersion = "Old";
            this.val$server.version = 0;
         }

         if (var3.getPlayerCountData() == null) {
            ServerData var10 = this.val$server;
            String var11 = String.valueOf(EnumChatFormatting.DARK_GRAY);
            var10.populationInfo = var11 + "???";
         } else {
            ServerData var10000 = this.val$server;
            String var10001 = String.valueOf(EnumChatFormatting.GRAY);
            var10000.populationInfo = var10001 + var3.getPlayerCountData().J() + String.valueOf(EnumChatFormatting.DARK_GRAY) + "/" + String.valueOf(EnumChatFormatting.GRAY) + var3.getPlayerCountData().V();
            if (ArrayUtils.isNotEmpty(var3.getPlayerCountData().getPlayers())) {
               StringBuilder var4 = new StringBuilder();

               for(GameProfile var8 : var3.getPlayerCountData().getPlayers()) {
                  if (var4.length() > 0) {
                     var4.append("\n");
                  }

                  var4.append(var8.getName());
               }

               if (var3.getPlayerCountData().getPlayers().length < var3.getPlayerCountData().J()) {
                  if (var4.length() > 0) {
                     var4.append("\n");
                  }

                  var4.append("... and ").append(var3.getPlayerCountData().J() - var3.getPlayerCountData().getPlayers().length).append(" more ...");
               }

               this.val$server.playerList = var4.toString();
            }
         }

         if (var3.getFavicon() != null) {
            String var9 = var3.getFavicon();
            if (var9.startsWith("data:image/png;base64,")) {
               this.val$server.setBase64EncodedIconData(var9.substring("data:image/png;base64,".length()));
            } else {
               OldServerPinger.logger.error("Invalid server icon (unknown format)");
            }
         } else {
            this.val$server.setBase64EncodedIconData((String)null);
         }

         this.G = Minecraft.getSystemTime();
         this.val$networkmanager.P(new C01PacketPing(this.G));
         this.F = true;
      }

   }

   public void handlePong(S01PacketPong var1) {
      long var2 = this.G;
      long var4 = Minecraft.getSystemTime();
      this.val$server.pingToServer = var4 - var2;
      this.val$networkmanager.closeChannel(new ChatComponentText("Finished"));
   }

   public void onDisconnect(IChatComponent var1) {
      if (!this.F) {
         OldServerPinger.logger.error("Can't ping " + this.val$server.serverIP + ": " + var1.getUnformattedText());
         ServerData var10000 = this.val$server;
         String var10001 = String.valueOf(EnumChatFormatting.DARK_RED);
         var10000.serverMOTD = var10001 + "Can't connect to server.";
         this.val$server.populationInfo = "";
         this.this$0.tryCompatibilityPing(this.val$server);
      }

   }
}
